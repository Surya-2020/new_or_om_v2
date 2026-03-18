package com.mercedesbenz.om.common.service.impl;

import static com.mercedesbenz.om.common.enumeration.FileType.CSV;
import static com.mercedesbenz.om.common.enumeration.FileType.XLSX;
import static com.mercedesbenz.om.common.enumeration.MasterDataType.SALES_TYPES;
import static com.mercedesbenz.om.common.util.CommissionNumberGenerationUtil.assignCommissionNumbersSixt;
import static com.mercedesbenz.om.common.util.MarketUtils.getMarket;
import static com.mercedesbenz.om.common.util.OmConstants.*;
import static com.mercedesbenz.om.common.util.OrderCreationUtils.calculateAdditionalOptionPrice;
import static com.mercedesbenz.om.common.util.OrderCreationUtils.calculateContractPrice;
import static com.mercedesbenz.om.common.util.OrderCreationUtils.selectableToOrderOptions;
import static com.mercedesbenz.om.common.util.YearUtils.firstDayOfYear;
import static com.mercedesbenz.om.common.util.YearUtils.lastDayOfYear;
import static java.lang.String.format;
import static java.math.BigDecimal.valueOf;
import static java.time.Instant.now;
import static java.time.format.DateTimeFormatter.ofPattern;
import static java.util.Objects.nonNull;
import static java.util.Optional.ofNullable;
import static java.util.Objects.isNull;
import static org.apache.commons.collections4.CollectionUtils.isNotEmpty;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoField;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import com.github.fge.jsonpatch.JsonPatch;
import com.mercedesbenz.om.common.entity.*;
import com.mercedesbenz.om.common.entity.enumerated.OrganizationLevel;
import com.mercedesbenz.om.common.exception.*;
import com.mercedesbenz.om.common.repository.VanDCDataRepository;
import com.mercedesbenz.om.common.security.helper.AuthorityHelper;
import com.mercedesbenz.om.common.service.*;
import com.mercedesbenz.om.common.util.*;
import org.apache.commons.collections4.ListUtils;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.SessionFactory;
import org.hibernate.StatelessSession;
import org.hibernate.Transaction;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mercedesbenz.om.common.dto.bbc.ContractPartyDto;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfiguration;
import com.mercedesbenz.om.common.dto.ccsconfiguration.PriceInformationDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.SelectableOptionCodeDto;
import com.mercedesbenz.om.common.entity.enumerated.DeliveryPlanStatus;
import com.mercedesbenz.om.common.entity.enumerated.DeliveryPlanType;
import com.mercedesbenz.om.common.entity.enumerated.StatusState;
import com.mercedesbenz.om.common.entity.json.MonthlyPlannedVolume;
import com.mercedesbenz.om.common.entity.json.VehicleContracts;
import com.mercedesbenz.om.common.entity.json.VehicleRequest;
import com.mercedesbenz.om.common.enumeration.FileType;
import com.mercedesbenz.om.common.export.model.DeliveryPlanCsvContentHolder;
import com.mercedesbenz.om.common.export.model.DeliveryPlanExcelContentHolder;
import com.mercedesbenz.om.common.export.service.csv.CsvExportService;
import com.mercedesbenz.om.common.export.service.excel.ExcelExportService;
import com.mercedesbenz.om.common.repository.CustomerInfoRepository;
import com.mercedesbenz.om.common.repository.DeliveryPlanRepository;
import com.mercedesbenz.om.common.repository.ExportHeaderMappingRepository;
import com.mercedesbenz.om.common.repository.OrderRepository;
import com.mercedesbenz.om.common.repository.TransportationCostRepository;

import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@AllArgsConstructor
public class DeliveryPlanServiceImpl implements DeliveryPlanService {

  private final MasterDataService masterDataService;
  private final OrderServiceImpl orderService;
  private final CsvExportService csvExportService;
  private final DeliveryPlanRepository repository;
  private final ApplicationContextUtil applicationContextUtil;
  private final ObjectMapper mapper;
  private final OrderStatusService orderStatusService;
  private final OrderOriginatorService orderOriginatorService;
  private final BrandService brandService;
  private final GsonCloneFactory gsonCloneFactory;
  private final CcsService ccsService;
  private final ExcelExportService excelExportService;
  private final ExportHeaderMappingRepository exportHeaderMappingRepository;
  private final UserNotificationService userNotificationService;
  private final AutomatedOrderTransmissionService automatedOrderTransmissionService;
  private final SessionFactory sessionFactory;
  private final AuthorityHelper authorityHelper;
  private final VanDCDataRepository vanDCDataRepository;
  private final TransportationCostRepository transportationCostRepository;
  private final NstMappingService nstMappingService;
  private final BrandOrderInfoService brandOrderInfoService;
  private final CustomerInfoRepository customerInfoRepository;
  private final OrderRepository orderRepository;
  
  private static final List<StatusState> orderStates = Arrays.asList(
          StatusState.NEW_ORDER_REQUEST_RECEIVED,
          StatusState.ORDER_MATCHING_FAILED,
          StatusState.NST_MATCHING_FAILED
  );



