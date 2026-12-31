/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.alibaba.nacos.spring.context.annotation.ai;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.springframework.context.annotation.Import;

import com.alibaba.nacos.api.annotation.NacosInjected;
import com.alibaba.nacos.api.annotation.NacosProperties;

/**
 * Annotation for enabling Nacos 3.x AI module features (AiService/LockService injection,
 * MCP/Agent/Prompt/Skill services, etc.).
 * <p>
 * This annotation can be applied to any Spring {@code @Configuration} class:
 * <pre class="code">
 * &#64;Configuration
 * &#64;EnableNacosAi(globalProperties = @NacosProperties(serverAddr = "127.0.0.1:8848"))
 * public class NacosAiConfiguration {
 *
 *     &#64;NacosInjected
 *     private AiService aiService;
 *
 *     &#64;NacosInjected
 *     private LockService lockService;
 * }
 * </pre>
 *
 * @author nacos-spring-project
 * @see NacosInjected
 * @see com.alibaba.nacos.api.ai.AiService
 * @see com.alibaba.nacos.api.lock.LockService
 * @since 3.0.0
 */
@Target({ ElementType.TYPE, ElementType.ANNOTATION_TYPE })
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Import({ NacosAiBeanDefinitionRegistrar.class, EnableNacosAiAotProcessor.class })
public @interface EnableNacosAi {

	/**
	 * Global {@link NacosProperties Nacos Properties} for AI services.
	 *
	 * @return required
	 * @see NacosInjected#properties()
	 */
	NacosProperties globalProperties();
}
