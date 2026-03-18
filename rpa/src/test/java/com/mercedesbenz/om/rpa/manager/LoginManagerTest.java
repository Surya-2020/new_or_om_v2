package com.mercedesbenz.om.rpa.manager;

import static com.mercedesbenz.om.rpa.manager.LoginConstants.FIRST_CHECK_LOGIN_CONDITIONS;
import static com.mercedesbenz.om.rpa.manager.LoginConstants.SECOND_CHECK_LOGIN_CONDITIONS;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.rpa.driver.Driver;
import com.mercedesbenz.om.rpa.exception.LoginError;
import com.mercedesbenz.om.rpa.loader.PageDefinition;
import com.mercedesbenz.om.rpa.util.ConfigPages;
import java.time.Duration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.openqa.selenium.NoSuchSessionException;
import org.openqa.selenium.support.ui.ExpectedCondition;

@ExtendWith(MockitoExtension.class)
class LoginManagerTest {

  @Mock
  private ManagerProperties managerProperties;
  @Mock
  private Driver driver;
  @Mock
  private ConfigPages configPages;
  @Captor
  private ArgumentCaptor<ExpectedCondition<Boolean>> expectedConditionArgumentCaptor;
  private LoginManager loginManager;

  @BeforeEach
  void setUp() {
    loginManager = LoginManager.builder()
                               .managerProperties(managerProperties)
                               .driver(driver)
                               .configPages(configPages)
                               .build();
  }

  @Test
  void should_handleNoSuchSessionException() {
    // given
    when(driver.doesSessionRequiresEstablishing()).thenThrow(NoSuchSessionException.class);

    // when
    LoginError result = assertThrows(LoginError.class, () -> loginManager.prepareSession());

    // then
    assertEquals("Did not manage to login to Afab.", result.getMessage());
    verify(configPages, times(2)).getLoginPage();
    verify(driver).doesSessionRequiresEstablishing();
    verify(driver, times(2)).refreshPage();
    verify(driver).resetWebDriver();
  }

  @Test
  void should_doNothing_whenSessionIsAlreadyEstablishedCookiesArteNotExpired() {
    // given
    when(driver.doesSessionRequiresEstablishing()).thenReturn(false);
    when(driver.areCookiesExpired()).thenReturn(false);

    // when
    loginManager.prepareSession();

    // then
    verify(configPages, never()).getLoginPage();
    verify(driver).doesSessionRequiresEstablishing();
    verify(driver).areCookiesExpired();
  }

  @Test
  void should_doNothing_whenSessionIsAlreadyEstablishedCookiesArteExpired() {
    // given
    when(configPages.getLoginPage()).thenReturn(mock(PageDefinition.class));
    when(driver.doesSessionRequiresEstablishing()).thenReturn(false);
    when(driver.areCookiesExpired()).thenReturn(true);
    when(driver.doesTitleContains("LOGINSUCCESS")).thenReturn(false)
                                                  .thenReturn(true);

    // when
    loginManager.prepareSession();

    // then
    verify(configPages).getLoginPage();
    verify(driver).doesSessionRequiresEstablishing();
    verify(driver).areCookiesExpired();
    verify(driver).provideCredentials(managerProperties);
    verify(driver, times(2)).doesTitleContains(any());
    verify(driver).waitUntil(expectedConditionArgumentCaptor.capture(),
        eq(Duration.ofSeconds(15)));
    ExpectedCondition<Boolean> expectedConditionArgumentCaptorValue = expectedConditionArgumentCaptor.getValue();
    assertEquals(FIRST_CHECK_LOGIN_CONDITIONS, expectedConditionArgumentCaptorValue);
  }