  @Override
  @Transactional
  public DeliveryPlan internalSearch(long brandId, int year, String language) {
    var masterData = masterDataService.findAllByBrandIdAndTypeAndActiveAndYear(brandId,
        SALES_TYPES, ACTIVE, firstDayOfYear(year), lastDayOfYear(year));

    var deliveryPlan = repository.findLatestVersionByYearAndBrandId(year, brandId)
                                 .orElseGet(() -> create(year, masterData));

    var current = deliveryPlan.getVehicleRequest()
                              .stream()
                              .map(VehicleRequest::getMasterDataId)
                              .collect(Collectors.toSet());

    var notExisting = masterData.stream()
                                .filter(md -> !current.contains(md.getId()))
                                .toList();

    var archived = current.stream()
                          .filter(id -> this.isArchived(id, masterData))
                          .toList();

    return update(language, deliveryPlan, notExisting, archived);
  }

  @Override
  public DeliveryPlan externalSearch(long brandId, int year, String language) {
    var deliveryPlan = repository.findLatestVersionByYearAndBrandId(year, brandId)
                                 .orElseThrow(EntityNotFoundException::new);
    return update(language, deliveryPlan, Collections.emptyList(), Collections.emptyList());
  }

  @Override
  public DeliveryPlan save(long id, DeliveryPlanStatus status, List<VehicleRequest> request) {
    var found = findById(id);
    LogUtil.initializeTags(
        String.valueOf(id),
        StringUtils.EMPTY,
        found.getBrand()
             .getId(),
        PROCESS_DELIVERY_PLAN,
        SUBPROCESS_UPDATE,
        TYPE_DELIVERY_PLAN
    );
    validate(request, found);
    var clone = gsonCloneFactory.deepClone(found, DeliveryPlan.class);
    var response = repository.save(clone.update(status, request));
    if(response.getStatus() == DeliveryPlanStatus.SENT) {
      userNotificationService.saveNotification(
              14L, found.getBrand().getId(),
              "DP Send Delivery Plan", String.valueOf(true), 1
      );
    } else if(response.getStatus() == DeliveryPlanStatus.APPROVED){
     validateDeliveryPlan(request, response);
      userNotificationService.saveNotification(
              12L, found.getBrand().getId(),
              "DP Approve", String.valueOf(true), 1
      );
    }
    LogUtil.logEnd();
    return response;
  }

  private void validate(List<VehicleRequest> vehicleRequest, DeliveryPlan found) {
    if (vehicleRequest.stream()
                      .anyMatch(vr -> vr.getAnnualPlannedVolumes() < 0)) {
      throw new MissingRequiredArgumentException(
          "Vehicle request annual planned volumes shouldn`t be negative");
    }

    if (vehicleRequest.stream()
                      .anyMatch(vr -> vr.getHoldingPeriod() < 0)) {
      throw new MissingRequiredArgumentException(
          "Vehicle request holding periods shouldn`t be negative");
    }

    if (vehicleRequest.stream()
                      .anyMatch(
                          vr -> vr.sumOfMonthlyPlannedVolumes() > vr.getAnnualPlannedVolumes())) {
      throw new MissingRequiredArgumentException("""
          Error: The combined entered monthly planned volumes exceed the annual planned volumes.
          Please correct either annual or monthly planned volumes""");
    }
    if (found.getStatus() == DeliveryPlanStatus.APPROVED) {
      vehicleRequest.forEach(vr -> {
            found.getVehicleRequest()
                 .forEach(fvr -> {
                   if (vr.getMasterDataId() == fvr.getMasterDataId()) {
                     vr.getMonthlyPlannedVolumes()
                       .forEach(mpv -> fvr.getMonthlyPlannedVolumes()
                                          .forEach(fmpv -> {
                                            if (mpv.getMonth() == fmpv.getMonth()
                                                && mpv.getVolume() < fmpv.getVolume()) {
                                              log.error(
                                                  "Vehicle Request cannot be decreased. Found: MD:{}, {}, {} Received: MD:{}, {}, {}",
                                                  vr.getMasterDataId(), mpv.getMonth()
                                                                           .toString(),
                                                  mpv.getVolume(),
                                                  fvr.getMasterDataId(), fmpv.getMonth()
                                                                             .toString(),
                                                  fmpv.getVolume());
                                              throw new MissingRequiredArgumentException(
                                                  "Vehicle requests cannot be decreased");

                                            }
                                          })
                       );
                   }
                 });
          }
      ); 
    }
  
  }

	private void validateDeliveryPlan(List<VehicleRequest> vehicleRequest, DeliveryPlan found) {	
		validateCustomerInfoAndCesarFields(vehicleRequest,found);
		validateDeliveryLocation(vehicleRequest,found);	
	}
	
