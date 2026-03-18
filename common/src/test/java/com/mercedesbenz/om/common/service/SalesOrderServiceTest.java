package com.mercedesbenz.om.common.service;

import static com.mercedesbenz.om.common.entity.enumerated.StatusState.CONFIG_CHANGED;
import static com.mercedesbenz.om.common.entity.enumerated.StatusState.CREATED;
import static com.mercedesbenz.om.common.entity.enumerated.StatusState.DELIVERY_DATE_CHANGED;
import static com.mercedesbenz.om.common.entity.enumerated.StatusState.GC_PENDING;
import static com.mercedesbenz.om.common.entity.enumerated.StatusState.INVALID_ORDER;
import static com.mercedesbenz.om.common.entity.enumerated.StatusState.NEW_ORDER_REQUEST_RECEIVED;
import static com.mercedesbenz.om.common.entity.enumerated.StatusState.TRANSMISSION_FAILED;
import static com.mercedesbenz.om.common.util.OmConstants.ACTIVE;
import static com.mercedesbenz.om.common.util.OmConstants.BERLIN_TIME_ZONE;
import static com.mercedesbenz.om.common.util.OmConstants.CSV_FILE_NAME_TIMESTAMP;
import static com.mercedesbenz.om.common.util.OmConstants.VISIBLE;
import static com.mercedesbenz.om.common.util.OmConstants.ZERO;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import com.mercedesbenz.om.common.exception.DuplicateValueException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import com.mercedesbenz.om.common.dto.AbhScopeDto;
import com.mercedesbenz.om.common.dto.OrderExportDto;
import com.mercedesbenz.om.common.dto.SalesOrderDetailsDto;
import com.mercedesbenz.om.common.dto.ZwangsVerbindungDto;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfiguration;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.PriceInformationDto;
import com.mercedesbenz.om.common.dto.notification.BrandDto;
import com.mercedesbenz.om.common.dto.notification.order.OrderDto;
import com.mercedesbenz.om.common.dto.notification.order.OrderStatusDto;
import com.mercedesbenz.om.common.dto.page.PageableRequest;
import com.mercedesbenz.om.common.dto.request.IdSetRequest;
import com.mercedesbenz.om.common.dto.rpa.AbhOrderCreationDto;
import com.mercedesbenz.om.common.dto.rpa.ZwangVerbindungPriceDTO;
import com.mercedesbenz.om.common.entity.AbhScope;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.Contact;
import com.mercedesbenz.om.common.entity.Country;
import com.mercedesbenz.om.common.entity.DeliveryLocation;
import com.mercedesbenz.om.common.entity.ExportHeaderMapping;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.entity.OrderStatus;
import com.mercedesbenz.om.common.entity.StockVehicleCommissionNumber;
import com.mercedesbenz.om.common.entity.ZwangsVerbindung;
import com.mercedesbenz.om.common.entity.enumerated.Color;
import com.mercedesbenz.om.common.entity.enumerated.OrganizationLevel;
import com.mercedesbenz.om.common.entity.enumerated.StatusState;
import com.mercedesbenz.om.common.entity.enumerated.TransferPath;
import com.mercedesbenz.om.common.enumeration.AbhType;
import com.mercedesbenz.om.common.enumeration.BrandName;
import com.mercedesbenz.om.common.enumeration.FileType;
import com.mercedesbenz.om.common.enumeration.OrderAmendStatus;
import com.mercedesbenz.om.common.enumeration.TimeRange;
import com.mercedesbenz.om.common.exception.ABHInvalidApprovalNumberException;
import com.mercedesbenz.om.common.exception.AccessDeniedException;
import com.mercedesbenz.om.common.exception.SendToAfabValidationException;
import com.mercedesbenz.om.common.export.model.SalesOrderKpiCompleteContentHolder;
import com.mercedesbenz.om.common.export.model.SalesOrderKpiMonthlyContentHolder;
import com.mercedesbenz.om.common.export.service.csv.CsvExportService;
import com.mercedesbenz.om.common.export.service.excel.ExcelExportService;
import com.mercedesbenz.om.common.export.service.pdf.PdfExportService;
import com.mercedesbenz.om.common.notification.event.impl.SalesKpiMonthlyReportNotificationEvent;
import com.mercedesbenz.om.common.notification.service.NotificationService;
import com.mercedesbenz.om.common.repository.AbhScopeRepository;
import com.mercedesbenz.om.common.repository.ContactRepository;
import com.mercedesbenz.om.common.repository.CountryRepository;
import com.mercedesbenz.om.common.repository.DeliveryLocationRepository;
import com.mercedesbenz.om.common.repository.ExportHeaderMappingRepository;
import com.mercedesbenz.om.common.repository.MasterDataRepository;
import com.mercedesbenz.om.common.repository.OrderRepository;
import com.mercedesbenz.om.common.repository.StockVehicleCommissionNumberRepository;
import com.mercedesbenz.om.common.security.helper.AuthorityHelper;
import com.mercedesbenz.om.common.service.impl.AutomatedOrderTransmissionServiceImpl;
import com.mercedesbenz.om.common.service.impl.SalesOrderServiceImpl;
import com.mercedesbenz.om.common.util.ApplicationContextUtil;

@ExtendWith(MockitoExtension.class)
class SalesOrderServiceTest {

  private static final long ID = 1111_1111L;
  private static final long BRAND_ID = 2222_1111L;
  private static final String NST = "B06";
  private static final String BAUMUSTER = "19476262";
  private static final String COMMISSION_NUMBER = "1245321";
  private static final String EXT_REF_NUMBER = "1234";
  private static final String EXT_ORD_ID = "1920";
  private static final String COMMENT = "comment";
  private static final String CUSTOMER_MODEL_NAME = "name";
  private static final String SALES_REF_NAME = "sales ref name";
  private static final String COUNTRY_CODE = "080";

