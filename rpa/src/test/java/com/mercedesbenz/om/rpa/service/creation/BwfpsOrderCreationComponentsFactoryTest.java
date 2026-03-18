package com.mercedesbenz.om.rpa.service.creation;

import static com.mercedesbenz.om.rpa.service.creation.CreationTestHelper.getBrandFor;
import static com.mercedesbenz.om.rpa.service.creation.CreationTestHelper.getOrderFor;
import static com.mercedesbenz.om.rpa.service.creation.CreationTestHelper.getVehicleConfiguration;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.common.dto.bbc.VehicleConfiguration;
import com.mercedesbenz.om.common.dto.rpa.EmptyRpaResult;
import com.mercedesbenz.om.common.entity.AfabOrderQueue;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.enumeration.QueueType;
import com.mercedesbenz.om.common.service.OrderService;
import com.mercedesbenz.om.rpa.manager.BaseManager;
import com.mercedesbenz.om.rpa.manager.ManagerProvider;
import com.mercedesbenz.om.rpa.script.Script;
import com.mercedesbenz.om.rpa.service.AfabInput;
import com.mercedesbenz.om.rpa.service.JobName;
import com.mercedesbenz.om.rpa.service.OrderTask;
import com.mercedesbenz.om.rpa.service.PostProcessingTask;
import java.util.HashMap;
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
class BwfpsOrderCreationComponentsFactoryTest {

  @Mock
  private ManagerProvider managerProvider;
  @Mock
  private OrderService orderService;
  @Mock
  private BaseManager manager;
  @Mock
  private BwfpsInputCreator inputCreator;

  @InjectMocks
  private BwfpsOrderCreationComponentsFactory factory;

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
                       .name("bwfps")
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
  void should_createInput() {
    // given
    Brand brand = getBrandFor("name");
    VehicleConfiguration vehicleConfiguration = getVehicleConfiguration();
    Order order = getOrderFor(brand, vehicleConfiguration);
    HashMap<String, Object> inputData = new HashMap<>();
    AfabInput afabInput = AfabInput.builder()
                                   .commissionNumber("4643634")
                                   .inputData(inputData)
                                   .build();
    when(inputCreator.createInput(any())).thenReturn(afabInput);

    // when
    AfabInput result = factory.createInput(order);

    // then
    assertEquals(afabInput, result);
    assertEquals("4643634", result.getCommissionNumber());
    assertEquals(inputData, result.getInputData());
    verify(inputCreator).createInput(order);


  }

  @Test
  void should_createManager() {
    // given
    String name = "bwfps";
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
  void should_createOrderStatusUpdateAndHandleCaseWhenOfferDetailsIsShorterThanHundredAndOneCharacters() {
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
        Arguments.of("bwfps", true),
        Arguments.of("other", false));
  }
}