	private void validateDeliveryLocation(List<VehicleRequest> vehicleRequest, DeliveryPlan found) {
		if (nonNull(found.getBrand()) && found.getBrand().isOrganizationLevelDE()) {
			vehicleRequest.stream().forEach(vr -> {
				if (vr.getMonthlyPlannedVolumes().stream().filter(mpv -> nonNull(mpv))
						.anyMatch(m -> m.getVolume() > 0)) {
					var masterData = masterDataService.findById(vr.getMasterDataId());
					orderService.resolveActiveDeliveryLocation(masterData.getDeliveryLocation(),
							masterData.getBaumuster(), masterData.getBrand().getId());
				}
			});
		}
	}

private void validateCustomerInfoAndCesarFields(List<VehicleRequest> vehicleRequest, DeliveryPlan found) {
	if (nonNull(found.getBrand()) && found.getBrand().isOrganizationLevelEs()) {
		List<String> emptyFields = new ArrayList<>();
		var customerInfo = customerInfoRepository.findByBrandId(found.getBrand().getId());
		ValidationUtils.validateCustomerInfo(emptyFields, customerInfo);
		if(!emptyFields.isEmpty()) {				
			throw new IncompleteCustomerInfoException(OmConstants.MSG_PREFIX,String.join(OmConstants.COMMA,emptyFields));
		}
		vehicleRequest.stream().forEach(vr->{
			if (vr.getMonthlyPlannedVolumes().stream().filter(mpv -> nonNull(mpv)).anyMatch(m -> m.getVolume() > 0)) {
				var masterData=masterDataService.findById(vr.getMasterDataId());
				ValidationUtils.validateFields(emptyFields,masterData);
				if(!emptyFields.isEmpty()) {	
					log.error("Missing some mandatory fields {} for creating cesar request payload. MasterDataId : {} ",emptyFields,vr.getMasterDataId());
					throw new CesarMandatoryFieldException(OmConstants.MSG_PREFIX,String.join(OmConstants.COMMA,emptyFields));
				}
			}		
		});
	}
}

@Override
  public List<DeliveryPlan> findByYearAndVersionAndCustomerNumber(Integer year, Long version,
      String customerNumber) {
    return repository.findByYearAndVersionAndCustomerNumber(year, version, customerNumber);
  }

  @Override
  public Long approve(long version, String customerNumber) {
    var found = repository.findByIdAndBrand_CustomerNumber(version, customerNumber)
                          .orElseThrow(() -> new EntityNotFoundException(
                              "Delivery plan by version: " + version));

    var clone = gsonCloneFactory.deepClone(found, DeliveryPlan.class);
    clone.reset();

    var response = repository.save(clone.toBuilder()
                                .approvalDate(ZonedDateTime.now())
                                .status(DeliveryPlanStatus.APPROVED)
                                .build())
                     .getId();
    userNotificationService.saveNotification(
            12L, found.getBrand().getId(),
            "DP Approve Public API", String.valueOf(true), 1
    );
    return response;
  }

  @Override
  public byte[] export(long brandId, int year, FileType fileType) {
    var content = repository.findLatestVersionByYearAndBrandId(year, brandId)
    						.map(data -> fileType.name().equals(CSV.name())
    								? DeliveryPlanCsvContentHolder.fromDeliveryPlan(data)
    								: DeliveryPlanExcelContentHolder.fromDeliveryPlan(data))
                            .orElseThrow(EntityNotFoundException::new);
    var headers = exportHeaderMappingRepository.findByExportType(DP_DATA_EXPORT).getHeaderList();

    return CSV == fileType ?
        csvExportService.export(headers, content) :
        XLSX == fileType ?
            excelExportService.export(headers, content,
                getFileName(brandId, year, DELIVERY_PLAN_XLSX_SHEETNAME))
            : null;
  }

  @Override
  @SneakyThrows
  public Long updateComment(long id, String comment) {
    var deliveryPlan = findById(id).toBuilder()
            .comment(comment)
            .build();
    var response = repository.save(deliveryPlan)
            .getId();
    userNotificationService.saveNotification(
            13L, deliveryPlan.getBrand().getId(),
            "DP Send Change Request", String.valueOf(true), 1
    );
    return response;
  }

  @Override
  public DeliveryPlan findById(long id) {
    return repository.findById(id)
                     .orElseThrow(EntityNotFoundException::new);
  }

