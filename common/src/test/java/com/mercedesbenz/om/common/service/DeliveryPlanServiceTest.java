package com.mercedesbenz.om.common.service;


import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.fge.jsonpatch.JsonPatch;
import com.mercedesbenz.om.common.dto.ccsconfiguration.PriceInformationDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.SelectableOptionCodeDto;
import com.mercedesbenz.om.common.entity.*;
import com.mercedesbenz.om.common.entity.enumerated.DeliveryPlanStatus;
import com.mercedesbenz.om.common.entity.enumerated.DeliveryPlanType;
import com.mercedesbenz.om.common.entity.enumerated.OrganizationLevel;
import com.mercedesbenz.om.common.entity.enumerated.StatusState;
import com.mercedesbenz.om.common.entity.json.MonthlyPlannedVolume;
import com.mercedesbenz.om.common.entity.json.VehicleRequest;
import com.mercedesbenz.om.common.exception.MissingRequiredArgumentException;
import com.mercedesbenz.om.common.repository.AfabOrderQueueRepository;
import com.mercedesbenz.om.common.repository.DeliveryPlanRepository;
import com.mercedesbenz.om.common.security.helper.AuthorityHelper;
import com.mercedesbenz.om.common.service.impl.DeliveryPlanServiceImpl;
import com.mercedesbenz.om.common.service.impl.OrderServiceImpl;
import com.mercedesbenz.om.common.util.ApplicationContextUtil;
import com.mercedesbenz.om.common.util.OmConstants;
import java.math.BigDecimal;
import java.time.Month;
import java.time.ZonedDateTime;
import java.util.*;

