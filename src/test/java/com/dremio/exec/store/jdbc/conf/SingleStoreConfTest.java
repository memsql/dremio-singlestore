/*
 * Copyright (C) 2022 SingleStore, Inc.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.dremio.exec.store.jdbc.conf;

import static org.junit.Assert.assertEquals;

import java.lang.reflect.Method;

import org.junit.Test;

import com.dremio.exec.store.jdbc.JdbcPluginConfig;
import com.dremio.options.OptionManager;
import com.dremio.services.credentials.CredentialsService;

/**
 * Dremio 24.3 creates a source by calling buildPluginConfig with
 * com.dremio.services.credentials.CredentialsService. A jar compiled against
 * the 23.1 type does not override that method, and saving the source returns 500.
 */
public class SingleStoreConfTest {

  @Test
  public void pluginConfigUsesDremio24CredentialsService() throws Exception {
    // Loading the class also parses singlestore-arp.yaml.
    Class<?> conf = SingleStoreConf.class;
    Method method = conf.getDeclaredMethod(
        "buildPluginConfig",
        JdbcPluginConfig.Builder.class,
        CredentialsService.class,
        OptionManager.class);
    assertEquals(CredentialsService.class, method.getParameterTypes()[1]);
    assertEquals("com.dremio.services.credentials.CredentialsService",
        method.getParameterTypes()[1].getName());
  }

  @Test
  public void connectionStringIncludesDatabaseUserAndPassword() {
    SingleStoreConf conf = new SingleStoreConf();
    conf.host = "db.example";
    conf.port = 3306;
    conf.database = "analytics";
    conf.user = "reader";
    conf.password = "secret";
    assertEquals(
        "jdbc:singlestore://db.example:3306/analytics?user=reader&password=secret",
        conf.toJdbcConnectionString());
  }
}