  @Override
  public List<Order> createOrdersFromDeliveryPlan(long deliveryPlanId) {
    var deliveryPlan = findById(deliveryPlanId);
    LogUtil.initializeTags(
        String.valueOf(deliveryPlanId),
        StringUtils.EMPTY,
        deliveryPlan.getBrand()
                    .getId(),
        PROCESS_DELIVERY_PLAN,
        SUBPROCESS_APPROVE,
        TYPE_DELIVERY_PLAN
    );
    var previousApprovedDeliveryPlan = repository.findPreviousApprovedVersionByYearAndBrandId(
        deliveryPlan.getYear(), deliveryPlan.getBrand()
                                            .getId());
    var vehicleRequest = deliveryPlan.getVehicleRequest();
    var masterData = masterDataService.findAllById(vehicleRequest.stream()
                                                                 .map(
                                                                     VehicleRequest::getMasterDataId)
                                                                 .toList())
                                      .stream()
                                      .collect(
                                          Collectors.toMap(MasterData::getId, Function.identity()));
    //var orderStatus = orderStatusService.findStatusByState(StatusState.NEW_ORDER_REQUEST_RECEIVED);
    var statusMap = orderStatusService.findStatusesByStates(orderStates);

    var orderStatus = statusMap.get(StatusState.NEW_ORDER_REQUEST_RECEIVED);
    var orderMatchingFailed = statusMap.get(StatusState.ORDER_MATCHING_FAILED);
    var nstMatchingFailed = statusMap.get(StatusState.NST_MATCHING_FAILED);

    var originator = orderOriginatorService.findByCode(DELIVERY_PLAN);
//    var savedOrders = orderService.saveAll(vehicleRequest
//        .stream()
//        .map(vehicle -> toOrder(deliveryPlan, previousApprovedDeliveryPlan, vehicle,
//            masterData.get(vehicle.getMasterDataId()), orderStatus, originator))
//        .flatMap(Collection::stream)
//        .collect(Collectors.toList()));
    // TODO for prod bulk task auto cretion must be turn off untill said otherwise
/*afabOrderQueueRepository.saveAll(savedOrders.stream()
                                                .map(order -> AfabOrderQueue.builder()
                                                                            .type(QueueType.NEW)
                                                                            .orderId(order.getId())
                                                                            .priority(2L)
                        .priority(2L)
                                                                            .build())
                                                .toList());*/

    var brand = deliveryPlan.getBrand();
    var organizationLevel = brand.getOrganization().getOrganizationLevel();
    var brandAdditionalOrderInfo = organizationLevel.equals(OrganizationLevel.ES) ?
            brandOrderInfoService.getOrderTransmissionSettings(brand.getId()) : null;
    boolean isAutomaticOrderMatchingApplicable =organizationLevel.equals(OrganizationLevel.ES)
            ? isOrderMatchingApplicable(brand, brandAdditionalOrderInfo) : false ;

    List<Order> orders = new ArrayList<>();
    Map<String, String> baumusterCommissionNumberMap = new ConcurrentHashMap<>();
    for (VehicleRequest vehicle : vehicleRequest) {
      MasterData masterDataForVehicle = masterData.get(vehicle.getMasterDataId());
      List<Order> vehicleOrders = toOrder(deliveryPlan, previousApprovedDeliveryPlan, vehicle, masterDataForVehicle, orderStatus, originator);    
      if (deliveryPlan.getBrand() != null && !deliveryPlan.getBrand().isPrebooking()) {
        if(deliveryPlan.getBrand().getName().equals(SIXT)) {
          String vehicleCommissionNumber = getNextCommissionNumber(baumusterCommissionNumberMap, deliveryPlan, vehicle);
          String nextCommissionNumber = assignCommissionNumbersSixt(vehicleCommissionNumber, vehicleOrders);
          baumusterCommissionNumberMap.put(getBaumusterKey(vehicle.getBaumuster()), nextCommissionNumber);
        }else
          assignCommissionNumbers(vehicleOrders, deliveryPlan, vehicle);
	} else if (organizationLevel.equals(OrganizationLevel.ES)) {
		setTransportCost(vehicleOrders, masterDataForVehicle);
		if (isAutomaticOrderMatchingApplicable)
			preBookingOrderMatchingForDeliveryPlan(vehicle, vehicleOrders, brandAdditionalOrderInfo, brand,
					orderMatchingFailed, nstMatchingFailed);
	}
      orders.addAll(vehicleOrders);
    }
    saveOrdersInChunks(orders);
	if (nonNull(brand) && brand.isOrganizationLevelEs()) {
		var brandId=deliveryPlan.getBrand().getId();
		CustomerInfo customerInfo = customerInfoRepository.findByBrandId(brandId);
		automatedOrderTransmissionService.transmitOrdersToCesarViaDeliveryPlan(brandAdditionalOrderInfo, orders, customerInfo);
	}else {
        automatedOrderTransmissionService.transmitOrdersUsingStatelessSession(deliveryPlan.getBrand().getId(),orders, false);
    }
    return orders;
  }

	private void setTransportCost(List<Order> vehicleOrders, MasterData masterDataForVehicle) {
		var transportCost = transportationCostRepository.findByRangeAndActiveTrue(masterDataForVehicle.getRange());
		vehicleOrders.forEach(
				order -> order.setTransportationCost(nonNull(transportCost) ? transportCost.getTransportationCost() : null));
	}

private void assignCommissionNumbers(List<Order> vehicleOrders, DeliveryPlan deliveryPlan, VehicleRequest vehicle) {
    for(Order order: vehicleOrders)
      order.setNumber(orderService.getCommissionNumber(deliveryPlan.getBrand(),vehicle.getBaumuster() , deliveryPlan.getYear()).orElse(null));
  }

  private String getNextCommissionNumber(Map<String, String> baumusterCommissionNumberMap, DeliveryPlan deliveryPlan, VehicleRequest vehicle) {
    String initialCommissionNumber = orderService.getCommissionNumber(deliveryPlan.getBrand(), vehicle.getBaumuster(), deliveryPlan.getYear()).orElse(null);
    if(Objects.isNull(initialCommissionNumber))
      return null;
    return baumusterCommissionNumberMap.getOrDefault(getBaumusterKey(vehicle.getBaumuster()), initialCommissionNumber);
  }

  private String getBaumusterKey(String baumuster) {
    if("907,910".contains(baumuster.substring(0,3)))
      return "9";
    else
      return baumuster.substring(0,3);
  }

