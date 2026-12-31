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

import com.alibaba.nacos.api.ai.AgentService;
import com.alibaba.nacos.api.ai.AgentSpecService;
import com.alibaba.nacos.api.ai.AiService;
import com.alibaba.nacos.api.ai.McpService;
import com.alibaba.nacos.api.ai.PromptService;
import com.alibaba.nacos.api.ai.SkillService;
import com.alibaba.nacos.api.ai.model.mcp.McpServerDetailInfo;
import com.alibaba.nacos.spring.metadata.NacosServiceMetaData;

/**
 * {@link DelegatingAiService} Test (Nacos 3.x AI module).
 *
 * @author nacos-spring-project
 * @since 3.0.0
 */
public class DelegatingAiServiceTest {

	@Test
	public void testSubServiceAccessorsAndShutdown() throws Exception {
		AiService delegate = Mockito.mock(AiService.class);
		McpService mcp = Mockito.mock(McpService.class);
		SkillService skill = Mockito.mock(SkillService.class);
		PromptService prompt = Mockito.mock(PromptService.class);
		AgentService agent = Mockito.mock(AgentService.class);
		AgentSpecService agentSpec = Mockito.mock(AgentSpecService.class);
		Mockito.when(delegate.mcp()).thenReturn(mcp);
		Mockito.when(delegate.skill()).thenReturn(skill);
		Mockito.when(delegate.prompt()).thenReturn(prompt);
		Mockito.when(delegate.agent()).thenReturn(agent);
		Mockito.when(delegate.agentSpec()).thenReturn(agentSpec);

		Properties properties = new Properties();
		properties.setProperty("serverAddr", "127.0.0.1:8848");

		DelegatingAiService service = new DelegatingAiService(delegate, properties);

		Assert.assertSame(mcp, service.mcp());
		Assert.assertSame(skill, service.skill());
		Assert.assertSame(prompt, service.prompt());
		Assert.assertSame(agent, service.agent());
		Assert.assertSame(agentSpec, service.agentSpec());
		Assert.assertSame(properties, service.getProperties());
		Assert.assertTrue(service instanceof NacosServiceMetaData);

		service.shutdown();
		Mockito.verify(delegate, Mockito.times(1)).shutdown();

		service.destroy();
		Mockito.verify(delegate, Mockito.times(2)).shutdown();
	}

	@Test
	public void testCompositeDefaultMethodDelegatedThroughMcp() throws Exception {
		AiService delegate = Mockito.mock(AiService.class);
		McpService mcp = Mockito.mock(McpService.class);
		McpServerDetailInfo detail = new McpServerDetailInfo();
		Mockito.when(delegate.mcp()).thenReturn(mcp);
		Mockito.when(mcp.getMcpServer("mcp-a", "DEFAULT_GROUP")).thenReturn(detail);

		DelegatingAiService service = new DelegatingAiService(delegate,
				new Properties());

		// default composite method of AiService delegates via mcp()
		McpServerDetailInfo result = service.getMcpServer("mcp-a", "DEFAULT_GROUP");
		Assert.assertSame(detail, result);
		Mockito.verify(mcp).getMcpServer("mcp-a", "DEFAULT_GROUP");
	}
}
