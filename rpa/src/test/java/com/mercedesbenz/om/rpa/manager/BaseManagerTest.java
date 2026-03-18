package com.mercedesbenz.om.rpa.manager;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.common.exception.OrderNotFoundException;
import com.mercedesbenz.om.rpa.container.ScreenshotContainer;
import com.mercedesbenz.om.rpa.container.ScreenshotStorage;
import com.mercedesbenz.om.rpa.driver.Driver;
import com.mercedesbenz.om.rpa.loader.PageDefinition;
import com.mercedesbenz.om.rpa.page.ReplicatePage;
import com.mercedesbenz.om.rpa.util.ConfigPages;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BaseManagerTest {

  @Mock
  private ManagerProperties managerProperties;
  @Mock
  private Driver driver;
  @Mock
  private ConfigPages configPages;
  private BaseManager baseManager;

  @BeforeEach
  public void setUp() {
    baseManager = new TestBaseManager(managerProperties, driver, configPages);
  }

  @Test
  void should_getLoginManager() {
    // given when
    LoginManager result = baseManager.getLoginManager();
    // then
    assertNotNull(result);
  }

  @Test
  void should_openOrder() {
    // given
    String pageDefinitionName = "pageDefinitionName";
    Map<String, Object> inputData = new HashMap<>();
    ScreenshotContainer container = mock(ScreenshotContainer.class);
    PageDefinition pageDefinition = mock(PageDefinition.class);
    when(configPages.get(pageDefinitionName)).thenReturn(pageDefinition);

    // when
    baseManager.openOrder(pageDefinitionName, inputData, container);

    // then
    verify(configPages).get(pageDefinitionName);
    verify(managerProperties).getUrl();
  }

  @Test
  void should_handleException_whenOpeningOrder() {
    // given
    String pageDefinitionName = "pageDefinitionName";
    Map<String, Object> inputData = new HashMap<>();
    ScreenshotContainer container = mock(ScreenshotContainer.class);
    when(configPages.get(pageDefinitionName)).thenThrow(RuntimeException.class);

    // when
    assertThrows(OrderNotFoundException.class,
        () -> baseManager.openOrder(pageDefinitionName, inputData, container));

    // then
    verify(configPages).get(pageDefinitionName);
  }

  @Test
  void should_preDestroy() {
    // given when
    baseManager.preDestroy();
    // then
    verify(driver).close();
  }

  @Test
  void should_processPage() {
    // given
    String pageDefinitionName = "pageDefinitionName";
    PageProcessingInput pageProcessingInput = mock(PageProcessingInput.class);
    when(configPages.get(any())).thenReturn(mock(PageDefinition.class));
    // when
    baseManager.processPage(pageDefinitionName, pageProcessingInput);
    // then
    verify(configPages).get(pageDefinitionName);
    verify(pageProcessingInput).getInputData();
    verify(pageProcessingInput).getContainer();
    verify(driver).waitSeconds(3);
  }

  @Test
  void should_processDisplayPage() {
    // given
    String pageDefinitionName = "pageDefinitionName";
    Map<String, Object> inputData = new HashMap<>();
    when(configPages.get(any())).thenReturn(mock(PageDefinition.class));
    // when
    baseManager.processDisplayPage(pageDefinitionName, inputData);
    // then
    verify(configPages).get(pageDefinitionName);
    verify(driver).waitSeconds(3);
  }

  @Test
  void should_processNewOrderInfoPage() {
    // given
    String pageDefinitionName = "pageDefinitionName";
    PageProcessingInput pageProcessingInput = mock(PageProcessingInput.class);
    when(configPages.get(any())).thenReturn(mock(PageDefinition.class));
    // when
    baseManager.processNewOrderInfoPage(pageDefinitionName, pageProcessingInput);
    // then
    verify(configPages).get(pageDefinitionName);
    verify(pageProcessingInput).getInputData();
    verify(pageProcessingInput).getContainer();
  }

  @Test
  void should_replicate() {
    // given
    String pageDefinitionName = "pageDefinitionName";
    Map<String, Object> inputData = new HashMap<>();
    when(configPages.get(any())).thenReturn(mock(PageDefinition.class));
    // when
    ReplicatePage result = baseManager.replicate(pageDefinitionName, inputData);
    // then
    assertNotNull(result);
    verify(configPages).get(pageDefinitionName);
  }

  @Test
  void should_writeToZipAndStore() {
    // given
    PageProcessingInput pageProcessingInput = mock(PageProcessingInput.class);
    ScreenshotContainer container = mock(ScreenshotContainer.class);
    when(pageProcessingInput.getContainer()).thenReturn(container);
    ScreenshotStorage storage = mock(ScreenshotStorage.class);
    when(container.getStorage(any(), any())).thenReturn(storage);
    boolean success = true;
    // when
    baseManager.writeToZipAndStore(pageProcessingInput, success);
    // then
    verify(managerProperties).getScreenshotProperty();
    verify(pageProcessingInput).getCommissionNumber();
    verify(storage).writeToZipAndStore(success);
  }

  @Test
  void should_checkIfNeedsToConfirmTheData() {
    // given
    String pageDefinitionName = "pageDefinitionName";
    PageProcessingInput pageProcessingInput = mock(PageProcessingInput.class);
    PageDefinition pageDefinition = mock(PageDefinition.class);
    when(driver.isPresentOnPageSource(any())).thenReturn(true);
    when(configPages.get(pageDefinitionName)).thenReturn(pageDefinition);
    // when
    baseManager.checkIfNeedsToConfirmTheData(pageDefinitionName, pageProcessingInput);
    // then
    verify(configPages).get(pageDefinitionName);
    verify(pageProcessingInput).getInputData();
    verify(driver).waitSeconds(1);
    verify(driver).isPresentOnPageSource("BITTE BESTÄTIGEN");
  }

  @Test
  void should_processIndexBasedPage() {
    // given
    String pageDefinitionName = "pageDefinitionName";
    Integer index = 7;
    PageProcessingInput pageProcessingInput = mock(PageProcessingInput.class);
    PageDefinition pageDefinition = mock(PageDefinition.class);
    when(configPages.get(pageDefinitionName)).thenReturn(pageDefinition);

    // when
    baseManager.processIndexBasedPage(pageDefinitionName, index, pageProcessingInput);

    // then
    verify(pageProcessingInput).getInputData();
    verify(pageProcessingInput).getContainer();
    verify(managerProperties).getUrl();
    verify(configPages).get(pageDefinitionName);
  }

  @Test
  void should_cleanUpAfterProcessing() {
    // given when
    baseManager.cleanUpAfterProcessing();
    // then
    verify(driver).cleanUp();
  }

  private static class TestBaseManager extends BaseManager {

    public TestBaseManager(ManagerProperties managerProperties,
        Driver driver,
        ConfigPages configPages) {
      super(managerProperties, driver, configPages);
    }
  }
}