  private void saveOrdersInChunks(List<Order> orders){
    StatelessSession session = sessionFactory.openStatelessSession();
    Transaction tx = session.beginTransaction();
      try (session) {
          List<List<Order>> orderChunks = ListUtils.partition(orders, 100);
          for (List<Order> orderChunk : orderChunks) {
              for (Order order : orderChunk) {
                  order.setCreatedBy(authorityHelper.extractUser());
                  order.setLastModifiedBy(authorityHelper.extractUser());
                  order.setCreatedDate(ZonedDateTime.now());
                  order.setLastModifiedDate(ZonedDateTime.now());
                  order.setExternalReferenceNumber(UUID.randomUUID().toString());
                  session.insert(order);
              }
              Thread.sleep(500);
          }
          tx.commit();
      }
      catch(InterruptedException e) {
        log.error("Interrupted exception during Order placement failed for delivery plan : {}",e.getMessage(), e);
        tx.rollback();
        Thread.currentThread().interrupt();
        throw new OrderCreationInterruptedException();
      }
      catch (Exception e) {
          log.error("Order placement failed for delivery plan : {}",e.getMessage(), e);
          tx.rollback();
          throw new OrderCreationInterruptedException();
      }finally {
        session.close();
      }
  }


  private List<Order> toOrder(DeliveryPlan deliveryPlan,
      Optional<DeliveryPlan> previousApprovedDeliveryPlan, VehicleRequest vehicle,
      MasterData masterData, OrderStatus orderStatus, OrderOriginator originator) {

	  if(isNull(masterData)) {
		  throw new MissingFormatArgumentException(
		            "Master data by id: " + vehicle.getMasterDataId() + " not found!");
	  }

    var configuration = masterData.getConfiguration();
    var brand = masterData.getBrand();
    var ccsOptions = configuration.getOptions();
   
    var selectableOptions = ccsOptions.stream()
                                      .filter(
                                          option -> !COLOUR_CODE_TYPE.equals(option.getCodeType())
                                                    &&
                                                    ofNullable(option.getSelected())
                                                        .orElse(false))
                                      .collect(Collectors.toList());

    ccsOptions.stream()
              .filter(
                  option -> COLOUR_CODE_TYPE.equals(option.getCodeType()) && ofNullable(
                      option.getSelected())
                      .orElse(false))
              .findFirst()
              .ifPresentOrElse(colorOption -> {
                    colorOption.setSelected(Boolean.TRUE);
                    selectableOptions.add(colorOption);
                  },
                  () -> {
                    throw new MissingFormatArgumentException("Color option with name: " +
                                                             vehicle.getColor()
                                                             + " not found in MasterData with ID: "
                                                             + masterData.getId());
                  });

    var isSpain=brand.isOrganizationLevelEs();


    var options = selectableToOrderOptions(selectableOptions);
    var baseVehiclePrice = configuration.getBasePrice();
    var additionalOptionsPrice = calculateAdditionalOptionPrice(options);
	DeliveryLocation deliveryLocation =orderService.resolveActiveDeliveryLocation(masterData.getDeliveryLocation(),masterData.getBaumuster(),brand.getId());
    var contractPrice = Objects.nonNull(masterData.getFixedPrice()) ?
        ofNullable(configuration.getContractPrice())
            .orElseThrow(() ->
                new MissingFormatArgumentException(
                    "brand.fixedPrice is true but contractPrice is missing in MasterData with ID: "
                    + masterData.getId())) :
        calculateContractPrice(options, baseVehiclePrice, Optional.ofNullable(masterData.getDiscountEquipment()).orElse(ZERO),
          Optional.ofNullable(masterData.getDiscountBaseVehicle()).orElse(ZERO));
    var previousApprovedDeliveryPlanMonthlyVolumes = previousApprovedDeliveryPlan
        .map(DeliveryPlan::getVehicleRequest)
        .orElse(Collections.emptyList())
        .stream()
        .filter(e -> e.getMasterDataId() == masterData.getId())
        .flatMap(e -> e.getMonthlyPlannedVolumes()
                       .stream())
        .collect(Collectors.toMap(MonthlyPlannedVolume::getMonth, MonthlyPlannedVolume::getVolume));
    return vehicle.getMonthlyPlannedVolumes()
                  .stream()
                  .map(mpv -> {
                    var requestedDeliveryDateFrom = LocalDate.of(deliveryPlan.getYear(),
                        mpv.getMonth(), 1);
                    var requestedDeliveryDateTo = requestedDeliveryDateFrom.with(
                        TemporalAdjusters.lastDayOfMonth());

                    return IntStream.range(0,
                                        mpv.getVolume() - previousApprovedDeliveryPlanMonthlyVolumes.getOrDefault(
                                            mpv.getMonth(), 0))
                                    .mapToObj(index ->
                                        Order.builder()
                                             .requestedDeliveryDateFrom(requestedDeliveryDateFrom)
                                             .requestedDeliveryDateTo(requestedDeliveryDateTo)
//                                             .number(orderService.generateCommissionNumber(
//                                                 vehicle.getBaumuster(), brand,
//                                                 deliveryPlan.getYear()))
                                             .brand(deliveryPlan.getBrand())
                                             .consumingMarket(ofNullable(masterData.getCountry())
                                                     .map(Country::getCountryCode)
                                                     .orElse(null))
                                             .orderingMarket(ofNullable(masterData.getCountry())
                                                     .map(Country::getCountryCode)
                                                     .orElse(null))
                                             .vehicleConfiguration(VehicleConfiguration.builder()
                                                                                       .vehicleConfigurationEquipments(
                                                                                           options)
                                                                                       .build())
                                             .initConfig(VehicleConfiguration.builder()
                                                                             .vehicleConfigurationEquipments(
                                                                                 options)
                                                                             .build())
                                             .approvedConfig(VehicleConfiguration.builder()
                                                                                 .vehicleConfigurationEquipments(
                                                                                     options)
                                                                                 .build())
                                             .vehicleContracts(VehicleContracts.builder()
                                                                               .requestedDeliveryDateFrom(
                                                                                   requestedDeliveryDateFrom)
                                                                               .requestedDeliveryDateTo(
                                                                                   requestedDeliveryDateTo)
                                                                               .contractParty(
                                                                                   ContractPartyDto
                                                                                       .builder()
                                                                                       .contractPartyId(
                                                                                           brand.getCustomerNumber())
                                                                                       .build())
                                                                               .contractPrice(
                                                                                   contractPrice)
                                                                               .isLeasing(
                                                                                   Boolean.TRUE)
                                                                               .build())
								.deliveryLocation(deliveryLocation)
                                             .active(ACTIVE)
                                             .validatedOn(LocalDate.now())
                                             .originator(originator)
                                             .isLeasing(Boolean.FALSE)
                                             .requestedDeliveryWeek(requestedDeliveryDateTo.get(
                                                 ChronoField.ALIGNED_WEEK_OF_YEAR))
                                             .baseVehiclePrice(valueOf(baseVehiclePrice))
                                             .additionalOptionsPrice(additionalOptionsPrice)
                                             .totalVehiclePrice(Double.sum(baseVehiclePrice,
                                                 additionalOptionsPrice))
                                             .netVehiclePrice(valueOf(contractPrice))
                                             .tosKey(ofNullable(
                                            		 deliveryLocation)
                                                 .map(DeliveryLocation::getTosKey)
                                                 .orElse(null))
                                             .deliveryLocationName(ofNullable(
                                            		 deliveryLocation)
                                                 .map(DeliveryLocation::getName)
                                                 .orElse(null))
                                             .discountBaseVehicle(Optional.of(masterData)
                                                                          .map(
                                                                              MasterData::getDiscountBaseVehicle)
                                                                          .orElse(OmConstants.ZERO))
                                             .discountEquipment(Optional.of(masterData)
                                                                        .map(
                                                                            MasterData::getDiscountEquipment)
                                                                        .orElse(OmConstants.ZERO))
                                             .baumuster(masterData.getBaumuster())
                                             .nst(masterData.getNst())
                                             .customerModelName(masterData.getCustomerModelName())
                                             .salesReferenceName(masterData.getSalesReferenceName())
                                             .status(orderStatus)
                                             .isValid(ACTIVE)
                                             .visible(isSpain)
                                             .createdInAfab(false)
                                             .portfolioId(masterData.getPortfolioId())
                                             .templateName(masterData.getName())

					                         .pricingDate(isSpain ? masterData.getPricingDate() :null)
                                             .configurationDate(isSpain ? masterData.getConfigurationDate() :null)
                                             .build())
                                    .toList();
                  })
                  .flatMap(Collection::stream)
                  .toList();
  }

