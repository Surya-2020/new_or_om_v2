package com.mercedesbenz.om.rpa.element;

import java.util.List;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class TableInputElement extends BaseElement {

  private static final int START_ROW_INDEX = 0;
  private final List<String> values;

  public TableInputElement(ElementInputWithListValue input) {
    super(input.getDriver(), input.getLocator());
    this.values = input.getListValue();
    super.findElements();
  }

  @Override
  public TableInputElement proceed() {
    fillOptionsAux(0, 0);
    return this;
  }

  private void fillOptionsAux(int idxValues, int idxElements) {
    if (idxValues >= values.size()) {
      return;
    }
    try {
      getWebElements().get(idxElements)
                      .sendKeys(values.get(idxValues));
      fillOptionsAux(++idxValues, ++idxElements);
    } catch (IndexOutOfBoundsException e) {
      findElements();
      fillOptionsAux(idxValues, START_ROW_INDEX);
    }
  }
}
