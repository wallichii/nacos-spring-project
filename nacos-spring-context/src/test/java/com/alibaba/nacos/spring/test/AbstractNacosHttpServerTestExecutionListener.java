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
package com.alibaba.nacos.spring.test;

import static com.alibaba.nacos.embedded.web.server.NacosConfigHttpHandler.CONTENT_PARAM_NAME;
import static com.alibaba.nacos.embedded.web.server.NacosConfigHttpHandler.DATA_ID_PARAM_NAME;
import static com.alibaba.nacos.embedded.web.server.NacosConfigHttpHandler.GROUP_ID_PARAM_NAME;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import org.junit.AssumptionViolatedException;
import org.springframework.test.context.TestContext;
import org.springframework.test.context.TestExecutionListener;
import org.springframework.test.context.support.AbstractTestExecutionListener;

import com.alibaba.nacos.api.NacosFactory;
import com.alibaba.nacos.api.PropertyKeyConst;
import com.alibaba.nacos.api.annotation.NacosProperties;
import com.alibaba.nacos.api.common.Constants;
import com.alibaba.nacos.api.config.ConfigService;
import com.alibaba.nacos.embedded.web.server.EmbeddedNacosHttpServer;

/**
 * Abstract Nacos HTTP Server {@link TestExecutionListener}
 *
 * @author <a href="mailto:mercyblitz@gmail.com">Mercy</a>
 * @since 0.1.0
 */