  @Override
  public List<DeliveryPlan> history(long brandId, int year, String language) {
    var deliveryPlans = repository.findAllVersionsByYearAndBrandId(year, brandId);
    deliveryPlans.forEach(
        dp -> update(language, dp, Collections.emptyList(), Collections.emptyList()));
    return deliveryPlans;
  }

  @Override
  @SneakyThrows
  public DeliveryPlan patch(long id, String jsonNode) {
    JsonPatch patch = null;
    try{
      patch = JsonPatch.fromJson(new ObjectMapper().readTree(jsonNode));
    }catch(Exception e){
      log.error("Error while applying patch to session with id: {}, error: {}", id, e.getMessage());
      throw new RegularBadRequestException("Error parsing request");
    }
    var session = findById(id);
    var patched = patch.apply(mapper.convertValue(session, JsonNode.class));
    return repository.save(mapper.treeToValue(patched, DeliveryPlan.class));
  }

  private DeliveryPlan create(int year, List<MasterData> masterData) {
    var brand = masterData.stream()
                          .findFirst()
                          .map(MasterData::getBrand)
                          .orElseThrow(RuntimeException::new);

    return repository.save(DeliveryPlan.builder()
                                       .year(year)
                                       .brand(brand)
                                       .type(DeliveryPlanType.valueOf(
                                           applicationContextUtil.isExternalApp()))
                                       .newSalesTypesAvailable(false)
                                       .reviewed(true)
                                       .vehicleRequest(new ArrayList<>(masterData.stream()
                                                                 .map(
                                                                     md -> this.populateVehicleRequest(
                                                                         year, md))
                                                                 .flatMap(Collection::stream)
                                                                 .toList()))
                                       .savedDate(ZonedDateTime.now())
                                       .status(DeliveryPlanStatus.SAVED)
                                       .build());
  }