  @Mock
  private OrderRepository repository;
  @Mock
  private CountryRepository countryRepository;
  @Mock
  private OrderService orderService;
  @Mock
  private OrderStatusService orderStatusService;
  @Mock
  private ApplicationContextUtil applicationContextUtil;
  @Mock
  private AuthorityHelper authorityHelper;
  @Mock
  private AbhScopeRepository abhScopeRepository;
  @Mock
  private NotificationService notificationService;
  @Mock
  private CsvExportService csvExportService;
  @Mock
  private ExcelExportService excelExportService;
  @Mock
  private BrandService brandService;
  @Mock
  private AbhScopeService abhScopeService;
  @Mock
  private ZwangsVerbindungService zwangsVerbindungService;
  @Mock
  private UserNotificationService userNotificationService;
  @Mock
  private DeliveryLocationRepository deliveryLocationRepository;
  @Mock
  private OrderTransferService orderTransferService;
  @Mock
  private StockVehicleCommissionNumberRepository stockVehicleCommissionNumberRepository;
  @Mock
  private ContactRepository contactRepository;
  @Mock
  private PdfExportService pdfExportService;
  @Mock
  private ExportHeaderMappingRepository exportHeaderMappingRepository;
  @Mock
  private MasterDataRepository masterDataRepository;
  @Mock
  private OrderAmendmentSettingsService orderAmendmentSettingsService;
  @Mock
  private  VarService varService;
  
  @Mock
  private AutomatedOrderTransmissionServiceImpl automatedOrderTransmissionServiceImpl;
  
  @InjectMocks
  private SalesOrderServiceImpl salesOrderService;
  

  @Test
  void searchTest() {
    int page = 0;
    int pageSize = 10;
    var orders = List.of(mock());
    var pageableRequestMock = Mockito.mock(PageableRequest.class);
    var expectedPage = new PageImpl<>(orders, PageRequest.of(page, pageSize, Sort.by(Sort.Direction.ASC, "baumuster")), 1);
    when(repository.findAllByBrandIdInAndQueryAndActive(BRAND_ID, pageableRequestMock, ACTIVE,
            OrderAmendStatus.ALL, List.of()))
            .thenReturn(expectedPage);
    var result = salesOrderService.search(BRAND_ID, pageableRequestMock, ACTIVE, OrderAmendStatus.ALL);
    assertEquals(expectedPage, result);
  }

  @Test
  void findByIdTest() {
    var order = mock();
    when(repository.findById(ID))
            .thenReturn(Optional.of(order));
    var actual = salesOrderService.findById(ID);
    assertEquals(order.getCustomerModelName(), actual.getCustomerModelName());
  }
  
	@Test
	void filterTest() {
		long brandId = 1L;
		String query = "query";
		var actual = salesOrderService.filter(brandId, query);
		assertNull(actual);
	}

  @Test
  void sendTest() {
    var order = mock();
    var orderStatus = OrderStatus.builder()
            .state(CREATED)
            .build();
    var captor = ArgumentCaptor.forClass(Order.class);
    when(repository.findById(ID))
            .thenReturn(Optional.of(order));
    when(orderStatusService.determineStatus(order))
            .thenReturn(orderStatus);
    when(repository.save(any(Order.class)))
            .thenReturn(order);
    doNothing().when(orderTransferService).transfer(order);

    salesOrderService.send(ID);
    verify(repository, times(1)).save(captor.capture());
    verify(orderTransferService, times(1)).transfer(order);
    assertEquals(CREATED, captor.getValue().getStatus().getState());
  }

  @Test
  void exportKPITest_Complete_CSV() {
    var order = SalesOrderKpiCompleteContentHolder.builder()
            .customer(BrandName.BWFPS.getName())
            .build();
    var bytes = new byte[]{0, 1};
    when(repository.findKpiOrders())
            .thenReturn(List.of(order));
    when(csvExportService.export(anyList(), anyList()))
            .thenReturn(bytes);
    var actual = salesOrderService.exportKpi(FileType.CSV, TimeRange.COMPLETE.getTimeRange());
    verify(repository, times(1)).findKpiOrders();
    verify(csvExportService, times(1)).export(anyList(), anyList());
    assertEquals(0, actual[0]);
    assertEquals(1, actual[1]);
  }

  @Test
  void exportKPITest_Complete_XLSX() {
    var order = SalesOrderKpiCompleteContentHolder.builder()
            .customer(BrandName.BWFPS.getName())
            .build();
    var bytes = new byte[]{0, 1};
    when(repository.findKpiOrders())
            .thenReturn(List.of(order));
    when(excelExportService.export(anyList(), anyList(), anyString()))
            .thenReturn(bytes);
    var actual = salesOrderService.exportKpi(FileType.XLSX, TimeRange.COMPLETE.getTimeRange());
    verify(repository, times(1)).findKpiOrders();
    verify(excelExportService, times(1)).export(anyList(), anyList(), anyString());
    assertEquals(0, actual[0]);
    assertEquals(1, actual[1]);
  }

  @Test
  void exportKPITest_Monthly_CSV() {
    @SuppressWarnings("unchecked")
    ArgumentCaptor<List<SalesOrderKpiMonthlyContentHolder>> listCaptor = ArgumentCaptor.forClass(List.class);
    var bytes = new byte[]{0, 1};
    when(repository.getSalesOrderMonthlyReport())
            .thenReturn(getKPIMonthlyList());
    when(csvExportService.export(anyList(), anyList()))
            .thenReturn(bytes);
    var actual = salesOrderService.exportKpi(FileType.CSV, TimeRange.MONTHLY.getTimeRange());
    verify(repository, times(1)).getSalesOrderMonthlyReport();
    verify(csvExportService, times(1))
            .export(anyList(), listCaptor.capture());
    assertEquals(3, listCaptor.getValue().size());
    assertEquals(15L, listCaptor.getValue().get(2).getCount());
    assertEquals(0, actual[0]);
    assertEquals(1, actual[1]);
  }