  @Test
  void should_prepareSession_whenCookieExpiredAndLoginIsFailure() {
    // given
    when(configPages.getLoginPage()).thenReturn(mock(PageDefinition.class));
    when(driver.doesSessionRequiresEstablishing()).thenReturn(false);
    when(driver.areCookiesExpired()).thenReturn(true);
    when(driver.doesTitleContains("LOGINSUCCESS")).thenReturn(false);

    // when
    LoginError result = assertThrows(LoginError.class, () -> loginManager.prepareSession());

    // then
    assertEquals("Did not manage to login to Afab.", result.getMessage());
    verify(configPages, times(2)).getLoginPage();
    verify(driver).doesSessionRequiresEstablishing();
    verify(driver).areCookiesExpired();
    verify(driver, times(2)).provideCredentials(managerProperties);
    verify(driver, times(4)).doesTitleContains(any());
    verify(driver, times(2)).waitUntil(expectedConditionArgumentCaptor.capture(),
        eq(Duration.ofSeconds(15)));
    ExpectedCondition<Boolean> expectedConditionArgumentCaptorValue = expectedConditionArgumentCaptor.getValue();
    assertEquals(FIRST_CHECK_LOGIN_CONDITIONS, expectedConditionArgumentCaptorValue);
  }

  @Test
  void should_prepareSession_whenSessionRequiresEstablishing() {
    // given
    when(configPages.getLoginPage()).thenReturn(mock(PageDefinition.class));
    when(driver.doesSessionRequiresEstablishing()).thenReturn(true);
    when(driver.doesTitleContains("LOGINSUCCESS")).thenReturn(false)
                                                  .thenReturn(true);

    // when
    loginManager.prepareSession();

    // then

    verify(configPages).getLoginPage();
    verify(driver).doesSessionRequiresEstablishing();
    verify(driver).provideCredentials(managerProperties);
    verify(driver, times(2)).doesTitleContains(any());
    verify(driver).waitUntil(expectedConditionArgumentCaptor.capture(), eq(Duration.ofSeconds(15)));
    ExpectedCondition<Boolean> expectedConditionArgumentCaptorValue = expectedConditionArgumentCaptor.getValue();
    assertEquals(FIRST_CHECK_LOGIN_CONDITIONS, expectedConditionArgumentCaptorValue);
  }

  @Test
  void should_logIn_whenFirstLoginCheckIsFulfilled() {
    // given
    when(configPages.getLoginPage()).thenReturn(mock(PageDefinition.class));
    when(driver.doesTitleContains("LOGINSUCCESS")).thenReturn(false)
                                                  .thenReturn(true);

    // when
    LoginResult result = loginManager.logIn();

    // then
    assertTrue(result.isSuccess());
    verify(configPages).getLoginPage();
    verify(driver).provideCredentials(managerProperties);
    verify(driver, times(2)).doesTitleContains(any());
    verify(driver).waitUntil(expectedConditionArgumentCaptor.capture(), eq(Duration.ofSeconds(15)));
    ExpectedCondition<Boolean> expectedConditionArgumentCaptorValue = expectedConditionArgumentCaptor.getValue();
    assertEquals(FIRST_CHECK_LOGIN_CONDITIONS, expectedConditionArgumentCaptorValue);
  }

  @Test
  void should_logIn_whenSecondLoginCheckIsFulfilled() {
    // given
    when(configPages.getLoginPage()).thenReturn(mock(PageDefinition.class));
    doThrow(new RuntimeException()).when(driver)
                                   .waitUntil(any(), any());
    when(driver.doesTitleContains("LOGINSUCCESS")).thenReturn(false)
                                                  .thenReturn(true);

    // when
    LoginResult result = loginManager.logIn();

    // then
    assertTrue(result.isSuccess());
    verify(configPages).getLoginPage();
    verify(driver).provideCredentials(managerProperties);
    verify(driver, times(2)).doesTitleContains(any());
    verify(driver, times(1)).isPresentOnPageSource(any());
    verify(driver, times(2)).waitUntil(any(), eq(Duration.ofSeconds(15)));
    verify(driver).waitUntil(expectedConditionArgumentCaptor.capture(), eq(Duration.ofSeconds(15)),
        eq(Duration.ofSeconds(4)));
    ExpectedCondition<Boolean> expectedConditionArgumentCaptorValue = expectedConditionArgumentCaptor.getValue();
    assertEquals(SECOND_CHECK_LOGIN_CONDITIONS, expectedConditionArgumentCaptorValue);
  }

