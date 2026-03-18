package com.mercedesbenz.om.common.service.impl;

import static com.mercedesbenz.om.common.dto.SalesOrderDetailsDto.fromOrder;
import static com.mercedesbenz.om.common.dto.SalesOrderDetailsDto.setTransportCostOptionForSpain;
import static com.mercedesbenz.om.common.enumeration.FileType.CSV;
import static com.mercedesbenz.om.common.enumeration.FileType.PDF;
import static com.mercedesbenz.om.common.enumeration.FileType.XLSX;
import static com.mercedesbenz.om.common.export.util.ExportHeaderUtils.MasterData.SALES_KPI_MONTHLY_REPORT_HEADERS;
import static com.mercedesbenz.om.common.export.util.ExportHeaderUtils.SalesOrder.INTERNAL_ORDER_CARLIST_HEADERS;
import static com.mercedesbenz.om.common.export.util.ExportHeaderUtils.SalesOrder.SALES_KPI_COMPLETE_REPORT_HEADERS;
import static com.mercedesbenz.om.common.export.util.ExportHeaderUtils.SalesOrder.XLSX_INTERNAL_LEASING_FAKTOR_HEADERS;
import static com.mercedesbenz.om.common.export.util.FileNameUtils.Header.ATTACHMENT_GENERAL_FILENAME;
import static com.mercedesbenz.om.common.export.util.FileNameUtils.Header.ATTACHMENT_MBAG_BESTELLUNG_FILENAME;
import static com.mercedesbenz.om.common.util.OmConstants.*;
import static java.lang.String.format;
import static java.util.Objects.nonNull;
import static java.util.Objects.isNull;
import static java.util.Optional.ofNullable;
import static org.apache.commons.collections4.CollectionUtils.emptyIfNull;
import static org.apache.commons.collections4.CollectionUtils.isEmpty;
import static org.apache.commons.collections4.CollectionUtils.isNotEmpty;
import static org.apache.commons.lang3.StringUtils.EMPTY;
import java.io.File;
import java.io.IOException;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import com.mercedesbenz.om.common.dto.*;
import com.mercedesbenz.om.common.entity.*;
import com.mercedesbenz.om.common.entity.DeliveryLocation;
import com.mercedesbenz.om.common.enumeration.OrderAmendStatus;
import com.mercedesbenz.om.common.exception.*;
import com.mercedesbenz.om.common.repository.*;
import com.mercedesbenz.om.common.service.*;
import com.mercedesbenz.om.common.util.*;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.dto.email.Attachment;
import com.mercedesbenz.om.common.dto.notification.count.SODCount;
import com.mercedesbenz.om.common.dto.page.PageableRequest;
import com.mercedesbenz.om.common.dto.request.IdSetRequest;
import com.mercedesbenz.om.common.dto.rpa.AbhOrderCreationDto;
import com.mercedesbenz.om.common.dto.rpa.ZwangVerbindungPriceDTO;
import com.mercedesbenz.om.common.dto.rpa.ZwangsVerbindungCreationDto;
import com.mercedesbenz.om.common.dto.rpa.ZwangsVerbindungListDto;
import com.mercedesbenz.om.common.entity.enumerated.StatusState;
import com.mercedesbenz.om.common.enumeration.AbhType;
import com.mercedesbenz.om.common.enumeration.FileType;
import com.mercedesbenz.om.common.enumeration.MasterDataType;
import com.mercedesbenz.om.common.enumeration.TimeRange;
import com.mercedesbenz.om.common.export.model.BwfpsSalesOrderPdfContentHolder;
import com.mercedesbenz.om.common.export.model.ExternalOrderCsvContentHolder;
import com.mercedesbenz.om.common.export.model.ExternalOrderExcelContentHolder;
import com.mercedesbenz.om.common.export.model.InternalOrderCarListCsvContentHolder;
import com.mercedesbenz.om.common.export.model.InternalOrderCsvContentHolder;
import com.mercedesbenz.om.common.export.model.InternalOrderExcelContentHolder;
import com.mercedesbenz.om.common.export.model.LeasingFaktorIntOrderCsvContentHolder;
import com.mercedesbenz.om.common.export.model.SalesOrderKpiMonthlyContentHolder;
import com.mercedesbenz.om.common.export.model.base.BaseContentHolder;
import com.mercedesbenz.om.common.export.service.csv.CsvExportService;
import com.mercedesbenz.om.common.export.service.excel.ExcelExportService;
import com.mercedesbenz.om.common.export.service.pdf.PdfExportService;
import com.mercedesbenz.om.common.notification.event.impl.SalesKpiMonthlyReportNotificationEvent;
import com.mercedesbenz.om.common.notification.service.NotificationService;
import com.mercedesbenz.om.common.order.status.OrderStatusStatesDeterminer;
import com.mercedesbenz.om.common.security.helper.AuthorityHelper;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class SalesOrderServiceImpl implements SalesOrderService {

  private final OrderRepository orderRepository;
  private final OrderService orderService;
  private final OrderStatusService orderStatusService;
  private final CountryRepository countryRepository;
  private final CsvExportService csvExportService;
  private final ApplicationContextUtil applicationContextUtil;
  private final AuthorityHelper authorityHelper;
  private final StockVehicleCommissionNumberRepository stockVehicleCommissionNumberRepository;
  private final MasterDataRepository masterDataRepository;
  private final PdfExportService pdfExportService;
  private final ContactRepository contactRepository;
  private final AbhScopeService abhScopeService;
  private final AbhScopeRepository abhScopeRepository;
  private final NotificationService notificationService;
  private final ZwangsVerbindungService zwangsVerbindungService;
  private final DeliveryLocationRepository deliveryLocationRepository;
  private final ExcelExportService excelExportService;
  private final BrandService brandService;
  private final OrderTransferService orderTransferService;
  private final ExportHeaderMappingRepository exportHeaderMappingRepository;
  private final UserNotificationService userNotificationService;
  private final OrderAmendmentSettingsService orderAmendmentSettingsService;
  private final CustomerInfoRepository customerInfoRepository;
  private final AutomatedOrderTransmissionServiceImpl orderTransmissionServiceImpl;
  private final BrandOrderInfoService brandOrderInfoService;
  private final DeliveryLocationService deliveryLocationService;

  @Override
  public Page<Order> search(long brandId, PageableRequest pageableRequest, boolean current, OrderAmendStatus amendStatus) {
    OrderAmendmentSettings orderAmendmentSettings = orderAmendmentSettingsService.getOrderAmendmentSettings(brandId);
    return orderRepository.findAllByBrandIdInAndQueryAndActive(brandId,
        PageableRequestUtil.mapSalesOrderData(pageableRequest, orderAmendmentSettings,
            applicationContextUtil.isExternalApp()),
        current, amendStatus, SalesOrderUtils.getActiveFreezePoints(orderAmendmentSettings));
  }

  @Override
  public Order findById(long id) {
    return orderRepository.findById(id)
                          .orElseThrow(() -> new EntityNotFoundException(id));
  }

  @Override
  public Order filter(long brandId, String query) {
    return null;
  }

  @Override
  public byte[] exportKpi(FileType fileType, String range) {
    if(range.equals(TimeRange.COMPLETE.getTimeRange())) {
      var orders = orderRepository.findKpiOrders();

      return switch (fileType){
        case CSV -> csvExportService.export(SALES_KPI_COMPLETE_REPORT_HEADERS, orders);
        case XLSX -> excelExportService.export(SALES_KPI_COMPLETE_REPORT_HEADERS, orders, getSalesKpiSheetName(range));
        default -> null;
      };
    } else {
      var orders = orderRepository.getSalesOrderMonthlyReport();
      var totalCount = 0L;
      for(var row: orders) {
        totalCount += row.getCount();
      }
      orders.add(SalesOrderKpiMonthlyContentHolder.builder()
              .count(totalCount)
              .build());
      var csvHeaders = new ArrayList<>(SALES_KPI_MONTHLY_REPORT_HEADERS);
      csvHeaders.add(2, getPreviousMonthYearMonthString());

      return switch (fileType){
        case CSV -> csvExportService.export(csvHeaders, orders);
        case XLSX -> excelExportService.export(csvHeaders, orders, getSalesKpiSheetName(range));
        default -> null;
      };
    }
  }

  private static boolean isRetrofittingLegacyCode(VehicleConfigurationEquipmentDto o) {
    return ofNullable(o.getLegacyCodeType())
        .orElse(BLANK)
        .equals(RETROFITTING_LEGACY_CODE);
  }

  @Override
  public SalesOrderDetailsDto details(long id) {
    var order = orderRepository.findById(id)
                               .orElseThrow(EntityNotFoundException::new);
    var country = countryRepository.findByCountryCode(order.getConsumingMarket());
    var isSpain=order.getBrand().isOrganizationLevelEs();
    var details = fromOrder(order, applicationContextUtil.isExternalApp());
	if (isSpain) {
		setTransportCostOptionForSpain(details.getConfiguration().getOptions(),Optional.ofNullable(order.getTransportationCost()).orElse(ZERO));
	}
    country.ifPresent(details::populateCountry);
    var abhScopes = abhScopeRepository.findByOrderId(order.getId());
    if (isNotEmpty(abhScopes) && !applicationContextUtil.isExternalApp()) {
      details.populateAbhDetails(abhScopes);
    }

    return details;
  }


@Override
  public List<Long> archiveOrRestore(List<Long> ids, boolean active, long brandId) {
    List<Long> responseIds = new ArrayList<>();
    var orders = CollectionUtils.isEmpty(ids) ?
        orderRepository.findAllByBrand_IdAndActiveNot(brandId, active) :
        orderRepository.findAllByActiveNotAndIdIn(active, ids);
    orders.forEach(order -> {
      order.setActive(active);
      responseIds.add(order.getId());
    });
    orderRepository.saveAll(orders);
    return responseIds;
  }

  @Override
  public SalesOrderDetailsDto edit(long id, SalesOrderDetailsDto dto, boolean sendToAFAB) {
    var order = orderService.findById(id);
    if(order.getStatus().getState().equals(StatusState.INVALID_ORDER)
    		|| order.getStatus().getState().equals(StatusState.NOT_BUILDABLE)){
    	throw new IllegalStateException("Invalid Orders/Vehicles that are not buildable cannot be sent to AFAB.");
    }
    List<StatusState> achievedStatus = OrderStatusStatesDeterminer
        .determineAchievedStates(order, brandService);
    if(sendToAFAB && achievedStatus.contains(StatusState.CREATED))
        throw new SendToAfabValidationException("Order has already been created");
    if(sendToAFAB && (achievedStatus.contains(StatusState.CREATION_REQUEST_SENT) || achievedStatus.contains(StatusState.ORDER_REQUEST_SENT)))
        throw new SendToAfabValidationException("Order has already been sent");

    if (nonNull(dto.getIsLeasing())) {
      order.setIsLeasing(dto.getIsLeasing());
    }
    if (!StringUtils.equals(dto.getInternalComment(), order.getInternalComment())) {
      order.setInternalComment(dto.getInternalComment());
      order.setInternalCommentLastModifiedDate(LocalDateTime.now());
    }

    List<AbhScope> scopes = abhScopeService.getScopesByID(order.getId());

    if (sendToAFAB && BooleanUtils.isTrue(order.getAbhRelevant())) {
      verifyGCNumbersNotMissing(scopes);
    }

    validateOfferDetailsAndPurchaseNumbers(order, scopes);
    Brand orderBrand = order.getBrand();
    setDeliveryLocationIfNotActive(order, order.getBaumuster(), orderBrand.getId());
   /* Optional<DeliveryLocation> tosKey = ofNullable(findByBaumusterAndBrandId(
        BaumusterUtils.first4Digits(order.getBaumuster()), orderBrand.getId()));
    if (tosKey.isEmpty()) {
      throw new EntityNotFoundException(SEND_TO_AFAB_TOS_KEY_NOT_EXIST_ERROR_MSG,
          order.getBaumuster());
    }*/
    if (sendToAFAB) {
      if (BooleanUtils.isTrue(order.getAbhRelevant())) {
        preSendCheck(order);
      }
      log.info("Send to AFAB order with id={}, task type={}", id);

	if (isAmendment(orderBrand) && doesCommissionNumberDiffer(dto, order)) {
        if (!authorityHelper.hasSameBrandId(orderBrand
                .getId(),
            "OR_SOD_READ_CREATE_COMMISSION_NUMBER")) {
          orderRepository.save(order);
          throw new AccessDeniedException(orderBrand.getName());
        }
        if (orderRepository.existsByNumberAndIdNot(dto.getCommissionNumber(), id))
          throw new DuplicateValueException("Commission number already in use for other order, please use a different Commission Number");
        // if true - provided number is stock vehicle number and
        // valid com num should be found/maintained in db table, otherwise error
        var isEnhancedPrebooking = orderBrand.isEnhancedPrebooking();
        order.setNumber(isEnhancedPrebooking
            ? findCommissionNumberByStockVehicleNumber(dto.getCommissionNumber())
            : dto.getCommissionNumber());

        if (isEnhancedPrebooking) {
          order.setStockVehicleNumber(dto.getCommissionNumber());
        }

        order.setNumberLastModifiedDate(LocalDateTime.now());
        orderRepository.save(order);
        storeTaskAndUpdateStatus(order);
      }
      if (isCreation(orderBrand)) {
        storeTaskAndUpdateStatus(order);
      }

    }
    return fromOrder(orderRepository.save(order),
        applicationContextUtil.isExternalApp());
  }
  
	private void setDeliveryLocationIfNotActive(Order order, String baumuster, Long brandId) {
		if (nonNull(order.getDeliveryLocation()) && order.getDeliveryLocation().isActive()) {
			return;
		}
		if (isNull(order.getDeliveryLocation())) {
			throw new EntityNotFoundException(SEND_TO_AFAB_TOS_KEY_NOT_EXIST_ERROR_MSG, baumuster);
		}
		try {
			order.setDeliveryLocation(deliveryLocationService.findByBaumusterAndBrandId(baumuster, brandId));
		} catch (Exception e) {
			throw new EntityNotFoundException(SEND_TO_AFAB_TOS_KEY_NOT_EXIST_ERROR_MSG, baumuster);
		}
	}

	@Override
	public Long updateOrder(long id) {
		 Order order = orderService.findById(id);
		 order.setNumber(EMPTY);
		 return orderRepository.save(order).getId();
	}

    @Override
    public Long updateOrder(long id, SalesOrderDetailsDto dto) {
        Order order = orderService.findById(id);
        if (orderRepository.existsByNumberAndIdNot(dto.getCommissionNumber(), id))
          throw new DuplicateValueException("Commission number already in use for other order, please use a different Commission Number");
        order.setNumber(dto.getCommissionNumber());
        return orderRepository.save(order).getId();
    }

    @Override
    public Long sendToCesar(long id, SalesOrderDetailsDto dto) {
      updateOrder(id, dto);
      Order order = orderService.findById(id);
      var customerInfo = customerInfoRepository.findByBrandId(order.getBrand().getId());
      BrandAdditionalOrderInfo brandFeatures = brandOrderInfoService.getOrderTransmissionSettings(order.getBrand().getId());
      var masterData = masterDataRepository.findByPortfolioIdAndBrandIdAndType(order.getPortfolioId(), order.getBrand().getId(), MasterDataType.SALES_TYPES.getTypeId());
      if(Objects.isNull(masterData))
        throw new EntityNotFoundException("Master Data not found for id: "+order.getPortfolioId());
      validateOrder(order,customerInfo,masterData);
      if(ValidationUtils.checkCommissionNumNotStockVehicle(order)) {
    	  nullifyFieldsForRetrigger(order);
    	}
      if(nonNull(order.getTransferRequestTimestamp())) {
    	  throw new SentToCesarValidationException("Order has already been sent.");
      }
      orderTransmissionServiceImpl.transferAndUpdateOrder(order, brandFeatures,customerInfo);
      return id;
    }

	private void validateOrder(Order order, CustomerInfo customerInfo, MasterData masterData) {
		List<String> missingCustomerFields = ValidationUtils.validateCustomerInfo(new ArrayList<>(), customerInfo);
		if (!missingCustomerFields.isEmpty())
			throw new IncompleteCustomerInfoException(EMPTY, String.join(OmConstants.COMMA, missingCustomerFields));
		List<String> emptyMasterDataFields = ValidationUtils.validateFields(new ArrayList<>(), masterData);
		if (!emptyMasterDataFields.isEmpty()) {
			log.error("Missing some mandatory fields {} for creating cesar request payload. MasterDataId : {} ",
					emptyMasterDataFields, masterData.getId());
			throw new CesarMandatoryFieldException(EMPTY, String.join(OmConstants.COMMA, emptyMasterDataFields));
		}
		List<String> emptyOrderFields = ValidationUtils.validateOrderFields(new ArrayList<>(), order);
		if (!emptyOrderFields.isEmpty()) {
			log.error("Missing some mandatory fields {} for creating cesar request payload. OrderId : {} ",
					emptyOrderFields, order.getId());
			throw new CesarMandatoryFieldException(EMPTY, String.join(OmConstants.COMMA, emptyOrderFields));
		}

	}

	private void nullifyFieldsForRetrigger(Order order) {
		order.setErrorReason(null);
		order.setTransferRequestTimestamp(null);
	}

	@Override
    public List<Long> bulkSendToCesar(List<Long> ids, long brandId) {
      List<Long> successfulIds = new ArrayList<>();
      CustomerInfo customerInfo = customerInfoRepository.findByBrandId(brandId);
      List<String> customerMissingFields = ValidationUtils.validateCustomerInfo(new ArrayList<>(), customerInfo);
      if(!customerMissingFields.isEmpty())
        return successfulIds;
      
      BrandAdditionalOrderInfo brandFeatures = brandOrderInfoService.getOrderTransmissionSettings(brandId);
      List<Order> orders =  orderRepository.findAllByIdInAndActiveAndBrand_Id(ids, ACTIVE, brandId);
      for(Order order: orders) {
    	checkIfNotstockVehicle(order);  
		if(isNull(order.getTransferRequestTimestamp())) {
		    var masterData = masterDataRepository.findByPortfolioIdAndBrandIdAndType(order.getPortfolioId(), order.getBrand().getId(), MasterDataType.SALES_TYPES.getTypeId());
            if(Objects.isNull(masterData))
              throw new EntityNotFoundException("Master Data not found for id: "+order.getPortfolioId());
	        List<String> emptyMasterDataFields = ValidationUtils.validateFields(new ArrayList<>(), masterData);
	        List<String> emptyOrderFields= ValidationUtils.validateOrderFields(new ArrayList<>(), order);
	        logEmptyfields(order,emptyMasterDataFields,emptyOrderFields);
	        if (emptyMasterDataFields.isEmpty() && emptyOrderFields.isEmpty()) {			
				orderTransmissionServiceImpl.transferAndUpdateOrder(order, brandFeatures,customerInfo);
				if(nonNull(order.getTransferRequestTimestamp()))
					successfulIds.add(order.getId());
			}
		} 
      }
      return successfulIds;
    }

private void logEmptyfields(Order order, List<String> emptyMasterDataFields, List<String> emptyOrderFields) {
	if (!emptyMasterDataFields.isEmpty() || !emptyOrderFields.isEmpty()) {
		log.info("Missing some mandatory fields {} {} for order id : {}", emptyMasterDataFields, emptyOrderFields,order.getId());
	}
}

private void checkIfNotstockVehicle(Order order) {
	if (ValidationUtils.checkCommissionNumNotStockVehicle(order)) {
		nullifyFieldsForRetrigger(order);
	}
}

private void preSendCheck(Order order) {
    if (order.getBrand()
             .isBwfps()) {
      List<AbhOrderCreationDto> abhScopes = abhScopeService.getGuAbhScopesByOrderId(order.getId());
      List<ZwangVerbindungPriceDTO> n3CodeRelatedPrice = getN3CodeRelatedPrice(order);
      validate(n3CodeRelatedPrice, abhScopes);

    }
  }

  private static void validate(List<ZwangVerbindungPriceDTO> n3CodeRelatedPrices,
      List<AbhOrderCreationDto> abhScopes) {
    int n3CodeRelatedPriceSize = emptyIfNull(n3CodeRelatedPrices).size();
    int abhScopesSize = emptyIfNull(abhScopes).size();
    if (n3CodeRelatedPriceSize > MAXIMAL_ABH_SCOPE_NUMBER) {
      throw new SendToAfabValidationException("Only three N3 data per order are allowed");
    }
    if (abhScopesSize > MAXIMAL_ABH_SCOPE_NUMBER) {
      throw new SendToAfabValidationException("Only three abh scopes per order are allowed");
    }
    if ((n3CodeRelatedPriceSize + abhScopesSize) > MAXIMAL_ABH_SCOPE_AND_N3_RELATED_PRICE_NUMBER) {
      throw new SendToAfabValidationException(
          "Only 5 in total n3 data and abh scopes per order are allowed");
    }
  }

  private List<ZwangVerbindungPriceDTO> getN3CodeRelatedPrice(Order order) {
    return zwangsVerbindungService
        .getN3CodesRelatedPrices(getN3Codes(order),
            order.getCreatedDate()
                 .toLocalDate(),
            order.getBaumuster());
  }

  private static List<VehicleConfigurationEquipmentDto> getN3Codes(Order order) {
    return order.getOptions()
                .stream()
                .filter(o -> !isRetrofittingLegacyCode(o))
                .toList();
  }

  /*private DeliveryLocation findByBaumusterAndBrandId(String baumuster, Long brandId) {
    return deliveryLocationRepository.findAllByBrandIdAndActiveAndBaumusterStartingWith(brandId,
                                         ACTIVE, baumuster)
                                     .stream()
                                     .findFirst()
                                     .orElseThrow(() -> new EntityNotFoundException(
                                         SEND_TO_AFAB_TOS_KEY_NOT_EXIST_ERROR_MSG, baumuster));
  }*/

  
  private void storeTaskAndUpdateStatus(Order order) {
    orderTransferService.transfer(order);
    order.setStatus(orderStatusService.determineStatus(order));
  }

  private static boolean doesCommissionNumberDiffer(SalesOrderDetailsDto dto, Order order) {
    return order.isOrderMatched() ? true : !StringUtils.equals(dto.getCommissionNumber(), order.getNumber());
  }

  private void validateOfferDetailsAndPurchaseNumbers(Order order, List<AbhScope> scopes) {
    Set<String> codes = getSearchedAbhCodes(order);
    List<ZwangsVerbindungDto> result =
        zwangsVerbindungService.findAllByAbhCodeInValidForOrder(
            codes,
            order.getCreatedDate()
                 .toLocalDate(),
            order.getBaumuster());
    ZwangsVerbindungCreationDto extract = new ZwangsVerbindungListDto(result).extract();
    if (nonNull(extract)
        && nonNull(extract.getOfferDetails())
        && extract.getOfferDetails()
                  .length() > 100) {
      throw new PackageLengthExceedsException(extract.getOfferDetails());
    }
    scopes.forEach(scope -> {
      var abhDetails = zwangsVerbindungService.findAllByAbhId(scope.getAbhId());
      var purchaseNumbers = abhDetails.stream()
                                      .map(ZwangsVerbindung::getPurchaseNumber)
                                      .filter(pn -> !pn.equalsIgnoreCase(NO_PURCHASE_NUMBER))
                                      .filter(pn -> !pn.equalsIgnoreCase(ZNB_BANF_PURCHASE_NUMBER))
                                      .distinct()
                                      .toList();
      if (purchaseNumbers.size() > 1) {
        throw new MultiplePurchaseNumbersForABHException(scope.getAbhId());
      }
    });
  }

  private static Set<String> getSearchedAbhCodes(Order order) {
    return order.getOptions()
                .stream()
                .filter(code -> ABH_LEGACY_CODE_TYPE.equalsIgnoreCase(code.getLegacyCodeType()))
                .filter(code -> !BWFPS_COLOUR_CODE_TYPE.equals(code.getCodeType()))
                .map(VehicleConfigurationEquipmentDto::getCode)
                .collect(Collectors.toSet());
  }

  private String findCommissionNumberByStockVehicleNumber(String stockVehicleNumber) {
    // remove all except for digits, dashes
    var number = stockVehicleNumber.strip()
                                   .replaceAll("[^\\d-]", BLANK);
    var regexPattern = Pattern.compile(STOCK_VEHICLE_NUMBER_PATTERN);
    if (regexPattern.matcher(number)
                    .matches()) {
      var justNumbers = number.replaceAll("[^\\d]", BLANK);
      if (justNumbers.length() == 9) {
        var formattedNumber = justNumbers.charAt(0) + "-" +
                              justNumbers.substring(1, 4) +
                              justNumbers.substring(4);
        return stockVehicleCommissionNumberRepository.findByStockVehicleNumberAndActive(
                                                         formattedNumber, ACTIVE)
                                                     .map(
                                                         StockVehicleCommissionNumber::getCommissionNumber)
                                                     .orElseThrow(
                                                         StockVehicleNumberNotFoundException::new);
      }
    }
    throw new StockVehicleNumberNotFoundException();
  }

  @Override
  public void updateStatus(long brandId, IdSetRequest<Long> request) {
    var orders = isEmpty(request.getIds()) ?
        orderRepository.findAllByActiveAndBrand_Id(ACTIVE, brandId) :
        orderRepository.findAllById(request.getIds());
    for (var order : orders) {
      var previousState = order.getStatus()
                               .getState();
      log.info("Status state: {}", previousState);
      if (previousState == StatusState.CONFIG_CHANGED) {
        order.setApprovedConfig(order.getVehicleConfiguration());
        order.setAddedOptions(null);
        order.setRemovedOptions(null);
      } else if (previousState == StatusState.DELIVERY_DATE_CHANGED) {
        order.setOldDeliveryDateQuota(null);
      }
      order.setStatus(orderStatusService.determineStatus((order)));
    }
    orderRepository.saveAll(orders);
  }

  @Override
  public void send(Long id) {
    orderRepository
        .findById(id)
        .ifPresent(
            o -> {
              o.setStatus(orderStatusService.determineStatus(o));
              var savedOrder = orderRepository.save(o);
              orderTransferService.transfer(savedOrder);
            });
  }

  private boolean isAmendment(Brand brand) {
    return brand.isPrebooking() || brand.isEnhancedPrebooking();
  }

  private boolean isCreation(Brand brand) {
    return !brand.isPrebooking() && !brand.isEnhancedPrebooking();
  }
  
  @Override
	public byte[] exportGeneral(long brandId, List<Long> ids, FileType fileType, String sheetName) throws IOException{
	  try {
		log.info("Entering the export of Orders");
		var isExternal = applicationContextUtil.isExternalApp();
		var brand = brandService.findById(brandId);
		var isOrgUK = brand.isOrganizationLevelUk();
		var isBwfpsOrder = BWFPS.equalsIgnoreCase(brand.getName());
		var headers = exportHeaderMappingRepository
				.findByExportType(isExternal 
						? isOrgUK ? OM_UK_EXTERNAL_DATA_EXPORT : OM_HQ_EXTERNAL_DATA_EXPORT
						: isOrgUK ? SOD_UK_INTERNAL_DATA_EXPORT : SOD_HQ_INTERNAL_DATA_EXPORT)
				.getHeaderList();

		return fileType.name().equals(CSV.name())
				? csvFileGeneration(isExternal, isOrgUK, isBwfpsOrder, ids, headers, fileType, brandId, sheetName)
				: excelFileGeneration(isExternal, isOrgUK, isBwfpsOrder, ids, headers, fileType, brandId, sheetName);
	  } catch (IOException e) {
		      log.error("Failed to export "+fileType.name()+" file", e);
		      throw new RuntimeException("Failed to export "+fileType.name()+" file");
		}
	}

	private byte[] excelFileGeneration(boolean isExternal, boolean isOrgUK, boolean isBwfpsOrder, List<Long> ids,
			List<String> headers, FileType fileType, long brandId, String sheetName) throws IOException {
		try {
			log.info("Entered Order XLSX file genertion");
			if (isEmpty(ids)) {
				log.info("XLSX Export of All Items Started");
				int offset = 0;
				int batchSize = 500;
				log.info("XLSX file creation started");
				log.info("XLSX temp file creation started");
				String tempDirPath = "/tmp/poi-temp";
				System.setProperty("poi.temp.dir", tempDirPath);
				File tempDir = new File(tempDirPath);
				if (!tempDir.exists()) {
					boolean created = tempDir.mkdirs();
					if (created) {
						log.info("Temp directory created: " + tempDirPath);
					} else {
						log.error("Failed to create temp directory: " + tempDirPath);

					}
				}
				System.setProperty("org.apache.poi.ss.ignoreMissingFontSystem", "true");
				SXSSFWorkbook workbook = new SXSSFWorkbook(100);
				var textCellStyle = excelExportService.createTextCellStyle(workbook);
				log.info("XLSX file workbook is created");
				var sheet = excelExportService.createExcelWithHeaders(sheetName, headers, workbook);
				log.info("XLSX file sheet is created");
				log.info("Excel sheet is created");
				while (true) {
					log.info("Batchwise data fetch inprogress");
					var orderBatch = orderRepository.findAllByActiveAndBrandId(brandId, isExternal, offset, batchSize);
					log.info("order batch size " + orderBatch.size());
					if (orderBatch.isEmpty()) {
						break;
					}
					var xlsxOrders = getExcelConent(orderBatch, isExternal, isOrgUK, isBwfpsOrder, fileType);
					log.info("XLSX batch contenthodlder data size " + xlsxOrders.size());
					excelExportService.writeDataToExcel(textCellStyle,workbook, sheet, sheetName, xlsxOrders, batchSize);
					offset += batchSize;
				}
				return excelExportService.generateExcelByteArray(workbook);
			} else {
				log.info("XLSX Export of Selected Ids Started");
				var orderBatch = orderRepository.findAllByActiveAndBrandIdAndIdsIn(ids, brandId);
				log.info(" selected orders size " + orderBatch.size());
				var xlsxOrders = getExcelConent(orderBatch, isExternal, isOrgUK, isBwfpsOrder, fileType);
				log.info("XLSX contenthodlder data size " + xlsxOrders.size());
				log.info("XLSX file creation started for selected ids");
				return excelExportService.export(headers, xlsxOrders, sheetName);
			}
		} catch (RuntimeException e) {
			log.error("XLSX file generation failed " + e.getMessage());
			return null;
		}
	}

	private byte[] csvFileGeneration(boolean isExternal, boolean isOrgUK, boolean isBwfpsOrder, List<Long> ids,
			List<String> headers, FileType fileType, long brandId, String sheetName) {
		try {
			log.info("Entered Order CSV file genertion");
			if (isEmpty(ids)) {
				log.info("CSV Export of All Items Started");
				int offset = 0;
				int batchSize = 500;
				List<BaseContentHolder> ordersFinalList = new ArrayList<>();
				while (true) {
					log.info("Batchwise data fetch inprogress");
					var orderBatch = orderRepository.findAllByActiveAndBrandId(brandId, isExternal, offset, batchSize);
					log.info("csv order batch size " + orderBatch.size());
					if (orderBatch.isEmpty()) {
						break;
					}
					var csvOrders = getCsvConent(orderBatch, isExternal, isOrgUK, isBwfpsOrder, fileType);
					log.info("CSV batch contenthodlder data size " + csvOrders.size());
					ordersFinalList.addAll(csvOrders);
					offset += batchSize;
				}
				log.info("Export CSV total batch data size " + ordersFinalList.size());
				return csvExportService.export(headers, ordersFinalList);
			} else {
				log.info("CSV Export of Selected Items Started");
				var orderBatch = orderRepository.findAllByActiveAndBrandIdAndIdsIn(ids, brandId);
				var csvOrders = getCsvConent(orderBatch, isExternal, isOrgUK, isBwfpsOrder, fileType);
				log.info("Export CSV data size " + csvOrders.size());
				return csvExportService.export(headers, csvOrders);
			}
		} catch (RuntimeException e) {
			log.error("XLSX file generation failed " + e.getMessage());
			return null;
		}
	}

	private List<? extends BaseContentHolder> getCsvConent(List<OrderExportDto> orders, boolean isExternal,
			boolean isOrgUK, boolean isBwfpsOrder, FileType fileType) {
		return orders.stream()
				.map(order -> isExternal
						? ExternalOrderCsvContentHolder.fromOrder(order,
								isBwfpsOrder ? getAbhNameByOrderId(order.getId()) : Collections.emptyList(),
								fileType.name(), isOrgUK, isBwfpsOrder)
						: InternalOrderCsvContentHolder.fromOrder(order,
								isBwfpsOrder ? getAbhNameByOrderId(order.getId()) : Collections.emptyList(),
								fileType.name(), isOrgUK, isBwfpsOrder))

				.toList();
	}

	private List<? extends BaseContentHolder> getExcelConent(List<OrderExportDto> orders, boolean isExternal,
			boolean isOrgUK, boolean isBwfpsOrder, FileType fileType) {
		return orders.stream()
				.map(order -> isExternal
						? ExternalOrderExcelContentHolder.fromOrder(order,
								isBwfpsOrder ? getAbhNameByOrderId(order.getId()) : Collections.emptyList(),
								fileType.name(), isOrgUK, isBwfpsOrder)
						: InternalOrderExcelContentHolder.fromOrder(order,
								isBwfpsOrder ? getAbhNameByOrderId(order.getId()) : Collections.emptyList(),
								fileType.name(), isOrgUK, isBwfpsOrder))
				.toList();
	}

  @Override
  public byte[] exportLeasingList(long brandId, IdSetRequest<Long> request) {
    var orders = isEmpty(request.getIds()) ?
        orderRepository.findAllByActiveAndBrand_Id(ACTIVE, brandId) :
        orderRepository.findAllByIdInAndActiveAndBrand_Id(request.getIds(), ACTIVE, brandId);

    var csvOrders = orders.stream()
                          .map(order ->
                              LeasingFaktorIntOrderCsvContentHolder.fromOrder(order,
                                  ofNullable(order.getPortfolioId())
                                      .flatMap(
                                          portfolioId -> masterDataRepository.findTopByPortfolioIdAndActiveAndBrand_Id(
                                              portfolioId, ACTIVE, brandId)))
                          )
                          .toList();
    return excelExportService.export(XLSX_INTERNAL_LEASING_FAKTOR_HEADERS, csvOrders,
        "Leasingfaktor");
  }

  private List<AbhScope> getAbhNameByOrderId(Long id) {
    return abhScopeRepository.findByOrderId(id);
  }

  @Override
  public List<String> generateGeneralFileName(long brandId, List<Long> ids, FileType fileType) {
    var fileNameBuilder = new StringBuilder();
    var list = new ArrayList<String>();

    fileNameBuilder
        .append(ZonedDateTime.now(ZoneId.of(BERLIN_TIME_ZONE))
                             .format(DateTimeFormatter.ofPattern(CSV_FILE_NAME_TIMESTAMP)))
        .append("_");

    if (isEmpty(ids)) {
      fileNameBuilder.append("Overview_Current_Orders");
    } else if (ids.size() == 1) {
      var orderId = ids.get(0);
      fileNameBuilder
          .append("Order_")
          .append(orderRepository.findById(orderId)
                                 .map(Order::getExternalReferenceNumber)
                                 .orElseThrow(() -> new EntityNotFoundException(orderId)));
    } else {
      fileNameBuilder.append("Selected_Current_Orders");
    }

    list.add(fileNameBuilder.toString());
    list.add(
        CSV == fileType ?
            format(ATTACHMENT_GENERAL_FILENAME + fileType.getExtension(), fileNameBuilder) :
            XLSX == fileType ?
                format(ATTACHMENT_GENERAL_FILENAME + fileType.getExtension(), fileNameBuilder) :
                EMPTY);

    return list;
  }

  @Override
  public String generateBwfpsPDFFileName(Long id) {
    var commissionNumber = orderRepository.findById(id)
                                          .map(Order::getNumber)
                                          .orElseThrow(EntityNotFoundException::new);
    ZonedDateTime temporal = Instant.now(Clock.systemUTC())
                                    .atZone(ZoneId.of(BERLIN_TIMEZONE));
    String date = DateTimeFormatter.ofPattern(YYYYMMDD_HHMM)
                                   .format(temporal);
    return ATTACHMENT_MBAG_BESTELLUNG_FILENAME.formatted(date,
        Optional.of(commissionNumber)
                .filter(StringUtils::isNotBlank)
                .orElse(BLANK)) + PDF.getExtension();
  }

  @Override
  @Transactional
  public void toggleVisibility(List<Long> ids, boolean visible, long brandId) {
      if (isEmpty(ids)) orderRepository.updateAllByActiveAndBrand_IdAndVisibleNot(ACTIVE, brandId, visible);
      else orderRepository.updateAllByActiveAndVisibleNotAndIdIn(ACTIVE, visible, ids);
  }

  @Override
  public List<Long> ids(long brandId, String query) {
    return orderRepository.fetchIdsByBrandIdAndQuery(brandId, query, ACTIVE);
  }

 
  @Override
  public byte[] exportCarList(long brandId, LocalDate dateFrom, LocalDate dateTo,
      FileType fileType) {
    log.info(
        "Entering SalesOrderServiceImpl :: exportCsvCarList() with brand id: {} date from: {} date to: {} fileType:{}",
        brandId, dateFrom, dateTo, fileType);
    var orders = orderRepository.findByCreatedDateRange(brandId, dateFrom, dateTo);
    var csvOrders = orders.stream()
                          .map(InternalOrderCarListCsvContentHolder::fromOrder)
                          .toList();

    return CSV == fileType ?
        csvExportService.export(INTERNAL_ORDER_CARLIST_HEADERS, csvOrders) :
        XLSX == fileType ?
            excelExportService.export(INTERNAL_ORDER_CARLIST_HEADERS, csvOrders, getSheetName())
            : null;
  }

  private String getSheetName() {
    return format(OmConstants.ATTACHMENT_CARLIST_XLSX_SHEETNAME,
        DateTimeFormatter.ofPattern(OmConstants.CSV_FILE_NAME_TIMESTAMP)
                         .format(Instant.now()
                                        .atZone(ZoneId.of(BERLIN_TIMEZONE))));
  }

  private String getSalesKpiSheetName(String range) {
    return format(range.equals(TimeRange.COMPLETE.getTimeRange()) ? COMPLETE_SALES_KPI_SHEETNAME : MONTHLY_SALES_KPI_SHEETNAME,
            DateTimeFormatter.ofPattern(SALES_KPI_FILE_NAME_TIMESTAMP)
                    .format(Instant.now().atZone(ZoneId.of(BERLIN_TIMEZONE))));
  }

  @Override
  public byte[] exportBwfpsPDF(Long id) {
    var order = orderRepository.findById(id)
                               .orElseThrow(() -> new EntityNotFoundException(id));
    var options = order.getOptions();
    var orderDate = ofNullable(order.getCreatedDate())
        .map(ZonedDateTime::toLocalDate)
        .map(ldt -> ldt.format(DateTimeFormatter.ofPattern(DD_MM_YYYY)))
        .orElse(BLANK);

    var masterData = MasterData.builder()
            .baumuster(order.getBaumuster())
            .salesReferenceName(order.getSalesReferenceName())
            .discountEquipment(order.getDiscountEquipment())
            .discountBaseVehicle(order.getDiscountBaseVehicle())
            .build();
//     var masterData = masterDataRepository.findByPortfolioIdAndDate(
//                                              order.getPortfolioId(),
//                                              order.getCreatedDate()
//                                                   .toLocalDate(),
//                                              brandId,
//                                              ACTIVE)
//                                          .orElseThrow(EntityNotFoundException::new);

    var lackierungList = options.stream()
                                .filter(item -> nonNull(item.getCodeType()))
                                .filter(item -> item.getCodeType()
                                                    .equals(COLOUR_CODE_TYPE))
                                .sorted(VehicleConfigurationEquipmentDto::compareTo)
                                .toList();

    var fahrzeugausstattungList = options.stream()
                                         .filter(
                                             item -> nonNull(item.getCodeType())
                                                     && Objects.isNull(item.getLegacyCodeType()))
                                         .filter(item -> !item.getCodeType()
                                                              .equals(COLOUR_CODE_TYPE))
                                         .sorted(VehicleConfigurationEquipmentDto::compareTo)
                                         .toList();

    var weitereSachverhalteList = options.stream()
                                         .filter(item -> nonNull(item.getLegacyCodeType()))
                                         .filter(item -> item.getLegacyCodeType()
                                                             .equals(ABH_LEGACY_CODE_TYPE)
                                                         || item.getLegacyCodeType()
                                                                .equals(HILFSCODE_LEGACY_CODE_TYPE))
                                         .sorted(VehicleConfigurationEquipmentDto::compareTo)
                                         .toList();

    var ausstattungList = options.stream()
                                 .map(VehicleConfigurationEquipmentDto::getCode)
                                 .sorted()
                                 .collect(Collectors.joining("; ")) + ";";

    var ruckrustungsList = options.stream()
                                  .filter(item -> nonNull(item.getLegacyCodeType()))
                                  .filter(e -> e.getLegacyCodeType()
                                                .equals(RUCKRUSTUNG_LEGACY_CODE_TYPE)
                                               && !e.getCode()
                                                    .equals(RETURN_COSTS_OPTION_CODE))
                                  .sorted(VehicleConfigurationEquipmentDto::compareTo)
                                  .collect(Collectors.toList());

    var ruckfuhrungCosts = options.stream()
                                  .filter(e -> e.getCode()
                                                .equals(RETURN_COSTS_OPTION_CODE))
                                  .findFirst()
                                  .map(
                                      option -> SalesOrderUtils.getFormattedPrice(
                                          option.getPriceInformation()
                                                .getNetPrice()))
                                  .orElse(null);

    var salesContact = contactRepository.findByEmailRecipientForContainingPDFAndActive(ACTIVE)
                                        .stream()
                                        .findFirst()
                                        .orElseThrow(() -> new EntityNotFoundException("contact"));

    var gesamtPreisBrutto = BLANK;
    var gesamtPreisNetto = BLANK;
    var gesamtPreisInklUSt = BLANK;
    var rebatablePrices = BLANK;
    var abschlag = BLANK;
    var uberfuhrungskosten = BLANK;
    var basePrice = BLANK;

    if (nonNull(order.getBaseVehiclePrice())) {
      var baseVehiclePriceDouble = order.getBaseVehiclePrice()
                                        .doubleValue();

      var uberfuhrungskostenDouble = options.stream()
                                            .filter(e -> ofNullable(
                                                e.getLegacyCodeType())
                                                .map(
                                                    legacyCodeType -> legacyCodeType.equals(
                                                        LEGACY_CODE_TYPE_NINE))
                                                .orElse(false))
                                            .map(o -> o.getPriceInformation()
                                                       .getNetPrice())
                                            .mapToDouble(Double::doubleValue)
                                            .sum();

      List<VehicleConfigurationEquipmentDto> gesamtpreisBruttoList = new ArrayList<>();
      gesamtpreisBruttoList.addAll(lackierungList);
      gesamtpreisBruttoList.addAll(fahrzeugausstattungList);
      gesamtpreisBruttoList.addAll(weitereSachverhalteList);

      var gesamtPreisBruttoDouble = Double.sum(baseVehiclePriceDouble,
          gesamtpreisBruttoList.stream()
                               .map(o -> o.getPriceInformation()
                                          .getNetPrice())
                               .mapToDouble(Double::doubleValue)
                               .sum());

      var rebatableEquipmentPrices = options.stream()
                                            .filter(VehicleConfigurationEquipmentDto::getRebatable)
                                            .mapToDouble(o -> o.getPriceInformation()
                                                               .getNetPrice())
                                            .sum();

      var abschlagDouble = Double.sum(
          (Optional.ofNullable(masterData.getDiscountBaseVehicle()).orElse(ZERO) / 100.00) * baseVehiclePriceDouble,
          (Optional.ofNullable(masterData.getDiscountEquipment()).orElse(ZERO)  / 100.00) * rebatableEquipmentPrices
      );

      var gesamtpreisNettoDouble = gesamtPreisBruttoDouble - abschlagDouble;
      var gesamtpreisInklUstDouble = (gesamtpreisNettoDouble + uberfuhrungskostenDouble) * 1.19;

      gesamtPreisBrutto = SalesOrderUtils.getFormattedPrice(gesamtPreisBruttoDouble);
      gesamtPreisNetto = SalesOrderUtils.getFormattedPrice(gesamtpreisNettoDouble);
      gesamtPreisInklUSt = SalesOrderUtils.getFormattedPrice(gesamtpreisInklUstDouble);
      rebatablePrices = SalesOrderUtils.getFormattedPrice(
          rebatableEquipmentPrices + baseVehiclePriceDouble);
      abschlag = SalesOrderUtils.getFormattedPrice(abschlagDouble);
      uberfuhrungskosten = SalesOrderUtils.getFormattedPrice(uberfuhrungskostenDouble);
      basePrice = SalesOrderUtils.getFormattedPrice(baseVehiclePriceDouble);
    }

    var data = BwfpsSalesOrderPdfContentHolder.builder()
                                              .mercedesImage(MERCEDES_LOGO_IMAGE)
                                              .order(order)
                                              .orderDate(orderDate)
                                              .masterData(masterData)
                                              .lackierung(lackierungList)
                                              .fahrzeugausstattung(fahrzeugausstattungList)
                                              .weitereSachverhalte(weitereSachverhalteList)
                                              .ruckfuhrungskosten(ruckfuhrungCosts)
                                              .ausstattung(ausstattungList)
                                              .ruckrustung(ruckrustungsList)
                                              .salesContactMbag(salesContact)
                                              .clientContact(BWFPS_CLIENT_CONTACT)
                                              .gesamtPreisBrutto(gesamtPreisBrutto)
                                              .gesamtPreisNetto(gesamtPreisNetto)
                                              .gesamtPreisInklUSt(gesamtPreisInklUSt)
                                              .rebatablePrices(rebatablePrices)
                                              .abschlag(abschlag)
                                              .uberfuhrungskosten(uberfuhrungskosten)
                                              .basePrice(basePrice)
                                              .build();

    return pdfExportService.export(ATTACHMENT_PDF_TEMPLATE_PATH, data);
  }

  @Override
  public List<AbhScopeDto> editAbhScopes(List<AbhScopeDto> dtos) {
    Long orderID = null;
    if (!dtos.isEmpty()) {
      orderID = dtos.get(0)
                    .getOrderId();
    }

    var abhScopeIds = new ArrayList<Long>();
    dtos.forEach(dto -> {
      var status = abhScopeService.update(dto);
      if (!status && dto.getId() != null) {
        abhScopeIds.add(dto.getId());
      }
    });
    if (!abhScopeIds.isEmpty()) {
      throw new ABHInvalidApprovalNumberException(abhScopeIds);
    }
    var order = orderRepository.findById(orderID);
    List<AbhScope> scopes = abhScopeService.getScopesByID(orderID);
    order.ifPresent(o -> {
      var previousState = o.getStatus()
                           .getState();
      if (Objects.nonNull(previousState) && previousState.equals(StatusState.GC_PENDING)) {
        if (scopes.stream()
                  .filter(scope -> scope.getAbhType()
                                        .equals(AbhType.GU))
                  .map(AbhScope::getInquiry)
                  .noneMatch(Objects::isNull)) {
          o.setStatus(orderStatusService.findStatusByState(StatusState.NEW_ORDER_REQUEST_RECEIVED));
        }
        orderRepository.save(o);
      }
    });
    return dtos;
  }

  @Override
  public void notifySalesKpiMonthlyReport() {
    try {
      log.info("Monthly report content generation started");
      var salesOrderMonthlyReportContent = orderRepository.getSalesOrderMonthlyReport();
      var totalCount = 0L;
      for(var row: salesOrderMonthlyReportContent) {
        totalCount += row.getCount();
      }
      salesOrderMonthlyReportContent.add(SalesOrderKpiMonthlyContentHolder.builder()
                      .count(totalCount)
              .build());
      var csvHeaders = new ArrayList<>(SALES_KPI_MONTHLY_REPORT_HEADERS);
      csvHeaders.add(2, getPreviousMonthYearMonthString());
      var attachment = createAttachment(csvHeaders, salesOrderMonthlyReportContent);
      log.info("Sending mail notification started");
      notificationService.sendNotification(SalesKpiMonthlyReportNotificationEvent.builder()
                                                                                 .attachments(
                                                                                     attachment)
                                                                                 .build());
      log.info("Sales KPI monthly report generation and send mail notification completed");
    } catch (RuntimeException e) {
      log.error("Sales KPI monthly report exception {}", e.getMessage());
      LogUtil.clearTags();
    }
  }

  private List<Attachment> createAttachment(List<String> csvHeaders,
      List<SalesOrderKpiMonthlyContentHolder> salesOrderMonthlyReportContent) {
    var attachmentName = format(SALES_KPI_MONTHLY_REPORT_FILENAME + XLSX.getExtension(),
        DateTimeFormatter.ofPattern(SALES_KPI_FILE_NAME_TIMESTAMP)
                         .format(Instant.now()
                                        .atZone(ZoneId.of(BERLIN_TIMEZONE))));
    return List.of(Attachment.builder()
                             .name(attachmentName)
                             .content(excelExportService.export(csvHeaders,
                                 salesOrderMonthlyReportContent, getSalesKpiSheetName(TimeRange.MONTHLY.getTimeRange())))
                             .build());
  }

  private String getPreviousMonthYearMonthString() {
    LocalDate previousMonth = LocalDate.now()
                                       .minusMonths(1);
    return previousMonth.format(DateTimeFormatter.ofPattern("MMM-yyyy"));
  }

  public List<String> getFilterOptions(long brandId, String columnName, boolean current) {
    return orderRepository.getDistinctValuesByColumnNameAndActiveAndBrand_Id(columnName, current,
        brandId);
  }

  private void verifyGCNumbersNotMissing(List<AbhScope> scopes) {
    Optional.ofNullable(scopes)
            .filter(CollectionUtils::isNotEmpty)
            .ifPresentOrElse(
                scopeList -> scopeList.stream()
                                      .filter(scope -> scope.getAbhType()
                                                            .equals(AbhType.GU)
                                                       && StringUtils.isEmpty(
                                          scope.getGcApprovalNumber()))
                                      .findFirst()
                                      .ifPresent(scope -> {
                                        throw new RegularBadRequestException(
                                            "Please provide GC approval number");
                                      }),
                () -> {
                  throw new RegularBadRequestException("Please provide GC approval number");
                }
            );
  }

  @Override
  public void sodNotificationJob() {
    var ordersList = orderRepository.fetchAllActiveOrders();
    log.info("Total orders: {}", ordersList.size());
    HashMap<Long, SODCount> map = new HashMap<>();
    ordersList.forEach(
            order -> {
              var brandId = order.getBrand()
                      .getId();
              var value = map.getOrDefault(brandId, new SODCount());
              var state = order.getStatus().getState();
              value.process(state);
              map.put(brandId, value);
            }
    );

    map.forEach(
            (brandId, sodCount) -> {
              log.info("Current state for the brandId: {} is: {}", brandId, sodCount);
              populateNotifications(6L, brandId, sodCount.getNewOrderRequestReceived());
              populateNotifications(7L, brandId, sodCount.getInvalidOrder());
              populateNotifications(8L, brandId, sodCount.getVehicleNotBuildable());
              populateNotifications(9L, brandId, sodCount.getOrderTransmissionFailed());
              populateNotifications(10L, brandId, sodCount.getConfigChanged());
              populateNotifications(11L, brandId, sodCount.getDeliveryDateChanged());
              populateNotifications(15L, brandId, sodCount.getNewDealRequired());
              populateNotifications(16L, brandId, sodCount.getGcPending());
              populateNotifications(17L, brandId, sodCount.getValidationFailed());
              populateNotifications(18L, brandId, sodCount.getWorkBox());
              populateNotifications(19L, brandId, sodCount.getFactoryOrderNotConfirmed());
              populateNotifications(20L, brandId, sodCount.getAmmendmentDeclined());
            }
    );
  }

  void populateNotifications(Long typeId, Long brandId, Integer count) {
    userNotificationService.saveNotification(
            typeId, brandId, "SOD Cron Job", String.valueOf(count), 2
    );
  }
}