  @Test
  void exportKPITest_Monthly_XLSX() {
    @SuppressWarnings("unchecked")
    ArgumentCaptor<List<SalesOrderKpiMonthlyContentHolder>> listCaptor = ArgumentCaptor.forClass(List.class);
    var bytes = new byte[]{0, 1};
    when(repository.getSalesOrderMonthlyReport())
            .thenReturn(getKPIMonthlyList());
    when(excelExportService.export(anyList(), anyList(), anyString()))
            .thenReturn(bytes);
    var actual = salesOrderService.exportKpi(FileType.XLSX, TimeRange.MONTHLY.getTimeRange());
    verify(repository, times(1)).getSalesOrderMonthlyReport();
    verify(excelExportService, times(1))
            .export(anyList(), listCaptor.capture(), anyString());
    assertEquals(3, listCaptor.getValue().size());
    assertEquals(15L, listCaptor.getValue().get(2).getCount());
    assertEquals(0, actual[0]);
    assertEquals(1, actual[1]);
  }

  @Test
  void detailsTest() {
    var order = mock();
    var country = Country.builder()
            .countryName("Test-CN")
            .enCountryName("Test-ECN")
            .build();
    var abhScope = AbhScope.builder()
            .abhId("Test-AbhId")
            .abhName("Test-AbhName")
            .gcApprovalNumber("Test-GC")
            .abhType(AbhType.GU)
            .orderId(ID)
            .build();
    when(repository.findById(ID))
            .thenReturn(Optional.of(order));
    when(countryRepository.findByCountryCode(COUNTRY_CODE))
            .thenReturn(Optional.of(country));
    when(abhScopeRepository.findByOrderId(ID))
            .thenReturn(List.of(abhScope));
    var actual = salesOrderService.details(ID);
    verify(repository, times(1)).findById(ID);
    verify(countryRepository, times(1)).findByCountryCode(COUNTRY_CODE);
    verify(abhScopeRepository, times(1)).findByOrderId(ID);
    assertEquals("Desc", actual.getStatusDescription());
    assertEquals("Test-ECN", actual.getDetails().getEnTargetCountryDescription());
    assertEquals(AbhType.GU, actual.getAbhDetails().get(0).getAbhType());
  }
  
  @Test
  void testUpdateOrder() {
	  var testOrder = Order.builder().id(1L).number("123").build();
	  long orderId = 1L;
      Long expectedId = 1L;
      
	  when(orderService.findById(1L))
      .thenReturn(testOrder); 
	  when(repository.save(any(Order.class))).thenReturn(testOrder);

      // When
      Long result = salesOrderService.updateOrder(orderId);

      // Then
      assertNotNull(result);
      assertEquals(expectedId, result);
      
      // Verify interactions
      verify(orderService, times(1)).findById(orderId);
      verify(repository, times(1)).save(testOrder);
      
      assertEquals("", testOrder.getNumber());

  }

  @Test
  void archiveTest_WithIds() {
    var ids = List.of(ID);
    var orders = List.of(mock());
    when(repository.findAllByActiveNotAndIdIn(false, ids)).thenReturn(orders);
    when(repository.saveAll(orders)).thenReturn(orders);
    salesOrderService.archiveOrRestore(ids, false, BRAND_ID);
    verify(repository, times(1)).findAllByActiveNotAndIdIn(false, ids);
    verify(repository, times(1)).saveAll(orders);
  }
  
  @Test
  void archiveTest_WithoutIds() {
	List<Long> ids = new ArrayList<>();
    var orders = List.of(mock());
    when(repository.findAllByBrand_IdAndActiveNot(BRAND_ID, false)).thenReturn(orders);
    when(repository.saveAll(orders)).thenReturn(orders);
    salesOrderService.archiveOrRestore(ids, false, BRAND_ID);
    verify(repository, times(1)).findAllByBrand_IdAndActiveNot(BRAND_ID, false);
    verify(repository, times(1)).saveAll(orders);
  }

  @Test
  void editTest_SendToAfabValidationException1() {
    var existingOrder = mock();
    existingOrder.setCreatedInAfab(true);
    existingOrder.setTransferTimestamp(Instant.now());
    var dto = new SalesOrderDetailsDto().toBuilder()
            .build();
    var transferPathMock = Mockito.mock(TransferPath.class);
    when(orderService.findById(ID)).thenReturn(existingOrder);
    when(brandService.getTransferPathFor(any(Order.class)))
            .thenReturn(transferPathMock);
    var exception = assertThrows(SendToAfabValidationException.class,
            () -> salesOrderService.edit(ID, dto, true));

    verify(orderService, times(1)).findById(ID);
    assertEquals("Order has already been created", exception.getMessage());
  }

  @Test
  void editTest_SendToAfabValidationException2() {
    var existingOrder = mock();
    existingOrder.setTransferRequestTimestamp(Instant.now());
    var dto = new SalesOrderDetailsDto().toBuilder()
            .build();
    var transferPathMock = Mockito.mock(TransferPath.class);
    when(orderService.findById(ID)).thenReturn(existingOrder);
    when(brandService.getTransferPathFor(any(Order.class)))
            .thenReturn(transferPathMock);
    var exception = assertThrows(SendToAfabValidationException.class,
            () -> salesOrderService.edit(ID, dto, true));

    verify(orderService, times(1)).findById(ID);
    assertEquals("Order has already been sent", exception.getMessage());
  }

