/*
 *
 *  * Licensed to the Apache Software Foundation (ASF) under one or more
 *  * contributor license agreements.  See the NOTICE file distributed with
 *  * this work for additional information regarding copyright ownership.
 *  * The ASF licenses this file to You under the Apache License, Version 2.0
 *  * (the "License"); you may not use this file except in compliance with
 *  * the License.  You may obtain a copy of the License at
 *  *
 *  *     http://www.apache.org/licenses/LICENSE-2.0
 *  *
 *  * Unless required by applicable law or agreed to in writing, software
 *  * distributed under the License is distributed on an "AS IS" BASIS,
 *  * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  * See the License for the specific language governing permissions and
 *  * limitations under the License.
 *
 */

package com.alibaba.nacos.spring.aot;

import com.alibaba.nacos.api.annotation.NacosInjected;
import com.alibaba.nacos.api.config.annotation.NacosConfigListener;
import com.alibaba.nacos.api.config.annotation.NacosConfigurationProperties;
import com.alibaba.nacos.api.config.annotation.NacosValue;
import com.alibaba.nacos.api.config.convert.NacosConfigConverter;
import org.springframework.aot.generate.GenerationContext;
import org.springframework.aot.hint.ExecutableMode;
import org.springframework.aot.hint.MemberCategory;
import org.springframework.beans.factory.aot.BeanRegistrationAotContribution;
import org.springframework.beans.factory.aot.BeanRegistrationAotProcessor;
import org.springframework.beans.factory.aot.BeanRegistrationCode;
import org.springframework.beans.factory.support.RegisteredBean;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.util.ReflectionUtils;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * {@link NacosInjected}, {@link NacosValue}, {@link NacosConfigListener} and
 * {@link NacosConfigurationProperties} AotProcessor.
 * <p>
 * Nacos Spring injects values and invokes methods reflectively at runtime, so the relevant
 * reflection metadata must be registered at AOT / GraalVM native-image build time:
 * <ul>
 * <li>fields annotated with {@link NacosInjected} or {@link NacosValue} (field
 * injection);</li>
 * <li>methods annotated with {@link NacosInjected}, {@link NacosValue} (method / setter
 * injection) or {@link NacosConfigListener} (listener methods invoked reflectively);</li>
 * <li>custom {@link NacosConfigListener#converter()} implementations (instantiated
 * reflectively);</li>
 * <li>beans annotated with {@link NacosConfigurationProperties} and their nested bean
 * types (bound through Spring {@code DataBinder} and reflective field inspection).</li>
 * </ul>
 *
 * @author SuperZ1999
 * @author nacos-spring-project
 */
public class NacosAnnotationBeanRegistrationAotProcessor implements BeanRegistrationAotProcessor {

    @Override
    public BeanRegistrationAotContribution processAheadOfTime(RegisteredBean registeredBean) {
        Class<?> beanClass = registeredBean.getBeanClass();
        Hints hints = new Hints();

        // 1. Field injection: @NacosInjected / @NacosValue on fields
        ReflectionUtils.doWithFields(beanClass, field -> {
            if (AnnotatedElementUtils.hasAnnotation(field, NacosInjected.class)
                    || AnnotatedElementUtils.hasAnnotation(field, NacosValue.class)) {
                hints.fields.add(field);
            }
        });

        // 2. Method (setter) injection and @NacosConfigListener methods
        ReflectionUtils.doWithMethods(beanClass, method -> {
            if (AnnotatedElementUtils.hasAnnotation(method, NacosInjected.class)
                    || AnnotatedElementUtils.hasAnnotation(method, NacosValue.class)) {
                hints.methods.add(method);
            }
            NacosConfigListener listener = AnnotatedElementUtils.findMergedAnnotation(method,
                    NacosConfigListener.class);
            if (listener != null) {
                hints.methods.add(method);
                Class<? extends NacosConfigConverter> converterClass = listener.converter();
                if (!NacosConfigConverter.class.equals(converterClass)) {
                    hints.converterTypes.add(converterClass);
                }
            }
        });

        // 3. @NacosConfigurationProperties binding (DataBinder + reflective field inspection)
        if (AnnotatedElementUtils.hasAnnotation(beanClass, NacosConfigurationProperties.class)) {
            collectBindingTypes(beanClass, hints.bindingTypes, new HashSet<>());
        }

        if (hints.isEmpty()) {
            return null;
        }
        return new AotContribution(hints);
    }

    /**
     * Recursively collect the types that participate in
     * {@link NacosConfigurationProperties} binding.
     */
    private static void collectBindingTypes(Class<?> type, Set<Class<?>> bindingTypes,
            Set<Class<?>> visited) {
        if (type == null || !visited.add(type)) {
            return;
        }
        if (type.isPrimitive() || type.isEnum() || type.isArray() || type.isInterface()) {
            return;
        }
        String name = type.getName();
        if (name.startsWith("java.") || name.startsWith("javax.") || name.startsWith("jakarta.")) {
            return;
        }
        bindingTypes.add(type);
        ReflectionUtils.doWithFields(type, field -> collectBindingTypes(field.getType(),
                bindingTypes, visited));
    }

    private static class Hints {
        private final List<Field> fields = new ArrayList<>();
        private final List<Method> methods = new ArrayList<>();
        private final List<Class<?>> converterTypes = new ArrayList<>();
        private final Set<Class<?>> bindingTypes = new LinkedHashSet<>();

        private boolean isEmpty() {
            return fields.isEmpty() && methods.isEmpty() && converterTypes.isEmpty()
                    && bindingTypes.isEmpty();
        }
    }

    private static class AotContribution implements BeanRegistrationAotContribution {
        private final Hints hints;

        public AotContribution(Hints hints) {
            this.hints = hints;
        }

        @Override
        public void applyTo(GenerationContext generationContext,
                BeanRegistrationCode beanRegistrationCode) {
            for (Field field : hints.fields) {
                generationContext.getRuntimeHints().reflection().registerField(field);
            }
            for (Method method : hints.methods) {
                generationContext.getRuntimeHints().reflection().registerMethod(method,
                        ExecutableMode.INVOKE);
            }
            for (Class<?> converterType : hints.converterTypes) {
                generationContext.getRuntimeHints().reflection().registerType(converterType,
                        MemberCategory.INVOKE_DECLARED_CONSTRUCTORS);
            }
            for (Class<?> bindingType : hints.bindingTypes) {
                generationContext.getRuntimeHints().reflection().registerType(bindingType,
                        MemberCategory.DECLARED_FIELDS,
                        MemberCategory.INVOKE_DECLARED_CONSTRUCTORS,
                        MemberCategory.INTROSPECT_PUBLIC_METHODS,
                        MemberCategory.INVOKE_PUBLIC_METHODS);
            }
        }
    }
}
