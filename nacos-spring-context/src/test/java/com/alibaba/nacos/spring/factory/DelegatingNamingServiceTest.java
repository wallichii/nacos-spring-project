/*
 *
 *  * Licensed to the Apache Software Foundation (ASF) under one or more
 *  * contributor license agreements.  See the NOTICE file distributed with
 *  * this work for additional information regarding copyright ownership.
 *  * The ASF licenses this file to You under the Apache License, Version 2.0
 *  * (the "License"); you may not use this file except in compliance with
 *  * the License.  You may obtain a copy of the License at
 *  *
 *  *     http://www.apache.org/licenses/LICENSE-2.0
 *  *
 *  * Unless required by applicable law or agreed to in writing, software
 *  * distributed under the License is distributed on an "AS IS" BASIS,
 *  * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  * See the License for the specific language governing permissions and
 *  * limitations under the License.
 *
 */

package com.alibaba.nacos.spring.factory;

import com.alibaba.nacos.api.naming.NamingService;
import com.alibaba.nacos.api.naming.pojo.Instance;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;
import java.util.Properties;

/**
 * {@link DelegatingNamingService} Test
 * @author SuperZ1999
 * @date 2023/9/28
 */
public class DelegatingNamingServiceTest {

    @Test
    public void testNamingService() throws Exception {
        NamingService delegate = Mockito.mock(NamingService.class);
        Instance instance = new Instance();
        instance.setIp("127.0.0.1");
        instance.setPort(8080);
        List<Instance> instances = Collections.singletonList(instance);

        Mockito.when(delegate.getAllInstances("example")).thenReturn(instances);
        Mockito.when(delegate.selectOneHealthyInstance("example")).thenReturn(instance);
        Mockito.when(delegate.getServerStatus()).thenReturn("UP");

        DelegatingNamingService namingService = new DelegatingNamingService(delegate,
                new Properties());

        namingService.registerInstance("example", instance);
        Mockito.verify(delegate).registerInstance("example", instance);

        namingService.deregisterInstance("example", instance);
        Mockito.verify(delegate).deregisterInstance("example", instance);

        List<Instance> result = namingService.getAllInstances("example");
        Assert.assertNotNull(result);
        Assert.assertEquals(1, result.size());
        Assert.assertSame(instance, result.get(0));
        Assert.assertSame(instance, namingService.selectOneHealthyInstance("example"));
        Assert.assertEquals("UP", namingService.getServerStatus());

        namingService.destroy();
        Mockito.verify(delegate).shutDown();
    }
}
