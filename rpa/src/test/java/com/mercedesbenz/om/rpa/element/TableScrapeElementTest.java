package com.mercedesbenz.om.rpa.element;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.rpa.driver.Driver;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

@ExtendWith(MockitoExtension.class)
class TableScrapeElementTest {

  @Test
  void should_proceed() {
    // given
    Driver driver = mock(Driver.class);
    ElementInputWithStringValue input = ElementInput.createFor(driver, mock(By.class), null);
    WebElement webElement = mock(WebElement.class);
    when(driver.waitUntilAndGetElements(any(), any())).thenReturn(List.of(webElement));
    when(webElement.getText()).thenReturn("123");
    TableScrapeElement tableScrapeElement = TableScrapeElement.create(input);
    // when
    TableScrapeElement result = tableScrapeElement.proceed();
    // then
    assertEquals(tableScrapeElement, result);
    verify(driver).waitUntilAndGetElements(any(), any());
    assertThat((List<String>) result.getData()
                                    .getValue()).containsExactly("123");
  }
}