  private DeliveryPlan update(String language, DeliveryPlan deliveryPlan,
      List<MasterData> masterData, List<Long> archived) {
    var vehicleRequest = deliveryPlan.getVehicleRequest();

    if (!deliveryPlan.isApproved()) {
      vehicleRequest.removeIf(vr -> archived.contains(vr.getMasterDataId()));
    }

    var additional = masterData.stream()
                               .map(md -> populateVehicleRequest(deliveryPlan.getYear(), md))
                               .flatMap(Collection::stream)
                               .toList();

    vehicleRequest.addAll(additional);

    var all = masterDataService.findAllById(vehicleRequest.stream()
                                                          .map(VehicleRequest::getMasterDataId)
                                                          .toList());

    vehicleRequest.stream()
                  .parallel()
                  .forEach(vr ->
                      all.stream()
                         .filter(md -> vr.getMasterDataId() == md.getId())
                         .findFirst()
                         .ifPresent(md -> {
                           vr.setNetPrice(valueOf(md.getConfiguration()
                                                    .getContractPrice()));
                           var brand = md.getBrand();

                           var market = !brand.isOrganizationLevelDE() ? brand.getTargetMarket() :
                               getMarket(language,
                                   md.getCountry()
                                     .getIsoCountryCode(),
                                   brand.getParsedTargetMarket());
                           var models = ModelUtils.getModels(md.getBaumuster(), md.getNst());
                           var configuration = md.getConfiguration();
                           md.getConfiguration().getOptions()
                                   .stream()
                                   .filter(option ->
                                           COLOUR_CODE_TYPE.equals(option.getCodeType())
                                                   && option.getSelected())
                                   .findFirst()
                                   .ifPresent(c -> vr.setColor(c.getName()));
                           var currency = ofNullable(configuration.getOptions())
                               .stream()
                               .flatMap(Collection::stream)
                               .filter(
                                   option -> nonNull(option.getPriceInformation())
                                             && nonNull(option.getPriceInformation()
                                                              .getCurrency()))
                               .map(SelectableOptionCodeDto::getPriceInformation)
                               .map(PriceInformationDto::getCurrency)
                               .findFirst()
                               .orElse(null);
                           vr.setCurrency(currency);
                         }));

    deliveryPlan.setNewSalesTypesAvailable(isNotEmpty(additional));
    vehicleRequest.stream().forEach(vr -> {
      vr.getMonthlyPlannedVolumes().stream().forEach(v -> v.setApproved(setApprovedFlag(deliveryPlan, v)));
    });
    return repository.save(deliveryPlan);
  }

  private static boolean setApprovedFlag(DeliveryPlan deliveryPlan, MonthlyPlannedVolume v) {
    var approvedFlag = deliveryPlan.getYear() < LocalDate.now().getYear() || (deliveryPlan.getYear() == LocalDate.now().getYear() && v.getMonth().getValue() < LocalDate.now().getMonth().getValue() + 1);
    return approvedFlag;
  }
  private List<VehicleRequest> populateVehicleRequest(int year, MasterData md) {
    var configuration = md.getConfiguration();
    return configuration.getColorOptions()
                        .stream()
                        .map(option -> {
                          var monthProjections = orderService.countAllByBaumusterAndNstAndBrandIdAndColorAndPdi(
                              md.getBaumuster(),
                              md.getNst(),
                              md.getBrand()
                                .getId(),
                              option.getName(),
                              year);
                          return VehicleRequest.builder()
                                               .masterDataId(md.getId())
                                               .color(option.getName())
                                               .baumuster(md.getBaumuster())
                                               .nst(md.getNst())
                                               .customerModelName(md.getCustomerModelName())
                                               .salesReferenceName(md.getSalesReferenceName())
                                               .vehicleClass(configuration.getVehicleClass())
                                               .vehicleBody(configuration.getVehicleBody())
                                               .netPrice(ofNullable(
                                                   configuration.getContractPrice())
                                                   .map(BigDecimal::valueOf)
                                                   .orElse(BigDecimal.ZERO))
                                               .monthlyPlannedVolumes(
                                                   YearUtils.year(year, monthProjections))
                                               .holdingPeriod(0)
                                               .annualPlannedVolumes(0)
                                               .build();
                        })
                        .toList();
  }

  private boolean isArchived(long id, List<MasterData> masterData) {
    return masterData.stream()
                     .noneMatch(md -> md.getId()
                                        .equals(id) || !md.isActive());
  }

  public String getFileName(long brandId, int year, String fileName) {
    return format(fileName, ofPattern(CSV_FILE_NAME_TIMESTAMP)
            .format(now().atZone(ZoneId.of(BERLIN_TIMEZONE))),
        brandService.findById(brandId)
                    .getName(), year);
  }

  private boolean isOrderMatchingApplicable(Brand brand, BrandAdditionalOrderInfo brandAdditionalOrderInfo) {
    if(brand.getOrganization().getOrganizationLevel().equals(OrganizationLevel.ES)){
      var isPreBookingApplicable = brand.isPrebooking() && (brand.getAfabAreaCode().equals(577));
      if(isPreBookingApplicable) {
        log.info(" The Delivery Plan orders are eligible for pre booking order matching.");
        if(brandAdditionalOrderInfo != null && brandAdditionalOrderInfo.getOrderMatching() != null) {
          var automatedOrderMatching = brandAdditionalOrderInfo.getOrderMatching().getAutomatedOrderMatching();
          var isOrderMatchingApplicable = automatedOrderMatching != null && automatedOrderMatching;
          log.info("The order  is applicable for pre booking through order matching :: {}",isOrderMatchingApplicable);
          return isOrderMatchingApplicable;
        }}}
    return false;
  }

