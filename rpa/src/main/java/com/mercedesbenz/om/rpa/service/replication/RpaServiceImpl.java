package com.mercedesbenz.om.rpa.service.replication;

import com.mercedesbenz.om.common.entity.AfabOrderQueue;
import com.mercedesbenz.om.common.enumeration.QueueType;
import com.mercedesbenz.om.common.repository.AfabOrderQueueRepository;
import com.mercedesbenz.om.rpa.property.RpaProperty;
import com.mercedesbenz.om.rpa.service.RpaService;
import com.mercedesbenz.om.rpa.service.afab.AfabRequest;
import com.mercedesbenz.om.rpa.service.afab.GU;
import com.mercedesbenz.om.rpa.service.afab.Kaufmaennisch;
import com.mercedesbenz.om.rpa.service.afab.Kaufmaennisch.Data;
import com.mercedesbenz.om.rpa.service.afab.Startup;
import com.mercedesbenz.om.rpa.service.afab.Technik;
import com.mercedesbenz.om.rpa.service.afab.Termine;
import com.mercedesbenz.om.rpa.service.afab.Versand;
import java.security.KeyManagementException;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.util.List;
import java.util.Objects;
import javax.net.ssl.SSLContext;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.hc.client5.http.auth.AuthScope;
import org.apache.hc.client5.http.auth.UsernamePasswordCredentials;
import org.apache.hc.client5.http.config.ConnectionConfig;
import org.apache.hc.client5.http.impl.auth.BasicCredentialsProvider;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClientBuilder;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.apache.hc.client5.http.ssl.SSLConnectionSocketFactory;
import org.apache.hc.client5.http.ssl.SSLConnectionSocketFactoryBuilder;
import org.apache.hc.client5.http.ssl.TrustAllStrategy;
import org.apache.hc.core5.http.HttpHost;
import org.apache.hc.core5.ssl.SSLContexts;
import org.apache.hc.core5.util.Timeout;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Service
@RequiredArgsConstructor
public class RpaServiceImpl implements RpaService {

  private static final long PRIORITY_ONE = 1L;
  private final RpaProperty rpaProperty;
  private final AfabOrderQueueRepository afabOrderQueueRepository;

  private static AfabOrderQueue getAfabOrderQueueFor(Long id, QueueType queueType) {
    return AfabOrderQueue.builder()
                         .type(queueType)
                         .orderId(id)
                         .priority(PRIORITY_ONE)
                         .build();
  }

  @Override
  public void amendOrder(Long id) {
    afabOrderQueueRepository.save(getAfabOrderQueueFor(id, QueueType.AMENDMENT));
  }

  @Override
  public void replicateOrder(Long id) {
    afabOrderQueueRepository.save(getAfabOrderQueueFor(id, QueueType.FULL_REPLICATION));
  }

  @Override
  public void replicateOrderApi(String commissionNum) {
    for (int i = 0; i < 10; i++) {
      try {
        replicateOrder(commissionNum);
        return;
      } catch (HttpClientErrorException.Unauthorized e) {
        log.info("refreshing tocken attempt -{}", i);
      }
    }
  }

  private static CloseableHttpClient getHttpClientFor(String url, int port, String user,
      String password) throws NoSuchAlgorithmException, KeyManagementException, KeyStoreException {
    var credentialsProvider = new BasicCredentialsProvider();
    credentialsProvider.setCredentials(
        new AuthScope(url, port),
        new UsernamePasswordCredentials(user, password.toCharArray())
    );

    return HttpClientBuilder.create()
                            .setConnectionManager(getConnectionManager())
                            .setProxy(new HttpHost(url, port))
                            .setDefaultCredentialsProvider(credentialsProvider)
                            .evictExpiredConnections()
                            .build();
  }

  private static PoolingHttpClientConnectionManager getConnectionManager()
      throws NoSuchAlgorithmException, KeyManagementException, KeyStoreException {
    var sslcontext = getSslContext();
    var sslSocketFactory = getSslSocketFactoryFor(sslcontext);
    return getPoolingHttpClientConnectionManagerFor(sslSocketFactory);
  }

  private static PoolingHttpClientConnectionManager getPoolingHttpClientConnectionManagerFor(
      SSLConnectionSocketFactory sslSocketFactory) {
    var connectionConfig = ConnectionConfig.custom()
            .setConnectTimeout(Timeout.ofSeconds(20))
            .setSocketTimeout(Timeout.ofSeconds(60))
            .setTimeToLive(Timeout.ofMinutes(5))
            .build();
    return PoolingHttpClientConnectionManagerBuilder.create()
                                                    .setSSLSocketFactory(sslSocketFactory)
                                                    .setDefaultConnectionConfig(connectionConfig)
                                                    .build();
  }

  private static SSLConnectionSocketFactory getSslSocketFactoryFor(SSLContext sslcontext) {
    return SSLConnectionSocketFactoryBuilder.create()
                                            .setSslContext(sslcontext)
                                            .build();
  }

  private static SSLContext getSslContext()
      throws NoSuchAlgorithmException, KeyManagementException, KeyStoreException {
    return SSLContexts.custom()
                      .loadTrustMaterial(null, new TrustAllStrategy())
                      .build();
  }