  @Test
  void editTest_AccessDeniedException() {
    var newCommissionNumber = "123456789";
    var newInternalComment = "changed commission number and leasing";
    var abhId = "abhId";
    var createdDate = ZonedDateTime.now();

    var existingOrder = mock();

    var brand = existingOrder.getBrand();
    brand.setName(BrandName.BWFPS.getName());
    brand.setEnhancedPrebooking(true);

    existingOrder.setBrand(brand);
    existingOrder.setCreatedDate(createdDate);

    var dto = SalesOrderDetailsDto.builder()
            .isLeasing(false).commissionNumber(newCommissionNumber)
            .internalComment(newInternalComment).build();
    var abhScope = AbhScope.builder()
            .abhId(abhId).gcApprovalNumber("gcApprovalNumber")
            .abhType(AbhType.GU).build();
    var abhScopeCreationDto = AbhOrderCreationDto.builder().build();
    var zwangsVerbindungDto = ZwangsVerbindungDto.builder()
            .abhCode("abhCode").bwfpsCodeDescription("bwfpsCodeDescription")
            .abhPrice(100d).abhPriceExc(50d)
            .regieprice(10d).purchaseNumber("001")
            .offerNumber("Test-ON").offerDate(LocalDate.now())
            .build();
    var zwangsVerbindungPriceDto = ZwangVerbindungPriceDTO.createOf(zwangsVerbindungDto);
    var deliveryLocation = DeliveryLocation.builder().active(ACTIVE).build();
    var transferPathMock = Mockito.mock(TransferPath.class);
    existingOrder.setDeliveryLocation(deliveryLocation);
    when(orderService.findById(ID))
            .thenReturn(existingOrder);
    when(brandService.getTransferPathFor(existingOrder))
            .thenReturn(transferPathMock);
    when(abhScopeService.getScopesByID(ID))
            .thenReturn(List.of(abhScope));
    when(zwangsVerbindungService
            .findAllByAbhCodeInValidForOrder(Set.of("123"), createdDate.toLocalDate(), BAUMUSTER))
            .thenReturn(List.of(zwangsVerbindungDto));
       when(zwangsVerbindungService.findAllByAbhId(abhId))
            .thenReturn(List.of(ZwangsVerbindung.builder()
                    .purchaseNumber("purchaseNumber")
                    .build()
            ));
    when(abhScopeService.getGuAbhScopesByOrderId(ID))
            .thenReturn(List.of(abhScopeCreationDto));
    when(zwangsVerbindungService
            .getN3CodesRelatedPrices(anyList(), any(), anyString()))
            .thenReturn(List.of(zwangsVerbindungPriceDto));
    when(authorityHelper.hasSameBrandId(BRAND_ID, "OR_SOD_READ_CREATE_COMMISSION_NUMBER"))
            .thenReturn(false);
    when(repository.save(any())).thenReturn(existingOrder);

    var exception = assertThrows(AccessDeniedException.class,
            () -> salesOrderService.edit(ID, dto, true));
    assertEquals("Access denied for user: BWFPS", exception.getMessage());
  }

  @Test
  void editTest_Success() {
    var newCommissionNumber = "123456789";
    var newInternalComment = "changed commission number and leasing";
    var abhId = "abhId";
    var createdDate = ZonedDateTime.now();

    var existingOrder = mock();

    var brand = existingOrder.getBrand();
    brand.setName(BrandName.BWFPS.getName());
    brand.setEnhancedPrebooking(true);

    existingOrder.setBrand(brand);
    existingOrder.setCreatedDate(createdDate);

    var dto = SalesOrderDetailsDto.builder()
            .isLeasing(false).commissionNumber(newCommissionNumber)
            .internalComment(newInternalComment).build();
    var abhScope = AbhScope.builder()
            .abhId(abhId).gcApprovalNumber("gcApprovalNumber")
            .abhType(AbhType.GU).build();
    var abhScopeCreationDto = AbhOrderCreationDto.builder().build();
    var zwangsVerbindungDto = ZwangsVerbindungDto.builder()
            .abhCode("abhCode").bwfpsCodeDescription("bwfpsCodeDescription")
            .abhPrice(100d).abhPriceExc(50d)
            .regieprice(10d).purchaseNumber("001")
            .offerNumber("Test-ON").offerDate(LocalDate.now())
            .build();
    var zwangsVerbindungPriceDto = ZwangVerbindungPriceDTO.createOf(zwangsVerbindungDto);
    var deliveryLocation = DeliveryLocation.builder().active(ACTIVE). build();
    var transferPathMock = Mockito.mock(TransferPath.class);
    existingOrder.setDeliveryLocation(deliveryLocation);
    when(orderService.findById(ID))
            .thenReturn(existingOrder);
    when(brandService.getTransferPathFor(existingOrder))
            .thenReturn(transferPathMock);
    when(abhScopeService.getScopesByID(ID))
            .thenReturn(List.of(abhScope));
    when(zwangsVerbindungService
            .findAllByAbhCodeInValidForOrder(Set.of("123"), createdDate.toLocalDate(), BAUMUSTER))
            .thenReturn(List.of(zwangsVerbindungDto));
  
    when(zwangsVerbindungService.findAllByAbhId(abhId))
            .thenReturn(List.of(ZwangsVerbindung.builder()
                            .purchaseNumber("purchaseNumber")
                    .build()
            ));
    when(abhScopeService.getGuAbhScopesByOrderId(ID))
            .thenReturn(List.of(abhScopeCreationDto));
    when(zwangsVerbindungService
            .getN3CodesRelatedPrices(existingOrder.getOptions(), createdDate.toLocalDate(), BAUMUSTER))
            .thenReturn(List.of(zwangsVerbindungPriceDto));
    when(authorityHelper.hasSameBrandId(BRAND_ID, "OR_SOD_READ_CREATE_COMMISSION_NUMBER"))
            .thenReturn(true);
    when(stockVehicleCommissionNumberRepository
            .findByStockVehicleNumberAndActive("1-23456789", ACTIVE))
            .thenReturn(Optional.of(StockVehicleCommissionNumber.builder()
                            .commissionNumber(newCommissionNumber).build()));
    when(repository.save(any())).thenReturn(existingOrder);
    doNothing().when(orderTransferService).transfer(any());
    when(orderStatusService.determineStatus(any())).thenReturn(OrderStatus.builder()
                    .state(NEW_ORDER_REQUEST_RECEIVED).build());
    var updatedDetails = salesOrderService.edit(ID, dto, true);

    verify(orderService).findById(ID);
    verify(repository, times(2)).save(any());
    assertEquals(newCommissionNumber, updatedDetails.getCommissionNumber());
    assertEquals(newInternalComment, updatedDetails.getInternalComment());
  }

