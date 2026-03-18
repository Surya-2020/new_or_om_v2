package com.mercedesbenz.om.rpa.property;

import static com.mercedesbenz.om.rpa.property.ConfigConstants.DEFAULT_CONFIG_NAME;
import static com.mercedesbenz.om.rpa.property.ConfigConstants.RENTAL_CREATION_CONFIG_NAME;

import com.mercedesbenz.om.rpa.container.S3BucketConfig;
import com.mercedesbenz.om.rpa.container.ScreenshotConfig;
import com.mercedesbenz.om.rpa.loader.ConfigLoader;
import com.mercedesbenz.om.rpa.manager.ManagerProperties;
import com.mercedesbenz.om.rpa.service.JobName;
import com.mercedesbenz.om.rpa.util.ConfigPages;
import jakarta.annotation.PostConstruct;
import java.util.Collection;
import java.util.Map;
import java.util.stream.Stream;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Slf4j
@Data
@ConfigurationProperties(prefix = "afab")
public class RpaProperty implements ManagerProperties, JobProperty {

  private String url;
  private ScreenshotProperty screenshotProperty = new ScreenshotProperty();
  private Users users = new Users();

  private ConfigList configList;

  @Data
  public static class ScreenshotProperty implements ScreenshotConfig {

    private String path;
    private String nameFormat;
    private Boolean enabled;
    private S3Bucket s3bucket;
  }

  @Data
  public static class S3Bucket implements S3BucketConfig {

    private String accessKey;
    private String secretKey;
    private String bucketName;
    private String region;
  }

  @Data
  public static class ConfigList {

    private Map<String, Config> createConfigs;
    private Map<String, Config> amendmentConfigs;
    private Map<String, Config> replicateConfigs;
    private Map<String, Boolean> jobs;

    private boolean isJobActiveFor(JobName jobName) {
      String name = jobName.name();
      return jobs.containsKey(name)
             && Boolean.TRUE.equals(jobs.get(name));
    }

    public ConfigPages getCreateConfigPagesFor(String name) {
      return createConfigs.get(name)
                          .getConfigPage();
    }

    public ConfigPages getAmendmentConfigPagesFor(String name) {
      return amendmentConfigs.get(name)
                             .getConfigPage();
    }


    public ConfigPages getRentalCreateConfigPages() {
      return createConfigs.get(RENTAL_CREATION_CONFIG_NAME)
                          .getConfigPage();
    }

    public ConfigPages getDefaultAmendmentConfigPages() {
      return amendmentConfigs.get(DEFAULT_CONFIG_NAME)
                             .getConfigPage();
    }

    public ConfigPages getDefaultReplicateConfigPages() {
      return replicateConfigs.get(DEFAULT_CONFIG_NAME)
                             .getConfigPage();
    }

    public void loadConfigPages() {
      Stream.of(createConfigs, amendmentConfigs, replicateConfigs)
            .map(Map::values)
            .flatMap(Collection::stream)
            .forEach(Config::loadConfigPage);
    }
  }

  @Data
  public static class Config {

    private String path;
    private ConfigPages configPage;

    void loadConfigPage() {
      configPage = new ConfigLoader().load(path);
    }
  }

  @Data
  public static class Users {

    private Credentials replication;
    private Credentials amendment;
    private Credentials creation;
  }

  @Data
  public static class Credentials {

    private String username;
    private String password;
  }

  @Override
  public Credentials getCreationUserCredentials() {
    return users.getCreation();
  }

  @Override
  public Credentials getAmendmentUserCredentials() {
    return users.getAmendment();
  }

  @Override
  public Credentials getReplicationUserCredentials() {
    return users.getReplication();
  }

  @Override
  public boolean isJobActiveFor(JobName jobName) {
    return configList.isJobActiveFor(jobName);
  }

  @PostConstruct
  public void setup() {
    log.info("RPA job config: {}", configList.getJobs());
    configList.loadConfigPages();
  }
}
