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

import com.alibaba.nacos.api.ai.AgentService;
import com.alibaba.nacos.api.ai.AgentSpecService;
import com.alibaba.nacos.api.ai.AiService;
import com.alibaba.nacos.api.ai.McpService;
import com.alibaba.nacos.api.ai.PromptService;
import com.alibaba.nacos.api.ai.SkillService;
import com.alibaba.nacos.api.exception.NacosException;
import com.alibaba.nacos.spring.metadata.NacosServiceMetaData;
import org.springframework.beans.factory.DisposableBean;

/**
 * Delegating {@link AiService} with {@link NacosServiceMetaData}, introduced for
 * Nacos 3.x AI capabilities.
 *
 * @author nacos-spring-project
 * @since 3.0.0
 */
class DelegatingAiService implements AiService, NacosServiceMetaData, DisposableBean {

	private final AiService delegate;

	private final Properties properties;

	DelegatingAiService(AiService delegate, Properties properties) {
		this.delegate = delegate;
		this.properties = properties;
	}

	@Override
	public McpService mcp() {
		return delegate.mcp();
	}

	@Override
	public SkillService skill() {
		return delegate.skill();
	}

	@Override
	public PromptService prompt() {
		return delegate.prompt();
	}

	@Override
	public AgentService agent() {
		return delegate.agent();
	}

	@Override
	public AgentSpecService agentSpec() {
		return delegate.agentSpec();
	}

	@Override
	public void shutdown() throws NacosException {
		delegate.shutdown();
	}

	@Override
	public Properties getProperties() {
		return properties;
	}

	/**
	 * Destroy lifecycle method to invoke {@link #shutdown()}.
	 */
	@Override
	public void destroy() throws Exception {
		shutdown();
	}
}