  @Test
  void updateStatusTest_ById() {
    var request = new IdSetRequest<>(List.of(ID));
    var status1 = OrderStatus.builder()
            .state(DELIVERY_DATE_CHANGED)
            .build();
    var status2 = OrderStatus.builder()
            .state(CREATED)
            .build();
    var order = mock();
    order.setStatus(status1);
    var orders = List.of(order);
    @SuppressWarnings("unchecked")
    ArgumentCaptor<List<Order>> captor = ArgumentCaptor.forClass(List.class);

    when(repository.findAllById(request.getIds())).thenReturn(orders);
    when(orderStatusService.determineStatus(any()))
            .thenReturn(status2);
    salesOrderService.updateStatus(BRAND_ID, request);
    verify(repository, times(1)).findAllById(List.of(ID));
    verify(orderStatusService, times(1)).determineStatus(any());
    verify(repository, times(1)).saveAll(captor.capture());

    assertEquals(CREATED, captor.getValue().get(0).getStatus().getState());
  }

  @Test
  void updateStatusTest_All() {
    var request = new IdSetRequest<Long>(List.of());
    var status1 = OrderStatus.builder()
            .state(CONFIG_CHANGED)
            .build();
    var status2 = OrderStatus.builder()
            .state(CREATED)
            .build();
    var order = mock();
    order.setStatus(status1);
    var orders = List.of(order);
    @SuppressWarnings("unchecked")
    ArgumentCaptor<List<Order>> captor = ArgumentCaptor.forClass(List.class);

    when(repository.findAllByActiveAndBrand_Id(ACTIVE, BRAND_ID)).thenReturn(orders);
    when(orderStatusService.determineStatus(any()))
            .thenReturn(status2);
    salesOrderService.updateStatus(BRAND_ID, request);
    verify(repository, times(1)).findAllByActiveAndBrand_Id(ACTIVE, BRAND_ID);
    verify(orderStatusService, times(1)).determineStatus(any());
    verify(repository, times(1)).saveAll(captor.capture());

    assertEquals(CREATED, captor.getValue().get(0).getStatus().getState());
  }

  @Test
  void exportCarListTest_CSV() {
    var order = mock();
    var date = LocalDate.now();
    var bytes = new byte[]{0, 1};
    when(repository.findByCreatedDateRange(BRAND_ID, date, date))
            .thenReturn(List.of(order));
    when(csvExportService.export(anyList(), anyList()))
            .thenReturn(bytes);
    var actual = salesOrderService.exportCarList(BRAND_ID, date, date, FileType.CSV);
    assertEquals(0, actual[0]);
    assertEquals(1, actual[1]);
  }

  @Test
  void exportCarListTest_XSLX() {
    var order = mock();
    var date = LocalDate.now();
    var bytes = new byte[]{0, 1};
    when(repository.findByCreatedDateRange(BRAND_ID, date, date))
            .thenReturn(List.of(order));
    when(excelExportService.export(anyList(), anyList(), anyString()))
            .thenReturn(bytes);
    var actual = salesOrderService.exportCarList(BRAND_ID, date, date, FileType.XLSX);
    assertEquals(0, actual[0]);
    assertEquals(1, actual[1]);
  }

  @Test
  void generateBwfpsPDFFileNameTest() {
    var order = mock();
    when(repository.findById(ID))
            .thenReturn(Optional.of(order));
    var actual = salesOrderService.generateBwfpsPDFFileName(ID);
    assertTrue(actual.contains(order.getNumber()));
  }

  @Test
  void idsTest() {
    var ids = List.of(1L, 2L);
    when(repository.fetchIdsByBrandIdAndQuery(BRAND_ID, "Query", ACTIVE))
            .thenReturn(ids);
    var actual = salesOrderService.ids(BRAND_ID, "Query");
    assertEquals(2, actual.size());
  }

  @Test
  void generateGeneralFileNameTest_Overview_CSV() {
    var list = salesOrderService.generateGeneralFileName(BRAND_ID, new ArrayList<>(), FileType.CSV);

    var expectedFileName = ZonedDateTime.now(ZoneId.of(BERLIN_TIME_ZONE))
            .format(DateTimeFormatter.ofPattern(CSV_FILE_NAME_TIMESTAMP))
            + "_" + "Overview_Current_Orders";
    assertEquals(expectedFileName, list.get(0));
    assertEquals("attachment:=filename=" + expectedFileName + ".csv", list.get(1));
  }

  @Test
  void generateGeneralFileNameTest_Selected_CSV() {
    var list = salesOrderService.generateGeneralFileName(BRAND_ID, List.of(1L,2L), FileType.CSV);

    var expectedFileName = ZonedDateTime.now(ZoneId.of(BERLIN_TIME_ZONE))
            .format(DateTimeFormatter.ofPattern(CSV_FILE_NAME_TIMESTAMP))
            + "_" + "Selected_Current_Orders";
    assertEquals(expectedFileName, list.get(0));
    assertEquals("attachment:=filename=" + expectedFileName + ".csv", list.get(1));
  }

