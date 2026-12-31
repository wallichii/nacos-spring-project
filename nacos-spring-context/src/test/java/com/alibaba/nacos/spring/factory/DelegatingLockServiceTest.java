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

import org.junit.Assert;
import org.junit.Test;
import org.mockito.Mockito;

import com.alibaba.nacos.api.lock.LockService;
import com.alibaba.nacos.api.lock.model.LockInstance;
import com.alibaba.nacos.spring.metadata.NacosServiceMetaData;

/**
 * {@link DelegatingLockService} Test (Nacos 3.x Lock module).
 *
 * @author nacos-spring-project
 * @since 3.0.0
 */
public class DelegatingLockServiceTest {

	@Test
	public void testDelegation() throws Exception {
		LockService delegate = Mockito.mock(LockService.class);
		LockInstance instance = new LockInstance("test-key", 5000L, "test-type");
		Mockito.when(delegate.lock(instance)).thenReturn(Boolean.TRUE);
		Mockito.when(delegate.unLock(instance)).thenReturn(Boolean.FALSE);
		Mockito.when(delegate.remoteTryLock(instance)).thenReturn(Boolean.TRUE);
		Mockito.when(delegate.remoteReleaseLock(instance)).thenReturn(Boolean.TRUE);
		Mockito.when(delegate.renew(instance)).thenReturn(Boolean.FALSE);

		Properties properties = new Properties();
		properties.setProperty("serverAddr", "127.0.0.1:8848");
		DelegatingLockService service = new DelegatingLockService(delegate, properties);

		Assert.assertTrue(service.lock(instance));
		Assert.assertFalse(service.unLock(instance));
		Assert.assertTrue(service.remoteTryLock(instance));
		Assert.assertTrue(service.remoteReleaseLock(instance));
		Assert.assertFalse(service.renew(instance));
		Assert.assertSame(properties, service.getProperties());
		Assert.assertTrue(service instanceof NacosServiceMetaData);

		service.shutdown();
		Mockito.verify(delegate, Mockito.times(1)).shutdown();

		service.destroy();
		Mockito.verify(delegate, Mockito.times(2)).shutdown();
	}
}
