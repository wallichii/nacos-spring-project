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

import java.util.Properties;

import org.junit.Assert;
import org.junit.Test;
import org.springframework.beans.factory.support.DefaultListableBeanFactory;

import static com.alibaba.nacos.spring.util.NacosBeanUtils.AI_GLOBAL_NACOS_PROPERTIES_BEAN_NAME;
import static com.alibaba.nacos.spring.util.NacosBeanUtils.GLOBAL_NACOS_PROPERTIES_BEAN_NAME;
import static com.alibaba.nacos.spring.util.NacosBeanUtils.LOCK_GLOBAL_NACOS_PROPERTIES_BEAN_NAME;

/**
 * {@link GlobalNacosPropertiesSource} Test, covering the Nacos 3.x AI/LOCK sources.
 *
 * @author nacos-spring-project
 * @since 3.0.0
 */
public class GlobalNacosPropertiesSourceTest {

	@Test
	public void testAiSourceFallsBackToGlobal() {
		DefaultListableBeanFactory beanFactory = new DefaultListableBeanFactory();
		Properties global = new Properties();
		global.setProperty("serverAddr", "127.0.0.1:8848");
		beanFactory.registerSingleton(GLOBAL_NACOS_PROPERTIES_BEAN_NAME, global);

		Properties merged = GlobalNacosPropertiesSource.AI
				.getMergedGlobalProperties(beanFactory);

		Assert.assertEquals("127.0.0.1:8848", merged.getProperty("serverAddr"));
	}

	@Test
	public void testAiSourceMergesSpecificProperties() {
		DefaultListableBeanFactory beanFactory = new DefaultListableBeanFactory();
		Properties global = new Properties();
		global.setProperty("serverAddr", "127.0.0.1:8848");
		beanFactory.registerSingleton(GLOBAL_NACOS_PROPERTIES_BEAN_NAME, global);
		Properties ai = new Properties();
		ai.setProperty("namespace", "ns-ai");
		beanFactory.registerSingleton(AI_GLOBAL_NACOS_PROPERTIES_BEAN_NAME, ai);

		Properties merged = GlobalNacosPropertiesSource.AI
				.getMergedGlobalProperties(beanFactory);

		Assert.assertEquals("ns-ai", merged.getProperty("namespace"));
		Assert.assertEquals("127.0.0.1:8848", merged.getProperty("serverAddr"));
	}

	@Test
	public void testLockSourceFallsBackToGlobal() {
		DefaultListableBeanFactory beanFactory = new DefaultListableBeanFactory();
		Properties global = new Properties();
		global.setProperty("serverAddr", "127.0.0.1:8848");
		beanFactory.registerSingleton(GLOBAL_NACOS_PROPERTIES_BEAN_NAME, global);

		Properties merged = GlobalNacosPropertiesSource.LOCK
				.getMergedGlobalProperties(beanFactory);

		Assert.assertEquals("127.0.0.1:8848", merged.getProperty("serverAddr"));
	}

	@Test
	public void testLockSourceMergesSpecificProperties() {
		DefaultListableBeanFactory beanFactory = new DefaultListableBeanFactory();
		Properties global = new Properties();
		global.setProperty("serverAddr", "127.0.0.1:8848");
		beanFactory.registerSingleton(GLOBAL_NACOS_PROPERTIES_BEAN_NAME, global);
		Properties lock = new Properties();
		lock.setProperty("namespace", "ns-lock");
		beanFactory.registerSingleton(LOCK_GLOBAL_NACOS_PROPERTIES_BEAN_NAME, lock);

		Properties merged = GlobalNacosPropertiesSource.LOCK
				.getMergedGlobalProperties(beanFactory);

		Assert.assertEquals("ns-lock", merged.getProperty("namespace"));
		Assert.assertEquals("127.0.0.1:8848", merged.getProperty("serverAddr"));
	}
}
