package com.mercedesbenz.om.rpa.element;

import static com.mercedesbenz.om.rpa.element.ElementType.CLICK;
import static com.mercedesbenz.om.rpa.element.ElementType.CLICK_IF_AVAILABLE;
import static com.mercedesbenz.om.rpa.element.ElementType.COMMISSION_NUM_INPUT;
import static com.mercedesbenz.om.rpa.element.ElementType.DATE_INPUT;
import static com.mercedesbenz.om.rpa.element.ElementType.DOUBLE_CLICK;
import static com.mercedesbenz.om.rpa.element.ElementType.INPUT;
import static com.mercedesbenz.om.rpa.element.ElementType.LOGIN_CLICK;
import static com.mercedesbenz.om.rpa.element.ElementType.RIGHT_CLICK;
import static com.mercedesbenz.om.rpa.element.ElementType.SCRAPE;
import static com.mercedesbenz.om.rpa.element.ElementType.TABLE_INPUT;
import static com.mercedesbenz.om.rpa.element.ElementType.TABLE_SCRAPE;
import static java.util.Collections.emptyList;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;

import com.mercedesbenz.om.rpa.driver.Driver;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.openqa.selenium.By;

class ElementTypeTest {

  @ParameterizedTest
  @MethodSource("provideElementTypes")
  void should_getElement(ElementType elementType, Class<BaseElement> expectedElement) {
    // given
    Driver driver = mock(Driver.class);
    By locator = mock(By.class);
    Object object = emptyList();
    // when
    BaseElement result = elementType.getElement(driver, locator, object);
    // then
    assertEquals(expectedElement, result.getClass());
  }

  private static Stream<Arguments> provideElementTypes() {
    return Stream.of(

        Arguments.of(INPUT, InputElement.class),
        Arguments.of(CLICK, ClickableElement.class),
        Arguments.of(RIGHT_CLICK, RightClickElement.class),
        Arguments.of(TABLE_INPUT, TableInputElement.class),
        Arguments.of(DOUBLE_CLICK, DoubleClickElement.class),
        Arguments.of(SCRAPE, ScrapeElement.class),
        Arguments.of(TABLE_SCRAPE, TableScrapeElement.class),
        Arguments.of(LOGIN_CLICK, LoginClickElement.class),
        Arguments.of(COMMISSION_NUM_INPUT, CommissionNumElement.class),
        Arguments.of(DATE_INPUT, DateInputElement.class),
        Arguments.of(CLICK_IF_AVAILABLE, ClickIfAvailableElement.class));
  }
}