public abstract class AbstractNacosHttpServerTestExecutionListener
		extends AbstractTestExecutionListener {

	static {
		System.setProperty("nacos.standalone", "true");
	}

	/**
	 * System property that points the tests to a live Nacos server, e.g.
	 * {@code -Dnacos.test.server=127.0.0.1:8848}. When it is not set, tests that
	 * {@link #requiresLiveNacosServer() require a live Nacos server} are skipped, because
	 * nacos-client 3.x talks to the server over gRPC which the HTTP-only
	 * {@link EmbeddedNacosHttpServer} cannot serve.
	 */
	public static final String LIVE_SERVER_PROPERTY = "nacos.test.server";

	/**
	 * The max time in milliseconds to wait for a seeded configuration to become visible
	 * from the live Nacos server.
	 */
	private static final long SEED_TIMEOUT_MILLIS = 15 * 1000L;

	private static final String NAMESPACE_PROPERTY = "nacos.namespace";

	private static final String CONFIG_NAMESPACE_PROPERTY = "nacos.config.namespace";

	private EmbeddedNacosHttpServer httpServer;

	private String isolatedNamespace;

	@Override
	public void beforeTestClass(TestContext testContext) throws Exception {
		String liveServer = System.getProperty(LIVE_SERVER_PROPERTY);
		boolean hasLiveServer = liveServer != null && !liveServer.trim().isEmpty();
		if (requiresLiveNacosServer() && !hasLiveServer) {
			throw new AssumptionViolatedException(
					"Skipped: this test requires a live Nacos 3.x server. Start one and "
							+ "run with -D" + LIVE_SERVER_PROPERTY + "=host:port");
		}
		if (hasLiveServer) {
			initEnvironment(testContext);
			System.setProperty(getServerAddressPropertyName(), liveServer);
			isolateNamespace(testContext);
			seedConfigurations(liveServer);
			return;
		}
		initEnvironment(testContext);
		httpServer = new EmbeddedNacosHttpServer();
		init(httpServer);
		System.setProperty(getServerAddressPropertyName(),
				"127.0.0.1:" + httpServer.getPort());
		httpServer.start(true);
	}

	/**
	 * Isolate each test class in its own Nacos namespace when running against a live
	 * Nacos server, so that the configurations published by one test class can not affect
	 * the others. The namespace explicitly specified by the user (via
	 * {@code -Dnacos.namespace} or {@code -Dnacos.config.namespace}) is respected.
	 *
	 * @param testContext the test context
	 */
	private void isolateNamespace(TestContext testContext) {
		String namespace = firstNotBlank(System.getProperty(CONFIG_NAMESPACE_PROPERTY),
				System.getProperty(NAMESPACE_PROPERTY));
		if (namespace != null) {
			return;
		}
		Class<?> testClass = testContext.getTestClass();
		String testClassName = testClass == null ? "Test" : testClass.getName();
		// The Nacos server limits the length of a namespace ID (64 chars at most),
		// so keep it short yet unique per test class and per run.
		isolatedNamespace = "ns-" + Integer.toHexString(testClassName.hashCode()) + "-"
				+ Long.toString(System.nanoTime(), 36);
		System.setProperty(NAMESPACE_PROPERTY, isolatedNamespace);
	}

	private void releaseNamespace() {
		if (isolatedNamespace != null) {
			System.getProperties().remove(NAMESPACE_PROPERTY);
			isolatedNamespace = null;
		}
	}

	/**
	 * Publish the configurations registered by {@link #init(EmbeddedNacosHttpServer)} to
	 * the live Nacos server, since the embedded HTTP server is not started in that mode.
	 *
	 * @param liveServer the address of the live Nacos server, e.g. {@code 127.0.0.1:8848}
	 * @throws Exception if the configurations can not be published
	 */
	private void seedConfigurations(String liveServer) throws Exception {
		ConfigSeedCollector seedCollector = new ConfigSeedCollector();
		init(seedCollector);
		List<Map<String, String>> configurations = seedCollector.getConfigurations();
		if (configurations.isEmpty()) {
			return;
		}
		ConfigService configService = NacosFactory
				.createConfigService(seedNacosProperties(liveServer));
		try {
			for (Map<String, String> configuration : configurations) {
				seedConfiguration(configService, configuration);
			}
		}
		finally {
			configService.shutDown();
		}
	}

	private Properties seedNacosProperties(String liveServer) {
		Properties properties = new Properties();
		properties.put(PropertyKeyConst.SERVER_ADDR, liveServer);
		String namespace = firstNotBlank(System.getProperty("nacos.config.namespace"),
				System.getProperty("nacos.namespace"));
		if (namespace != null) {
			properties.put(PropertyKeyConst.NAMESPACE, namespace);
		}
		String username = firstNotBlank(System.getProperty("nacos.config.username"),
				System.getProperty("nacos.username"));
		if (username != null) {
			properties.put(PropertyKeyConst.USERNAME, username);
			String password = firstNotBlank(System.getProperty("nacos.config.password"),
					System.getProperty("nacos.password"));
			properties.put(PropertyKeyConst.PASSWORD, password == null ? "" : password);
		}
		return properties;
	}

	private void seedConfiguration(ConfigService configService,
			Map<String, String> configuration) throws Exception {
		String dataId = configuration.get(DATA_ID_PARAM_NAME);
		String groupId = configuration.get(GROUP_ID_PARAM_NAME);
		if (groupId == null || groupId.isEmpty()) {
			groupId = Constants.DEFAULT_GROUP;
		}
		String content = configuration.get(CONTENT_PARAM_NAME);
		configService.publishConfig(dataId, groupId, content);
		// The Nacos server dumps a published config into its in-memory cache
		// asynchronously, so wait until the seeded content is visible to readers.
		long deadline = System.currentTimeMillis() + SEED_TIMEOUT_MILLIS;
		while (System.currentTimeMillis() < deadline) {
			if (content.equals(configService.getConfig(dataId, groupId, 3000L))) {
				return;
			}
			Thread.sleep(100L);
		}
		throw new IllegalStateException("The configuration[dataId : " + dataId
				+ " , groupId : " + groupId + "] was not visible in "
				+ SEED_TIMEOUT_MILLIS + " ms");
	}

	private static String firstNotBlank(String... values) {
		for (String value : values) {
			if (value != null && !value.trim().isEmpty()) {
				return value.trim();
			}
		}
		return null;
	}

	/**
	 * An {@link EmbeddedNacosHttpServer} that only collects the configurations passed to
	 * {@link #initConfig(Map)} instead of serving them over HTTP, so that the
	 * configurations can be published to a live Nacos server.
	 */
	private static class ConfigSeedCollector extends EmbeddedNacosHttpServer {

		private final List<Map<String, String>> configurations = new ArrayList<Map<String, String>>();

		ConfigSeedCollector() throws IOException {
			super();
		}

		@Override
		public void initConfig(Map<String, String> map) {
			configurations.add(new HashMap<String, String>(map));
		}

		List<Map<String, String>> getConfigurations() {
			return Collections.unmodifiableList(configurations);
		}

	}

	/**
	 * Whether this test class requires a live Nacos server. When {@code true} and
	 * {@link #LIVE_SERVER_PROPERTY} is not set, the test class is skipped.
	 * <p>
	 * Defaults to {@code true} because nacos-client 3.x communicates with the server over
	 * gRPC, which the HTTP-only {@link EmbeddedNacosHttpServer} cannot serve. Override and
	 * return {@code false} only for tests that never talk to a real Nacos server.
	 *
	 * @return {@code true} by default
	 */
	protected boolean requiresLiveNacosServer() {
		return true;
	}

	public void initEnvironment(TestContext testContext) {

	}

	@Override
	public final void afterTestClass(TestContext testContext) throws Exception {
		if (httpServer != null) {
			httpServer.stop();
		}
		System.getProperties().remove(getServerAddressPropertyName());
		releaseNamespace();
	}

	/**
	 * Initialize before test , this method just will be invoked once in current test
	 * case.
	 *
	 * @param server {@link EmbeddedNacosHttpServer}
	 */
	protected void init(EmbeddedNacosHttpServer server) {

	}

	/**
	 * The property name of Nacos HTTP Server Address
	 *
	 * @return non-null
	 * @see NacosProperties#serverAddr()
	 */
	protected abstract String getServerAddressPropertyName();

}
