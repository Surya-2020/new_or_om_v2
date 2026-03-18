package com.mercedesbenz.om.rpa.manager;

import static com.mercedesbenz.om.rpa.util.OmRpaWaits.PAGE_WAIT;

import com.mercedesbenz.om.common.exception.OrderNotFoundException;
import com.mercedesbenz.om.common.util.OmConstants;
import com.mercedesbenz.om.rpa.container.ScreenshotContainer;
import com.mercedesbenz.om.rpa.container.ScreenshotStorage;
import com.mercedesbenz.om.rpa.driver.Driver;
import com.mercedesbenz.om.rpa.loader.PageDefinition;
import com.mercedesbenz.om.rpa.page.BasePage;
import com.mercedesbenz.om.rpa.page.MenuPage;
import com.mercedesbenz.om.rpa.page.ReplicatePage;
import com.mercedesbenz.om.rpa.script.ScriptExecutables;
import com.mercedesbenz.om.rpa.service.AfabInput;
import com.mercedesbenz.om.rpa.util.ConfigPages;
import jakarta.annotation.PreDestroy;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@AllArgsConstructor
public class BaseManager {

  private final ManagerProperties managerProperties;
  private final Driver driver;
  private final ConfigPages configPages;


  @PreDestroy
  void preDestroy() {
    driver.close();
  }

  LoginManager getLoginManager() {
    return LoginManager.builder()
                       .managerProperties(managerProperties)
                       .driver(driver)
                       .configPages(configPages)
                       .build();
  }

  public ScriptExecutables getScriptExecutablesFor(AfabInput input) {
    return ScriptExecutables.builder()
                            .afabInput(input)
                            .baseManager(this)
                            .loginManager(getLoginManager())
                            .build();
  }

  public void cleanUpAfterProcessing() {
    driver.cleanUp();
  }

  public void processPage(String pageDefinitionName, PageProcessingInput pageProcessingInput) {
    processPage(getPageDefinitionFor(pageDefinitionName), pageProcessingInput.getInputData(),
        pageProcessingInput.getContainer());
  }

  private void processPage(PageDefinition pageDefinition, Map<String, Object> inputData,
      ScreenshotContainer container) {
    getPageFor(pageDefinition, inputData, container).proceed(getUrl());
    pauseAndWait(PAGE_WAIT);
  }

  private BasePage getPageFor(PageDefinition pageDefinition, Map<String, Object> inputData,
      ScreenshotContainer container) {
    return BasePage.builder()
                   .driver(driver)
                   .pageDefinition(pageDefinition)
                   .inputValues(inputData)
                   .container(container)
                   .build();
  }

  public void openOrder(String pageDefinitionName, Map<String, Object> inputData,
      ScreenshotContainer container) {
    try {
      getPageFor(getPageDefinitionFor(pageDefinitionName), inputData, container).proceed(getUrl());
    } catch (Exception e) {
      log.error("Order wasn't found in afab");
      throw new OrderNotFoundException();
    }
  }

  private void processPage(PageDefinition pageDefinition, Map<String, Object> inputData) {
    getPageFor(pageDefinition, inputData).proceed(getUrl());
    pauseAndWait(PAGE_WAIT);
  }

  private BasePage getPageFor(PageDefinition pageDefinition, Map<String, Object> inputData) {
    return BasePage.builder()
                   .driver(driver)
                   .pageDefinition(pageDefinition)
                   .inputValues(inputData)
                   .build();
  }

  private String getUrl() {
    return managerProperties.getUrl();
  }

  public void pauseAndWait(Integer pageWait) {
    driver.waitSeconds(pageWait);
  }


  public void processDisplayPage(String pageDefinitionName, Map<String, Object> inputData) {
    getPageFor(getPageDefinitionFor(pageDefinitionName), inputData)
        .proceedDisplay(getUrl());
    pauseAndWait(PAGE_WAIT);
  }


  public void processNewOrderInfoPage(
      String pageDefinitionName, PageProcessingInput pageProcessingInput) {
    processNewOrderInfoPage(getPageDefinitionFor(pageDefinitionName),
        pageProcessingInput.getInputData(), pageProcessingInput.getContainer());
  }

  private void processNewOrderInfoPage(
      PageDefinition newOrder, Map<String, Object> inputData, ScreenshotContainer container) {
    MenuPage.builder()
            .driver(driver)
            .pageDefinition(newOrder)
            .inputValues(inputData)
            .container(container)
            .build()
            .proceed(getUrl());
  }

  public ReplicatePage replicate(String pageDefinitionName, Map<String, Object> inputData) {
    return replicate(getPageDefinitionFor(pageDefinitionName), inputData);
  }

  private ReplicatePage replicate(PageDefinition pageDefinition, Map<String, Object> inputData) {
    return ReplicatePage.builder()
                        .driver(driver)
                        .pageDefinition(pageDefinition)
                        .inputValues(inputData)
                        .build()
                        .proceed();
  }

  protected PageDefinition getPageDefinitionFor(String key) {
    return configPages.get(key);
  }

  public void writeToZipAndStore(PageProcessingInput pageProcessingInput, boolean success) {
    ScreenshotContainer container = pageProcessingInput.getContainer();
    ScreenshotStorage storage = container.getStorage(managerProperties.getScreenshotProperty(),
        pageProcessingInput.getCommissionNumber());
    storage.writeToZipAndStore(success);
  }

  public void checkIfNeedsToConfirmTheData(String pageDefinitionName,
      PageProcessingInput pageProcessingInput) {
    checkIfNeedsToConfirmTheData(getPageDefinitionFor(pageDefinitionName),
        pageProcessingInput.getInputData());
  }

  private void checkIfNeedsToConfirmTheData(
      PageDefinition additionalPageDefinition, Map<String, Object> inputData) {
    pauseAndWait(1);

    if (doesAnyRequestsRequiresAdditionalConfirmation()) {
      log.info("Additional confirmation was required");
      processPage(additionalPageDefinition, inputData);
    }
  }

  private boolean doesAnyRequestsRequiresAdditionalConfirmation() {
    return OmConstants.WARNINGS_FOR_BESTATIGEN.stream()
                                              .anyMatch(e -> getBasePage().isPresentOnThePage(e));
  }

  private BasePage getBasePage() {
    return BasePage.builder()
                   .driver(driver)
                   .build();
  }

  public void processIndexBasedPage(String pageDefinitionName, Integer index,
      PageProcessingInput pageProcessingInput) {
    getPageFor(
        getPageDefinitionFor(pageDefinitionName),
        pageProcessingInput.getInputData(),
        pageProcessingInput.getContainer())
        .proceed(getUrl(), index);
  }
}
