package com.mercedesbenz.om.rpa.service.creation;

import static com.mercedesbenz.om.common.util.OmConstants.DD_MM_YYYY_DTF;
import static com.mercedesbenz.om.rpa.service.creation.CreationTestHelper.getBrandFor;
import static com.mercedesbenz.om.rpa.service.creation.CreationTestHelper.getFrameContractList;
import static com.mercedesbenz.om.rpa.service.creation.CreationTestHelper.getVehicleConfiguration;
import static com.mercedesbenz.om.rpa.service.creation.CreationTestHelper.getVehicleConfigurationEquipment;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.common.dto.bbc.VehicleConfiguration;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.dto.rpa.EmptyRpaResult;
import com.mercedesbenz.om.common.entity.AfabOrderQueue;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.FrameContract;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.enumeration.QueueType;
import com.mercedesbenz.om.common.dto.rpa.EmptyRpaResult;
import com.mercedesbenz.om.common.entity.*;
import com.mercedesbenz.om.common.enumeration.QueueType;
import com.mercedesbenz.om.common.service.FrameContractService;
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
import com.mercedesbenz.om.rpa.service.AfabInput;
import com.mercedesbenz.om.rpa.service.AfabInputService;
import com.mercedesbenz.om.rpa.service.JobName;
import com.mercedesbenz.om.rpa.service.OrderTask;
import com.mercedesbenz.om.rpa.service.PostProcessingTask;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.List;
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
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class RentalOrderCreationComponentsFactoryTest {

  @Mock
  private FrameContractService frameContractService;
  @Mock
  private MasterDataService masterDataService;
  @Mock
  private ManagerProvider managerProvider;
  @Mock
  private OrderService orderService;
  @Mock
  private BaseManager manager;
  @Mock
  private AfabInputService afabInputService;
  @InjectMocks
  private RentalOrderCreationComponentsFactory factory;

  @ParameterizedTest
  @MethodSource("provideBrandNames")
  void should_checkIfFactoryIsForGivenBrand(String brandName, boolean expectedResult) {
    // given
    Brand brand = Brand.builder()
                       .name(brandName)
                       .build();
    OrderTask orderTask = OrderTask.of(null, getCreationAfabOrderQueue(), getOrderFor(brand));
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
                       .name("sixt")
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
  void should_createInput_whenThereIsNoLegacyCodeTypeNineInOptions() {
    // given
    Brand brand = getBrandFor("name");
    VehicleConfiguration vehicleConfiguration = getVehicleConfiguration();
    Order order = CreationTestHelper.getOrderFor(brand, vehicleConfiguration);
    List<FrameContract> frameContracts = getFrameContractList();
    when(frameContractService.findAllByYearAndBrandId(2024, 1L)).thenReturn(frameContracts);
    when(masterDataService.findPortfolioByPortfolioId(anyLong())).thenReturn(MasterData.builder().range("VS30").build());


    // when
    doNothing().when(afabInputService)
               .addBrandData(eq(order), anyMap());
    AfabInput result = factory.createInput(order);

    // then
    assertNotNull(result);
    assertEquals("4643634", result.getCommissionNumber());
    assertFalse(result.isLegacyCodeTypeNine());
    assertEquals(30, result.getInputData()
                           .size());
    verify(frameContractService).findAllByYearAndBrandId(2024, 1L);
  }

  @Test
  void should_createInput_whenThereIsLegacyCodeTypeNineInOptions() {
    // given
    Brand brand = getBrandFor("name");
    VehicleConfiguration vehicleConfiguration = VehicleConfiguration
        .builder()
        .vehicleConfigurationEquipments(
            List.of(getVehicleConfigurationEquipment(), VehicleConfigurationEquipmentDto
                .builder()
                .code("123")
                .codeType("1")
                .legacyCodeType("9")
                .build()))
        .build();

    Order order = CreationTestHelper.getOrderFor(brand, vehicleConfiguration);

    List<FrameContract> frameContracts = getFrameContractList();
    when(frameContractService.findAllByYearAndBrandId(2024, 1L)).thenReturn(frameContracts);
    when(masterDataService.findPortfolioByPortfolioId(anyLong())).thenReturn(MasterData.builder().range("VS30").build());
    // when
    doNothing().when(afabInputService)
               .addBrandData(eq(order), anyMap());
    AfabInput result = factory.createInput(order);

    // then
    assertNotNull(result);
    assertEquals("4643634", result.getCommissionNumber());
    assertTrue(result.isLegacyCodeTypeNine());
    assertEquals(30, result.getInputData()
                           .size());
    verify(frameContractService).findAllByYearAndBrandId(2024, 1L);
  }

  @Test
  void should_createManager() {
    // given
    String name = "rental";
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
    Order order = CreationTestHelper.getOrderFor(brand, vehicleConfiguration);
    // when
    PostProcessingTask result = factory.createOrderStatusUpdate();
    result.execute(order, new EmptyRpaResult());
    // then
    assertNotNull(result);
    verify(orderService).setStatusAndSave(order);
  }

  @Test
  void should_returnDates_WhenVs30() {
    when(frameContractService.findAllByYearAndBrandId(2024, 1L)).thenReturn(
        getFrameContractList());
    when(masterDataService.findPortfolioByPortfolioId(anyLong())).thenReturn(MasterData.builder().range("VS30").build());
    Brand brand = getBrandFor("name");
    VehicleConfiguration vehicleConfiguration = getVehicleConfiguration();
    Order order = CreationTestHelper.getOrderFor(brand, vehicleConfiguration);
    AfabInput afabInput = factory.createInput(order);
    assertEquals("01.03.2024", afabInput.getInputData().get("requestedDeliveryDateFrom"));
    assertEquals("31.03.2024", afabInput.getInputData().get("requestedDeliveryDateTo"));
    assertEquals("01.03.2024", afabInput.getInputData().get("ltGw"));
    assertEquals("01.03.2024", afabInput.getInputData().get("ltSoll"));
  }

  @Test
  void should_returnFormattedDates_whenVs20() {
    ReflectionTestUtils.setField(factory, "applicableMonths", List.of(1, 2, 3));
    var frameContract = getFrameContractList();
    var contractSigned = LocalDate.of(2024, 11, 22);
    frameContract.get(0)
                 .setContractSignedOn(contractSigned);
    when(frameContractService.findAllByYearAndBrandId(2024, 1L)).thenReturn(
        frameContract);
    when(masterDataService.findPortfolioByPortfolioId(anyLong())).thenReturn(MasterData.builder().range("VS20").build());
    Brand brand = getBrandFor("name");
    VehicleConfiguration vehicleConfiguration = getVehicleConfiguration();
    Order order = CreationTestHelper.getOrderFor(brand, vehicleConfiguration);
    AfabInput afabInput = factory.createInput(order);
    assertEquals(DD_MM_YYYY_DTF.format(contractSigned), afabInput.getInputData()
                                                                 .get("validFrom"));
    assertEquals("01.03.2024", afabInput.getInputData().get("requestedDeliveryDateFrom"));
    assertEquals("31.03.2024", afabInput.getInputData().get("requestedDeliveryDateTo"));
    assertEquals("01.02.2024", afabInput.getInputData().get("ltGw"));
    assertEquals("01.02.2024", afabInput.getInputData().get("ltSoll"));
  }

  private static Stream<Arguments> provideBrandNames() {
    return Stream.of(
        Arguments.of("sixt", true),
        Arguments.of("mbam", true),
        Arguments.of("other", false));
  }

  private static Order getOrderFor(Brand brand) {
    return Order.builder()
                .brand(brand)
                .build();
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
}
