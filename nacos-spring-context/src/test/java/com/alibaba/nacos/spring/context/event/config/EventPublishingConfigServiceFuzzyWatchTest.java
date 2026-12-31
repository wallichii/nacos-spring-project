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
package com.alibaba.nacos.spring.context.event.config;

import java.util.Properties;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.Future;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.support.GenericApplicationContext;

import com.alibaba.nacos.api.config.ConfigService;
import com.alibaba.nacos.api.config.listener.FuzzyWatchEventWatcher;

/**
 * {@link EventPublishingConfigService} fuzzy watch delegation Test
 * (Nacos 3.x new APIs).
 *
 * @author nacos-spring-project
 * @since 3.0.0
 */
public class EventPublishingConfigServiceFuzzyWatchTest {

	private ConfigService mockConfigService;

	private ConfigurableApplicationContext context;

	private EventPublishingConfigService configService;

	@Before
	public void init() {
		this.mockConfigService = Mockito.mock(ConfigService.class);
		this.context = new GenericApplicationContext();
		this.context.refresh();
		this.configService = new EventPublishingConfigService(mockConfigService,
				new Properties(), context, new Executor() {
					@Override
					public void execute(Runnable command) {
						command.run();
					}
				});
	}

	@After
	public void destroy() {
		this.context.close();
	}

	@Test
	public void testFuzzyWatchDelegation() throws Exception {
		FuzzyWatchEventWatcher watcher = Mockito.mock(FuzzyWatchEventWatcher.class);
		Future<Set<String>> future = new CompletableFuture<Set<String>>();
		Mockito.when(mockConfigService.fuzzyWatchWithGroupKeys("group*", watcher))
				.thenReturn(future);
		Mockito.when(mockConfigService.fuzzyWatchWithGroupKeys("data*", "group*", watcher))
				.thenReturn(future);

		configService.fuzzyWatch("group*", watcher);
		configService.fuzzyWatch("data*", "group*", watcher);
		Assert.assertSame(future, configService.fuzzyWatchWithGroupKeys("group*", watcher));
		Assert.assertSame(future,
				configService.fuzzyWatchWithGroupKeys("data*", "group*", watcher));
		configService.cancelFuzzyWatch("group*", watcher);
		configService.cancelFuzzyWatch("data*", "group*", watcher);

		Mockito.verify(mockConfigService).fuzzyWatch("group*", watcher);
		Mockito.verify(mockConfigService).fuzzyWatch("data*", "group*", watcher);
		Mockito.verify(mockConfigService).fuzzyWatchWithGroupKeys("group*", watcher);
		Mockito.verify(mockConfigService).fuzzyWatchWithGroupKeys("data*", "group*", watcher);
		Mockito.verify(mockConfigService).cancelFuzzyWatch("group*", watcher);
		Mockito.verify(mockConfigService).cancelFuzzyWatch("data*", "group*", watcher);
	}
}