  @Test
  void generateGeneralFileNameTest_XLSX() {
    var order = mock();
    var extRef = order.getExternalReferenceNumber();
    when(repository.findById(ID))
            .thenReturn(Optional.of(order));
    var list = salesOrderService.generateGeneralFileName(BRAND_ID, List.of(ID), FileType.XLSX);

    var expectedFileName = ZonedDateTime.now(ZoneId.of(BERLIN_TIME_ZONE))
            .format(DateTimeFormatter.ofPattern(CSV_FILE_NAME_TIMESTAMP))
            + "_Order_" + extRef;
    assertEquals(expectedFileName, list.get(0));
    assertEquals("attachment:=filename=" + expectedFileName + ".xlsx", list.get(1));
  }

//  @Test
//  void exportGeneralTest_XLSX() throws IOException {
//    var order = mock();
//    var brand = order.getBrand();
//    List<Long> ids = new ArrayList<>();
//    var headers = List.of("Test Header");
//    when(applicationContextUtil.isExternalApp()).thenReturn(false);
//    when(brandService.findById(BRAND_ID)).thenReturn(brand);
//    when(exportHeaderMappingRepository.findByExportType("sod_hq_internal_data_export"))
//            .thenReturn(ExportHeaderMapping.builder()
//                    .headerList(headers)
//                    .build()
//            );
//    var cellStyle = Mockito.mock(CellStyle.class);
//    var xssfSheet = Mockito.mock(SXSSFSheet.class);
//    when(excelExportService.createTextCellStyle(any()))
//            .thenReturn(cellStyle);
//    when(excelExportService.createExcelWithHeaders(anyString(), anyList(), any()))
//            .thenReturn(xssfSheet);
//    doNothing().when(excelExportService).writeDataToExcel(any(), any(), any(), anyString(), anyList(), anyInt());
//    when(repository.findAllByActiveAndBrandId(BRAND_ID, false, 0, 500))
//            .thenReturn(List.of(OrderExportDto.builder()
//                    .id(ID)
//                    .baseVehiclePrice(order.getBaseVehiclePrice())
//                    .additionalOptionsPrice(order.getAdditionalOptionsPrice())
//                    .vehicleConfiguration(order.getVehicleConfiguration())
//                    .color(Color.BLUE)
//                    .build()));
//    var expected = new byte[]{0,1};
//    var listCaptor = ArgumentCaptor.forClass(List.class);
//    var sheetCaptor = ArgumentCaptor.forClass(String.class);
//
//    when(excelExportService.generateExcelByteArray(any())).thenReturn(expected);
//
//    var response = salesOrderService.exportGeneral(BRAND_ID, ids, FileType.XLSX, "Sheet");
//    assertEquals(2, response.length);
//    verify(excelExportService, times(1)).writeDataToExcel(any(), any(), any(), sheetCaptor.capture(), listCaptor.capture(), anyInt());
//    assertEquals(1, listCaptor.getValue().size());
//    assertEquals("Sheet", sheetCaptor.getValue());
//  }

  @Test
  void exportGeneralTest_XLSX_Selected() throws IOException {
    var order = mock();
    var brand = order.getBrand();
    var ids = List.of(1L);
    var headers = List.of("Test Header");
    when(applicationContextUtil.isExternalApp()).thenReturn(false);
    when(brandService.findById(BRAND_ID)).thenReturn(brand);
    when(exportHeaderMappingRepository.findByExportType("sod_hq_internal_data_export"))
            .thenReturn(ExportHeaderMapping.builder()
                    .headerList(headers)
                    .build()
            );
    when(repository.findAllByActiveAndBrandIdAndIdsIn(ids, BRAND_ID))
            .thenReturn(List.of(OrderExportDto.builder()
                    .id(ID)
                    .baseVehiclePrice(order.getBaseVehiclePrice())
                    .additionalOptionsPrice(order.getAdditionalOptionsPrice())
                    .vehicleConfiguration(order.getVehicleConfiguration())
                    .color(Color.BLUE)
                    .build()));
    var expected = new byte[]{0,1};
    @SuppressWarnings("unchecked")
    ArgumentCaptor<List<String>> listCaptor = ArgumentCaptor.forClass(List.class);
    var sheetCaptor = ArgumentCaptor.forClass(String.class);

    when(excelExportService.export(anyList(), anyList(), anyString())).thenReturn(expected);

    var response = salesOrderService.exportGeneral(BRAND_ID, ids, FileType.XLSX, "Sheet");
    assertEquals(2, response.length);
    verify(excelExportService, times(1)).export(listCaptor.capture(), anyList(), sheetCaptor.capture());
    assertEquals(1, listCaptor.getValue().size());
    assertEquals("Sheet", sheetCaptor.getValue());
  }

  @Test
  void exportGeneralTest_CSV() throws IOException {
    var order = mock();
    var brand = order.getBrand();
    List<Long> ids = new ArrayList<>();
    when(applicationContextUtil.isExternalApp()).thenReturn(false);
    when(brandService.findById(BRAND_ID)).thenReturn(brand);
    when(exportHeaderMappingRepository.findByExportType("sod_hq_internal_data_export"))
            .thenReturn(ExportHeaderMapping.builder()
                    .headerList(List.of("Test Header"))
                    .build()
            );
    when(repository.findAllByActiveAndBrandId(BRAND_ID, false, 0, 500))
            .thenReturn(List.of(OrderExportDto.builder()
                    .id(ID)
                    .baseVehiclePrice(order.getBaseVehiclePrice())
                    .additionalOptionsPrice(order.getAdditionalOptionsPrice())
                    .vehicleConfiguration(order.getVehicleConfiguration())
                    .color(Color.BLUE)
                    .build()));
    var expected = new byte[]{0,1};
    @SuppressWarnings("unchecked")
    ArgumentCaptor<List<String>> captor = ArgumentCaptor.forClass(List.class);

    when(csvExportService.export(any(), anyList())).thenReturn(expected);

    var response = salesOrderService.exportGeneral(BRAND_ID, ids, FileType.CSV, null);
    assertEquals(2, response.length);
    verify(csvExportService, times(1)).export(captor.capture(), anyList());
    assertEquals(1, captor.getValue().size());
  }