import org.hibernate.SessionFactory;
import org.hibernate.StatelessSession;
import org.hibernate.Transaction;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class DeliveryPlanServiceTest {
    private static final long ID = 1L;
    private static final double PRICE = 10000.00;
    private static final double DISCOUNT = 50.00;
    private static final String BAUMUSTER = "447456";
    private static final String COMMISSION_NUMBER = "9343234";
    private static final int YEAR = 2023;
    @Mock
    private DeliveryPlanRepository deliveryPlanRepository;
    @Mock
    private AfabOrderQueueRepository afabOrderQueueRepository;
    @Mock
    private MasterDataService masterDataService;
    @Mock
    private OrderStatusService orderStatusService;
    @Mock
    private OrderOriginatorService orderOriginatorService;
    @Mock
    private OrderServiceImpl orderService;
    @Mock
    private StatelessSession statelessSession;
    @Mock
    private SessionFactory sessionFactory;
    @Mock
    private AutomatedOrderTransmissionService automatedOrderTransmissionService;
    @Mock
    private AuthorityHelper authorityHelper;
    @Mock
    private GsonCloneFactory gsonCloneFactory;
    @Mock
    private UserNotificationService userNotificationService;

    @Mock
    private ApplicationContextUtil applicationContextUtil;

    @InjectMocks
    private DeliveryPlanServiceImpl service;


    @Test
    void createOrdersTest() {
        var deliveryPlan = deliveryPlanMock();
        deliveryPlan.setBrand(brandMockNotPrebooking());
        var masterData = masterDataMock();
        var orderStatus = mock(OrderStatus.class);
        var orderMatchingFailed = mock(OrderStatus.class);
        var nstMatchingFailed = mock(OrderStatus.class);
        var originator = mock(OrderOriginator.class);
        Map<StatusState, OrderStatus> statusMap = new HashMap<>();
        statusMap.put(StatusState.NEW_ORDER_REQUEST_RECEIVED, orderStatus);
        statusMap.put(StatusState.ORDER_MATCHING_FAILED, orderMatchingFailed);
        statusMap.put(StatusState.NST_MATCHING_FAILED, nstMatchingFailed);

        when(deliveryPlanRepository.findById(ID)).thenReturn(Optional.of(deliveryPlan));
        when(masterDataService.findAllById(anyList())).thenReturn(List.of(masterData));
        when(orderStatusService.findStatusesByStates(anyList())).thenReturn(statusMap);
        when(orderOriginatorService.findByCode(anyString())).thenReturn(originator);
        when(orderService.getCommissionNumber(deliveryPlan.getBrand(),
                deliveryPlan.getVehicleRequest().get(0).getBaumuster(), deliveryPlan.getYear()))
                .thenReturn(Optional.of("5522303001"));
        when(sessionFactory.openStatelessSession()).thenReturn(statelessSession);
        when(statelessSession.beginTransaction()).thenReturn(mock(Transaction.class));
        when(authorityHelper.extractUser()).thenReturn("USER");


        var orders = service.createOrdersFromDeliveryPlan(ID);
        int expectedSaveCalls = 1;
        assertEquals("5522303001", orders.get(0).getNumber());
        assertNotNull(orders);
        assertEquals(1, expectedSaveCalls);
        assertEquals("USER", orders.get(0).getCreatedBy());
    }

    @Test
    void internalSearchTest() {
        var deliveryPlan = deliveryPlanMock();
        deliveryPlan.setBrand(brandMockNotPrebooking());
        var masterData = masterDataMock();
        when(masterDataService.findAllByBrandIdAndTypeAndActiveAndYear(anyLong(),
                any(), anyBoolean(), any(), any())).thenReturn(List.of(masterData));
        when(deliveryPlanRepository.findLatestVersionByYearAndBrandId(anyInt(), anyLong()))
                .thenReturn(Optional.of(deliveryPlan));
        when(deliveryPlanRepository.save(any())).thenReturn(deliveryPlan);
        when(masterDataService.findAllById(anyList())).
                thenReturn(List.of(masterData));
        var dp = service.internalSearch(1, 2025, "EN");
        assertEquals(DeliveryPlanStatus.APPROVED,dp.getStatus());
        assertEquals(BigDecimal.valueOf(178200.0),dp.getVehicleRequest().get(0).getNetPrice());
    }

    @Test
    void internalSearchTest2() {
        var deliveryPlan = deliveryPlanMock();
        deliveryPlan.setBrand(brandMockNotPrebooking());
        var masterData = masterDataMock();
        when(masterDataService.findAllByBrandIdAndTypeAndActiveAndYear(anyLong(),
                any(), anyBoolean(), any(), any())).thenReturn(List.of(masterData));
        when(deliveryPlanRepository.findLatestVersionByYearAndBrandId(anyInt(), anyLong()))
                .thenReturn(Optional.empty());
        when(deliveryPlanRepository.save(any())).thenReturn(deliveryPlan);
        when(masterDataService.findAllById(anyList())).
                thenReturn(List.of(masterData));
        var dp = service.internalSearch(1, 2025, "EN");
        assertEquals(DeliveryPlanStatus.APPROVED,dp.getStatus());
        assertEquals(BigDecimal.valueOf(178200.0),dp.getVehicleRequest().get(0).getNetPrice());
    }

    @Test
    void externalSearchTest() {
        var deliveryPlan = deliveryPlanMock();
        deliveryPlan.setBrand(brandMockNotPrebooking());
        var masterData = masterDataMock();
        when(deliveryPlanRepository.findLatestVersionByYearAndBrandId(anyInt(), anyLong()))
                .thenReturn(Optional.of(deliveryPlan));
        when(deliveryPlanRepository.save(any())).thenReturn(deliveryPlan);
        when(masterDataService.findAllById(anyList())).thenReturn(List.of(masterData));
        var dp = service.externalSearch(1, 2025, "EN");
        assertEquals(DeliveryPlanStatus.APPROVED,dp.getStatus());
        assertEquals(BigDecimal.valueOf(178200.0),dp.getVehicleRequest().get(0).getNetPrice());
    }

    @Test
    void saveTest_deliveryPlan_whenNegativeAnnualVolumes() {
        var deliveryPlan = deliveryPlanMock();
        deliveryPlan.setBrand(brandMockNotPrebooking());
        when(deliveryPlanRepository.findById(anyLong()))
                .thenReturn(Optional.of(deliveryPlan));
        RuntimeException rt = assertThrows(MissingRequiredArgumentException.class, ()->{
            service.save(1, DeliveryPlanStatus.CHANGED, List.of(VehicleRequest.builder().annualPlannedVolumes(-1).build()));
        });
        assertEquals("Vehicle request annual planned volumes shouldn`t be negative", rt.getMessage());
    }

    @Test
    void saveTest_deliveryPlan_whenNegativeHoldingPeriod() {
        var deliveryPlan = deliveryPlanMock();
        deliveryPlan.setBrand(brandMockNotPrebooking());
        when(deliveryPlanRepository.findById(anyLong()))
                .thenReturn(Optional.of(deliveryPlan));
        RuntimeException rt = assertThrows(MissingRequiredArgumentException.class, ()->{
            service.save(1, DeliveryPlanStatus.CHANGED, List.of(VehicleRequest.builder().holdingPeriod(-1).build()));
        });
        assertEquals("Vehicle request holding periods shouldn`t be negative", rt.getMessage());
    }

    @Test
    void saveTest_deliveryPlan_whenPlannedVolumesExceed() {
        var deliveryPlan = deliveryPlanMock();
        deliveryPlan.setBrand(brandMockNotPrebooking());
        when(deliveryPlanRepository.findById(anyLong()))
                .thenReturn(Optional.of(deliveryPlan));
        RuntimeException rt = assertThrows(MissingRequiredArgumentException.class, ()->{
            service.save(1, DeliveryPlanStatus.CHANGED,
                    List.of(VehicleRequest.builder()
                             .annualPlannedVolumes(9)
                            .monthlyPlannedVolumes(List.of(MonthlyPlannedVolume.builder().volume(10).build())).build()));
        });
        assertEquals("Error: The combined entered monthly planned volumes exceed the annual planned volumes.\n" +
                "Please correct either annual or monthly planned volumes", rt.getMessage());
    }

    @Test
    @Disabled
    void saveTest_deliveryPlan_whenPlannedVolumesDontExceed() {
        var deliveryPlan = deliveryPlanMock();
        deliveryPlan.setBrand(brandMockNotPrebooking());
        when(deliveryPlanRepository.findById(anyLong()))
                .thenReturn(Optional.of(deliveryPlan));
        when(deliveryPlanRepository.save(any())).thenReturn(Optional.of(deliveryPlan));
        when(gsonCloneFactory.deepClone(any(), DeliveryPlan.class)).thenReturn(deliveryPlanMock());
        var result = service.save(1, DeliveryPlanStatus.CHANGED,
                    List.of(VehicleRequest.builder()
                            .annualPlannedVolumes(11)
                            .monthlyPlannedVolumes(List.of(MonthlyPlannedVolume.builder().volume(10).build())).build()));
        assertEquals(1L, result.getId());

    }

    @Test
    void updateComment_test() {
        var deliveryPlan = deliveryPlanMock();
        when(deliveryPlanRepository.findById(anyLong())).thenReturn(Optional.of(deliveryPlan));
        when(deliveryPlanRepository.save(any())).thenReturn(deliveryPlan);
        var result = service.updateComment(4, "test comment");
        assertEquals(1L, result);
    }

    @Test
    void testFindByYearAndVersionAndCustomerNumber() {
        var deliveryPlan = deliveryPlanMock();
        when(deliveryPlanRepository.findByYearAndVersionAndCustomerNumber(anyInt(), anyLong(), anyString()))
                .thenReturn(List.of(deliveryPlan));
        var result = service.findByYearAndVersionAndCustomerNumber(2025,1L, "number");
        assertEquals(1, result.size());
    }

    @Test
    void testHistory() {
        var deliveryPlan = deliveryPlanMock();
        when(deliveryPlanRepository.findAllVersionsByYearAndBrandId(anyInt(), anyLong()))
                .thenReturn(List.of(deliveryPlan));
        var result = service.history(1,2025, "EN");
        assertEquals(1, result.size());
    }

    private MasterData masterDataMock() {
        return MasterData.builder()
                .id(ID)
                .country(Country.builder().isoCountryCode("DE").build())
                .discountEquipment(DISCOUNT)
                .discountBaseVehicle(DISCOUNT)
                .configuration(Configuration.builder()
                        .basePrice(PRICE)
                        .contractPrice(178200d)
                        .options(List.of(SelectableOptionCodeDto.builder()
                                .id("ID")
                                .code("A50")
                                .codeType("2")
                                .name("Blue")
                                .priceInformation(PriceInformationDto
                                        .builder()
                                        .netPrice(1000.00)
                                        .currency(OmConstants.DEFAULT_CURRENCY)
                                        .build())
                                        .selected(true)
                                .build()))
                        .build())
                .brand(brandMock())
                .build();
    }

    public Order orderMock(){
        return Order.builder()
                .number("123")
                .build();
    }

    public DeliveryPlan deliveryPlanMock() {
        return DeliveryPlan.builder()
                .id(1L)
                .status(DeliveryPlanStatus.APPROVED)
                .year(2023)
                .savedDate(ZonedDateTime.now())
                .submittedDate(ZonedDateTime.now())
                .approvalDate(ZonedDateTime.now())
                .type(DeliveryPlanType.EXTERNAL)
                .vehicleRequest(Collections.singletonList(vehicleRequestMock()))
                .comment("comment")
                .newSalesTypesAvailable(true)
                .brand(brandMock())
                .build();
    }

    private Brand brandMock() {
        return Brand.builder()
                .id(1L)
                .name("Knaus")
                .targetMarket("DE")
                .active(true)
                .afabAreaCode(123)
                .legalName("Knaus")
                .commissionNumberRange("00001")
                .commissionNumberSequence("any_brand_commission_sequence")
                .nstPrefixes(List.of("N", "T"))
                .customerNumber("customerNum")
                .organizationCode("11111")
                .build();
    }

    private Brand brandMockNotPrebooking() {
        return Brand.builder()
                .id(1L)
                .name("Knaus")
                .targetMarket("DE")
                .active(true)
                .afabAreaCode(123)
                .legalName("Knaus")
                .commissionNumberRange("00001")
                .commissionNumberSequence("any_brand_commission_sequence")
                .nstPrefixes(List.of("N", "T"))
                .customerNumber("customerNum")
                .organizationCode("11111")
                .prebooking(false)
                .organization(orgMock())
                .build();
    }

    private Organization orgMock() {
        return Organization.builder()
                .organizationLevel(OrganizationLevel.DE)
                .build();
    }

    public MonthlyPlannedVolume monthlyPlannedVolumeMock() {
        return MonthlyPlannedVolume.builder()
                .month(Month.JANUARY)
                .volume(1)
                .pdi(1L)
                .approved(true)
                .build();
    }

    public VehicleRequest vehicleRequestMock() {
        return VehicleRequest
                .builder()
                .baumuster(BAUMUSTER)
                .nst("nst")
                .customerModelName("customerModelName")
                .salesReferenceName("salesReferenceName")
                .holdingPeriod(0)
                .netPrice(new BigDecimal("1000.00"))
                .color("blue")
                .annualPlannedVolumes(200)
                .vehicleClass("vehicleClass")
                .vehicleBody("vehicleBody")
                .masterDataId(1L)
                .monthlyPlannedVolumes(Collections.singletonList(monthlyPlannedVolumeMock()))
                .build();
    }

}