  @Test
  void should_logIn_whenHasIndicatorOfSuccessfulLogin() {
    // given
    when(configPages.getLoginPage()).thenReturn(mock(PageDefinition.class));
    when(driver.isPresentOnPageSource(any())).thenReturn(false)
                                             .thenReturn(true);
    doThrow(new RuntimeException()).when(driver)
                                   .waitUntil(any(), any());

    // when
    LoginResult result = loginManager.logIn();

    // then
    assertTrue(result.isSuccess());
    verify(configPages, times(2)).getLoginPage();
    verify(driver, times(2)).provideCredentials(managerProperties);
    verify(driver, times(3)).doesTitleContains(any());
    verify(driver, times(2)).isPresentOnPageSource("Sales Order Fulfillment");
    verify(driver, times(3)).waitUntil(any(), eq(Duration.ofSeconds(15)));
    verify(driver, times(1)).waitUntil(any(), eq(Duration.ofSeconds(15)),
        eq(Duration.ofSeconds(4)));
  }

  @Test
  void should_logIn_whenHasIndicatorOfSuccessfulLogin1111() {
    // given
    when(configPages.getLoginPage()).thenReturn(mock(PageDefinition.class));
    when(driver.isPresentOnPageSource(any())).thenReturn(false)
                                             .thenReturn(true);
    doThrow(new RuntimeException()).when(driver)
                                   .waitUntil(any(), any(), any());

    // when
    LoginResult result = loginManager.logIn();

    // then
    assertTrue(result.isSuccess());
    verify(configPages, times(1)).getLoginPage();
    verify(driver, times(1)).provideCredentials(managerProperties);
    verify(driver).doesTitleContains(any());
    verify(driver, times(2)).isPresentOnPageSource("Sales Order Fulfillment");
    verify(driver, times(2)).waitUntil(any(), eq(Duration.ofSeconds(15)));
    verify(driver, times(1)).waitUntil(any(), eq(Duration.ofSeconds(15)),
        eq(Duration.ofSeconds(4)));
  }

  @Test
  void should_logIn_whenHasTitleSuccessfulInfo() {
    // given
    when(configPages.getLoginPage()).thenReturn(mock(PageDefinition.class));
    when(driver.doesTitleContains("LOGINSUCCESS")).thenReturn(false)
                                                  .thenReturn(true);
    doThrow(new RuntimeException()).when(driver)
                                   .waitUntil(any(), any());
    doThrow(new RuntimeException()).when(driver)
                                   .waitUntil(any(), any(), any());

    // when
    LoginResult result = loginManager.logIn();

    // then
    assertTrue(result.isSuccess());
    verify(configPages).getLoginPage();
    verify(driver).provideCredentials(managerProperties);
    verify(driver, times(2)).doesTitleContains("LOGINSUCCESS");
    verify(driver, times(2)).isPresentOnPageSource("Sales Order Fulfillment");
    verify(driver, times(2)).waitUntil(any(), eq(Duration.ofSeconds(15)));
    verify(driver, times(2)).waitUntil(any(), eq(Duration.ofSeconds(15)),
        eq(Duration.ofSeconds(4)));
  }

  @Test
  void should_notLogIn() {
    // given
    when(configPages.getLoginPage()).thenReturn(mock(PageDefinition.class));
    when(driver.doesTitleContains("LOGINSUCCESS")).thenReturn(false);
    doThrow(new RuntimeException()).when(driver)
                                   .waitUntil(any(), any());
    doThrow(new RuntimeException()).when(driver)
                                   .waitUntil(any(), any(), any());

    // when
    LoginResult result = loginManager.logIn();

    // then
    assertTrue(result.isFailure());
    verify(configPages, times(2)).getLoginPage();
    verify(driver, times(2)).provideCredentials(managerProperties);
    verify(driver, times(4)).doesTitleContains("LOGINSUCCESS");
    verify(driver, times(4)).isPresentOnPageSource("Sales Order Fulfillment");
    verify(driver, times(4)).waitUntil(any(), eq(Duration.ofSeconds(15)));
    verify(driver, times(4)).waitUntil(any(), eq(Duration.ofSeconds(15)),
        eq(Duration.ofSeconds(4)));
  }
}