  @Test
  void exportGeneralTest_CSV_Selected() throws IOException {
    var order = mock();
    var brand = order.getBrand();
    brand.setName(BrandName.BWFPS.getName());
    var ids = List.of(1L);
    when(applicationContextUtil.isExternalApp()).thenReturn(false);
    when(brandService.findById(BRAND_ID)).thenReturn(brand);
    when(abhScopeRepository.findByOrderId(order.getId()))
            .thenReturn(new ArrayList<>());
    when(exportHeaderMappingRepository.findByExportType("sod_hq_internal_data_export"))
            .thenReturn(ExportHeaderMapping.builder()
                    .headerList(List.of("Test Header"))
                    .build()
            );
    when(repository.findAllByActiveAndBrandIdAndIdsIn(ids, BRAND_ID))
            .thenReturn(List.of(OrderExportDto.builder()
                            .id(ID)
                            .baseVehiclePrice(order.getBaseVehiclePrice())
                            .additionalOptionsPrice(order.getAdditionalOptionsPrice())
                            .vehicleConfiguration(order.getVehicleConfiguration())
                            .color(Color.BLUE)
                    .build()));
    var expected = new byte[]{0,1};
    @SuppressWarnings("unchecked")
    ArgumentCaptor<List<String>> captor = ArgumentCaptor.forClass(List.class);

    when(csvExportService.export(any(), anyList())).thenReturn(expected);

    var response = salesOrderService.exportGeneral(BRAND_ID, ids, FileType.CSV, null);
    assertEquals(2, response.length);
    verify(csvExportService, times(1)).export(captor.capture(), anyList());
    assertEquals(1, captor.getValue().size());
  }

  @Test
  void exportLeasingListTest() {
    var order = mock();
    order.setStatus(OrderStatus.builder()
                    .color(Color.BLUE)
            .build());
    order.setCreatedDate(ZonedDateTime.now());
    when(repository.findAllByActiveAndBrand_Id(ACTIVE, BRAND_ID))
            .thenReturn(List.of(order));
    when(masterDataRepository.findTopByPortfolioIdAndActiveAndBrand_Id(order.getPortfolioId(), ACTIVE, BRAND_ID))
            .thenReturn(Optional.empty());

    var expected = new byte[]{0,1};
    when(excelExportService.export(anyList(), anyList(), anyString()))
            .thenReturn(expected);
    var response = salesOrderService.exportLeasingList(BRAND_ID, new IdSetRequest<>());
    assertEquals(2, response.length);
  }

  @Test
  void editAbhScopesTest_ABHInvalidApprovalNumberException() {
    var abhScopeDto = AbhScopeDto.builder()
            .id(1L)
            .build();
    when(abhScopeService.update(abhScopeDto))
            .thenReturn(false);

    List<AbhScopeDto> list = new ArrayList<>();
    list.add(abhScopeDto);
    var exception = assertThrows(ABHInvalidApprovalNumberException.class,
            () -> salesOrderService.editAbhScopes(list));

    assertEquals("Invalid GC Approval Number provided for Abh Scope IDs:1", exception.getMessage());
  }

  @Test
  void whenExport_thenReturnByteArray() {
    var orderMock = mock();
    orderMock.setCreatedDate(ZonedDateTime.now());
    when(repository.findById(ID)).thenReturn(Optional.of(orderMock));
    when(contactRepository.findByEmailRecipientForContainingPDFAndActive(ACTIVE)).thenReturn(
            List.of(mockContact()));
    when(pdfExportService.export(anyString(), any()))
            .thenReturn(new byte[10]);

    assertNotNull(salesOrderService.exportBwfpsPDF(ID));
    verify(repository, times(1)).findById(ID);
    verify(pdfExportService, times(1)).export(anyString(), any());
  }

  @Test
  void editAbhScopesTest_Success() {
    var abhScopeDto = AbhScopeDto.builder()
            .id(1L)
            .orderId(ID)
            .build();
    var order = mock();
    var captor = ArgumentCaptor.forClass(Order.class);
    order.setStatus(OrderStatus.builder()
            .state(GC_PENDING)
            .build());
    when(abhScopeService.update(abhScopeDto))
            .thenReturn(true);
    when(repository.findById(ID)).thenReturn(Optional.of(order));
    when(abhScopeService.getScopesByID(ID))
            .thenReturn(new ArrayList<>());
    when(orderStatusService.findStatusByState(NEW_ORDER_REQUEST_RECEIVED))
            .thenReturn(OrderStatus.builder()
                    .state(NEW_ORDER_REQUEST_RECEIVED)
                    .build());
    when(repository.save(any())).thenReturn(order);

    var result = salesOrderService.editAbhScopes(List.of(abhScopeDto));

    verify(repository, times(1)).save(captor.capture());
    assertEquals(NEW_ORDER_REQUEST_RECEIVED, captor.getValue().getStatus().getState());
    assertEquals(1, result.size());
  }

  @Test
  void toggleVisibilityTest_All() {
    var ids = new ArrayList<Long>();
    doNothing().when(repository).updateAllByActiveAndBrand_IdAndVisibleNot(ACTIVE, BRAND_ID, ACTIVE);
    salesOrderService.toggleVisibility(ids, ACTIVE, BRAND_ID);
    verify(repository, times(1))
            .updateAllByActiveAndBrand_IdAndVisibleNot(ACTIVE, BRAND_ID, VISIBLE);
  }

  @Test
  void toggleVisibilityTest() {
    var ids = List.of(1L, 2L, 3L);
    doNothing().when(repository).updateAllByActiveAndVisibleNotAndIdIn(ACTIVE, ACTIVE, ids);
    salesOrderService.toggleVisibility(ids, ACTIVE, BRAND_ID);
    verify(repository, times(1))
            .updateAllByActiveAndVisibleNotAndIdIn(ACTIVE, ACTIVE, ids);
  }

  @Test
  void getFilterOptionsTest() {
    var values = List.of("1", "2");
    when(repository.getDistinctValuesByColumnNameAndActiveAndBrand_Id("id", ACTIVE, BRAND_ID))
            .thenReturn(values);

    var actual = salesOrderService.getFilterOptions(BRAND_ID, "id", ACTIVE);
    assertEquals(2, actual.size());
  }

