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
package com.alibaba.nacos.spring.util;

import org.junit.Assert;
import org.junit.Test;
import org.springframework.beans.factory.support.DefaultListableBeanFactory;

import com.alibaba.nacos.spring.beans.factory.annotation.AiServiceBeanBuilder;
import com.alibaba.nacos.spring.beans.factory.annotation.LockServiceBeanBuilder;

/**
 * {@link NacosBeanUtils} AI bean registration Test (Nacos 3.x new).
 *
 * @author nacos-spring-project
 * @since 3.0.0
 */
public class NacosBeanUtilsAiTest {

	@Test
	public void testRegisterNacosAiBeans() {
		DefaultListableBeanFactory registry = new DefaultListableBeanFactory();

		NacosBeanUtils.registerNacosAiBeans(registry);

		Assert.assertTrue(registry
				.containsBeanDefinition(AiServiceBeanBuilder.BEAN_NAME));
		Assert.assertTrue(registry
				.containsBeanDefinition(LockServiceBeanBuilder.BEAN_NAME));
	}

	@Test
	public void testRegisterNacosCommonBeansIncludesAiBeans() {
		DefaultListableBeanFactory registry = new DefaultListableBeanFactory();

		NacosBeanUtils.registerNacosCommonBeans(registry);

		Assert.assertTrue(registry
				.containsBeanDefinition(AiServiceBeanBuilder.BEAN_NAME));
		Assert.assertTrue(registry
				.containsBeanDefinition(LockServiceBeanBuilder.BEAN_NAME));
	}
}
