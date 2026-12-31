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
package com.alibaba.nacos.spring.factory;

import java.util.Properties;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Future;

import org.junit.Assert;
import org.junit.Test;
import org.mockito.Mockito;

import com.alibaba.nacos.api.naming.NamingService;
import com.alibaba.nacos.api.naming.listener.FuzzyWatchEventWatcher;
import com.alibaba.nacos.api.naming.pojo.ListView;

/**
 * {@link DelegatingNamingService} fuzzy watch delegation Test (Nacos 3.x new APIs).
 *
 * @author nacos-spring-project
 * @since 3.0.0
 */
public class DelegatingNamingServiceFuzzyWatchTest {

	@Test
	public void testFuzzyWatchDelegation() throws Exception {
		NamingService delegate = Mockito.mock(NamingService.class);
		FuzzyWatchEventWatcher watcher = Mockito.mock(FuzzyWatchEventWatcher.class);
		Future<ListView<String>> future = new CompletableFuture<ListView<String>>();
		Mockito.when(delegate.fuzzyWatchWithServiceKeys("group*", watcher))
				.thenReturn(future);
		Mockito.when(delegate.fuzzyWatchWithServiceKeys("svc*", "group*", watcher))
				.thenReturn(future);

		DelegatingNamingService service = new DelegatingNamingService(delegate,
				new Properties());

		service.fuzzyWatch("group*", watcher);
		service.fuzzyWatch("svc*", "group*", watcher);
		Assert.assertSame(future, service.fuzzyWatchWithServiceKeys("group*", watcher));
		Assert.assertSame(future,
				service.fuzzyWatchWithServiceKeys("svc*", "group*", watcher));
		service.cancelFuzzyWatch("group*", watcher);
		service.cancelFuzzyWatch("svc*", "group*", watcher);

		Mockito.verify(delegate).fuzzyWatch("group*", watcher);
		Mockito.verify(delegate).fuzzyWatch("svc*", "group*", watcher);
		Mockito.verify(delegate).fuzzyWatchWithServiceKeys("group*", watcher);
		Mockito.verify(delegate).fuzzyWatchWithServiceKeys("svc*", "group*", watcher);
		Mockito.verify(delegate).cancelFuzzyWatch("group*", watcher);
		Mockito.verify(delegate).cancelFuzzyWatch("svc*", "group*", watcher);
	}
}
