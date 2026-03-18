package com.mercedesbenz.om.rpa.loader;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.rpa.driver.Driver;
import com.mercedesbenz.om.rpa.element.BaseElement;
import com.mercedesbenz.om.rpa.element.ElementType;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.openqa.selenium.By;

class IterativeElementDefinitionTest {

  @Test
  void should_interact() {
    // given
    ElementType elementType = mock(ElementType.class);
    BaseElement baseElement = mock(BaseElement.class);
    Driver driver = mock(Driver.class);
    when(elementType.getElement(any(), any(), any())).thenReturn(baseElement);
    IterativeElementDefinition elementDefinition = getElementDefinitionFor(elementType);
    String expectedValue = "value";
    Map<String, Object> inputValues = Map.of("someValue1", expectedValue);
    ArgumentCaptor<By> byArgumentCaptor = ArgumentCaptor.forClass(By.class);
    // when
    elementDefinition.interact(driver, 1, inputValues);
    // then
    verify(elementType).getElement(eq(driver), byArgumentCaptor.capture(), eq(expectedValue));
    assertEquals("By.id: someSelector1", byArgumentCaptor.getValue()
                                                         .toString());
    verify(baseElement).proceed();
  }

  private static IterativeElementDefinition getElementDefinitionFor(ElementType elementType) {
    return IterativeElementDefinition.builder()
                                     .value("someValue%s")
                                     .elType(elementType)
                                     .selector("someSelector%s")
                                     .selectorType(SelectorType.ID)
                                     .build();
  }
}