  @Test
  void notifySalesKPIMonthlyReportJobTest() {
    var monthlyContent = getKPIMonthlyList();
    @SuppressWarnings("unchecked")
    ArgumentCaptor<List<SalesOrderKpiMonthlyContentHolder>> listCaptor = ArgumentCaptor.forClass( List.class);
    when(repository.getSalesOrderMonthlyReport())
            .thenReturn(monthlyContent);
    doNothing().when(notificationService)
            .sendNotification(any(SalesKpiMonthlyReportNotificationEvent.class));
    when(excelExportService.export(anyList(), anyList(), anyString()))
            .thenReturn(new byte[0]);
    salesOrderService.notifySalesKpiMonthlyReport();
    verify(excelExportService, times(1))
            .export(anyList(), listCaptor.capture(), anyString());
    assertEquals(3, listCaptor.getValue().size());
    assertEquals(15L, listCaptor.getValue().get(2).getCount());
    verify(notificationService, times(1))
            .sendNotification(any(SalesKpiMonthlyReportNotificationEvent.class));
  }

  @Test
  void sodNotificationJob() {
    var sodMocks = List.of(
            sodMock(NEW_ORDER_REQUEST_RECEIVED),
            sodMock(INVALID_ORDER),
            sodMock(TRANSMISSION_FAILED),
            sodMock(DELIVERY_DATE_CHANGED),
            sodMock(INVALID_ORDER),
            sodMock(NEW_ORDER_REQUEST_RECEIVED),
            sodMock(NEW_ORDER_REQUEST_RECEIVED),
            sodMock(CONFIG_CHANGED)
    );

    when(repository.fetchAllActiveOrders())
            .thenReturn(sodMocks);

    salesOrderService.sodNotificationJob();

    verify(userNotificationService, times(1)).saveNotification(
            6L, BRAND_ID, "SOD Cron Job", "3", 2
    );
    verify(userNotificationService, times(1)).saveNotification(
            7L, BRAND_ID, "SOD Cron Job", "2", 2
    );
    verify(userNotificationService, times(1)).saveNotification(
            8L, BRAND_ID, "SOD Cron Job", "0", 2
    );
    verify(userNotificationService, times(1)).saveNotification(
            9L, BRAND_ID, "SOD Cron Job", "1", 2
    );
    verify(userNotificationService, times(1)).saveNotification(
            10L, BRAND_ID, "SOD Cron Job", "1", 2
    );
    verify(userNotificationService, times(1)).saveNotification(
            11L, BRAND_ID, "SOD Cron Job", "1", 2
    );
  }

  private List<SalesOrderKpiMonthlyContentHolder> getKPIMonthlyList() {
    return new ArrayList<>(List.of(
            SalesOrderKpiMonthlyContentHolder.builder()
                    .customer(BrandName.BWFPS.getName())
                    .market(OrganizationLevel.DE)
                    .count(10)
                    .build(),
            SalesOrderKpiMonthlyContentHolder.builder()
                    .customer(BrandName.HYMER.getName())
                    .market(OrganizationLevel.DE)
                    .count(5)
                    .build()
    ));
  }

  @Test
  void editTest2_Success() {
    var newCommissionNumber = "123456789";
    var newInternalComment = "changed commission number and leasing";
    var createdDate = ZonedDateTime.now();

    var existingOrder = mock();

    var brand = existingOrder.getBrand();
    brand.setName(BrandName.BWFPS.getName());
    brand.setEnhancedPrebooking(true);

    existingOrder.setBrand(brand);
    existingOrder.setCreatedDate(createdDate);

    var dto = SalesOrderDetailsDto.builder()
            .isLeasing(false).commissionNumber(newCommissionNumber)
            .internalComment(newInternalComment).build();

    when(orderService.findById(ID))
            .thenReturn(existingOrder);
    when(repository.existsByNumberAndIdNot(any(),any())).thenReturn(true);
    assertThrows(DuplicateValueException.class, () -> salesOrderService.updateOrder(ID, dto));

    verify(orderService).findById(ID);
  
  }

  private OrderDto sodMock(StatusState statusState) {
    return OrderDto.builder()
            .brand(BrandDto.builder()
                    .id(BRAND_ID)
                    .build())
            .status(OrderStatusDto.builder()
                    .state(statusState)
                    .build())
            .build();
  }

  private Order mock() {
    return Order.builder()
                .id(ID)
                .baumuster(BAUMUSTER)
                .nst(NST)
                .number(COMMISSION_NUMBER)
                .externalReferenceNumber(EXT_REF_NUMBER)
                .externalOrderId(EXT_ORD_ID)
                .isLeasing(true)
                .abhRelevant(true)
                .consumingMarket(COUNTRY_CODE)
                .status(OrderStatus.builder()
                                   .description("Desc")
                                   .externalDescription("Ext Desc")
                                   .active(true)
                                   .state(NEW_ORDER_REQUEST_RECEIVED)
                                   .build())
                .baumuster(BAUMUSTER)
                .vehicleConfiguration(VehicleConfiguration.builder()
                                                          .vehicleConfigurationEquipments(List.of(
                                                              VehicleConfigurationEquipmentDto.builder()
                                                                                              .codeType(
                                                                                                  "2")
                                                                                              .code(
                                                                                                  "123")
                                                                                              .legacyCodeType(
                                                                                                  "5")
                                                                                              .rebatable(
                                                                                                  true)
                                                                                              .priceInformation(
                                                                                                  PriceInformationDto.builder()
                                                                                                                     .netPrice(
                                                                                                                         123.0)
                                                                                                                     .build())
                                                                                              .build()))
                                                          .build())
                .comment(COMMENT)
                .additionalOptionsPrice(ZERO)
                .discountBaseVehicle(ZERO)
                .discountEquipment(ZERO)
                .brand(Brand.builder()
                            .id(BRAND_ID)
                            .active(true)
                            .build())
                .active(true)
                .baseVehiclePrice(BigDecimal.ZERO)
                .netVehiclePrice(BigDecimal.ZERO)
                .customerModelName(CUSTOMER_MODEL_NAME)
                .salesReferenceName(SALES_REF_NAME)
                .discountBaseVehicle(ZERO)
                .discountEquipment(ZERO)
                .portfolioId(100000L)
                .build();
  }


  private Contact mockContact() {
    return Contact.builder()
                  .email("email")
                  .name("test")
                  .build();
  }
}