  private void replicateOrder(String commissionNum) {
    log.info("{} Started processing . . .", commissionNum);
    long t = System.currentTimeMillis();

    RestTemplate restTemplate = configureRestTemplate(
        "security-proxy.ce.cloud.corpintra.net",
        3128,
        "2031-r",
        "nopwd"
    );

    HttpHeaders headers = new HttpHeaders();

    //        var cookie = getCookies(AFAB_COOKIE_NAME);

    //        String texInternet = afabManager.getTexCookie();
    //
    //        //   getCookies("TEX_INTERNET");
    //        headers.add("Cookie",
    //                "TEX_INTERNET=" + texInternet);
    //
    //        log.debug("TEX_INTERNET = " + texInternet);

    headers.setContentType(MediaType.APPLICATION_JSON);

    //        String url = "https://afab-int.i.mercedes-benz.com" + api;
    //        String url = "https://afab.i.mercedes-benz.com" + api;
    String url = rpaProperty.getUrl() + "api/afab/";

    String webClientId = "" + System.currentTimeMillis();
    // https://afab.i.mercedes-benz.com/api/private/tools/startup/1698742709724/afab
    String winNo = getWinNo(
        restTemplate,
        headers,
        rpaProperty.getUrl() + "api/private/tools/startup/webClientId/afab",
        webClientId
    );

    AfabRequest afabRequest =
        AfabRequest.builder()
                   .cAn(commissionNum)
                   .webClientId(webClientId)
                   .windowNo(winNo)
                   .language("de")
                   .build();

    //    tab(restTemplate, headers, url, "ks4/bkunde", afabRequest, Kunde.Root.class);
    Technik.Root tr = tab(
        restTemplate,
        headers,
        url,
        "ks3/btechnik",
        afabRequest,
        Technik.Root.class
    );
    Technik.ResData technikResData = tr.getResData();
    Technik.Data technikResDataData = technikResData.getData();
    log.info("cdok - {}, codes - {}", technikResDataData.getCDok(), technikResDataData.getCode());

    Termine.Root trm = tab(
        restTemplate,
        headers,
        url,
        "ks9/btermine",
        afabRequest,
        Termine.Root.class
    );
    Termine.ResData termineResData = trm.getResData();
    Termine.Data termineResDataData = termineResData.getData();
    log.info(
        "dFertErr - {}, dAendErr - {}, dFertIst - {}, dVersIsta - {}, dGltBatErr - {}, dEchdIn - {}, cProdNr - {}",
        termineResDataData.dFertErr,
        termineResDataData.dAendErr,
        termineResDataData.dFertIst,
        termineResDataData.dVersIsta,
        termineResDataData.dGltBatErr,
        termineResDataData.dEchdIn,
        termineResDataData.cProdNr);

    Kaufmaennisch.Root k = tab(
        restTemplate,
        headers,
        url,
        "ks3/bkaufm",
        afabRequest,
        Kaufmaennisch.Root.class
    );
    Kaufmaennisch.ResData kaufmaennischResData = k.getResData();
    Data kaufmaennischResDataData = kaufmaennischResData.getData();
    log.info("dFinal - {}, bUk - {}, ustBemess - {}",
        kaufmaennischResDataData.getDFinal(),
        kaufmaennischResDataData.getBUk(),
        kaufmaennischResDataData.getUstBemess()); // ustDm

    GU.Root gu = tab(restTemplate, headers, url, "ks9/bgu", afabRequest, GU.Root.class);
    GU.ResData guResData = gu.getResData();
    GU.Data guResDataData = guResData.getData();
    List<GU.Gu> guResDataDataGus = guResDataData.getGu();
    GU.Gu firstGuResDataDataGu = guResDataDataGus.get(0);
    log.info(
        "[0]abhNr - {}, abhName - {}, aufbPr - {}, ergRegi - {}",
        firstGuResDataDataGu.abhNr, // ???
        firstGuResDataDataGu.abhName,
        firstGuResDataDataGu.aufbPr,
        firstGuResDataDataGu.ergRegi
    );

    Versand.Root v = tab(
        restTemplate,
        headers,
        url,
        "ks5/bversand",
        afabRequest,
        Versand.Root.class
    );

    for (Versand.Lk l : v.getResData()
                         .getData()
                         .getLk()) {
      if ("DLT".equals(l.getLkAbschn())) {
        log.info("lkDSoll - {}, lkDPlan - {}", l.lkDSoll, l.lkDPlan);
      }
    }

    log.info("end replicate in {}", (System.currentTimeMillis() - t));
  }

  public <T> T tab(
      RestTemplate restTemplate,
      org.springframework.http.HttpHeaders headers,
      String url,
      String m,
      AfabRequest afabRequest,
      Class<T> clazz) {
    long t = System.currentTimeMillis();
    ResponseEntity<T> response = restTemplate.exchange(
        url + m + "/read",
        HttpMethod.POST,
        new HttpEntity<>(afabRequest, headers),
        clazz
    );
    log.info("{}: {}, {}", m, (System.currentTimeMillis() - t), response);
    return response.getBody();
  }

  public String getWinNo(
      RestTemplate restTemplate,
      org.springframework.http.HttpHeaders headers,
      String url,
      String webClientId) {
    long t = System.currentTimeMillis();
    ResponseEntity<Startup.Root> response = restTemplate.exchange(
        url.replace("webClientId", webClientId),
        HttpMethod.GET,
        new HttpEntity<AfabRequest>(headers),
        Startup.Root.class
    );
    log.info("startup : {}, {}", (System.currentTimeMillis() - t), response);
    return StringUtils.EMPTY + Objects.requireNonNull(response.getBody())
                                      .getResData()
                                      .getData()
                                      .getWindowNo()
                                      .getCurrentWindowNo();
  }

  @SneakyThrows
  private RestTemplate configureRestTemplate(String url, int port, String user, String password) {
    CloseableHttpClient build = getHttpClientFor(url, port, user, password);
    var requestFactory = new HttpComponentsClientHttpRequestFactory();
    requestFactory.setHttpClient(
        build);
    requestFactory.setConnectionRequestTimeout(20_200);

    return new RestTemplate(requestFactory);
  }
}
