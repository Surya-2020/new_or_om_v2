package com.mercedesbenz.om.rpa.page;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.rpa.driver.Driver;
import com.mercedesbenz.om.rpa.element.BaseElement;
import com.mercedesbenz.om.rpa.element.ElementType;
import com.mercedesbenz.om.rpa.loader.ElementDefinition;
import com.mercedesbenz.om.rpa.loader.PageDefinition;
import com.mercedesbenz.om.rpa.loader.SelectorType;
import com.mercedesbenz.om.rpa.property.RpaProperty.Credentials;
import com.mercedesbenz.om.rpa.script.TestLoggingHelper;
import java.util.List;
import org.junit.jupiter.api.Test;

class LoginPageTest {

  private static LoginPage getLoginPageFor(PageDefinition pageDefinition, Driver driver,
      Credentials credentials) {
    return LoginPage.builder()
                    .pageDefinition(pageDefinition)
                    .driver(driver)
                    .credentials(credentials)
                    .build();
  }

  private static ElementDefinition getElementDefinitionFor(String username,
      ElementType elementType) {
    return ElementDefinition.builder()
                            .name(username)
                            .selectorType(mock(SelectorType.class))
                            .elType(elementType)
                            .build();
  }

  @Test
  void should_proceedWithLogin() {
    // given
    PageDefinition pageDefinition = mock(PageDefinition.class);
    Driver driver = mock(Driver.class);
    Credentials credentials = mock(Credentials.class);
    ElementType elementType = mock(ElementType.class);
    when(elementType.getElement(any(), any(), any())).thenReturn(mock(BaseElement.class));
    ElementDefinition usernameElement = getElementDefinitionFor("username", elementType);
    ElementDefinition passwordElement = getElementDefinitionFor("password", elementType);
    when(pageDefinition.getUrl()).thenReturn("url");
    when(pageDefinition.getElements()).thenReturn(List.of(usernameElement, passwordElement));
    LoginPage loginPage = getLoginPageFor(pageDefinition, driver, credentials);

    // when
    LoginPage result = loginPage.proceed();

    // then
    assertEquals(loginPage, result);
    verify(pageDefinition).getElements();
    verify(pageDefinition).getUrl();
    verify(driver, times(4)).focus();
    verify(credentials).getUsername();
    verify(credentials).getPassword();
    verify(driver).navigate("url");
  }

  @Test
  void should_handleErrorDuringLogin() {
    // given
    TestLoggingHelper testLoggingHelper = TestLoggingHelper.create(LoginPage.class);
    PageDefinition pageDefinition = mock(PageDefinition.class);
    Driver driver = mock(Driver.class);
    Credentials credentials = mock(Credentials.class);
    when(pageDefinition.getElements()).thenThrow(RuntimeException.class);
    LoginPage loginPage = getLoginPageFor(pageDefinition, driver, credentials);

    // when
    LoginPage result = loginPage.proceed();

    // then
    assertEquals(loginPage, result);
    assertTrue(testLoggingHelper.contains("Could not login"));
  }

  @Test
  void should_navigateAndWaitFor() {
    // given
    PageDefinition pageDefinition = mock(PageDefinition.class);
    Driver driver = mock(Driver.class);
    Credentials credentials = mock(Credentials.class);
    LoginPage loginPage = getLoginPageFor(pageDefinition, driver, credentials);
    int wait = 111;
    // when
    loginPage.navigateAndWaitFor(wait);
    // then
    verify(driver).waitSeconds(wait);
  }

  @Test
  void should_handleNoneLoginElement() {
    // given
    PageDefinition pageDefinition = mock(PageDefinition.class);
    Driver driver = mock(Driver.class);
    Credentials credentials = mock(Credentials.class);
    ElementType elementType = mock(ElementType.class);
    when(elementType.getElement(any(), any(), any())).thenReturn(mock(BaseElement.class));
    ElementDefinition element = getElementDefinitionFor("empty", elementType);
    when(pageDefinition.getElements()).thenReturn(List.of(element));
    LoginPage loginPage = getLoginPageFor(pageDefinition, driver, credentials);

    // when
    LoginPage result = loginPage.proceed();

    // then
    assertEquals(loginPage, result);
    verify(pageDefinition).getElements();
    verify(pageDefinition).getUrl();
    verify(driver, times(2)).focus();
    verify(credentials, never()).getUsername();
    verify(credentials, never()).getPassword();
  }
}
