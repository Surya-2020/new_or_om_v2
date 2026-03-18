package com.mercedesbenz.om.rpa.service.creation;

import static com.mercedesbenz.om.rpa.service.creation.CreationTestHelper.getBrandFor;
import static com.mercedesbenz.om.rpa.service.creation.CreationTestHelper.getOrderFor;
import static com.mercedesbenz.om.rpa.service.creation.CreationTestHelper.getVehicleConfiguration;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.common.dto.bbc.VehicleConfiguration;
import com.mercedesbenz.om.common.dto.rpa.EmptyRpaResult;
import com.mercedesbenz.om.common.entity.AfabOrderQueue;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.MasterData;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.enumeration.QueueType;
import com.mercedesbenz.om.common.service.MasterDataService;
import com.mercedesbenz.om.common.service.OrderService;
import com.mercedesbenz.om.rpa.manager.BaseManager;
import com.mercedesbenz.om.rpa.manager.ManagerProvider;
import com.mercedesbenz.om.rpa.script.Script;
import com.mercedesbenz.om.rpa.service.AfabInput;
import com.mercedesbenz.om.rpa.service.AfabInputService;
import com.mercedesbenz.om.rpa.service.JobName;
import com.mercedesbenz.om.rpa.service.OrderTask;
import com.mercedesbenz.om.rpa.service.PostProcessingTask;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class KabeOrderCreationComponentsFactoryTest {

  @Mock
  private ManagerProvider managerProvider;
  @Mock
  private AfabInputService afabInputService;
  @Mock
  private MasterDataService masterDataService;
  @Mock
  private OrderService orderService;
  @Mock
  private BaseManager manager;
  @InjectMocks
  private KabeOrderCreationComponentsFactory factory;

  @ParameterizedTest
  @MethodSource("provideBrandNames")
  void should_checkIfFactoryIsForGivenBrand(String brandName, boolean expectedResult) {
    // given
    Brand brand = Brand.builder()
                       .name(brandName)
                       .build();
    OrderTask orderTask = OrderTask.of(null, getCreationAfabOrderQueue(), Order.builder()
                                                                               .brand(brand)
                                                                               .build());
    // when
    boolean result = factory.isFor(orderTask);
    // then
    assertEquals(expectedResult, result);
  }

  @ParameterizedTest
  @EnumSource(value = QueueType.class, names = {"AMENDMENT", "FULL_REPLICATION",
      "STATUS_REPLICATION", "ENHANCED_AMENDMENT"})
  void should_checkIfFactoryIsNotForGivenQueueTask(QueueType queueType) {
    // given
    Brand brand = Brand.builder()
                       .name("kabe")
                       .build();
    OrderTask orderTask = OrderTask.of(null, getAfabOrderQueueFor(queueType), Order.builder()
                                                                                   .brand(brand)
                                                                                   .build());

    // when
    boolean result = factory.isFor(orderTask);

    // then
    assertFalse(result);
  }

  @Test
  void should_createInput_whenExpectedIcotermIsEmpty() {
    // given
    Brand brand = getBrandFor("name");
    VehicleConfiguration vehicleConfiguration = getVehicleConfiguration();
    Order order = getOrderFor(brand, vehicleConfiguration);
    Long portfolioId = order.getPortfolioId();
    when(masterDataService.fetchPortfolioByPortfolioIdAndBrandId(portfolioId,
        brand.getId())).thenReturn(mock(MasterData.class));

    // when
    doNothing().when(afabInputService)
               .addBrandData(eq(order), anyMap());
    AfabInput result = factory.createInput(order);

    // then
    assertNotNull(result);
    verify(masterDataService).fetchPortfolioByPortfolioIdAndBrandId(portfolioId,
        brand.getId());
    assertEquals("4643634", result.getCommissionNumber());
    Map<String, Object> resultInputData = result.getInputData();
    assertEquals(16, resultInputData
        .size());
  }

  @Test
  void should_createInput_whenExpectedIcotermIsCIP() {
    // given
    Brand brand = getBrandFor("name");
    VehicleConfiguration vehicleConfiguration = getVehicleConfiguration();
    Order order = getOrderFor(brand, vehicleConfiguration);
    Long portfolioId = order.getPortfolioId();
    MasterData masterData = MasterData.builder()
                                      .range("VS30")
                                      .build();
    when(masterDataService.fetchPortfolioByPortfolioIdAndBrandId(portfolioId, brand.getId()))
        .thenReturn(masterData);

    // when
    doNothing().when(afabInputService)
               .addBrandData(eq(order), anyMap());
    AfabInput result = factory.createInput(order);

    // then
    assertNotNull(result);
    verify(masterDataService).fetchPortfolioByPortfolioIdAndBrandId(portfolioId,
        brand.getId());
    assertEquals("4643634", result.getCommissionNumber());
    Map<String, Object> resultInputData = result.getInputData();
    assertEquals(19, resultInputData
        .size());
    assertEquals("CIP", resultInputData.get("incoterm"));
    assertEquals("NO2", resultInputData.get("firstAdditionalCostKey"));
    assertEquals("N03", resultInputData.get("secondAdditionalCostKey"));
  }

  @Test
  void should_createInput_whenExpectedIcotermIsDAP() {
    // given
    Brand brand = getBrandFor("name");
    VehicleConfiguration vehicleConfiguration = getVehicleConfiguration();
    Order order = getOrderFor(brand, vehicleConfiguration);
    order.setBaumuster("463046");
    Long portfolioId = order.getPortfolioId();
    MasterData masterData = MasterData.builder()
                                      .range("VS30")
                                      .build();
    when(masterDataService.fetchPortfolioByPortfolioIdAndBrandId(portfolioId, brand.getId()))
        .thenReturn(masterData);

    // when
    doNothing().when(afabInputService)
               .addBrandData(eq(order), anyMap());
    AfabInput result = factory.createInput(order);

    // then
    assertNotNull(result);
    verify(masterDataService).fetchPortfolioByPortfolioIdAndBrandId(portfolioId,
        brand.getId());
    assertEquals("4643634", result.getCommissionNumber());
    Map<String, Object> resultInputData = result.getInputData();
    assertEquals(17, resultInputData
        .size());
    assertEquals("DAP", resultInputData.get("incoterm"));
  }

  @Test
  void should_createManager() {
    // given
    String name = "kabe";
    OrderTask task = OrderTask.of(JobName.AMEND_ALPHA, null, Order.builder()
                                                                  .build());
    when(managerProvider.getCreationManagerFor(task, name)).thenReturn(manager);
    // when
    BaseManager result = factory.createManager(task);

    // then
    assertNotNull(result);
    assertEquals(manager, result);
    verify(managerProvider).getCreationManagerFor(task, name);
  }

  @Test
  void should_createScript() {
    // given when
    Script<EmptyRpaResult> result = factory.createScript();
    // then
    assertNotNull(result);
  }

  @Test
  void should_should_createOrderStatusUpdateAndHandle() {
    // given
    Brand brand = getBrandFor("name");
    VehicleConfiguration vehicleConfiguration = getVehicleConfiguration();
    Order order = getOrderFor(brand, vehicleConfiguration);
    // when
    PostProcessingTask result = factory.createOrderStatusUpdate();
    result.execute(order, new EmptyRpaResult());
    // then
    assertNotNull(result);
    verify(orderService).setStatusAndSave(order);
  }

  private static AfabOrderQueue getCreationAfabOrderQueue() {
    QueueType creation = QueueType.CREATION;
    return getAfabOrderQueueFor(creation);
  }

  private static AfabOrderQueue getAfabOrderQueueFor(QueueType creation) {
    return AfabOrderQueue.builder()
                         .type(creation)
                         .build();
  }

  private static Stream<Arguments> provideBrandNames() {
    return Stream.of(
        Arguments.of("kabe", true),
        Arguments.of("other", false));
  }
}
