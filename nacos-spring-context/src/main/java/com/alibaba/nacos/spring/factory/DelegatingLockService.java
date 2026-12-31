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

import com.alibaba.nacos.api.exception.NacosException;
import com.alibaba.nacos.api.lock.LockService;
import com.alibaba.nacos.api.lock.model.LockInstance;
import com.alibaba.nacos.spring.metadata.NacosServiceMetaData;
import org.springframework.beans.factory.DisposableBean;

/**
 * Delegating {@link LockService} with {@link NacosServiceMetaData}, introduced for
 * Nacos 3.x distributed-lock capabilities.
 *
 * @author nacos-spring-project
 * @since 3.0.0
 */
class DelegatingLockService implements LockService, NacosServiceMetaData, DisposableBean {

	private final LockService delegate;

	private final Properties properties;

	DelegatingLockService(LockService delegate, Properties properties) {
		this.delegate = delegate;
		this.properties = properties;
	}

	@Override
	public Boolean lock(LockInstance instance) throws NacosException {
		return delegate.lock(instance);
	}

	@Override
	public Boolean unLock(LockInstance instance) throws NacosException {
		return delegate.unLock(instance);
	}

	@Override
	public Boolean remoteTryLock(LockInstance instance) throws NacosException {
		return delegate.remoteTryLock(instance);
	}

	@Override
	public Boolean remoteReleaseLock(LockInstance instance) throws NacosException {
		return delegate.remoteReleaseLock(instance);
	}

	@Override
	public Boolean renew(LockInstance instance) throws NacosException {
		return delegate.renew(instance);
	}

	@Override
	public void shutdown() throws NacosException {
		delegate.shutdown();
	}

	@Override
	public Properties getProperties() {
		return properties;
	}

	@Override
	public void destroy() throws Exception {
		shutdown();
	}
}
