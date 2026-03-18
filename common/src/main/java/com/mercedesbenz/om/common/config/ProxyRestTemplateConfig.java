package com.mercedesbenz.om.common.config;


import com.mercedesbenz.om.common.property.ProxyProperty;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.hc.client5.http.auth.AuthScope;
import org.apache.hc.client5.http.auth.UsernamePasswordCredentials;
import org.apache.hc.client5.http.config.ConnectionConfig;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.impl.auth.BasicCredentialsProvider;
import org.apache.hc.client5.http.impl.classic.HttpClientBuilder;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.apache.hc.client5.http.ssl.SSLConnectionSocketFactoryBuilder;
import org.apache.hc.client5.http.ssl.TrustAllStrategy;
import org.apache.hc.core5.http.HttpHost;
import org.apache.hc.core5.ssl.SSLContexts;
import org.apache.hc.core5.util.Timeout;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Configuration
@Profile("proxy")
public class ProxyRestTemplateConfig {

  @Bean("abhRestTemplate")
  public RestTemplate abhRestTemplate(ProxyProperty proxyProperty) {
    log.info("Creating an abh proxy rest template: {}", proxyProperty);

    return configureRestTemplate(proxyProperty);
  }

  @Bean("ccsRestTemplate")
  public RestTemplate ccsRestTemplate(ProxyProperty proxyProperty) {
    log.info("Creating a ccs proxy rest template: {}", proxyProperty);

    return configureRestTemplate(proxyProperty);
  }

  @Bean("cesarRestTemplate")
  public RestTemplate cesarRestTemplate(ProxyProperty proxyProperty) {
    log.info("Creating a cesar proxy rest template: {}", proxyProperty);

    return configureRestTemplate(proxyProperty);
  }
  

  @Bean("varRestTemplate")
  public RestTemplate varRestTemplate(ProxyProperty proxyProperty) {
    return new RestTemplate();
  }
  
  @Bean("accessTokenRestTemplate")
  public RestTemplate accessTokenRestTemplate(ProxyProperty proxyProperty) {
	log.info("Creating a access token proxy rest template: {}", proxyProperty);
    return configureRestTemplate(proxyProperty);
  }
  
  @Bean("delasRestTemplate")
  public RestTemplate delasRestTemplate(ProxyProperty proxyProperty) {
	log.info("Creating a delas proxy rest template: {}", proxyProperty);
    return new RestTemplate();
  }
  
  @Bean("cusmesRestTemplate")
  public RestTemplate cusmesRestTemplate(ProxyProperty proxyProperty) {
	log.info("Creating a cusmes proxy rest template: {}", proxyProperty);
    return configureRestTemplate(proxyProperty);
  }
  


  @SneakyThrows
  private RestTemplate  configureRestTemplate(ProxyProperty proxyProperty) {
    var credentialsProvider = new BasicCredentialsProvider();
    credentialsProvider.setCredentials(
        new AuthScope(proxyProperty.url(), proxyProperty.port()),
        new UsernamePasswordCredentials(proxyProperty.username(), proxyProperty.password()
                                                                               .toCharArray())
    );

    var myProxy = new HttpHost(proxyProperty.url(), proxyProperty.port());

    var requestFactory =
        new HttpComponentsClientHttpRequestFactory();

    var sslcontext = SSLContexts.custom()
                                .loadTrustMaterial(null, new TrustAllStrategy())
                                .build();
    var sslSocketFactory = SSLConnectionSocketFactoryBuilder.create()
                                                            .setSslContext(sslcontext)
                                                            .build();
    var connectionConfig = ConnectionConfig.custom()
            .setConnectTimeout(Timeout.ofSeconds(20))
            .setSocketTimeout(Timeout.ofSeconds(60))
            .setTimeToLive(Timeout.ofMinutes(5))
            .build();
    var cm = PoolingHttpClientConnectionManagerBuilder.create()
                                                      .setSSLSocketFactory(sslSocketFactory)
                                                      .setDefaultConnectionConfig(connectionConfig)
                                                      .build();

    requestFactory.setHttpClient(HttpClientBuilder.create()
                                                  .setConnectionManager(cm)
                                                  .setProxy(myProxy)
                                                  .setDefaultCredentialsProvider(
                                                      credentialsProvider)
                                                  .evictExpiredConnections()
                                                  .build());
    requestFactory.setConnectionRequestTimeout(20_200);

    return new RestTemplate(requestFactory);
  }
}
