package com.mercedesbenz.om.rpa.property;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.rpa.property.RpaProperty.Config;
import com.mercedesbenz.om.rpa.property.RpaProperty.ConfigList;
import com.mercedesbenz.om.rpa.property.RpaProperty.Credentials;
import com.mercedesbenz.om.rpa.property.RpaProperty.Users;
import com.mercedesbenz.om.rpa.service.JobName;
import com.mercedesbenz.om.rpa.util.ConfigPages;
import java.util.Map;
import org.junit.jupiter.api.Test;

class RpaPropertyTest {

  @Test
  void should_getReplicationUserCredentials() {
    // given
    RpaProperty rpaProperty = new RpaProperty();
    Users users = mock(Users.class);
    rpaProperty.setUsers(users);
    Credentials credentials = mock(Credentials.class);
    when(users.getReplication()).thenReturn(credentials);

    // when
    Credentials result = rpaProperty.getReplicationUserCredentials();
    // then
    assertEquals(credentials, result);
    verify(users).getReplication();
  }

  @Test
  void should_getCreationUserCredentials() {
    // given
    RpaProperty rpaProperty = new RpaProperty();
    Users users = mock(Users.class);
    rpaProperty.setUsers(users);
    Credentials credentials = mock(Credentials.class);
    when(users.getCreation()).thenReturn(credentials);

    // when
    Credentials result = rpaProperty.getCreationUserCredentials();
    // then
    assertEquals(credentials, result);
    verify(users).getCreation();
  }

  @Test
  void should_getgetAmendmentUserCredentials() {
    // given
    RpaProperty rpaProperty = new RpaProperty();
    Users users = mock(Users.class);
    rpaProperty.setUsers(users);
    Credentials credentials = mock(Credentials.class);
    when(users.getAmendment()).thenReturn(credentials);

    // when
    Credentials result = rpaProperty.getAmendmentUserCredentials();
    // then
    assertEquals(credentials, result);
    verify(users).getAmendment();
  }

  @Test
  void should_setup() {
    // given
    RpaProperty rpaProperty = new RpaProperty();
    ConfigList configList = mock(ConfigList.class);
    rpaProperty.setConfigList(configList);
    // when
    rpaProperty.setup();
    // then
    verify(configList).loadConfigPages();
  }

  @Test
  void should_checkIfJobActiveFor() {
    // given
    RpaProperty rpaProperty = new RpaProperty();
    ConfigList configList = new ConfigList();
    String firstJobName = "firstJobName";
    String secondJobName = "secondJobName";
    configList.setJobs(Map.of(firstJobName, true, secondJobName, false));
    rpaProperty.setConfigList(configList);
    JobName jobName = mock(JobName.class);
    when(jobName.name()).thenReturn(firstJobName, secondJobName);

    // when then
    assertTrue(rpaProperty.isJobActiveFor(jobName));
    assertFalse(rpaProperty.isJobActiveFor(jobName));
  }

  @Test
  void should_getCreateConfigPages() {
    // given

    ConfigList configList = new ConfigList();
    Config config = mock(Config.class);
    String name = "name";
    Map<String, Config> createConfigs = Map.of(name, config);
    configList.setCreateConfigs(createConfigs);
    ConfigPages configPages = mock(ConfigPages.class);
    when(config.getConfigPage()).thenReturn(configPages);

    // when
    ConfigPages result = configList.getCreateConfigPagesFor(name);

    // then
    assertEquals(configPages, result);
  }

  @Test
  void should_getAmendmentConfigPages() {
    // given

    ConfigList configList = new ConfigList();
    Config config = mock(Config.class);
    String name = "name";
    Map<String, Config> createConfigs = Map.of(name, config);
    configList.setAmendmentConfigs(createConfigs);
    ConfigPages configPages = mock(ConfigPages.class);
    when(config.getConfigPage()).thenReturn(configPages);

    // when
    ConfigPages result = configList.getAmendmentConfigPagesFor(name);

    // then
    assertEquals(configPages, result);
  }

  @Test
  void should_getRentalCreateConfigPages() {
    // given

    ConfigList configList = new ConfigList();
    Config config = mock(Config.class);
    String name = "rental";
    Map<String, Config> createConfigs = Map.of(name, config);
    configList.setCreateConfigs(createConfigs);
    ConfigPages configPages = mock(ConfigPages.class);
    when(config.getConfigPage()).thenReturn(configPages);

    // when
    ConfigPages result = configList.getRentalCreateConfigPages();

    // then
    assertEquals(configPages, result);
  }

  @Test
  void should_getDefaultAmendmentConfigPages() {
    // given

    ConfigList configList = new ConfigList();
    Config config = mock(Config.class);
    String name = "default";
    Map<String, Config> createConfigs = Map.of(name, config);
    configList.setAmendmentConfigs(createConfigs);
    ConfigPages configPages = mock(ConfigPages.class);
    when(config.getConfigPage()).thenReturn(configPages);

    // when
    ConfigPages result = configList.getDefaultAmendmentConfigPages();

    // then
    assertEquals(configPages, result);
  }

  @Test
  void should_getDefaultReplicateConfigPages() {
    // given

    ConfigList configList = new ConfigList();
    Config config = mock(Config.class);
    String name = "default";
    Map<String, Config> createConfigs = Map.of(name, config);
    configList.setReplicateConfigs(createConfigs);
    ConfigPages configPages = mock(ConfigPages.class);
    when(config.getConfigPage()).thenReturn(configPages);

    // when
    ConfigPages result = configList.getDefaultReplicateConfigPages();

    // then
    assertEquals(configPages, result);
  }

  @Test
  void should_loadConfigPages() {
    // given

    ConfigList configList = new ConfigList();
    Config config = mock(Config.class);
    String name = "default";
    Map<String, Config> createConfigs = Map.of(name, config);
    configList.setReplicateConfigs(createConfigs);
    configList.setCreateConfigs(createConfigs);
    configList.setAmendmentConfigs(createConfigs);
    ConfigPages configPages = mock(ConfigPages.class);
    when(config.getConfigPage()).thenReturn(configPages);

    // when
    configList.loadConfigPages();

    // then
    verify(config, times(3)).loadConfigPage();
  }
}
