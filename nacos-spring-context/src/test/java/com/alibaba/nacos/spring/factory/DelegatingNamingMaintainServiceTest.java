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

import com.alibaba.nacos.api.naming.NamingMaintainService;
import com.alibaba.nacos.api.naming.pojo.Instance;
import com.alibaba.nacos.api.naming.pojo.Service;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Properties;

/**
 * {@link DelegatingNamingMaintainService} Test
 * @author SuperZ1999
 * @date 2023/9/28
 */
public class DelegatingNamingMaintainServiceTest {

    @Test
    public void testNamingMaintainService() throws Exception {
        NamingMaintainService delegate = Mockito.mock(NamingMaintainService.class);
        Instance instance = new Instance();
        instance.setIp("127.0.0.1");
        instance.setPort(8080);
        Service service = new Service();
        service.setName("example");

        Mockito.when(delegate.queryService("example")).thenReturn(service);
        Mockito.when(delegate.deleteService("example")).thenReturn(Boolean.TRUE);

        DelegatingNamingMaintainService maintainService
                = new DelegatingNamingMaintainService(delegate, new Properties());

        maintainService.updateInstance("example", instance);
        Mockito.verify(delegate).updateInstance("example", instance);

        Assert.assertSame(service, maintainService.queryService("example"));
        Assert.assertTrue(maintainService.deleteService("example"));

        maintainService.shutDown();
        Mockito.verify(delegate).shutDown();
    }
}