  private void preBookingOrderMatchingForDeliveryPlan(VehicleRequest vehicle, List<Order> vehicleOrders,
                                                      BrandAdditionalOrderInfo brandAdditionalOrderInfo, Brand brand, OrderStatus orderMatchingFailed, OrderStatus nstMatchingFailed){
    if(!vehicleOrders.isEmpty()) {
      log.info("Entered to find a prebooking with order matching criteria for Delivery Plan orders");
      var vehicleBaumuster = vehicle.getBaumuster();
      var vehicleNst = vehicle.getNst();
      var dummyNstList = nstMappingService.findAllByRealNstAndBaumuster(vehicle.getNst(), vehicle.getBaumuster(), brand.getId());
      if (!dummyNstList.isEmpty()) {
        var baumusterMatchingCriteria = OrderMatchingUtils
                .findMatchingBaumuster(brandAdditionalOrderInfo.getOrderMatching(), vehicle.getBaumuster());
        if (!baumusterMatchingCriteria.isEmpty()) {
          Map<String, Map<LocalDate, List<Order>>> groupedOrders = vehicleOrders.stream()
                  .collect(Collectors.groupingBy(Order::getBaumuster,
                          Collectors.groupingBy(Order::getRequestedDeliveryDateFrom)));
          var matchingCriteria = baumusterMatchingCriteria.get(0);
          var isCodeCriteriaNotRequired = ((matchingCriteria.getCode()== null || matchingCriteria.getCode().isBlank())
                  && (matchingCriteria.getPaint() == null || matchingCriteria.getPaint().isBlank()));

          for (Map.Entry<String, Map<LocalDate, List<Order>>> baumusterEntry : groupedOrders.entrySet()) {
            String baumuster = baumusterEntry.getKey();
            Map<LocalDate, List<Order>> dateToOrdersMap = baumusterEntry.getValue();
            for (Map.Entry<LocalDate, List<Order>> dateEntry : dateToOrdersMap.entrySet()) {
              LocalDate requestedDate = dateEntry.getKey();
              List<Order> ordersInGroup = dateEntry.getValue();
              int requiredCount = ordersInGroup.size();
              List<VanDCData> preBookingOrders = new ArrayList<>();
              if(isCodeCriteriaNotRequired)
              {
                log.info("Finding a prebooking without code and paint criteria");
                preBookingOrders = vanDCDataRepository
                        .findAllPreBookingByBaumusterAndOrderingMarketAndModelYearIsNullOrEmpty(
                                baumusterMatchingCriteria.get(0).getBaumuster(),
                                String.valueOf(brand.getAfabAreaCode()),
                                brandAdditionalOrderInfo.getOrderMatching().getDeliveryDateAccuracy(),
                                requestedDate, brand.getCustomerNumber(), dummyNstList, true, requiredCount);
              }else {
                log.info("Finding a prebooking with code and paint criteria");
                preBookingOrders = vanDCDataRepository
                        .findAllByBaumusterAndOrderingMarketAndModelYearIsNullOrEmpty(
                                baumusterMatchingCriteria.get(0).getBaumuster(),
                                String.valueOf(brand.getAfabAreaCode()),
                                brandAdditionalOrderInfo.getOrderMatching().getDeliveryDateAccuracy(),
                                requestedDate, brand.getCustomerNumber(), dummyNstList, true);
              }



              if (!preBookingOrders.isEmpty()) {
                for (int i = 0; i < ordersInGroup.size(); i++) {
                  Order order = ordersInGroup.get(i);
                  if (isCodeCriteriaNotRequired) {
                    if (i < preBookingOrders.size()) {
                      order.setNumber(preBookingOrders.get(i).getCommissionNumber());
                      order.setOrderMatched(true);
                    } else {
                      order.setNumber(BLANK);
                      order.setStatus(orderMatchingFailed);
                      order.setErrorReason("There is no available Quota for the Baumuster "+ baumuster + " in AFAB");
                    }
                  } else {
                    if (i < preBookingOrders.size()) {
                      var commissionNumber = OrderMatchingUtils.findCommissionNumberFromPreBookingOrder(
                              preBookingOrders, matchingCriteria, order);
                      if (!(commissionNumber == null)) {
                        log.info("Prebooking found with Commission number: " + commissionNumber);
                        order.setNumber(commissionNumber);
                        order.setOrderMatched(true);
                        preBookingOrders.removeIf(preBookingOrder ->
                                commissionNumber.equals(preBookingOrder.getCommissionNumber())
                        );
                      }
                    } else {
                      order.setNumber(BLANK);
                      order.setStatus(orderMatchingFailed);
                      order.setErrorReason("There is no available Quota for the Baumuster "+ baumuster + " in AFAB");
                    }
                  }
                }
              } else {
                ordersInGroup.forEach(order -> {
                  order.setStatus(orderMatchingFailed);
                  order.setNumber(BLANK);
                  order.setErrorReason("There is no available Quota for the Baumuster " + baumuster + " in AFAB");
                });
              }
            }
          }

        } else {
          vehicleOrders.forEach(order -> {
            order.setStatus(orderMatchingFailed);
            order.setNumber(BLANK);
            order.setErrorReason("The Baumuster " + vehicleBaumuster + " is not present in the order matching settings.");
          });
        }
      } else {
        vehicleOrders.forEach(order -> {
          order.setStatus(nstMatchingFailed);
          order.setNumber(BLANK);
          order.setErrorReason("The NST " + vehicleNst + " is not present in the NST Mapping Table.");
        });
      }
    }
  }



}
