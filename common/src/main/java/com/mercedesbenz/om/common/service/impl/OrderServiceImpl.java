package com.mercedesbenz.om.common.service.impl;

import static com.mercedesbenz.om.common.entity.enumerated.Color.GREY;
import static com.mercedesbenz.om.common.entity.enumerated.Color.ORANGE;
import static com.mercedesbenz.om.common.entity.enumerated.Color.RED;
import static com.mercedesbenz.om.common.entity.enumerated.Color.YELLOW;
import static com.mercedesbenz.om.common.enumeration.MasterDataType.SALES_TYPES;
import static com.mercedesbenz.om.common.enumeration.MasterDataType.TEMPLATES;
import static com.mercedesbenz.om.common.util.CustomerAuthorizationUtils.validateCustomer;
import static com.mercedesbenz.om.common.util.MarketUtils.getMarket;
import static com.mercedesbenz.om.common.util.OmConstants.ACTIVE;
import static com.mercedesbenz.om.common.util.OmConstants.BLANK;
import static com.mercedesbenz.om.common.util.OmConstants.BUILDABILITY_CHECK_FAILED;
import static com.mercedesbenz.om.common.util.OmConstants.BULK_ORDER_REQUEST;
import static com.mercedesbenz.om.common.util.OmConstants.BWFPS;
import static com.mercedesbenz.om.common.util.OmConstants.BWFPS_EMPTY_BELNR_TDID;
import static com.mercedesbenz.om.common.util.OmConstants.BWFPS_GENERAL_CODE_TYPE;
import static com.mercedesbenz.om.common.util.OmConstants.BWFPS_LEASING;
import static com.mercedesbenz.om.common.util.OmConstants.BWFPS_UPDATE_STATUS_BLOCKED;
import static com.mercedesbenz.om.common.util.OmConstants.CODES_TYPES_FOR_VARIENT_KEY;
import static com.mercedesbenz.om.common.util.OmConstants.COLOUR_CODE_TYPE;
import static com.mercedesbenz.om.common.util.OmConstants.DASH;
import static com.mercedesbenz.om.common.util.OmConstants.DEALER_ORDER_SEQUENCE_NAME;
import static com.mercedesbenz.om.common.util.OmConstants.DEFAULT_LANGUAGE;
import static com.mercedesbenz.om.common.util.OmConstants.DEFAULT_WEIGHT;
import static com.mercedesbenz.om.common.util.OmConstants.DE_MARKET_CODE;
import static com.mercedesbenz.om.common.util.OmConstants.GERMAN_LANGUAGE;
import static com.mercedesbenz.om.common.util.OmConstants.ORDERING_API;
import static com.mercedesbenz.om.common.util.OmConstants.ORDER_MATCHING_MSG;
import static com.mercedesbenz.om.common.util.OmConstants.PERCENT_ZERO_TEN_DEE;
import static com.mercedesbenz.om.common.util.OmConstants.SELECTED;
import static com.mercedesbenz.om.common.util.OmConstants.STANDARD;
import static com.mercedesbenz.om.common.util.OmConstants.UNKNOWN_BAUMUSTER_PREFIX;
import static com.mercedesbenz.om.common.util.OmConstants.VARIENT_KEY_1;
import static com.mercedesbenz.om.common.util.OmConstants.VARIENT_KEY_2;
import static com.mercedesbenz.om.common.util.OmConstants.ZERO;
import static com.mercedesbenz.om.common.util.OmConstants.TRUE;
import static com.mercedesbenz.om.common.util.OmConstants.ELIGIBLE_STATUS;
import static com.mercedesbenz.om.common.util.OmConstants.FAILED_STATUS;
import static com.mercedesbenz.om.common.util.OmConstants.ORDER_CONFIRMATION_KEY;
import static com.mercedesbenz.om.common.util.OmConstants.EXCEPTION_TYPE_1;
import static com.mercedesbenz.om.common.util.OmConstants.EXCEPTION_TYPE_2;
import static com.mercedesbenz.om.common.util.OmConstants.EXCEPTION_TYPE_3;
import static com.mercedesbenz.om.common.util.OrderCreationUtils.calculateAdditionalOptionPrice;
import static com.mercedesbenz.om.common.util.OrderCreationUtils.selectableToOrderOptions;
import static com.mercedesbenz.om.common.util.OrderCreationUtils.validateDeltaWeight;
import static java.lang.Integer.parseInt;
import static java.lang.Long.parseLong;
import static java.lang.String.format;
import static java.lang.String.valueOf;
import static java.time.format.DateTimeFormatter.ISO_LOCAL_DATE;
import static java.util.List.of;
import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;
import static java.util.Optional.ofNullable;
import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.IntStream.range;
import static java.util.stream.IntStream.rangeClosed;
import static org.apache.commons.collections4.CollectionUtils.isEmpty;
import static org.apache.commons.collections4.CollectionUtils.isNotEmpty;
import static org.apache.commons.lang3.BooleanUtils.isFalse;
import static org.apache.commons.lang3.BooleanUtils.isTrue;
import static org.apache.commons.lang3.StringUtils.EMPTY;
import static org.apache.commons.lang3.StringUtils.isEmpty;
import static org.apache.commons.lang3.StringUtils.isNotBlank;

import java.math.BigDecimal;
import java.text.MessageFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoField;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.hibernate.SessionFactory;
import org.hibernate.StatelessSession;
import org.hibernate.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.google.gson.Gson;
import com.mercedesbenz.om.common.dto.BwfpsBuildabilityCheckResult;
import com.mercedesbenz.om.common.dto.ConfigurationInfo;
import com.mercedesbenz.om.common.dto.CreateOrderRequestDto;
import com.mercedesbenz.om.common.dto.ExternalOrderId;
import com.mercedesbenz.om.common.dto.MasterDataOrderRequest;
import com.mercedesbenz.om.common.dto.Options;
import com.mercedesbenz.om.common.dto.OrderInfo;
import com.mercedesbenz.om.common.dto.OrderRequestDto;
import com.mercedesbenz.om.common.dto.SessionOrderRequest;
import com.mercedesbenz.om.common.dto.ValidatedPrices;
import com.mercedesbenz.om.common.dto.bbc.ContractPartyDto;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigDto;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfiguration;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.ComponentCategoryDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.PriceInformationDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.SalesRefConfigurationDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.SelectableOptionCodeDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.WeightDto;
import com.mercedesbenz.om.common.dto.ordertransmission.MatchingCriteria;
import com.mercedesbenz.om.common.dto.request.ApiV1BwfpsOrderRequest;
import com.mercedesbenz.om.common.dto.request.ApiV1OrderRequest;
import com.mercedesbenz.om.common.dto.request.LineItems;
import com.mercedesbenz.om.common.dto.request.bwfps.IDoc;
import com.mercedesbenz.om.common.dto.request.bwfps.StatusCode;
import com.mercedesbenz.om.common.dto.request.bwfps.ZdbmContractsIDoc;
import com.mercedesbenz.om.common.dto.request.bwfps.ZdbmKText1;
import com.mercedesbenz.om.common.dto.request.bwfps.ZdbmOption;
import com.mercedesbenz.om.common.dto.request.bwfps.ZdbmText2;
import com.mercedesbenz.om.common.dto.request.bwfps.ZdbmVehicleIDoc;
import com.mercedesbenz.om.common.dto.request.bwfps.e1ed.k.E1edka1;
import com.mercedesbenz.om.common.dto.request.bwfps.e1ed.p.E1edp01;
import com.mercedesbenz.om.common.dto.request.rmh.ApiV1RmhOrderRequest;
import com.mercedesbenz.om.common.dto.request.rmh.OrderData;
import com.mercedesbenz.om.common.dto.request.rmh.RMHData;
import com.mercedesbenz.om.common.dto.response.ApiV1BwfpsBestlogResponse;
import com.mercedesbenz.om.common.dto.response.ApiV1BwfpsOrderResponse;
import com.mercedesbenz.om.common.entity.AfabOrderQueue;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.BrandAdditionalOrderInfo;
import com.mercedesbenz.om.common.entity.Configuration;
import com.mercedesbenz.om.common.entity.Country;
import com.mercedesbenz.om.common.entity.CustomerInfo;
import com.mercedesbenz.om.common.entity.DeliveryLocation;
import com.mercedesbenz.om.common.entity.IbisNumberMapping;
import com.mercedesbenz.om.common.entity.MasterData;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.entity.OrderConfirmationStatus;
import com.mercedesbenz.om.common.entity.OrderOriginator;
import com.mercedesbenz.om.common.entity.OrderRequestValidation;
import com.mercedesbenz.om.common.entity.OrderStatus;
import com.mercedesbenz.om.common.entity.Session;
import com.mercedesbenz.om.common.entity.ZwangsVerbindung;
import com.mercedesbenz.om.common.entity.enumerated.OrganizationLevel;
import com.mercedesbenz.om.common.entity.enumerated.StatusState;
import com.mercedesbenz.om.common.entity.json.TargetCountry;
import com.mercedesbenz.om.common.entity.json.VehicleContracts;
import com.mercedesbenz.om.common.enumeration.AbhType;
import com.mercedesbenz.om.common.enumeration.ConfirmationStatus;
import com.mercedesbenz.om.common.enumeration.QueueType;
import com.mercedesbenz.om.common.exception.BuildabilityCheckException;
import com.mercedesbenz.om.common.exception.BwfpsBuildabilityCheckException;
import com.mercedesbenz.om.common.exception.BwfpsEcktypeNotFoundException;
import com.mercedesbenz.om.common.exception.BwfpsOrderNotBuildableException;
import com.mercedesbenz.om.common.exception.CesarMandatoryFieldException;
import com.mercedesbenz.om.common.exception.CesarOrderRequestException;
import com.mercedesbenz.om.common.exception.ChangeRequestedDeliveryDateValidationException;
import com.mercedesbenz.om.common.exception.ColourCodeNotFoundValidationException;
import com.mercedesbenz.om.common.exception.ConfigurationNotFoundException;
import com.mercedesbenz.om.common.exception.ConflictedCodeValidationException;
import com.mercedesbenz.om.common.exception.DuplicateCodeValidationException;
import com.mercedesbenz.om.common.exception.EntityNotFoundException;
import com.mercedesbenz.om.common.exception.IncompleteCustomerInfoException;
import com.mercedesbenz.om.common.exception.InvalidCodeFormatValidationException;
import com.mercedesbenz.om.common.exception.LiefDatNotBetweenPortfolioValidityException;
import com.mercedesbenz.om.common.exception.MissingMandatoryCodeValidationException;
import com.mercedesbenz.om.common.exception.MissingRequiredArgumentException;
import com.mercedesbenz.om.common.exception.OrderCreationInterruptedException;
import com.mercedesbenz.om.common.exception.OrderNotFoundException;
import com.mercedesbenz.om.common.exception.OrderRequestValidationInvalidException;
import com.mercedesbenz.om.common.exception.OrderValidationException;
import com.mercedesbenz.om.common.exception.PayloadCreationException;
import com.mercedesbenz.om.common.exception.PortfolioHiddenValidationException;
import com.mercedesbenz.om.common.exception.PortfolioModelArchivedException;
import com.mercedesbenz.om.common.exception.PortfolioNotActiveValidationException;
import com.mercedesbenz.om.common.exception.PortfolioNotBuildableValidationException;
import com.mercedesbenz.om.common.exception.PortfolioValidationException;
import com.mercedesbenz.om.common.exception.PresentInvalidCodeValidationException;
import com.mercedesbenz.om.common.exception.PriceInformationValidationException;
import com.mercedesbenz.om.common.exception.RegularBadRequestException;
import com.mercedesbenz.om.common.exception.RemovedAddedCodeValidationException;
import com.mercedesbenz.om.common.exception.RequestedDeliveryDateValidationException;
import com.mercedesbenz.om.common.exception.RmhBuildabilityCheckException;
import com.mercedesbenz.om.common.exception.RmhOrderValidationException;
import com.mercedesbenz.om.common.kafka.producer.BaseKafkaProducer;
import com.mercedesbenz.om.common.kafka.property.KafkaProperty;
import com.mercedesbenz.om.common.mapper.BuildabilityMapper;
import com.mercedesbenz.om.common.mapper.OptionMapper;
import com.mercedesbenz.om.common.mapper.OrderMapper;
import com.mercedesbenz.om.common.mapper.OrderOptionMapper;
import com.mercedesbenz.om.common.notification.event.impl.NewIbisNumberRequiredNotificationEvent;
import com.mercedesbenz.om.common.notification.event.impl.WarningNewIbisNumberRequiredNotificationEvent;
import com.mercedesbenz.om.common.notification.service.NotificationService;
import com.mercedesbenz.om.common.property.BwfpsProperty;
import com.mercedesbenz.om.common.repository.AfabOrderQueueRepository;
import com.mercedesbenz.om.common.repository.BrandRepository;
import com.mercedesbenz.om.common.repository.CustomerInfoRepository;
import com.mercedesbenz.om.common.repository.IbisNumberMappingRepository;
import com.mercedesbenz.om.common.repository.OrderConfirmationStatusRepository;
import com.mercedesbenz.om.common.repository.OrderRepository;
import com.mercedesbenz.om.common.repository.OrderRequestValidationRepository;
import com.mercedesbenz.om.common.repository.VanDCDataRepository;
import com.mercedesbenz.om.common.repository.projection.CountPerMonthProjection;
import com.mercedesbenz.om.common.service.AbhScopeService;
import com.mercedesbenz.om.common.service.AutomatedOrderTransmissionService;
import com.mercedesbenz.om.common.service.BrandOrderInfoService;
import com.mercedesbenz.om.common.service.BrandService;
import com.mercedesbenz.om.common.service.BuildabilityService;
import com.mercedesbenz.om.common.service.CcsService;
import com.mercedesbenz.om.common.service.CountryService;
import com.mercedesbenz.om.common.service.DeliveryLocationService;
import com.mercedesbenz.om.common.service.MasterDataService;
import com.mercedesbenz.om.common.service.NstMappingService;
import com.mercedesbenz.om.common.service.OrderOriginatorService;
import com.mercedesbenz.om.common.service.OrderService;
import com.mercedesbenz.om.common.service.OrderStatusService;
import com.mercedesbenz.om.common.service.PkwEcktypeService;
import com.mercedesbenz.om.common.service.PriceProtectionService;
import com.mercedesbenz.om.common.service.SessionService;
import com.mercedesbenz.om.common.service.ZwangsVerbindungService;
import com.mercedesbenz.om.common.util.BaumusterUtils;
import com.mercedesbenz.om.common.util.ConfigurationUtils;
import com.mercedesbenz.om.common.util.DateUtils;
import com.mercedesbenz.om.common.util.LogUtil;
import com.mercedesbenz.om.common.util.MarketUtils;
import com.mercedesbenz.om.common.util.MasterDataPortfolioUtils;
import com.mercedesbenz.om.common.util.ModelUtils;
import com.mercedesbenz.om.common.util.NetPriceCalculatorUtil;
import com.mercedesbenz.om.common.util.OmConstants;
import com.mercedesbenz.om.common.util.OrderMatchingUtils;
import com.mercedesbenz.om.common.util.OrderStatusUtils;
import com.mercedesbenz.om.common.util.PriceUtils;
import com.mercedesbenz.om.common.util.SalesOrderUtils;
import com.mercedesbenz.om.common.util.ValidationUtils;
import com.mercedesbenz.om.common.validator.OrderAmendmentValidator;

import jakarta.persistence.PersistenceException;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;


@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

  private final OrderStatusService orderStatusService;
  private final OrderOriginatorService orderOriginatorService;
  private final OrderRepository repository;
  private final PriceProtectionService priceProtectionService;
  private final BrandService brandService;
  private final MasterDataService masterDataService;
  private final CcsService ccsService;
  private final OrderStatusService statusService;
  private final DeliveryLocationService deliveryLocationService;
  private final BuildabilityService buildabilityService;
  private final SessionService sessionService;
  private final BwfpsProperty bwfpsProperty;
  private final ZwangsVerbindungService zwangsVerbindungService;
  private final PkwEcktypeService pkwEcktypeService;
  private final IbisNumberMappingRepository ibisNumberMappingRepository;
  private final NotificationService notificationService;
  private final AbhScopeService abhScopeService;
  private final BrandRepository brandRepository;
  private final OrderRequestValidationRepository orderRequestValidationRepository;
  private final Gson gson;
  private final CountryService countryService;
  private final CustomerInfoRepository customerInfoRepository;
  private final KafkaProperty kafkaProperty;
  private final BaseKafkaProducer producer;
  private final AutomatedOrderTransmissionService automatedOrderTransmissionService;
  private final BrandOrderInfoService brandOrderInfoService;
  private final VanDCDataRepository vanDCDataRepository;
  private final AfabOrderQueueRepository afabOrderQueueRepository;
  private final SessionFactory sessionFactory;
  private final NstMappingService nstMappingService;
  private final OrderConfirmationStatusRepository orderConfirmationStatusRepository;
  private static final int MAX_ORDER_NUMBER_LENGTH = 34;
  private static final String MASTERDATA_NOT_FOUND = "No entry found in master data with ecktype {}";

  @Override
  public Order findById(long id) {
    return repository.findById(id)
                     .orElseThrow(() -> new OrderNotFoundException(id));
  }

  @Override
  public List<Order> findByBrandId(long id) {
    return repository.findAllByActiveAndBrand_Id(ACTIVE, id);
  }

  @Override
  public List<Order> findByBrandIdAndInCommissionRange(long brandId,
      long commissionNumberFrom,
      long commissionNumberTo) {
    return repository.findByBrandIdAndInCommissionNumberRange(brandId, commissionNumberFrom,
        commissionNumberTo);
  }

  @Override
  public Page<Order> findAllByExternalReferenceNumberAndVisible(String externalReferenceNumber,
      boolean visible, String customerNumber,
      int page, int pageSize, String sort, String direction) {
    var brand = brandService.findByCustomerNumber(customerNumber);
    LogUtil.setBrandIdTag(brand.getId());
    log.info("Brand: {} is retrieved", brand.getName());
    var response = repository.findAllActiveByExternalReferenceNumberAndBrandCustomerNumberAndVisible(
        ACTIVE,
        externalReferenceNumber, visible, customerNumber,
        PageRequest.of(page - 1, pageSize,
            Sort.by(Sort.Direction.fromString(direction.toUpperCase()), sort)))
            .map(this::setVinAndStatus);
    log.info("{} entries were retrieved", response.getTotalElements());
    return response;
  }

  @Override
  public List<Order> findAllByExternalReferenceNumberAndVisible(String externalReferenceNumber,
      boolean visible, String customerNumber) {
    return repository.findAllActiveByExternalReferenceNumberAndBrandCustomerNumberAndVisible(ACTIVE,
        externalReferenceNumber, visible, customerNumber);
  }

  @Override
  public Order findByNumberAndVisible(String number, String customerNumber, boolean visible) {
    var brand = brandService.findByCustomerNumber(customerNumber);
    LogUtil.setBrandIdTag(brand.getId());
    log.info("Brand: {} is retrieved", brand.getName());
    var response = repository.findByNumberAndBrand_CustomerNumberAndVisible(number, customerNumber,
                                 visible)
                             .orElseThrow(() -> new OrderNotFoundException("number: " + number));
    log.info("Order with id: {} is retrieved", response.getId());
    return setVinAndStatus(response);
  }

  public Order setVinAndStatus(Order order) {
    /* setting vin inside vehicle configuration */
    var config = order.getVehicleConfiguration();
    if(config != null) {
      config.setVin(order.getVin());
      order.setVehicleConfiguration(config);
      log.info("Setting VIN completed");
    }

    /* setting status for further transparency reverted back as not needed
    for prod deployment please add it after prod deployment on Monday 9 Dec 2024*/
    var orderStatus = order.getStatus();
    if(orderStatus != null) {
      var orderState = orderStatus.getState();
      if (orderState.equals(StatusState.INVALID_ORDER) ||
              orderState.equals(StatusState.NOT_BUILDABLE)) {
        orderStatus.setExternalDescription(orderStatus.getDescription());
        orderStatus.setExternalColor(orderStatus.getColor());
        log.info("Updating External Description and External Color as order state is: {}", orderState.name());
      }
      order.setStatus(orderStatus);
    }
    return order;
  }



  @Override
  public Order update(String number, String customerNumber, ApiV1OrderRequest request) {
    var foundOrder = repository.findByNumberAndBrand_CustomerNumber(number, customerNumber)
                               .orElseThrow(() -> new OrderNotFoundException("number: " + number));
    LogUtil.setInternalIdTag(foundOrder.getId()
                                       .toString());
    LogUtil.setBrandIdTag(foundOrder.getBrand()
                                    .getId());
    var response = process(foundOrder, request, customerNumber, Boolean.TRUE);
    LogUtil.logEnd();
    return response;
  }

  @Override
  public Order create(String customerNumber, ApiV1OrderRequest request) {
    var brand = brandService.findByCustomerNumber(customerNumber);
    log.info("Order create request is for brand: {}", brand.getName());
    LogUtil.setBrandIdTag(brand.getId());
    var order = OrderMapper.INSTANCE.toModel(request);
    var createdOrder = process(order, request, customerNumber, Boolean.FALSE);
    if (!isOrderMatchingFailed(createdOrder)) {
      log.info("Automated order transmission started");
      automatedOrderTransmissionService.transmitOrders(brand.getId(), List.of(createdOrder));
      log.info("Automated order transmission completed");
    }
    setVinAndStatus(createdOrder);
    return repository.save(createdOrder);
  }

  @Override
  public Order create(String customerNumber, ApiV1RmhOrderRequest request) {
    var order = OrderMapper.INSTANCE.toModel(request);
    var createdOrder = process(order, request, customerNumber);
    LogUtil.logEnd();
    if (!isOrderMatchingFailed(createdOrder)) {
    	automatedOrderTransmissionService.transmitOrders(createdOrder.getBrand().getId(), List.of(createdOrder));
    }
    return createdOrder;
  }

  @Override
  @Transactional
  public List<Order> createFromMasterData(MasterDataOrderRequest request) {
    var masterData = masterDataService.findById(request.getMasterDataId());
    var brand = masterData.getBrand();
    LogUtil.setExternalIdTag(masterData.getPortfolioId()
                                       .toString());
    LogUtil.setBrandIdTag(brand.getId());

    var pricingDate = priceProtectionService.getPricingDate(brand,
        request.getRequestedDeliveryDate(), LocalDate.now());

    var ccsResponse = fetchBaseVehicleInformation(
        masterData.getBaumuster(),
        masterData.getNst(),
        !brand.isOrganizationLevelDE() ? brand.getTargetMarket() : getMarket(request.getLanguage(),
            masterData.getCountry()
                      .getIsoCountryCode(),
            brand.getParsedTargetMarket()),
        request.getRequestedDeliveryDate()
               .toString(), pricingDate.toString());
    var orders = setStatusAndSave(range(0, request.getVehiclesToOrder())
        .mapToObj(i -> fromMasterData(request, masterData, brand,
            ccsResponse))
        .collect(Collectors.toList()));
    LogUtil.logEnd();
    return orders;
  }
  
  @Override
  @Transactional
	public List<Order> createClone(SessionOrderRequest request) {

	  var session = sessionService.findById(request.getId());
	  var externalOrderIds =  expandRanges(request.getExternalOrderId());
 
		var count = repository.countAllByExternalOrderIdIn(externalOrderIds);
		if (count > 0) {
			throw new OrderValidationException(false, "External Order ID(s) already exist(s) in the system");
		}

		if (isNotEmpty(request.getExternalOrderId()) && externalOrderIds.size() != request.getVehiclesToOrder()) {
			throw new OrderValidationException(false, "Mismatch between External Order ID(s) and volume");
		}

    if (nonNull(session.getBrand())) {
      LogUtil.setBrandIdTag(session.getBrand()
                                   .getId());
    }
    var portfolio = session.getMasterData();

    if (nonNull(portfolio.getPortfolioId())) {
      LogUtil.setExternalIdTag(portfolio.getPortfolioId()
                                        .toString());
    }

    if ((TEMPLATES.getTypeId() == portfolio.getType()) && nonNull(
        portfolio.getParentMasterData())) {
      if (!portfolio.getParentMasterData()
                    .isActive()) {
        throw new PortfolioModelArchivedException();
      } else if (portfolio.isHidden()) {
        throw new PortfolioHiddenValidationException("The Portfolio Model has been deactivated");
      }
    } else if (SALES_TYPES.getTypeId() == portfolio.getType()) {
      if (!portfolio.isActive()) {
        throw new PortfolioModelArchivedException();
      } else if (portfolio.isHidden()) {
        throw new PortfolioHiddenValidationException("The Portfolio Model has been deactivated");
      }
    }
    var brand = session.getBrand();
    var isUkBrand = brand.isOrganizationLevelUk();

    CustomerInfo customerInfo = null;
    if (isUkBrand) {
      customerInfo = customerInfoRepository.findByBrandId(brand.getId());
      if (!validateCustomerInfo(customerInfo)) {
        throw new IncompleteCustomerInfoException();
      }
    }

    if (portfolio.getPlannedVolume() != null && portfolio.getPlannedVolume() > 0) {
      var consumedVolume = portfolio.getConsumedVolume();
      var remainingVolume = portfolio.getPlannedVolume() - consumedVolume;

      if (request.getVehiclesToOrder() > remainingVolume) {
        throw new OrderValidationException(
            "No volumes left for the current portfolio model. Please contact your key account manager.");
      }
    }

    var today = LocalDate.now();
    var baumuster = portfolio.getBaumuster();
    var requestedDeliveryDate = session.getRequestDeliveryDate();
    
     buildabilityService.validateRequestedDeliveryDate(brand.getId(), session.getRange(),
    	            requestedDeliveryDate);
    
    var pricingDate = priceProtectionService.getPricingDate(brand, requestedDeliveryDate, today);

    var configurationDate = isUkBrand ? portfolio.getConfigurationDate().toString()
            : requestedDeliveryDate.toString();

    var baseVehicleInformation = fetchBaseVehicleInformation(
            baumuster,
            portfolio.getNst(),
            !brand.isOrganizationLevelDE() ? brand.getTargetMarket() : getMarket(request.getLanguage(),
                    portfolio.getCountry()
                            .getIsoCountryCode(), brand.getParsedTargetMarket()),
            configurationDate , pricingDate.toString());

    DeliveryLocation deliveryLocation;
    if (!isUkBrand) {
      deliveryLocation = resolveActiveDeliveryLocation(portfolio.getDeliveryLocation(),baumuster, brand.getId());
    }
    else
      deliveryLocation = null;
    var orginator = orderOriginatorService.findByCode(OmConstants.UI);
    var brandAdditionalOrderInfo = brandOrderInfoService.getOrderTransmissionSettings(brand.getId());

    var orders = range(0, request.getVehiclesToOrder())
        .mapToObj(i -> this.process(
            request,
            isNotEmpty(externalOrderIds) ? externalOrderIds.get(i) :  null,
            portfolio, session, baseVehicleInformation,
                deliveryLocation, orginator, brandAdditionalOrderInfo, pricingDate,false))
        .toList();

    if (brand.isSellingOrganizationMOC()) {
      var orderReqDtos=prepareCesarOrderRequest(customerInfo, session, portfolio, orders, request);
      validateRequest(orderReqDtos,request,portfolio,orders);
    } else {
      if(BWFPS.equalsIgnoreCase(brand.getName())) {
        orders.forEach(
                order -> abhScopeService.create(order, order.getInitConfig()
                        .getVehicleConfigurationEquipments()));
      }
    }
    LogUtil.logEnd();
	
	var transmitOrders = orders.stream().filter(order ->
	          !isOrderMatchingFailed(order)).toList();
	automatedOrderTransmissionService.transmitOrders(brand.getId(), transmitOrders);
	
    return orders;
  
	}

  // TODO
  @Transactional
  @Override
  public List<Order> create(SessionOrderRequest request) {
	  var session = sessionService.findById(request.getId());
	  var externalOrderIds =  expandRanges(request.getExternalOrderId());

		var count = repository.countAllByExternalOrderIdIn(externalOrderIds);
		if (count > 0) {
			throw new OrderValidationException(false, "External Order ID(s) already exist(s) in the system");
		}

		if (isNotEmpty(request.getExternalOrderId()) && externalOrderIds.size() != request.getVehiclesToOrder()) {
			throw new OrderValidationException(false, "Mismatch between External Order ID(s) and volume");
		}

    if (nonNull(session.getBrand())) {
      LogUtil.setBrandIdTag(session.getBrand()
                                   .getId());
    }
    var portfolio = session.getMasterData();

    if (nonNull(portfolio.getPortfolioId())) {
      LogUtil.setExternalIdTag(portfolio.getPortfolioId()
                                        .toString());
    }

    if ((TEMPLATES.getTypeId() == portfolio.getType()) && nonNull(
        portfolio.getParentMasterData())) {
      if (!portfolio.getParentMasterData()
                    .isActive()) {
        throw new PortfolioModelArchivedException();
      } else if (portfolio.isHidden()) {
        throw new PortfolioHiddenValidationException("The Portfolio Model has been deactivated");
      }
    } else if (SALES_TYPES.getTypeId() == portfolio.getType()) {
      if (!portfolio.isActive()) {
        throw new PortfolioModelArchivedException();
      } else if (portfolio.isHidden()) {
        throw new PortfolioHiddenValidationException("The Portfolio Model has been deactivated");
      }
    }
    var brand = session.getBrand();
    var isUkBrand = brand.isOrganizationLevelUk();
    var isSpain=brand.isOrganizationLevelEs();
    var isDE=brand.isOrganizationLevelDE();

    CustomerInfo customerInfo = null;
    if (isUkBrand || isSpain) {
      customerInfo = customerInfoRepository.findByBrandId(brand.getId());
      if (isUkBrand && !validateCustomerInfo(customerInfo)) {
        throw new IncompleteCustomerInfoException();
	} else if (isSpain) {
		List<String> emptyFields = new ArrayList<>();
		ValidationUtils.validateCustomerInfo(emptyFields, customerInfo);
		if (!emptyFields.isEmpty()) {
			throw new IncompleteCustomerInfoException(OmConstants.EMPTY, String.join(OmConstants.COMMA, emptyFields));
		}
	}
   }

    if (portfolio.getPlannedVolume() != null && portfolio.getPlannedVolume() > 0) {
      var consumedVolume = portfolio.getConsumedVolume();
      var remainingVolume = portfolio.getPlannedVolume() - consumedVolume;

      if (request.getVehiclesToOrder() > remainingVolume) {
        throw new OrderValidationException(
            "No volumes left for the current portfolio model. Please contact your key account manager.");
      }
    }

    var today = LocalDate.now();
    var baumuster = portfolio.getBaumuster();
    var requestedDeliveryDate = session.getRequestDeliveryDate();

     buildabilityService.validateRequestedDeliveryDate(brand.getId(), session.getRange(),
    	            requestedDeliveryDate);

    var pricingDate = getPricingDate(brand,requestedDeliveryDate,today,isSpain,portfolio) ;

    var configurationDate = isUkBrand || isSpain ? portfolio.getConfigurationDate().toString()
            : requestedDeliveryDate.toString();

    var baseVehicleInformation = fetchBaseVehicleInformation(
            baumuster,
            portfolio.getNst(),
            !brand.isOrganizationLevelDE() ? brand.getTargetMarket() : getMarket(request.getLanguage(),
                    portfolio.getCountry()
                            .getIsoCountryCode(), brand.getParsedTargetMarket()),
            configurationDate , pricingDate.toString());

    DeliveryLocation deliveryLocation;
	if (isDE) {
		deliveryLocation = resolveActiveDeliveryLocation(portfolio.getDeliveryLocation(), baumuster, brand.getId());
	}
	else if (isSpain) {
		deliveryLocation = nonNull(portfolio.getDeliveryLocation()) ? portfolio.getDeliveryLocation()
				: deliveryLocationService.findByBrandId(brand.getId());
	} else {
		deliveryLocation = null;
	}


    var orginator = orderOriginatorService.findByCode(OmConstants.UI);
    var brandAdditionalOrderInfo = brandOrderInfoService.getOrderTransmissionSettings(brand.getId());

    var orders = range(0, request.getVehiclesToOrder())
        .mapToObj(i -> this.process(
            request,
            isNotEmpty(externalOrderIds) ? externalOrderIds.get(i) :  null,
            portfolio, session, baseVehicleInformation,
                deliveryLocation, orginator, brandAdditionalOrderInfo, pricingDate,false))
        .toList();

    if (brand.isSellingOrganizationMOC()) {
      var orderReqDtos=prepareCesarOrderRequest(customerInfo, session, portfolio, orders, request);
      validateRequest(orderReqDtos,request,portfolio,orders);
      triggerCesar(orderReqDtos);
    } else if(isSpain) {
    	prepareCesarRequestAndTriggerCesarForES(orders,customerInfo,brandAdditionalOrderInfo,portfolio);
    }
    else {
      if(BWFPS.equalsIgnoreCase(brand.getName())) {
        orders.forEach(
                order -> abhScopeService.create(order, order.getInitConfig()
                        .getVehicleConfigurationEquipments()));
      }
    }
    LogUtil.logEnd();

	if (isDE) {
		var transmitOrders = orders.stream().filter(order -> !isOrderMatchingFailed(order)).toList();
		automatedOrderTransmissionService.transmitOrders(brand.getId(), transmitOrders);
	}

    return orders;
  }

	private void prepareCesarRequestAndTriggerCesarForES(List<Order> orders, CustomerInfo customerInfo,BrandAdditionalOrderInfo brandAdditionalOrderInfo, MasterData masterData) {
		validateFields(masterData);
		automatedOrderTransmissionService.transmitOrdersToCesar(brandAdditionalOrderInfo, orders,customerInfo);
}

	private void validateFields(MasterData masterData) {
		List<String> emptyFields = new ArrayList<>();
		ValidationUtils.validateFields(emptyFields,masterData);
		if (!emptyFields.isEmpty()) {
			throw new CesarMandatoryFieldException(EMPTY, String.join(OmConstants.COMMA, emptyFields));
		}
	}

	private LocalDate getPricingDate(Brand brand, LocalDate requestedDeliveryDate, LocalDate today, boolean isSpain, MasterData portfolio) {
		if(isSpain) {
			return portfolio.getPricingDate();
		}else {
			return priceProtectionService.getPricingDate(brand, requestedDeliveryDate, today);
		}
}

	public void validateRequest(List<OrderRequestDto> orderReqDtos, SessionOrderRequest request,
			MasterData portfolio, List<Order> orders) {
		if (orderReqDtos.isEmpty() || isNotValidRequest(orderReqDtos.get(0))) {
			throw new PayloadCreationException();
		} else {
			if (portfolio.getPlannedVolume() != null && portfolio.getPlannedVolume() > 0) {
				var consumedVolume = portfolio.getConsumedVolume();
				portfolio.setConsumedVolume(consumedVolume + request.getVehiclesToOrder());
				masterDataService.save(portfolio);
			}
			if (Boolean.FALSE.equals(request.getIsBulkOrder())) {
				setStatusAndSave(orders);
			}
		}
	}

	public void triggerCesar(List<OrderRequestDto> orderReqDtos) {
	     orderReqDtos.forEach(orderRequest -> {
	           RecordMetadata data = producer.produce(orderRequest, kafkaProperty.produce()
	                                                                             .cesar()
	                                                                             .topic(), null, Map.of());
	           if (data == null) {
	             throw new CesarOrderRequestException();
	           }
	         });
	}


public List<OrderRequestDto> prepareCesarOrderRequest(CustomerInfo customerInfo, Session session,
      MasterData portfolio, List<Order> orders, SessionOrderRequest request) {
    List<OrderRequestDto> orderReqDtos = new ArrayList<>();
    orders.forEach(order -> {
      order.setTransferRequestTimestamp(Instant.now());
      var requestDeliveryDate = session.getRequestDeliveryDate();
      var rpdDate = Objects.nonNull(requestDeliveryDate)
          ? requestDeliveryDate.minusDays(OmConstants.RPD_DAYS_RANGE_VALUE) : null;
      order.setDealerOrderNumber(repository.getdealerOrderNumber(DEALER_ORDER_SEQUENCE_NAME));
      var orderRequest = OrderRequestDto.builder()
                                        .systemID(OmConstants.OR_SYSTEM_ID)
                                        .country(ofNullable(portfolio.getCountry())
                                            .map(Country::getIsoCountryCode)
                                            .orElse(null))
                                        .plant(OmConstants.GB_PLANT_ID)
                                        .orderInfo(OrderInfo.builder()
                                                            .customerOrderNumber(
                                                                order.getExternalReferenceNumber())
                                                            .orderCurrencyUnit(getCurrency(
                                                                order.getVehicleConfiguration()))
                                                            .languageKey(
                                                                getLanguageKey(order.getBrand()))
                                                            .customerSoldToParty(
                                                                ofNullable(customerInfo)
                                                                    .map(customer -> format(PERCENT_ZERO_TEN_DEE,
                                                                        parseInt(
                                                                            customerInfo.getDealer())))
                                                                    .orElse(null))
                                                            .shipToParty(
                                                                ofNullable(customerInfo)
                                                                    .map(customer -> format(PERCENT_ZERO_TEN_DEE,
                                                                        parseInt(
                                                                            customerInfo.getFinalDestination())))
                                                                    .orElse(null))
                                                            .billToParty(
                                                                ofNullable(customerInfo)
                                                                    .map(customer -> format(PERCENT_ZERO_TEN_DEE,
                                                                        parseInt(
                                                                            customerInfo.getBillingAccount())))
                                                                    .orElse(null))
                                                            .payer(ofNullable(customerInfo)
                                                                .map(customer -> format(PERCENT_ZERO_TEN_DEE,
                                                                    parseInt(
                                                                        customerInfo.getBillingAccount())))
                                                                .orElse(null))
                                                            .vehicleUsage(
                                                                ofNullable(customerInfo)
                                                                    .map(
                                                                        CustomerInfo::getVehicleUsage)
                                                                    .orElse(null))
                                                            .rpdDate(rpdDate)
                                                            .rhdFrom(
                                                                Objects.nonNull(requestDeliveryDate)
                                                                    ? requestDeliveryDate : null)
                                                            .rhdTo(
                                                                Objects.nonNull(requestDeliveryDate)
                                                                    ? requestDeliveryDate.plusDays(
                                                                    OmConstants.RHD_DAYS_RANGE_VALUE)
                                                                    : null)
                                                            .lad(
                                                                Objects.nonNull(requestDeliveryDate)
                                                                    ? requestDeliveryDate.plusDays(
                                                                    OmConstants.LAD_DAYS_RANGE_VALUE)
                                                                    : null)
                                                            .dealerOrderNumber(
                                                                Optional.of(order)
                                                                        .map(
                                                                            dealerOrder -> String.valueOf(
                                                                                order.getDealerOrderNumber()))
                                                                        .orElse(null))
                                                            .weightOfAdditionalEquipment(
                                                                getDeltaWeight(session))
                                                            .pricingDate(ofNullable(portfolio)
                                                                .map(MasterData::getPricingDate)
                                                                .orElse(null))
                                                            .build())
                                        .configurationInfo(ConfigurationInfo.builder()
                                                                            .baumuster(

                                                                                portfolio.getBaumuster())

                                                                            .nationalExtension(

                                                                                portfolio.getNst())

                                                                            .baumusterDescription(

                                                                                order.getSalesReferenceName())

                                                                            .baumusterPrice(
                                                                                ofNullable(
                                                                                    portfolio.getConfiguration())
                                                                                    .filter(
                                                                                        f -> Objects.nonNull(
                                                                                            portfolio.getConfiguration()
                                                                                                     .getBasePrice()))
                                                                                    .map(
                                                                                        config -> config.getBasePrice() )
                                                                                    .orElse(
                                                                                        null))
                                                                            .options(getOptions(
                                                                                session.getOptions()))
                                                                            .build())

                                        .build();

      orderReqDtos.add(orderRequest);
    });

   return orderReqDtos;
  }

  private boolean isNotValidRequest(OrderRequestDto orderReqDto) {
    OrderInfo orderInfo = orderReqDto.getOrderInfo();
    ConfigurationInfo configInfo = orderReqDto.getConfigurationInfo();
    if (Objects.nonNull(orderInfo) && Objects.nonNull(configInfo)) {
      return Objects.isNull(orderInfo.getCustomerOrderNumber())
             || isEmpty(orderReqDto.getCountry())
             || Objects.isNull(orderInfo.getRpdDate())
             || Objects.isNull(orderInfo.getOrderCurrencyUnit())
             || Objects.isNull(orderInfo.getLanguageKey())
             || Objects.isNull(orderInfo.getRhdFrom())
             || Objects.isNull(orderInfo.getRhdTo())
             || Objects.isNull(orderInfo.getDealerOrderNumber())
             || Objects.isNull(orderInfo.getPricingDate())
             || Objects.isNull(configInfo.getBaumuster())
             || Objects.isNull(configInfo.getBaumusterDescription())
             || Objects.isNull(configInfo.getNationalExtension())
             || Objects.isNull(configInfo.getBaumusterPrice());
    } else {
      return true;
    }
  }

  private String getDeltaWeight(Session session) {
    if (Objects.nonNull(session) && Objects.nonNull(session.getDeltaWeight()) && Objects.nonNull(
        session.getDeltaWeight()
               .getAmount())) {
      Long weight = (Long) session.getDeltaWeight()
                                  .getAmount()
                                  .longValue();
      return weight.toString();
    }
    return null;
  }

  private List<Options> getOptions(List<SelectableOptionCodeDto> options) {
    if (Objects.nonNull(options) && !options.isEmpty()) {
      return options.stream()
                    .filter(option -> Objects.nonNull(option)
                                      && !OmConstants.EXTRA_COSTS.equalsIgnoreCase(
                        option.getComponentType()))
                    .map(option -> Options.builder()
                                          .optionCode(option.getCode())
                                          .optionCodeType(getCodeType(option))
                                          .optionDescription(option.getName())
                                          .optionCodePrice(getOptionCodePrice(option))
                                          .optionSeries(getOptionSeries(option))
                                          .build())
                    .collect(Collectors.toList());
    }
    return Collections.emptyList();

  }

  private String getCodeType(SelectableOptionCodeDto option) {
    if (Objects.nonNull(option.getCodeType()) && Objects.nonNull(option.getLegacyCodeType())
        && OmConstants.ZERO_CODE_TYPE.equals(option.getCodeType())
        && OmConstants.LEGACY_CODE_TYPES_2.contains(option.getLegacyCodeType())) {
      return option.getLegacyCodeType();
    } else {
      return option.getCodeType();
    }
  }

  private Double getOptionCodePrice(SelectableOptionCodeDto option) {
    if (Objects.nonNull(option.getPriceInformation())
        && Objects.nonNull(option.getPriceInformation()
                                 .getNetPrice())) {
      return option.getPriceInformation()
                   .getNetPrice();
    }
    return null;
  }

  private String getOptionSeries(SelectableOptionCodeDto option) {
    String optionSeries = null;
    if (Objects.nonNull(option.getStandard()) && Objects.nonNull(option.getSelected())) {
      if (Boolean.TRUE.equals(option.getStandard())) {
        optionSeries = STANDARD;
      } else {
        optionSeries = SELECTED;
      }
      if (nonNull(option.getLegacyCodeType()) && CODES_TYPES_FOR_VARIENT_KEY.contains(option.getLegacyCodeType())) {
        optionSeries += VARIENT_KEY_1;
      } else if (COLOUR_CODE_TYPE.equals(option.getCodeType())) {
        optionSeries += VARIENT_KEY_2;
      }
    }
    return optionSeries;
  }

  private String getLanguageKey(Brand brand) {
    if (Objects.nonNull(brand) && Objects.nonNull(brand.getTargetMarket())) {
      return brand.getTargetMarket()
                  .split(OmConstants.UNDERSCORE)[0];
    }
    return null;
  }

  private String getCurrency(VehicleConfiguration vehicleConfiguration) {
    if (Objects.nonNull(vehicleConfiguration)
        && Objects.nonNull(
        vehicleConfiguration.getVehicleConfigurationEquipments())) {
      Optional<String> cuurency = vehicleConfiguration.getVehicleConfigurationEquipments()
                                                      .stream()
                                                      .filter(f -> Objects.nonNull(
                                                          f.getPriceInformation()))
                                                      .map(v -> v.getPriceInformation()
                                                                 .getCurrency())
                                                      .findFirst();
      if (cuurency.isPresent()) {
        return cuurency.get();
      }
    }
    return null;
  }

  public boolean validateCustomerInfo(CustomerInfo customerInfo) {
    if (isNull(customerInfo)) {
      return false;
    }

    return isNotBlank(customerInfo.getBillingAccount()) &&
           isNotBlank(customerInfo.getDealer()) &&
           isNotBlank(customerInfo.getFinalDestination()) &&
           isNotBlank(customerInfo.getVehicleUsage());
  }

  @Override
  public List<CountPerMonthProjection> countAllByBaumusterAndNstAndBrandIdAndColorAndPdi(
      String baumuster, String nst, long brandId, String color, int year) {
    return repository.countAllByBaumusterAndNstAndBrandIdAndColorAndPdi(baumuster, nst, brandId,
        color, year);
  }

  @Override
  public Order setStatusAndSave(Order order) {
    log.info("Status determination orders error reason: {}",
        Optional.ofNullable(order.getErrorReason())
                .orElse("no error"));
    OrderStatus status = statusService.determineStatus(order);
    log.info("Order with id={} has status={}", order.getId(), status.getState());   
    order.setStatus(status);
    updateOrderConfirmationStatus(order, status);
    return repository.save(order);
  }

  @Override
	public Order setStatusAndSaveForRestoreAmendment(Order order) {
		log.info("Status determination orders error reason: {}",
				Optional.ofNullable(order.getErrorReason()).orElse("no error"));
		OrderStatus status = statusService.determineStatus(order);
		log.info("Order with id={} has status={}", order.getId(), status.getState());
		order.setStatus(status);
		return repository.save(order);
	}
  
  @Override
  public List<Order> setStatusAndSave(List<Order> orders) {
	  orders.forEach(order -> {
	        OrderStatus status = orderStatusService.determineStatus(order);
	        order.setStatus(status);
	        updateOrderConfirmationStatus(order, status);
	    });
    return repository.saveAll(orders);
  }
  
	private void updateOrderConfirmationStatus(Order order, OrderStatus status) {
		if (!OrganizationLevel.DE.equals(order.getBrand().getOrganization().getOrganizationLevel())) {
			return;
		}
		if (isNull(order.getOrderConfirmationStatus()) && !ELIGIBLE_STATUS.contains(status.getState())) {
			return;
		}
		boolean hasOrderConfirmationFlag = order.getMetadata() != null && TRUE.equalsIgnoreCase(order.getMetadata().get(ORDER_CONFIRMATION_KEY));
		boolean isAOCTrigger = Boolean.TRUE.equals(order.getIsAOCTriggerEligible());

		if ((StatusState.FACTORY_ORDER_CONFIRMED.equals(status.getState()) || StatusState.CONFIG_CHANGED.equals(status.getState())) 
				&& !hasOrderConfirmationFlag) {
			order.setOrderConfirmationStatus(orderConfirmationStatusRepository.findByConfirmationStatus(ConfirmationStatus.NOT_SEND_TO_CUSTOMER.getStatus()));
		} else if (ELIGIBLE_STATUS.contains(status.getState()) && hasOrderConfirmationFlag && isAOCTrigger) {
			order.setOrderConfirmationStatus(orderConfirmationStatusRepository.findByConfirmationStatus(ConfirmationStatus.REQUEST_SENT.getStatus()));
		}else if(FAILED_STATUS.contains(status.getState()) && hasOrderConfirmationFlag && isAOCTrigger) {
			order.setOrderConfirmationStatus(orderConfirmationStatusRepository.findByConfirmationStatus(ConfirmationStatus.FAILED_ORDER_STATUS.getStatus()));
		}
	}


  @Override
  public List<Order> saveAll(List<Order> orders) {
    return repository.saveAll(orders);
  }

  private Order process(Order order, ApiV1OrderRequest request, String customerNumber, Boolean isUpdate) {
    var contractPartyId = ofNullable(request.getVehicleContracts())
        .map(VehicleContracts::getContractParty)
        .map(ContractPartyDto::getContractPartyId)
        .orElseThrow(() -> new MissingRequiredArgumentException(
            "contract party id is missing"));


    var consumingCountry = countryService
        .findByCountryCode(ofNullable
            (request.getConsumingMarket())
            .orElse(DE_MARKET_CODE));
    var isoCountryCode = consumingCountry.getIsoCountryCode();
    log.info("Contract Party Id: {}", contractPartyId, " & Country Code: " + isoCountryCode);

    validateCustomer(customerNumber, contractPartyId);
    log.info("Customer validation completed");
    validateDeltaWeight(order.getDeltaWeight());
    log.info("Delta Weight validation completed");
    validateExternalReferenceNumber(request.getExternalReferenceNumber(), isUpdate);
    log.info("External Reference Number validation completed");

    var brand = brandService.findByCustomerNumber(customerNumber);
    var masterData = masterDataService.fetchPortfolioByPortfolioIdAndBrandId(
        request.getPortfolioId(), brand.getId());
    log.info("Master Data with id: {} is retrieved", masterData.getId());
    LogUtil.setMasterDataIdTag(masterData.getId());
    
    /*var deliveryLocation = findDeliveryLocation(
        request.getDeliveryLocation()
               .getTosKey(),
        masterData.getBaumuster(),
        brand.getId());*/
    var deliveryLocation=  findDeliveryLocation(masterData.getBaumuster(), brand.getId() , EXCEPTION_TYPE_2);
    log.info("Delivery Location Name: {}", nonNull(deliveryLocation) ? deliveryLocation.getName():null);
    var vehicleConfiguration = order.getVehicleConfiguration();
    var today = LocalDate.now();

    order.setRequest(gson.toJson(request));
    order.setBrand(brand);
    order.setActive(OmConstants.ACTIVE);
    order.setValidatedOn(today);
    order.setOriginator(orderOriginatorService.findByCode(ORDERING_API));
    order.setIsLeasing(ofNullable(request.getIsLeasing())
        .orElse(OmConstants.DISABLED));
    order.setCreatedInAfab(Boolean.FALSE);
    order.setRequestedDeliveryWeek(ofNullable(request.getRequestedDeliveryWeek())
        .orElse(request.getVehicleContracts()
                       .getRequestedDeliveryDateTo()
                       .get(ChronoField.ALIGNED_WEEK_OF_YEAR)));

    order.setRequestedDeliveryDateFrom(
        request.getVehicleContracts()
               .getRequestedDeliveryDateFrom());
    order.setRequestedDeliveryDateTo(request.getVehicleContracts()
                                            .getRequestedDeliveryDateTo());

    log.info("Configuration Date: {}", request.getVehicleContracts().getRequestedDeliveryDateFrom());
    var pricingDate = priceProtectionService.getPricingDate(brand, request.getVehicleContracts()
                                                                          .getRequestedDeliveryDateFrom(),
        today);
    log.info("Pricing Date: {}", pricingDate);

    try {
      buildabilityService.check(
          request.getVehicleConfiguration()
                 .getVehicleConfigurationEquipments(),
          request.getTotalVehiclePrice(), request.getBaseVehiclePrice(),
          request.getVehicleContracts()
                 .getContractPrice(),
          request.getVehicleContracts()
                 .getRequestedDeliveryDateFrom(), request.getLanguage(),
          masterData, masterData.getDiscountEquipment(), masterData.getDiscountBaseVehicle(), brand,
          pricingDate, true, false, isoCountryCode);

      order.setBaumuster(masterData.getBaumuster());
      order.setNst(masterData.getNst());
      order.setCustomerModelName(masterData.getCustomerModelName());
      order.setSalesReferenceName(masterData.getSalesReferenceName());

      var date = request.getVehicleContracts()
                        .getRequestedDeliveryDateFrom()
                        .toString();
      var targetMarket = brand.getParsedTargetMarket();
      var options = vehicleConfiguration.getVehicleConfigurationEquipments();
      var configuration = fetchConfiguration(
              ConfigurationUtils.buildVehicleIdForVehicleConfigurationEquipment(ModelUtils.getModels(masterData.getBaumuster(), masterData.getNst()),
            		  !brand.isOrganizationLevelDE() ? brand.getTargetMarket() : getMarket(request.getLanguage(),
                              isoCountryCode,
                              targetMarket),
			                  request.getVehicleConfiguration()
			                         .getVehicleConfigurationEquipments()),
	              date,
	              pricingDate.toString());
      log.info("Fetch Configuration CCS Call completed");

      updateOptionsWithPricesFromCCSConfig(options, configuration, true);
      updateOptionsWithSecondLevelComponents(options, configuration);
      updateOptionsWithComponentType(options, configuration);
      log.info("Update Options completed");

      var baseVehicleInformation = fetchBaseVehicleInformation(
          masterData.getBaumuster(),
          masterData.getNst(),
          !brand.isOrganizationLevelDE() ? brand.getTargetMarket() : getMarket(request.getLanguage(),
              isoCountryCode,
              targetMarket),
          date, pricingDate.toString());
      log.info("Fetch Base Vehicle Configuration CCS Call completed");

      order.setConfigurationDate(request.getVehicleContracts().getRequestedDeliveryDateFrom());
      order.setPricingDate(pricingDate);
      updateVehicleConfiguration(baseVehicleInformation, vehicleConfiguration);
      order.setVehicleConfiguration(vehicleConfiguration);
      order.setInitConfig(vehicleConfiguration);
      order.setApprovedConfig(vehicleConfiguration);

      var basePrice = configuration.getBasePrice()
                                   .getNetPrice();
      var additionalOptionsPrice = calculateAdditionalOptionPrice(options);

      order.setCustomerModelName(masterData.getCustomerModelName());
      order.setSalesReferenceName(masterData.getSalesReferenceName());
      order.setBaseVehiclePrice(BigDecimal.valueOf(basePrice));
      order.setAdditionalOptionsPrice(additionalOptionsPrice);
      order.setTotalVehiclePrice(basePrice + additionalOptionsPrice);
      order.setNetVehiclePrice(BigDecimal.valueOf(request.getVehicleContracts()
                                                         .getContractPrice()));
      order.setTosKey(nonNull(deliveryLocation) ? deliveryLocation.getTosKey():null );
      order.setDeliveryLocationName(nonNull(deliveryLocation) ? deliveryLocation.getName():null);
      order.setDiscountBaseVehicle(Optional.of(masterData)
                                           .map(MasterData::getDiscountBaseVehicle)
                                           .orElse(OmConstants.ZERO));
      order.setDiscountEquipment(Optional.of(masterData)
                                         .map(MasterData::getDiscountEquipment)
                                         .orElse(OmConstants.ZERO));
      order.setDeliveryLocation(deliveryLocation);
      order.setCreatedInAfab(OmConstants.DISABLED);
      order.setIsValid(ACTIVE);
      order.setVisible(true);
      order.setPortfolioId(masterData.getPortfolioId());
      order.setTemplateName(masterData.getName());
      order.setConsumingMarket(consumingCountry.getCountryCode());

      repository.findByExternalReferenceNumberAndActive(order.getExternalReferenceNumber(), ACTIVE)
                .ifPresent(existing -> order.setId(existing.getId()));
      var isPreBookingApplicable = brand.isPrebooking() && isValidOrderingMarketForOrderMatching(brand.getAfabAreaCode());
      if(isPreBookingApplicable) {
        log.info(" The order is applicable for pre  booking.");
        var brandAdditionalOrderInfo = brandOrderInfoService.getOrderTransmissionSettings(brand.getId());
        if(brandAdditionalOrderInfo != null && brandAdditionalOrderInfo.getOrderMatching() != null) {
          var automatedOrderMatching = brandAdditionalOrderInfo.getOrderMatching().getAutomatedOrderMatching();
          var isOrderMatchingApplicable = automatedOrderMatching != null && automatedOrderMatching;
          if (isOrderMatchingApplicable) {
            log.info(ORDER_MATCHING_MSG);
            return preBookingOrderMatching(order, brandAdditionalOrderInfo,false);
          }
        }
      }
      if(!brand.isPrebooking()){
        order.setNumber(getCommissionNumber(brand, masterData.getBaumuster(), LocalDate.now().getYear()).orElse(null));
      }
      return setStatusAndSave(order);
    } catch (RuntimeException e) {
      order.setDiscountBaseVehicle(
          ofNullable(masterData.getDiscountBaseVehicle())
              .orElse(OmConstants.ZERO));
      order.setDiscountEquipment(
          ofNullable(masterData.getDiscountEquipment())
              .orElse(OmConstants.ZERO));
      order.setIsValid(OmConstants.DISABLED);
      order.setCreatedInAfab(OmConstants.DISABLED);
      order.getVehicleConfiguration()
           .setIsValid(OmConstants.DISABLED);
      order.getVehicleConfiguration()
           .setValidatedOn(today);
      order.getInitConfig()
           .setIsValid(OmConstants.DISABLED);
      order.getInitConfig()
           .setValidatedOn(today);
      order.getApprovedConfig()
           .setIsValid(OmConstants.DISABLED);
      order.getApprovedConfig()
           .setValidatedOn(today);
      order.setErrorReason(e.getMessage());
      order.setDeliveryLocation(deliveryLocation);
      order.setDeliveryLocationName(nonNull(deliveryLocation) ? deliveryLocation.getName():null);
      order.setBaumuster(masterData.getBaumuster());
      order.setNst(masterData.getNst());
      order.setCustomerModelName(masterData.getCustomerModelName());
      order.setAdditionalOptionsPrice(OmConstants.ZERO);
      order.setRequest(gson.toJson(request));
      order.setConsumingMarket(consumingCountry.getCountryCode());
      order.setPortfolioId(masterData.getPortfolioId());

      repository.findByExternalReferenceNumberAndActive(order.getExternalReferenceNumber(), ACTIVE)
                .ifPresent(existing -> order.setId(existing.getId()));

      if (e.getClass() == ColourCodeNotFoundValidationException.class
          || e.getClass() == InvalidCodeFormatValidationException.class
          || e.getClass() == DuplicateCodeValidationException.class
          || e.getClass() == PortfolioNotActiveValidationException.class
          || e.getClass() == PortfolioHiddenValidationException.class
          || e.getClass() == MissingMandatoryCodeValidationException.class
          || e.getClass() == PresentInvalidCodeValidationException.class) {
        order.setStatus(statusService.findStatusByState(StatusState.INVALID_ORDER));
        repository.save(order);
        LogUtil.logEnd("INVALID ORDER");
      } else if (e.getClass() == ConflictedCodeValidationException.class
                 || e.getClass() == RemovedAddedCodeValidationException.class) {
        order.setStatus(statusService.findStatusByState(StatusState.NOT_BUILDABLE));
        repository.save(order);
        LogUtil.logEnd("NOT BUILDABLE");
      } else {
        setStatusAndSave(order);
      }

      log.error(OmConstants.BUILDABILITY_CHECK_FAILED);
      throw e;
    }
  }

	private DeliveryLocation findDeliveryLocation(String portfolioBaumuster, Long brandId, String exceptionType) {
		try {
			return deliveryLocationService.findByBaumusterAndBrandId(portfolioBaumuster, brandId);
		} catch (Exception e) {
			 if (exceptionType.equals(EXCEPTION_TYPE_2)) {
				throw new OrderValidationException("Delivery location not valid");
			} else if (exceptionType.equals(EXCEPTION_TYPE_3)) {
				throw new RmhOrderValidationException("Delivery location not valid");
			}
		}
		return null;
	}

private void updateOptionsWithComponentType(List<VehicleConfigurationEquipmentDto> options,
      VehicleConfigDto configuration) {
    var componentTypesMap = configuration.getVehicleComponents()
                                         .stream()
                                         .filter(e -> nonNull(e.getComponentType()))
                                         .collect(Collectors.toMap(SelectableOptionCodeDto::getId,
                                             SelectableOptionCodeDto::getComponentType));

    options
        .forEach(requestOption -> {
          var optionId = requestOption.getCodeType()
                                      .concat(DASH)
                                      .concat(requestOption.getCode());
          requestOption.setComponentType(componentTypesMap.get(optionId));
        });
  }

  @SneakyThrows
  private Order process(Order order, ApiV1RmhOrderRequest request, String customerNumber) {
    var rmhData = request.getRmhData();
    var orderData = request.getOrderData();

    try {
      validateRmhOrder(customerNumber, rmhData, orderData);
    } catch (RuntimeException ex) {
      LogUtil.logEnd();
      throw new RmhOrderValidationException();
    }

    var brand = brandService.findByCustomerNumber(customerNumber);
    var masterData = masterDataService.fetchPortfolioByPortfolioIdAndBrandId(
        Optional.of(orderData)
                .map(OrderData::getDataCatalogId)
                .orElseThrow(() -> new RmhOrderValidationException("data catalog id is missing")),
        brand.getId());
    var today = LocalDate.now();

    var orderOriginator = orderOriginatorService.findByCode(ORDERING_API);

    var orderBuilder = order.toBuilder();
    var xmlMapper = XmlMapper.builder().addModule(new JavaTimeModule()).build();
    orderBuilder.brand(brand)
                .active(ACTIVE)
                .validatedOn(today)
                .originator(orderOriginator)
                .isLeasing(Boolean.FALSE)
                .createdInAfab(Boolean.FALSE)
                .request(xmlMapper.writeValueAsString(request));

    var tosKey = rmhData.getCatalogDeliveryLocations()
                        .stream()
                        .findFirst()
                        .map(
                            com.mercedesbenz.om.common.dto.request.rmh.DeliveryLocation::getDestinationKey)
                        .orElseThrow(() -> new RmhOrderValidationException(
                            "delivery location key is missing"));
   /* var deliveryLocation =
        deliveryLocationService.findLatestByTosKeyAndBrandAndBaumusterPrefix(tosKey,
                                   BaumusterUtils.first4Digits(masterData.getBaumuster()),
                                   brand.getId())
                               .orElseThrow(() -> new RmhOrderValidationException(
                                   "Delivery location not valid"));*/
    var deliveryLocation=  findDeliveryLocation(masterData.getBaumuster(), brand.getId(), EXCEPTION_TYPE_3);

    orderBuilder.requestedDeliveryWeek(orderData.getRequestedCustomerDeliveryDateTo()
                                                .get(ChronoField.ALIGNED_WEEK_OF_YEAR))
                .requestedDeliveryDateFrom(orderData.getRequestedCustomerDeliveryDateFrom())
                .requestedDeliveryDateTo(orderData.getRequestedCustomerDeliveryDateTo());

    repository.findByExternalReferenceNumberAndActive(order.getExternalReferenceNumber(), ACTIVE)
              .ifPresent(existing -> orderBuilder.id(existing.getId()));

    var pricingDate = priceProtectionService.getPricingDate(brand, request.getOrderData()
                                                                          .getRequestedCustomerDeliveryDateFrom(),
        today);

    try {
      var config = masterData.getConfiguration();
      var additionalOptionsPrice = config.getOptions()
                                         .stream()
                                         .filter(e -> ofNullable(e.getSelected())
                                             .orElse(false))
                                         .mapToDouble(e -> e.getPriceInformation()
                                                            .getNetPrice())
                                         .sum();
      var options = config.getOptions()
                          .stream()
                          .filter(e -> ofNullable(e.getSelected())
                              .orElse(false))
                          .map(OrderOptionMapper.INSTANCE::fromCcsOption)
                          .toList();

      var vehicleContracts = VehicleContracts.builder()
                                             .requestedDeliveryDateFrom(
                                                 orderData.getRequestedCustomerDeliveryDateFrom())
                                             .requestedDeliveryDateTo(
                                                 orderData.getRequestedCustomerDeliveryDateTo())
                                             .contractParty(ContractPartyDto.builder()
                                                                            .contractPartyId(
                                                                                rmhData.getCustomerNumber())
                                                                            .build())
                                             .contractPrice(
                                                 ofNullable(masterData.getFixedPrice())
                                                     .map(BigDecimal::doubleValue)
                                                     .orElse(ZERO))
                                             .build();
      var baseVehiclePrice = config.getBasePrice();
      var totalVehiclePrice = Double.sum(config.getBasePrice(), additionalOptionsPrice);

      buildabilityService.check(
          options, totalVehiclePrice, baseVehiclePrice, vehicleContracts.getContractPrice(),
          vehicleContracts.getRequestedDeliveryDateFrom(), OmConstants.GERMAN_LANGUAGE,
          masterData, masterData.getDiscountEquipment(), masterData.getDiscountBaseVehicle(), brand,
          pricingDate, true, false, brand.getParsedCountryIsoCode());

      orderBuilder.baumuster(masterData.getBaumuster())
                  .nst(masterData.getNst())
                  .customerModelName(masterData.getCustomerModelName())
                  .salesReferenceName(masterData.getSalesReferenceName());

      var date = orderData.getRequestedCustomerDeliveryDateFrom()
                          .toString();
      var targetMarket = brand.getParsedTargetMarket();

      var configuration = fetchConfiguration(
              config.getVehicleId(ModelUtils.getModels(masterData.getBaumuster(), masterData.getNst()),
            		  !brand.isOrganizationLevelDE() ? brand.getTargetMarket() : getMarket(GERMAN_LANGUAGE, targetMarket)),
              date,
              pricingDate.toString());

      updateOptionsWithPricesFromCCSConfig(options, configuration, true);
      updateOptionsWithSecondLevelComponents(options, configuration);
      updateOptionsWithComponentType(options, configuration);

      var baseVehicleInformation = fetchBaseVehicleInformation(
          masterData.getBaumuster(),
          masterData.getNst(),
          !brand.isOrganizationLevelDE() ? brand.getTargetMarket() : getMarket(GERMAN_LANGUAGE, targetMarket),
          date, pricingDate.toString());

      var vehicleConfiguration = VehicleConfiguration.builder()
                                                     .productGroup(
                                                         baseVehicleInformation.getProductGroup())
                                                     .brand(baseVehicleInformation.getBrand()
                                                                                  .getName())
                                                     .vehicleBody(
                                                         baseVehicleInformation.getVehicleBody()
                                                                               .getBodyName())
                                                     .vehicleClass(
                                                         baseVehicleInformation.getVehicleClass()
                                                                               .getClassName())
                                                     .modelYear(
                                                         baseVehicleInformation.getModelYear())
                                                     .modelName(baseVehicleInformation.getName())
                                                     .baureihe(baseVehicleInformation.getBaureihe())
                                                     .vehicleConfigurationEquipments(options)
                                                     .configurationId(
                                                         ConfigurationUtils.buildConfigurationId(
                                                             options))
                                                     .build();

      orderBuilder.initConfig(vehicleConfiguration)
                  .vehicleContracts(VehicleContracts.builder()
                                                    .contractParty(ContractPartyDto.builder()
                                                                                   .contractPartyId(
                                                                                       rmhData.getCustomerNumber())
                                                                                   .build())
                                                    .requestedDeliveryDateFrom(
                                                        order.getRequestedDeliveryDateFrom())
                                                    .requestedDeliveryDateTo(
                                                        order.getRequestedDeliveryDateTo())
                                                    .isLeasing(Boolean.FALSE)
                                                    .build());

      // identical to initial configuration
      orderBuilder.vehicleConfiguration(vehicleConfiguration)
                  .vehicleContracts(VehicleContracts.builder()
                                                    .contractParty(ContractPartyDto.builder()
                                                                                   .contractPartyId(
                                                                                       rmhData.getCustomerNumber())
                                                                                   .build())
                                                    .requestedDeliveryDateFrom(
                                                        order.getRequestedDeliveryDateFrom())
                                                    .requestedDeliveryDateTo(
                                                        order.getRequestedDeliveryDateTo())
                                                    .isLeasing(Boolean.FALSE)
                                                    .build());

      // identical to initial configuration
      orderBuilder.approvedConfig(vehicleConfiguration)
                  .vehicleContracts(VehicleContracts.builder()
                                                    .contractParty(ContractPartyDto.builder()
                                                                                   .contractPartyId(
                                                                                       rmhData.getCustomerNumber())
                                                                                   .build())
                                                    .requestedDeliveryDateFrom(
                                                        order.getRequestedDeliveryDateFrom())
                                                    .requestedDeliveryDateTo(
                                                        order.getRequestedDeliveryDateTo())
                                                    .isLeasing(Boolean.FALSE)
                                                    .build());

      var basePrice = configuration.getBasePrice()
                                   .getNetPrice();
      var netPrice = masterData.getFixedPrice();
      var calculateAdditionalOptionPrice = calculateAdditionalOptionPrice(options);

      orderBuilder
          .portfolioId(masterData.getPortfolioId())
          .templateName(masterData.getName())
          .customerModelName(masterData.getCustomerModelName())
          .salesReferenceName(masterData.getSalesReferenceName())
          .baseVehiclePrice(BigDecimal.valueOf(basePrice))
          .additionalOptionsPrice(calculateAdditionalOptionPrice)
          .totalVehiclePrice(basePrice + calculateAdditionalOptionPrice)
          .netVehiclePrice(netPrice)
          .tosKey(nonNull(deliveryLocation) ? deliveryLocation.getTosKey():null)
          .discountBaseVehicle(masterData.getDiscountBaseVehicle())
          .discountEquipment(masterData.getDiscountEquipment())
          .deliveryLocation(deliveryLocation)
          .deliveryLocationName(nonNull(deliveryLocation) ? deliveryLocation.getName():null)
          .deltaWeight(ofNullable(config.getDeltaWeight())
              .map(WeightDto::getAmount)
              .orElse(ZERO))
          .createdInAfab(OmConstants.DISABLED)
          .isValid(ACTIVE)
          .visible(true);
      var isPreBookingApplicable = brand.isPrebooking() && isValidOrderingMarketForOrderMatching(brand.getAfabAreaCode());
      if(isPreBookingApplicable) {
        log.info("The  order is applicable for pre booking ");
        var brandAdditionalOrderInfo = brandOrderInfoService.getOrderTransmissionSettings(brand.getId());
        if(brandAdditionalOrderInfo != null && brandAdditionalOrderInfo.getOrderMatching() != null) {
          var automatedOrderMatching = brandAdditionalOrderInfo.getOrderMatching().getAutomatedOrderMatching();
          var isOrderMatchingApplicable = automatedOrderMatching != null && automatedOrderMatching;
          if (isOrderMatchingApplicable) {
            log.info("The order is applicable for pre  booking through order matching");
            return preBookingOrderMatching(orderBuilder.build(), brandAdditionalOrderInfo, false);
          }
        }
      }
      return setStatusAndSave(orderBuilder.build());
    } catch (BuildabilityCheckException e) {
      orderBuilder
          .baumuster(masterData.getBaumuster())
          .nst(masterData.getNst())
          .customerModelName(masterData.getCustomerModelName())
          .discountBaseVehicle(OmConstants.ZERO)
          .discountEquipment(OmConstants.ZERO)
          .isValid(OmConstants.DISABLED)
          .createdInAfab(OmConstants.DISABLED)
          .errorReason(e.getMessage())
          .deliveryLocation(deliveryLocation)
          .deliveryLocationName(nonNull(deliveryLocation) ? deliveryLocation.getName():null)
          .additionalOptionsPrice(OmConstants.ZERO)
          .baseVehiclePrice(BigDecimal.ZERO)
          .totalVehiclePrice(ZERO)
          .vehicleContracts(VehicleContracts.builder()
                                            .contractParty(ContractPartyDto
                                                .builder()
                                                .contractPartyId(rmhData.getCustomerNumber())
                                                .build())
                                            .requestedDeliveryDateFrom(
                                                order.getRequestedDeliveryDateFrom())
                                            .requestedDeliveryDateTo(
                                                order.getRequestedDeliveryDateTo())
                                            .isLeasing(brand.isPrebooking())
                                            .build())
          .initConfig(VehicleConfiguration.builder()
                                          .isValid(false)
                                          .validatedOn(today)
                                          .build())
          .vehicleConfiguration(VehicleConfiguration.builder()
                                                    .isValid(false)
                                                    .validatedOn(today)
                                                    .build())
          .approvedConfig(VehicleConfiguration.builder()
                                              .isValid(false)
                                              .validatedOn(today)
                                              .build())
          .deltaWeight(ZERO);

      setStatusAndSave(orderBuilder.build());
      log.error(OmConstants.BUILDABILITY_CHECK_FAILED);
      throw new RmhBuildabilityCheckException(e.getMessage());
    }
  }

  private void validateRmhOrder(String customerNumber, RMHData rmhData, OrderData orderData) {
    var contractPartyId = Optional.of(rmhData)
                                  .map(RMHData::getCustomerNumber)
                                  .orElseThrow(() -> new MissingRequiredArgumentException(
                                      "customer number is missing"));

    validateCustomer(customerNumber, contractPartyId);
    validateExternalReferenceNumber(orderData.getExternalOrderId(), Boolean.FALSE);

    var externalReferenceNumber = Optional.of(orderData)
                                          .map(OrderData::getExternalOrderId)
                                          .orElseThrow(() -> new MissingRequiredArgumentException(
                                              "external order id  is missing"));
    validateExternalReferenceNumber(externalReferenceNumber, Boolean.FALSE);
  }

  private DeliveryLocation findDeliveryLocation(String tosKey, String baumuster, Long brandId) {
    return deliveryLocationService.findLatestByTosKeyAndBrandAndBaumusterPrefix(tosKey,
                                      BaumusterUtils.first4Digits(baumuster),
                                      brandId)
                                  .orElseThrow(() -> new OrderValidationException(
                                      "Delivery location not valid"));
  }

	public DeliveryLocation resolveActiveDeliveryLocation(DeliveryLocation portfolioDeliveryLocation,String portfolioBaumuster, long brandId) {
		DeliveryLocation deliveryLocation = null;
		try {
			deliveryLocation = nonNull(portfolioDeliveryLocation) ? portfolioDeliveryLocation
					: deliveryLocationService.findByBaumusterAndBrandId(portfolioBaumuster, brandId);
			if (!deliveryLocation.isActive()) {
				deliveryLocation = deliveryLocationService.findByBaumusterAndBrandId(portfolioBaumuster, brandId);
			}
		} catch (Exception e) {		
				throw new OrderValidationException(false,
						"Order cannot be placed due to missing delivery location, please contact your KAM.");		
		}
		return deliveryLocation;
	}

  private Order fromMasterData(MasterDataOrderRequest request, MasterData masterData, Brand brand,
      SalesRefConfigurationDto ccsResponse) {
    log.info("Create order from masterdata");
    var configuration = masterData.getConfiguration();
    var requestedDeliveryDate = request.getRequestedDeliveryDate();
    var options = selectableToOrderOptions(configuration.getOptions());
    var today = LocalDate.now();
    var basePrice = configuration.getBasePrice();
    var additionalOptionsPrice = calculateAdditionalOptionPrice(options);
    String baumuster = masterData.getBaumuster();
    var deliveryLocation=resolveActiveDeliveryLocation(masterData.getDeliveryLocation() , baumuster, brand.getId());
    var order = Order.builder()
                     .brand(brand)
                     .consumingMarket(request.getTargetCountry())
                     .initConfig(VehicleConfiguration.builder()
                                                     .vehicleConfigurationEquipments(options)
                                                     .build())
                     .vehicleConfiguration(VehicleConfiguration.builder()
                                                               .vehicleConfigurationEquipments(
                                                                   options)
                                                               .build())
                     .approvedConfig(VehicleConfiguration.builder()
                                                         .vehicleConfigurationEquipments(options)
                                                         .build())
                     .vehicleContracts(VehicleContracts.builder()
                                                       .requestedDeliveryDateFrom(
                                                           requestedDeliveryDate)
                                                       .requestedDeliveryDateTo(
                                                           requestedDeliveryDate)
                                                       .contractParty(ContractPartyDto.builder()
                                                                                      .contractPartyId(
                                                                                          brand.getCustomerNumber())
                                                                                      .build())
                                                       .contractPrice(
                                                           configuration.getContractPrice())
                                                       .isLeasing(Boolean.FALSE)
                                                       .build())
                     .deliveryLocation(deliveryLocation)
                     .active(OmConstants.ACTIVE)
                     .validatedOn(today)
                     .originator(orderOriginatorService.findByCode(OmConstants.UI))
                     .isLeasing(Boolean.FALSE)
                     .requestedDeliveryWeek(
                         requestedDeliveryDate.get(ChronoField.ALIGNED_WEEK_OF_YEAR))
                     .baseVehiclePrice(BigDecimal.valueOf(basePrice))
                     .additionalOptionsPrice(additionalOptionsPrice)
                     .totalVehiclePrice(basePrice + additionalOptionsPrice)
                     .netVehiclePrice(masterData.getFixedPrice())
                     .tosKey(Optional.of(deliveryLocation)
                                     .map(e -> deliveryLocation
                                                .getTosKey())
                                     .orElse(BLANK))
                     .deliveryLocationName(ofNullable(deliveryLocation)
                                     .map(DeliveryLocation:: getName)
                                     .orElse(BLANK))
                     .discountBaseVehicle(Optional.of(masterData)
                                                  .map(MasterData::getDiscountBaseVehicle)
                                                  .orElse(OmConstants.ZERO))
                     .discountEquipment(Optional.of(masterData)
                                                .map(MasterData::getDiscountEquipment)
                                                .orElse(OmConstants.ZERO))
                     .baumuster(baumuster)
                     .nst(masterData.getNst())
                     .requestedDeliveryDateFrom(requestedDeliveryDate)
                     .requestedDeliveryDateTo(requestedDeliveryDate)
                     .status(OrderStatusUtils.defaultOrderStatus())
                     .isValid(ACTIVE)
                     .createdInAfab(Boolean.FALSE)
                     .visible(true)
                     .portfolioId(masterData.getPortfolioId())
                     .templateName(masterData.getName())
                     .number(getCommissionNumber(brand, baumuster, LocalDate.now()
                                                                            .getYear()).orElse(
                         null))
                     .build();

    updateVehicleConfiguration(ccsResponse, order.getVehicleConfiguration());
    order.setInitConfig(order.getVehicleConfiguration());
    order.setApprovedConfig(order.getVehicleConfiguration());

    return order;
  }

  @Override
  public Optional<String> getCommissionNumber(Brand brand, String baumuster, int year) {
    try {
      log.info("Entering commission number generation for the brand : {}", brand.getName());
      if (brand.getName()
               .equalsIgnoreCase(OmConstants.SIXT)) {
        if (!(brand.isPrebooking())) {
          return Optional.of(this.generateCommissionNumber(baumuster, brand, year));
        } else if (Objects.nonNull(brand) && brand.isPrebooking()) {
          return Optional.empty();
        }
      } else if (!brand.getName().equalsIgnoreCase(OmConstants.SIXT)
                 && !brand.isPrebooking()) {
        return Optional.ofNullable(brandService.generateCommissionNumber(baumuster, brand, year));
      } else if (brand.isPrebooking()) {
        return Optional.empty();
      }
    } catch (IllegalArgumentException e) {
      log.info("Commission number not generated");
      throw new IllegalArgumentException(
          "Cannot generate the commission number for the baumuster: " + baumuster);
    }
    return Optional.empty();
  }

  public Order process(SessionOrderRequest request, String externalOrderId,
                        MasterData portfolio, Session session, SalesRefConfigurationDto baseVehicleInformation,
                        DeliveryLocation deliveryLocation, OrderOriginator orginator, BrandAdditionalOrderInfo brandAdditionalOrderInfo,
                        LocalDate pricingDate, boolean isBulkOrder) {
    var requestedDeliveryDate = session.getRequestDeliveryDate();
    var brand = portfolio.getBrand();
    var localPrice = portfolio.getLocalPrice();
    var isUkBrand = brand.isOrganizationLevelUk();
    var isSpain=brand.isOrganizationLevelEs();
    var options = selectableToOrderOptions(session.getOptions());
    var today = LocalDate.now();
    var baumuster = portfolio.getBaumuster();
    var baseVehiclePrice = isUkBrand
        ? ofNullable(portfolio.getConfiguration())
        .map(Configuration::getBasePrice)
        .orElse(null)
        : session.getBaseVehiclePrice();
    var contractPrice =
        isUkBrand ? localPrice.getTotalVehicleCostWithDiscount() : PriceUtils.roundToHundredths(
            NetPriceCalculatorUtil.calculateNetPriceFromSelectables(baseVehiclePrice,
                session.getOptions()));



    var order = Order.builder()
                     .brand(brand)
                     .consumingMarket(ofNullable(session.getCountry())
                         .map(Country::getCountryCode)
                         .orElse(null))
                     .orderingMarket(ofNullable(session.getCountry())
                         .map(Country::getCountryCode)
                         .orElse(null))
                     .initConfig(VehicleConfiguration.builder()
                                                     .vehicleConfigurationEquipments(options)
                                                     .build())
                     .vehicleConfiguration(VehicleConfiguration.builder()
                                                               .vehicleConfigurationEquipments(
                                                                   options)
                                                               .build())
                     .approvedConfig(VehicleConfiguration.builder()
                                                         .vehicleConfigurationEquipments(options)
                                                         .build())
                     .configurationDate(requestedDeliveryDate)
                     .pricingDate(pricingDate)
                     .vehicleContracts(VehicleContracts.builder()
                                                       .requestedDeliveryDateFrom(
                                                           requestedDeliveryDate)
                                                       .requestedDeliveryDateTo(
                                                           isUkBrand
                                                               ? requestedDeliveryDate.plusDays(14)
                                                               : requestedDeliveryDate)
                                                       .contractParty(ContractPartyDto
                                                           .builder()
                                                           .contractPartyId(
                                                               brand.getCustomerNumber())
                                                           .build())
                                                       .contractPrice(contractPrice)
                                                       .isLeasing(Boolean.FALSE)
                                                       .build())
                     .deliveryLocation(deliveryLocation)
                     .active(OmConstants.ACTIVE)
                     .validatedOn(today)
                     .originator(orginator)
                     .isLeasing(Boolean.FALSE)
                     .requestedDeliveryWeek(
                         requestedDeliveryDate.get(ChronoField.ALIGNED_WEEK_OF_YEAR))
                     .baseVehiclePrice(isUkBrand ? ofNullable(portfolio.getConfiguration())
                         .map(config -> BigDecimal.valueOf(
                             config.getBasePrice()))
                         .orElse(null) :
                         BigDecimal.valueOf(
                             PriceUtils.roundToHundredths(session.getBaseVehiclePrice())))
                     .additionalOptionsPrice(isUkBrand ? localPrice.getTotalOptionsCost() :
                         PriceUtils.roundToHundredths(calculateAdditionalOptionPrice(options)))
                     .totalVehiclePrice(
                         isUkBrand ? localPrice.getTotalVehicleCostWithoutDiscount() : isSpain ? session.getTotalVehiclePrice() :
                             PriceUtils.roundToHundredths(
                                 session.getBaseVehiclePrice() + calculateAdditionalOptionPrice(
                                     options)))
                     .netVehiclePrice(isUkBrand ? BigDecimal.valueOf( localPrice.getTotalVehicleCostWithDiscount())
					    : (Objects.nonNull(portfolio.getFixedPrice()) ? portfolio.getFixedPrice()
							: BigDecimal.valueOf(session.getNetVehiclePrice())))
			   .deltaWeight(ofNullable(session.getDeltaWeight())
                         .map(WeightDto::getAmount)
                         .orElse(0.0))
                     .tosKey(ofNullable(deliveryLocation)
                         .map(DeliveryLocation :: getTosKey)
                         .orElse(BLANK))
                     .deliveryLocationName(ofNullable(deliveryLocation)
                         .map(DeliveryLocation :: getName)
                         .orElse(BLANK))
                     .discountBaseVehicle(
                         ofNullable(portfolio)
                             .map(
                                 MasterData::getDiscountBaseVehicle)
                             .orElse(null))
                     .discountEquipment(Optional.of(portfolio)
                                                .map(MasterData::getDiscountEquipment)
                                                .orElse(null))
                     .comment(request.getComment())
                     .baumuster(baumuster)
                     .nst(portfolio.getNst())
                     .customerModelName(portfolio.getCustomerModelName())
                     .salesReferenceName(portfolio.getSalesReferenceName())
                     .requestedDeliveryDateFrom(requestedDeliveryDate)
                     .requestedDeliveryDateTo(
                         isUkBrand ? requestedDeliveryDate.plusDays(14) : requestedDeliveryDate)
                     .status(Boolean.TRUE.equals(isBulkOrder) ? null: OrderStatusUtils.defaultOrderStatus())
                     .isValid(true)
                     .visible(true)
                     .createdInAfab(false)
                     .portfolioId(portfolio.getPortfolioId())
                     .dealNumber(portfolio.getDealNumber())
                     .templateName(portfolio.getName())
                     .transportationCost(session.getTransportationCost())
                     .number(brand.isOrganizationLevelDE() ? getCommissionNumber(brand, baumuster, LocalDate.now()
                                                                                         .getYear()).orElse(
                         null) : null)
                     .externalOrderId(externalOrderId)
                     .additionalCost(getAdditionalCost(isSpain,session.getLineItems()))
                     .build();

	if (Boolean.TRUE.equals(isBulkOrder)) {
         order.setCreatedBy(BULK_ORDER_REQUEST);
         order.setExternalReferenceNumber(UUID.randomUUID().toString());
	}
    updateVehicleConfiguration(baseVehicleInformation, order.getVehicleConfiguration());
    order.setInitConfig(order.getVehicleConfiguration());
    order.setApprovedConfig(order.getVehicleConfiguration());

    repository.findByExternalReferenceNumberAndActive(order.getExternalReferenceNumber(), ACTIVE)
              .ifPresent(existing -> order.setId(existing.getId()));

    setExternalReferenceNumberForUk(order, isUkBrand);
    var isPreBookingApplicable = brand.isPrebooking() && isValidOrderingMarketForOrderMatching(brand.getAfabAreaCode());

    if(isPreBookingApplicable) {
      log.info("The order is  applicable for pre booking");
      if(brandAdditionalOrderInfo != null && brandAdditionalOrderInfo.getOrderMatching() != null) {
        var automatedOrderMatching = brandAdditionalOrderInfo.getOrderMatching().getAutomatedOrderMatching();
        var isOrderMatchingApplicable = automatedOrderMatching != null && automatedOrderMatching;
        if (isOrderMatchingApplicable) {
          log.info(ORDER_MATCHING_MSG);
          return preBookingOrderMatching(order, brandAdditionalOrderInfo,isBulkOrder);
        }
      }
    }
    return isUkBrand ? order : (isBulkOrder ? order:setStatusAndSave(order));
  }



private Double getAdditionalCost(boolean isSpain, LineItems lineItems) {
	return isSpain && nonNull(lineItems) ? MasterDataPortfolioUtils.getAdditionalCost(lineItems) : null;
}

private void setExternalReferenceNumberForUk(Order order, boolean isUkBrand) {
    if (isUkBrand) {
      order.generateUUID();
    }
  }

  public void updateOptionsWithSecondLevelComponents(List<VehicleConfigurationEquipmentDto> options,
      VehicleConfigDto configuration) {
    configuration.getComponentCategories()
                 .forEach(parentNode -> parentNode.getSubcategories()
                                                  .forEach(
                                                      secondLevelNode -> findContainedOptionsAndSetSecondLevelAttr(
                                                          options,
                                                          secondLevelNode)));
  }

  private void findContainedOptionsAndSetSecondLevelAttr(
      List<VehicleConfigurationEquipmentDto> options, ComponentCategoryDto secondComponent) {
    var categoryName = secondComponent.getCategoryName();
    var categorySortId = secondComponent.getCategorySortId();
    var allRelatedOptions = secondComponent.getAllOptions();
    allRelatedOptions.forEach(nodeOption -> options
        .stream()
        .filter(vc -> (vc.getCodeType()
                         .concat("-")
                         .concat(vc.getCode())).equals(nodeOption))
        .findFirst()
        .ifPresent(vc -> {
              vc.setSecondLevelCategoryName(categoryName);
              vc.setSecondLevelCategorySortId(categorySortId);
            }
        )
    );
  }


  private void updateVehicleConfiguration(SalesRefConfigurationDto baseVehicleInformation,
      VehicleConfiguration vehicleConfiguration) {
    vehicleConfiguration.setProductGroup(baseVehicleInformation.getProductGroup());
    vehicleConfiguration.setBrand(baseVehicleInformation.getBrand()
                                                        .getName());
    vehicleConfiguration.setVehicleBody(baseVehicleInformation.getVehicleBody()
                                                              .getBodyName());
    vehicleConfiguration.setVehicleClass(baseVehicleInformation.getVehicleClass()
                                                               .getClassName());
    vehicleConfiguration.setModelYear(baseVehicleInformation.getModelYear());
    vehicleConfiguration.setModelName(baseVehicleInformation.getName());
    vehicleConfiguration.setBaureihe(baseVehicleInformation.getBaureihe());
  }

  private SalesRefConfigurationDto fetchBaseVehicleInformation(String baumuster, String nst,
      String market, String configurationDate, String pricingDate) {
    var models = ModelUtils.getModels(baumuster, nst);
    log.info("Fetching base vehicle information . . .");
    return ccsService.getBaseVehicleInformation(
        configurationDate,
        pricingDate,
        models,
        market
    );
  }

  private VehicleConfigDto fetchConfiguration(String vehicleId,
	      String date, String pricingDate) {
	    log.info("Fetching first ccs configuration from vehicle call. . .");
	    return ccsService.getVehicleConfig(
	    		vehicleId,
		        date,
		        pricingDate
	    );
	  }

  private void validateExternalReferenceNumber(String externalReferenceNumber, Boolean isUpdate) {
    if (!isUpdate && repository.existsByExternalReferenceNumberAndStatus_StateNotIn(
        externalReferenceNumber,
        List.of(StatusState.NOT_BUILDABLE, StatusState.INVALID_ORDER))
    ) {
      log.error("Order with ExternalReferenceNumber " + externalReferenceNumber
                + " already exists in db");
      throw new OrderValidationException(
          "ExternalReferenceNumber `" + externalReferenceNumber + "` already exists");
    }
  }

  private void updateOptionsWithPricesFromCCSConfig(List<VehicleConfigurationEquipmentDto> options,
      VehicleConfigDto config,
      boolean allFieldsUpdate) {
    var ccsOptions = config.getVehicleComponents();
    options
        .forEach(e -> {
              ccsOptions.stream()
                        .filter(o -> e.getCode()
                                      .equals(o.getCode()))
                        .findFirst()
                        .ifPresent(option -> {
                              var priceInfo = option.getPriceInformation();
                              e.setPriceInformation(priceInfo);

                              if (allFieldsUpdate) {
                                e.setName(option.getName());
                                e.setLegacyCodeType(option.getLegacyCodeType());
                                e.setBodyMountingWeightType(ofNullable(option.getWeight())
                                    .map(WeightDto::getUnit)
                                    .orElse(DEFAULT_WEIGHT));
                                e.setBodyMountingWeight(ofNullable(option.getWeight())
                                    .map(WeightDto::getAmount)
                                    .orElse(OmConstants.ZERO));
                                e.setStandard(option.getStandard());
                                e.setSelected(option.getSelected());
                                e.setFixed(option.getFixed());
                                e.setHidden(option.getHidden());
                                e.setPseudoCode(option.getPseudoCode());
                                e.setRebatable(option.getRebatable());
                              }
                            }
                        );
            }
        );
  }

  @Override
  public ApiV1BwfpsOrderResponse check(String customerNumber, ApiV1BwfpsOrderRequest request) {
    var now = LocalDate.now();
    var brand = brandService.findByCustomerNumber(customerNumber);
    LogUtil.setBrandIdTag(brand.getId());

    var configurationDate = ofNullable(request)
        .map(ApiV1BwfpsOrderRequest::getIdoc)
        .map(IDoc::getE1edp01)
        .map(E1edp01::getZdbmVehicleIDoc)
        .map(ZdbmVehicleIDoc::getDate)
        .orElse(now.plusDays(bwfpsProperty.bbkpConfigurationDays()));

    log.info("BBKP configuration date: {}", configurationDate);

    try {
      var idoc = ofNullable(request)
          .map(ApiV1BwfpsOrderRequest::getIdoc)
          .orElseThrow(
              () -> new BwfpsBuildabilityCheckException("Idoc element is missing"));

      var zdbmVehicleIDoc = Optional.of(idoc)
                                    .map(IDoc::getE1edp01)
                                    .map(E1edp01::getZdbmVehicleIDoc)
                                    .orElseThrow(() -> {
                                      log.info("ZDBM_VEHICLE_IDOC must be present in request");
                                      request.setErrorMessage(OmConstants.BWFPS_EMPTY_VEHICLE_IDOC);
                                      request.setTdIdMessage(
                                          OmConstants.BWFPS_EMPTY_VEHICLE_IDOC_TDID);
                                      return new BwfpsOrderNotBuildableException(request);
                                    });
      if (Objects.isNull(zdbmVehicleIDoc.getBedarfNum()) && nonNull(request)) {
        request.setTdIdAndErrorMessage(OmConstants.BWFPS_EMPTY_BEDARF_NR_TDID,
                OmConstants.BWFPS_EMPTY_BEDARF_NR);
        throw new BwfpsOrderNotBuildableException(request);
      }
      LogUtil.setTag("externalReferenceNumber", valueOf(zdbmVehicleIDoc.getBedarfNum()));
      var herstellerCode = idoc
          .getE1edp01()
          .getZdbmEkpoIdoc()
          .getHerstBestCode();

      var rcvprn = idoc
          .getEdiDc40()
          .getRcvprn();

      var colourOptions = idoc
          .getE1edp01()
          .getZdbmOptionsIdoc()
          .stream()
          .filter(e -> OmConstants.BWFPS_COLOUR_CODE_TYPE.equals(e.getZzk0010()))
          .toList();

      var abhCodes = idoc
          .getE1edp01()
          .getZdbmOptionsIdoc()
          .stream()
          .filter(option -> BWFPS_GENERAL_CODE_TYPE.equals(option.getZzk0010()))
          .map(ZdbmOption::getZzk0012)
          .filter(zwangsVerbindungService::isAbhCode)
          .collect(Collectors.toSet());

      var isPkw = isPkw(herstellerCode, rcvprn, request);
      log.info("PKW: " + isPkw);

      var requestedDeliveryDate = zdbmVehicleIDoc.getDate();
      var updatedDeliveryDate = updateDeliveryDate(herstellerCode, requestedDeliveryDate, brand,
          isPkw, request);
      log.info("Requested delivery date: " + requestedDeliveryDate + " & updated delivery date: " + updatedDeliveryDate);

      var options = idoc
          .getE1edp01()
          .getZdbmOptionsIdoc();

      var configurationEquipments = toVehicleEquipments(options);

      if (isPkw) {
        var response = BuildabilityMapper.INSTANCE.fromRequest(request);
        response.setStaticValues();
        return response;
      }

      var portfolios = masterDataService.findAllByCustomerModelName(herstellerCode, brand.getId());
      log.info(portfolios.size() + " portfolios were retrieved");
      var portfolio = extractCorrespondingBWFPSPortfolio(portfolios, updatedDeliveryDate,
          herstellerCode);
     var discountPortfolio = portfolios.stream()
                                        .filter(e -> DateUtils.isBetween(now, e.getValidFrom(),
                                            e.getValidTo()))
                                        .findFirst()
                                        .orElse(null);
      var discountPortfolioId = Objects.nonNull(discountPortfolio) ?
              discountPortfolio.getId() : 0L;
      log.info("Discount portfolio id: " + discountPortfolioId);

      if (isNull(portfolio) && nonNull(request)) {
        log.info(MASTERDATA_NOT_FOUND, herstellerCode);
        request.setErrorMessage(OmConstants.BWFPS_FALSE_VEHICLE_TYPE);
        request.setTdIdMessage(OmConstants.BWFPS_FALSCHER_FAHRZEUGTYP_TDID);
        var response = BuildabilityMapper.INSTANCE.fromRequest(request);
        response.setStaticValues();
        return response;
      }
      log.info("Master Data with id: " + (nonNull(portfolio) ? portfolio.getId() : 0L) + " is retrieved");

      if (!passBasicCheck(portfolio, brand, rcvprn, colourOptions, abhCodes, request)) {
        log.info("Basic check order request validation failed");
        var response = BuildabilityMapper.INSTANCE.fromRequest(request);
        response.setStaticValues();
        return response;
      }
      log.info("Basic check order request validation completed");

      passBuildabilityCheck(request, configurationEquipments, updatedDeliveryDate,
          portfolio, discountPortfolio, brand, isNull(updatedDeliveryDate));

      var response = BuildabilityMapper.INSTANCE.fromRequest(request);
      response.setStaticValues();
      return response;
    } catch (EntityNotFoundException e) {
      log.info("Error occurred: " + e);
      var response = BuildabilityMapper.INSTANCE.fromRequest(request);
      response.setErrorMessage(OmConstants.BWFPS_INVALID_CCS_RESPONSE_MESSAGE);
      response.setTdIdMessage(OmConstants.BWFPS_INVALID_CCS_RESPONSE_TDID);
      response.setStaticValues();
      return response;
    } catch (OrderCreationInterruptedException |
             BwfpsEcktypeNotFoundException |
             ConfigurationNotFoundException e) {
      log.info("Order can't be created");
      var response = BuildabilityMapper.INSTANCE.fromRequest(request);
      response.setStaticValues();
      return response;
    }
  }

  private List<VehicleConfigurationEquipmentDto> toVehicleEquipments(List<ZdbmOption> options) {
    return options.stream()
                  .filter(this::getRelevantOptionCode)
                  .filter(e -> isNotBlank(e.getZzk0012()))
                  .map(o -> VehicleConfigurationEquipmentDto.builder()
                                                            .code(getOrSubstringOptionCode(
                                                                o.getZzk0012()))
                                                            .codeType(
                                                                OmConstants.BWFPS_OPTIONS_CODE_TYPE_MAPPING
                                                                    .getOrDefault(o.getZzk0010(), 0)
                                                                    .toString())
                                                            .name(o.getZz0023())
                                                            .priceInformation(
                                                                PriceInformationDto.builder()
                                                                                   .price(
                                                                                       o.getPreisNach())
                                                                                   .netPrice(
                                                                                       o.getZz0024())
                                                                                   .currency(
                                                                                       o.getZz0025())
                                                                                   .build())
                                                            .rebatable(
                                                                isNull(o.getPreisNach()))
                                                            .build())
                  .collect(Collectors.toList());
  }

  private BwfpsBuildabilityCheckResult passBuildabilityCheck(ApiV1BwfpsOrderRequest request,
      List<VehicleConfigurationEquipmentDto> configurationEquipments, LocalDate requestDeliveryDate,
      MasterData portfolio, MasterData discountPortfolio, Brand brand,
      boolean ignoreRequestedDeliveryDate) {
    log.info("Buildability check configurationEquipments: {}, requestDeliveryDate: {}",
        configurationEquipments, requestDeliveryDate);
    var builder = BwfpsBuildabilityCheckResult.builder();
    try {
      var configuration = portfolio.getConfiguration();
      var discountBaseVehicle = ofNullable(discountPortfolio)
          .map(MasterData::getDiscountBaseVehicle)
          .orElse(portfolio.getDiscountBaseVehicle());
      var discountEquipment = ofNullable(discountPortfolio)
          .map(MasterData::getDiscountEquipment)
          .orElse(portfolio.getDiscountEquipment());
      if (request.getIdoc()
              .getE1edp01().getZdbmPreisIDoc() != null) {
        request.getIdoc().getE1edp01().getZdbmVehicleIDoc().setUpeFzg(request.getIdoc()
                .getE1edp01().getZdbmPreisIDoc().getDbmModPurcPrice());
        request.getIdoc().getE1edp01().getZdbmVehicleIDoc().setNpFzg(request.getIdoc()
                .getE1edp01().getZdbmPreisIDoc().getZdbmFleetNpFzg());
      }
      var upeFzg = request.getIdoc()
                          .getE1edp01()
                          .getZdbmVehicleIDoc()
                          .getUpeFzg();
      var npFzg = request.getIdoc()
                         .getE1edp01()
                         .getZdbmVehicleIDoc()
                         .getNpFzg();

      var basePrice = upeFzg;
      var totalVehiclePrice = upeFzg + calculateAdditionalOptionPrice(configurationEquipments);
      var contractPrice = npFzg;
      log.info("basePrice: {}, totalVehiclePrice:{}, contractPrice: {}", basePrice, totalVehiclePrice, contractPrice);
      var pricingDate = priceProtectionService.getPricingDate(brand, requestDeliveryDate,
          LocalDate.now());
      log.info("Pricing Date: " + pricingDate);

      buildabilityService.check(configurationEquipments,
          PriceUtils.roundToHundredths(totalVehiclePrice),
          PriceUtils.roundToHundredths(basePrice),
          PriceUtils.roundToHundredths(contractPrice), requestDeliveryDate, GERMAN_LANGUAGE,
          portfolio, discountEquipment, discountBaseVehicle, brand,
          pricingDate, true, ignoreRequestedDeliveryDate,
          portfolio.getCountry()
                   .getIsoCountryCode());
      return builder
          .validatedPrices(ValidatedPrices.builder()
                                          .basePrice(basePrice)
                                          .totalVehiclePrice(totalVehiclePrice)
                                          .contractPrice(contractPrice)
                                          .build()
          )
          .isBuildable(true)
          .build();
    } catch (BuildabilityCheckException | RegularBadRequestException e) {
      log.error("CCS buildability check exception: {}", e.getMessage());
      request.setErrorMessage(e.getMessage());
      request.setTdIdMessage(OmConstants.BWFPS_INVALID_CCS_RESPONSE_TDID);
      LogUtil.logEnd();
    } catch (PortfolioValidationException e) {
      log.error("Portfolio validation error: {}", e.getMessage());
      request.setErrorMessage(OmConstants.BWFPS_FALSE_VEHICLE_TYPE);
      request.setTdIdMessage(OmConstants.BWFPS_FALSCHER_FAHRZEUGTYP_TDID);
    } catch (PortfolioNotBuildableValidationException e) {
      log.error("Portfolio not buildable validation error: {}", e.getMessage());
      request.setErrorMessage(e.getMessage());
      request.setTdIdMessage(OmConstants.BWFPS_PORTFOLIO_IS_NOT_BUILDABLE_TDID);
    } catch (PortfolioHiddenValidationException e) {
      log.error("Portfolio hidden validation error: {}", e.getMessage());
      request.setErrorMessage(e.getMessage());
      request.setTdIdMessage(OmConstants.BWFPS_PORTFOLIO_IS_HIDDEN_TDID);

      builder.state(StatusState.INVALID_ORDER);
    } catch (PortfolioNotActiveValidationException e) {
      log.error("Portfolio not active validation error: {}", e.getMessage());
      request.setErrorMessage(e.getMessage());
      request.setTdIdMessage(OmConstants.BWFPS_PORTFOLIO_IS_HIDDEN_TDID);

      builder.state(StatusState.INVALID_ORDER);
    } catch (ChangeRequestedDeliveryDateValidationException e) {
      log.error("Change RequestedDeliveryDate validation error: {}", e.getMessage());
      request.setErrorMessage(e.getMessage());
      request.setTdIdMessage(OmConstants.BWFPS_KURZ_LIEFDATUM_TDID);
      LogUtil.logEnd();
      throw new OrderCreationInterruptedException();
    } catch (RequestedDeliveryDateValidationException e) {
      log.error("RequestedDeliveryDate validation error: {}", e.getMessage());
      request.setErrorMessage(e.getMessage());
      request.setTdIdMessage(OmConstants.BWFPS_LIEFDATUM_WITHIN_VALIDITY_PERIOD_TDID);
      LogUtil.logEnd();
      throw new OrderCreationInterruptedException();
    } catch (ColourCodeNotFoundValidationException e) {
      log.error("Colour code not found validation error: {}", e.getMessage());
      request.setErrorMessage(e.getMessage());
      request.setTdIdMessage(OmConstants.BWFPS_LACK_PRUFEN_TDID);

      builder.state(StatusState.INVALID_ORDER);
    } catch (InvalidCodeFormatValidationException e) {
      log.error("Invalid code format validation error: {}", e.getMessage());
      request.setErrorMessage(MessageFormat.format(OmConstants.BWFPS_FALSE_COLOR, e.getCode()));
      request.setTdIdMessage(OmConstants.BWFPS_LACK_PRUFEN_TDID);
      LogUtil.logEnd();
      throw new OrderCreationInterruptedException();
    } catch (DuplicateCodeValidationException e) {
      log.error("Duplicate code validation error: {}", e.getMessage());
      request.setErrorMessage(e.getMessage());
      request.setTdIdMessage(OmConstants.BWFPS_CODE_DUPLICATE_TDID);
    } catch (MissingMandatoryCodeValidationException e) {
      log.error("Missing mandatory code validation error: {}", e.getMessage());
      request.setErrorMessage(e.getMessage());
      request.setTdIdMessage(OmConstants.BWFPS_ADDED_OPTIONS_TDID);

      builder.state(StatusState.INVALID_ORDER);
    } catch (PresentInvalidCodeValidationException e) {
      log.error("Present invalid code validation error: {}", e.getMessage());
      request.setErrorMessage(e.getMessage());
      request.setTdIdMessage(OmConstants.BWFPS_PORTFOLIO_HAS_INVALID_CODES_TDID);

      builder.state(StatusState.INVALID_ORDER);
    } catch (ConflictedCodeValidationException e) {
      log.error("Conflicted code validation error: {}", e.getMessage());
      request.setErrorMessage(e.getMessage());
      request.setTdIdMessage(OmConstants.BWFPS_PORTFOLIO_HAS_INVALID_CODES_TDID);
    } catch (RemovedAddedCodeValidationException e) {
      log.error("Removed/added code validation error: {}", e.getMessage());
      request.setErrorMessage(e.getMessage());
      request.setTdIdMessage(OmConstants.BWFPS_ADDED_AND_REMOVED_OPTIONS_TDID);
    } catch (PriceInformationValidationException e) {
      log.error("Price information validation error: {}", e.getMessage());
      request.setErrorMessage(e.getMessage());
      request.setTdIdMessage(OmConstants.BWFPS_PRICE_VALIDATION_FAILED_TDID);

      builder.state(StatusState.INVALID_ORDER);
    }

    log.error(BUILDABILITY_CHECK_FAILED);
    LogUtil.logEnd();
    return builder
        .isBuildable(false)
        .build();
  }

  @Override
  @SneakyThrows
  public ApiV1BwfpsBestlogResponse create(String customerNumber, ApiV1BwfpsOrderRequest request) {
    var brand = brandService.findByCustomerNumber(customerNumber);
    LogUtil.setBrandIdTag(brand.getId());

    var idoc = ofNullable(request)
        .map(ApiV1BwfpsOrderRequest::getIdoc)
        .orElseThrow(
            () -> new BwfpsBuildabilityCheckException("Idoc element is missing"));

    var zdbmVehicleIDoc = Optional.of(idoc)
                                  .map(IDoc::getE1edp01)
                                  .map(E1edp01::getZdbmVehicleIDoc)
                                  .orElseThrow(() -> {
                                    log.info("ZDBM_VEHICLE_IDOC must be present in request");
                                    request.setErrorMessage(OmConstants.BWFPS_EMPTY_VEHICLE_IDOC);
                                    request.setTdIdMessage(
                                        OmConstants.BWFPS_EMPTY_VEHICLE_IDOC_TDID);
                                    request.setStaticValues();
                                    return new BwfpsOrderNotBuildableException(request);
                                  });

    Optional.of(idoc)
            .map(IDoc::getE1edka01)
            .ifPresent(e -> e.forEach(E1edka1::cleanPersonalData));

    var herstellerCode = idoc
        .getE1edp01()
        .getZdbmEkpoIdoc()
        .getHerstBestCode();

    var bedarfNum = zdbmVehicleIDoc.getBedarfNum();
    LogUtil.setTag("externalReferenceNumber", valueOf(bedarfNum));

    var existingOrder = findByBedarfnumIfExists(bedarfNum);
    log.info(existingOrder!=null ?  "Order exists with id: " + existingOrder.getId() : "Existing order not found");

    var isValidRequestBasedOnStatus = validateRequestBasedOnStatus(existingOrder);
    log.info("Order Status Color Validation: " + isValidRequestBasedOnStatus);
    if (!isValidRequestBasedOnStatus) {
      zdbmVehicleIDoc.setZdbmkText1(ZdbmKText1.builder()
                                              .tdId(BWFPS_EMPTY_BELNR_TDID)
                                              .zdbmText2(ZdbmText2.builder()
                                                                  .tdLine(MessageFormat.format(
                                                                      BWFPS_UPDATE_STATUS_BLOCKED,
                                                                      valueOf(bedarfNum)))
                                                                  .build())
                                              .build()
      );
    }
    var isValidRequest = validateRequest(request, existingOrder, isValidRequestBasedOnStatus);
    log.info("Request Validation Completed: " + isValidRequest);
    if (!isValidRequest || !isValidRequestBasedOnStatus) {
      LogUtil.logEnd();
      return ApiV1BwfpsBestlogResponse.builder()
                                      .sndprn(request.getIdoc()
                                                     .getEdiDc40()
                                                     .getSndprn())
                                      .statusCode(StatusCode.builder()
                                                            .status(OmConstants.BWFPS_ERROR_STATUS)
                                                            .code(zdbmVehicleIDoc
                                                                .getZdbmkText1()
                                                                .getTdId())
                                                            .build())
                                      .error(zdbmVehicleIDoc
                                          .getZdbmkText1()
                                          .getZdbmText2()
                                          .getTdLine())
                                      .customerRefNo(request.getIdoc()
                                                            .getE1edk01()
                                                            .getBelnr())
                                      .build();
    }

    var rcvprn = idoc
        .getEdiDc40()
        .getRcvprn();
    var isPkw = isPkw(herstellerCode, rcvprn, request);
    log.info("PKW: " + isPkw);

    try {
      var requestedDeliveryDate = zdbmVehicleIDoc.getDate();
      var deliveryDate = updateDeliveryDate(herstellerCode, requestedDeliveryDate, brand,
          isPkw, request);
      log.info("Requested delivery date: " + requestedDeliveryDate + " & delivery date: " + deliveryDate);

      var e1edp01 = idoc.getE1edp01();

      var today = LocalDate.now();

      var orderOriginator = orderOriginatorService.findByCode(ORDERING_API);
      log.info("Order Originator Code: " + orderOriginator.getCode());

      var order = OrderMapper.INSTANCE.toModel(request);
      var orderBuilder = order.toBuilder();
      var xmlMapper = XmlMapper.builder().addModule(new JavaTimeModule()).build();
      orderBuilder.brand(brand)
                  .active(ACTIVE)
                  .validatedOn(today)
                  .originator(orderOriginator)
                  .createdInAfab(Boolean.FALSE)
                  .request(xmlMapper.writeValueAsString(request));

      var options = idoc
          .getE1edp01()
          .getZdbmOptionsIdoc();

      Optional.of(zdbmVehicleIDoc)
              .map(ZdbmVehicleIDoc::getZdbmkText1)
              .ifPresentOrElse(
                  (zdbmkText1) -> {
                    zdbmkText1.setBedarfNr(bedarfNum);
                  },
                  () -> zdbmVehicleIDoc.setZdbmkText1(ZdbmKText1.builder()
                                                                .bedarfNr(bedarfNum)
                                                                .build()));

      var isLeasing = Optional.of(e1edp01)
                              .map(E1edp01::getZdbmContractsIDoc)
                              .map(ZdbmContractsIDoc::getVbez)
                              .map(vbez -> StringUtils.containsIgnoreCase(vbez, BWFPS_LEASING))
                              .orElse(false);
      log.info("Leasing: " + isLeasing);

      orderBuilder
          .isLeasing(isLeasing)
          .pkw(isPkw)
          .active(OmConstants.ACTIVE)
          .brand(brand);

      orderBuilder.id(ofNullable(existingOrder)
          .map(Order::getId)
          .orElse(null));

      if (isPkw) {
        orderBuilder
            .baumuster(OmConstants.BLANK)
            .nst(OmConstants.BLANK)
            .customerModelName(herstellerCode)
            .discountBaseVehicle(OmConstants.ZERO)
            .discountEquipment(OmConstants.ZERO)
            .isValid(OmConstants.DISABLED)
            .createdInAfab(OmConstants.DISABLED)
            .errorReason(Optional.of(zdbmVehicleIDoc)
                                 .map(ZdbmVehicleIDoc::getZdbmkText1)
                                 .map(ZdbmKText1::getZdbmText2)
                                 .map(ZdbmText2::getTdLine)
                                 .orElse(StringUtils.EMPTY))
            .additionalOptionsPrice(OmConstants.ZERO)
            .baseVehiclePrice(BigDecimal.ZERO)
            .totalVehiclePrice(ZERO)
            .requestedDeliveryWeek(deliveryDate.get(ChronoField.ALIGNED_WEEK_OF_YEAR))
            .requestedDeliveryDateFrom(deliveryDate)
            .requestedDeliveryDateTo(deliveryDate)
            .pkw(true)
            .isLeasing(isLeasing)
            .belnr(idoc
                .getE1edk01()
                .getBelnr()
            )
            .externalReferenceNumber(valueOf(zdbmVehicleIDoc.getBedarfNum()))
            .externalOrderId(valueOf(zdbmVehicleIDoc.getBedarfNum()))
            .vehicleContracts(VehicleContracts.builder()
                                              .contractParty(ContractPartyDto
                                                  .builder()
                                                  .build())
                                              .requestedDeliveryDateFrom(
                                                  order.getRequestedDeliveryDateFrom())
                                              .requestedDeliveryDateTo(
                                                  order.getRequestedDeliveryDateTo())
                                              .isLeasing(isLeasing)
                                              .build())
            .vehicleConfiguration(VehicleConfiguration.builder()
                                                      .vehicleConfigurationEquipments(
                                                          Collections.emptyList())
                                                      .isValid(false)
                                                      .validatedOn(today)
                                                      .build())
            .initConfig(VehicleConfiguration.builder()
                                            .vehicleConfigurationEquipments(Collections.emptyList())
                                            .isValid(false)
                                            .validatedOn(today)
                                            .build())
            .approvedConfig(VehicleConfiguration.builder()
                                                .vehicleConfigurationEquipments(
                                                    Collections.emptyList())
                                                .isValid(false)
                                                .validatedOn(today)
                                                .build())
            .deltaWeight(ZERO)
            .status(
                orderStatusService.findStatusByState(StatusState.FACTORY_ORDER_CONFIRMED));
        repository.save(orderBuilder.build());
        log.info("Order saved successfully: PKW");
        return ApiV1BwfpsBestlogResponse.builder()
                                        .sndprn(request.getIdoc()
                                                       .getEdiDc40()
                                                       .getSndprn())
                                        .customerRefNo(request.getIdoc()
                                                              .getE1edk01()
                                                              .getBelnr())
                                        .build();
      }

      var configurationEquipments = toVehicleEquipments(e1edp01.getZdbmOptionsIdoc());

      var portfolios = masterDataService.findAllByCustomerModelName(herstellerCode, brand.getId());
      log.info(portfolios.size() + " portfolios were retrieved");
      var portfolio = extractCorrespondingBWFPSPortfolio(portfolios, deliveryDate, herstellerCode);
      log.info("Master Data with id: " + portfolio.getId() + " is retrieved");
      var now = LocalDate.now();
      var discountPortfolio = portfolios.stream()
                                        .filter(e -> DateUtils.isBetween(now, e.getValidFrom(),
                                            e.getValidTo()))
                                        .findFirst()
                                        .orElse(null);
      log.info("Discount portfolio id: " + discountPortfolio.getId());
      var pricingDate = priceProtectionService.getPricingDate(brand, deliveryDate, today);
      log.info("Pricing Date: " + pricingDate);

      var buildabilityCheckResult = orderBuildabilityCheck(request,
          configurationEquipments,
          pricingDate.toString(),
          deliveryDate, brand, portfolio, discountPortfolio, isNull(requestedDeliveryDate),
          portfolio.getCountry()
                   .getIsoCountryCode());

      var initialConfig = makeFirstCCSCall(
          ModelUtils.getModels(portfolio.getBaumuster(), portfolio.getNst()),
          configurationEquipments,
          !brand.isOrganizationLevelDE() ? brand.getTargetMarket() : getMarket(GERMAN_LANGUAGE,
              portfolio.getCountry()
                       .getIsoCountryCode(),
              brand.getParsedTargetMarket()),
          ISO_LOCAL_DATE.format(pricingDate),
          ISO_LOCAL_DATE.format(deliveryDate));
      log.info("Initial Config CCS Call Successful");

      updateOptionsWithPricesFromCCSConfig(configurationEquipments, initialConfig, true);
      updateOptionsWithSecondLevelComponents(configurationEquipments, initialConfig);
      updateOptionsWithComponentType(configurationEquipments, initialConfig);
      log.info("Update Options completed");

      orderBuilder
              .configurationDate(deliveryDate)
              .pricingDate(pricingDate);
      if (!buildabilityCheckResult.isBuildable()) {
        orderBuilder
            .baumuster(portfolio.getBaumuster())
            .nst(portfolio.getNst())
            .portfolioId(portfolio.getPortfolioId())
            .customerModelName(portfolio.getCustomerModelName())
            .salesReferenceName(portfolio.getSalesReferenceName())
            .templateName(portfolio.getName())
            .discountBaseVehicle(ofNullable(discountPortfolio)
                .map(MasterData::getDiscountBaseVehicle)
                .orElse(portfolio.getDiscountBaseVehicle()))
            .discountEquipment(ofNullable(discountPortfolio)
                .map(MasterData::getDiscountEquipment)
                .orElse(portfolio.getDiscountEquipment()))
            .isValid(OmConstants.DISABLED)
            .createdInAfab(OmConstants.DISABLED)
            .errorReason(Optional.of(zdbmVehicleIDoc)
                                 .map(ZdbmVehicleIDoc::getZdbmkText1)
                                 .map(ZdbmKText1::getZdbmText2)
                                 .map(ZdbmText2::getTdLine)
                                 .orElse(
                                     "Portfolio Model aktuell nicht baubar. Bitte kontaktieren Sie Ihren Key Account Manager."))
            .additionalOptionsPrice(OmConstants.ZERO)
            .baseVehiclePrice(BigDecimal.ZERO)
            .totalVehiclePrice(ZERO)
            .requestedDeliveryWeek(deliveryDate.get(ChronoField.ALIGNED_WEEK_OF_YEAR))
            .requestedDeliveryDateFrom(deliveryDate)
            .requestedDeliveryDateTo(deliveryDate)
            .pkw(false)
            .belnr(idoc
                .getE1edk01()
                .getBelnr()
            )
            .externalReferenceNumber(valueOf(zdbmVehicleIDoc.getBedarfNum()))
            .externalOrderId(valueOf(zdbmVehicleIDoc.getBedarfNum()))
            .vehicleContracts(VehicleContracts.builder()
                                              .contractParty(ContractPartyDto
                                                  .builder()
                                                  .build())
                                              .requestedDeliveryDateFrom(
                                                  order.getRequestedDeliveryDateFrom())
                                              .requestedDeliveryDateTo(
                                                  order.getRequestedDeliveryDateTo())
                                              .isLeasing(isLeasing)
                                              .build())
            .vehicleConfiguration(VehicleConfiguration.builder()
                                                      .vehicleConfigurationEquipments(
                                                          configurationEquipments)
                                                      .build())
            .initConfig(VehicleConfiguration.builder()
                                            .vehicleConfigurationEquipments(configurationEquipments)
                                            .build())
            .approvedConfig(VehicleConfiguration.builder()
                                                .vehicleConfigurationEquipments(
                                                    configurationEquipments)
                                                .build())
            .deltaWeight(ZERO)
            .status(orderStatusService.findStatusByState(
                Optional.of(buildabilityCheckResult)
                        .map(BwfpsBuildabilityCheckResult::getState)
                        .orElse(StatusState.NOT_BUILDABLE)));
        repository.save(orderBuilder.build());
        request.setStaticValues();
        log.error("Order saved successfully: Not Buildable");
        throw new BwfpsOrderNotBuildableException(request);
      }
      var validatedPrices = buildabilityCheckResult.getValidatedPrices();
      var configuration = portfolio.getConfiguration();
      var isAbhRelevant = abhRelevantCheck(initialConfig);
      log.info("Abh Relevant: " + isAbhRelevant);
      var deliveryLocation = resolveActiveDeliveryLocation(portfolio.getDeliveryLocation(), portfolio.getBaumuster(),
  			brand.getId());
      orderBuilder
          .pkw(false)
          .consumingMarket(Optional.of(portfolio)
                                   .map(MasterData::getTargetCountry)
                                   .flatMap(list -> list.stream()
                                                        .findFirst())
                                   .map(TargetCountry::getCountryCode)
                                   .orElse(null))
          .orderingMarket(DE_MARKET_CODE)
          .vehicleConfiguration(VehicleConfiguration.builder()
                                                    .vehicleConfigurationEquipments(
                                                        configurationEquipments)
                                                    .build())
          .initConfig(VehicleConfiguration.builder()
                                          .vehicleConfigurationEquipments(configurationEquipments)
                                          .build())
          .approvedConfig(VehicleConfiguration.builder()
                                              .vehicleConfigurationEquipments(
                                                  configurationEquipments)
                                              .build())
          .vehicleContracts(VehicleContracts.builder()
                                            .requestedDeliveryDateFrom(deliveryDate)
                                            .requestedDeliveryDateTo(deliveryDate)
                                            .contractParty(ContractPartyDto
                                                .builder()
                                                .contractPartyId(brand.getCustomerNumber())
                                                .build())
                                            .contractPrice(validatedPrices.getContractPrice())
                                            .isLeasing(isLeasing)
                                            .build())
          .deliveryLocation(deliveryLocation)
          .active(OmConstants.ACTIVE)
          .validatedOn(LocalDate.now())
          .isLeasing(isLeasing)
          .baseVehiclePrice(
              BigDecimal.valueOf(PriceUtils.roundToHundredths(configuration.getBasePrice())))
          .additionalOptionsPrice(
              PriceUtils.roundToHundredths(calculateAdditionalOptionPrice(configurationEquipments)))
          .totalVehiclePrice(validatedPrices.getTotalVehiclePrice())
          .netVehiclePrice(BigDecimal.valueOf(validatedPrices.getContractPrice()))
          .deltaWeight(ofNullable(configuration.getDeltaWeight())
              .map(WeightDto::getAmount)
              .orElse(0.0))
          .tosKey(Optional.ofNullable(deliveryLocation)
                          .map(e -> deliveryLocation
                                     .getTosKey())
                          .orElse(BLANK))
          .deliveryLocationName(Optional.ofNullable(deliveryLocation)
                          .map(DeliveryLocation::getName)
                          .orElse(BLANK))
          .discountBaseVehicle(ofNullable(discountPortfolio)
              .map(MasterData::getDiscountBaseVehicle)
              .orElse(portfolio.getDiscountBaseVehicle()))
          .discountEquipment(ofNullable(discountPortfolio)
              .map(MasterData::getDiscountEquipment)
              .orElse(portfolio.getDiscountEquipment()))
          .requestedDeliveryDateFrom(deliveryDate)
          .baumuster(portfolio.getBaumuster())
          .nst(portfolio.getNst())
          .customerModelName(portfolio.getCustomerModelName())
          .salesReferenceName(portfolio.getSalesReferenceName())
          .requestedDeliveryDateFrom(deliveryDate)
          .requestedDeliveryDateTo(deliveryDate)
          .requestedDeliveryWeek(deliveryDate.get(ChronoField.ALIGNED_WEEK_OF_YEAR))
          .status(OrderStatusUtils.defaultOrderStatus())
          .portfolioId(portfolio.getPortfolioId())
          .templateName(portfolio.getName())
          .number(getCommissionNumber(portfolio.getBaumuster(), existingOrder, brand))
          .externalReferenceNumber(valueOf(zdbmVehicleIDoc.getBedarfNum()))
          .externalOrderId(valueOf(zdbmVehicleIDoc.getBedarfNum()))
          .belnr(idoc
              .getE1edk01()
              .getBelnr()
          )
          .abhRelevant(isAbhRelevant)
          .bodybuilderWorkCost(isAbhRelevant ?
              calculateBodybuilderWorkCost(
                  initialConfig,
                  portfolio.getBaumuster(),
                  deliveryDate) : null);

      order = orderBuilder.build();

      if (!updateDiscountableAndLegacyCodeTypeInfoInOptions(initialConfig, order)) {

        log.error(
            "Order was buildable, but encountered with an error during discountability/legacy code type retrieval from CCS");
        var error = ZdbmText2.builder()
                             .tdLine(OmConstants.BWFPS_INVALID_CCS_RESPONSE_MESSAGE)
                             .build();

        if (isNull(zdbmVehicleIDoc
            .getZdbmkText1())) {
          zdbmVehicleIDoc.setZdbmkText1(ZdbmKText1.builder()
                                                  .zdbmText2(error)
                                                  .build());
        } else {
          zdbmVehicleIDoc.getZdbmkText1()
                         .setZdbmText2(error);
        }

        setStatusAndSave(orderBuilder.build());
        log.error("Order saved successfully: Legacy Code Type Retrieval");
        throw new BwfpsOrderNotBuildableException(request);
      }

      if (isLeasing) {
        assignIbisNumber(herstellerCode, order, brand, existingOrder);
        log.info("Ibis Number assignment completed");
      }

      var createdOrder = setStatusAndSave(order);
      if (createdOrder.getAbhRelevant()) {
        var abhLegacyCodes = portfolio.getConfiguration()
                                      .getOptions()
                                      .stream()
                                      .filter(
                                          code -> code.getLegacyCodeType() != null &&
                                                  code.getLegacyCodeType()
                                                      .equals(OmConstants.ABH_LEGACY_CODE_TYPE)
                                      )
                                      .map(SelectableOptionCodeDto::getCode)
                                      .collect(Collectors.toSet());
        var vehicleEquipments = createdOrder.getInitConfig()
                                            .getVehicleConfigurationEquipments()
                                            .stream()
                                            .filter(
                                                code -> abhLegacyCodes.contains(code.getCode())
                                            )
                                            .toList();

        abhScopeService.create(createdOrder, vehicleEquipments);
        log.info("Abh Scopes created successfully");
      }

      automatedOrderTransmissionService.transmitOrders(brand.getId(),List.of(createdOrder));
      return ApiV1BwfpsBestlogResponse.builder()
                                      .sndprn(request.getIdoc()
                                                     .getEdiDc40()
                                                     .getSndprn())
                                      .customerRefNo(request.getIdoc()
                                                            .getE1edk01()
                                                            .getBelnr())
                                      .build();
    } catch (OrderCreationInterruptedException |
             BwfpsEcktypeNotFoundException |
             ConfigurationNotFoundException e) {
      request.setStaticValues();
      throw new BwfpsOrderNotBuildableException(request);
    }
  }

  private String getCommissionNumber(String baumuster, Order existingOrder, Brand brand) {
    log.info("Commission number assignment start for existing order");
    if (existingOrder != null && existingOrder.getNumber() != null) {
      return existingOrder.getNumber();
    }
  /***  /*Don't remove below commented line for Sonar FiX  this part of code required for later use
    // return brandService.generateCommissionNumber(baumuster, brand, LocalDate.now().getYear());*/
    return getCommissionNumber(brand, baumuster, LocalDate.now()
                                                          .getYear()).orElse(null);
  }

  private VehicleConfigDto makeFirstCCSCall(String models,
      List<VehicleConfigurationEquipmentDto> equipments, String targetMarket,
      String pricingDate, String configurationDate) {
    log.info("Making first CCS call...");
    var vehicleId = ConfigurationUtils.buildVehicleIdForVehicleConfigurationEquipment(models, targetMarket , equipments);
    return ccsService.getVehicleConfig(
    		vehicleId,
            configurationDate,
            pricingDate
        );
  }

  private void assignIbisNumber(String eckType, Order order, Brand brand, Order existingOrder) {
    if (existingOrder != null && existingOrder.getIbisNumber() != null) {
      order.setIbisNumber(existingOrder.getIbisNumber());
      return;
    }
    var ibisNumbers = ibisNumberMappingRepository.findActiveByIbisNumberMatchCriteria(
        eckType,
        LocalDate.now(ZoneId.of(OmConstants.BERLIN_TIMEZONE)),
        brand.getId(),
        ACTIVE);

    if (isNotEmpty(ibisNumbers)) {
      var ibisNumber = ibisNumbers.get(0);
      if (ibisNumber.getVehiclesLeft() > 0) {
        order.setIbisNumber(ibisNumber.getIbisNumber());
        ibisNumber.decrementVehiclesLeft();
        ibisNumberMappingRepository.save(ibisNumber);

        ibisNumberNotification(ibisNumber);
      }
    } else {
      ibisNumberNotification(IbisNumberMapping.builder()
                                              .vehiclesLeft(0)
                                              .portfolioModelName(order.getCustomerModelName())
                                              .build()
      );
    }
  }

  private void ibisNumberNotification(IbisNumberMapping ibisNumber) {
    if (ibisNumber.getVehiclesLeft() == 20 || ibisNumber.getVehiclesLeft() == 5) {
      log.info("Preparing to send notification");
      notificationService.sendNotification(NewIbisNumberRequiredNotificationEvent.builder()
                                                                                 .portfolioModel(
                                                                                     ibisNumber.getPortfolioModelName())
                                                                                 .vehiclesLeft(
                                                                                     valueOf(
                                                                                         ibisNumber.getVehiclesLeft()))
                                                                                 .build());
    } else if (ibisNumber.getVehiclesLeft() == 0) {
      log.info("Preparing to send a warning");
      notificationService.sendNotification(WarningNewIbisNumberRequiredNotificationEvent.builder()
                                                                                        .portfolioModel(
                                                                                            ibisNumber.getPortfolioModelName())
                                                                                        .build());
    }
  }
/***
//  private BigDecimal extractCcsNetPrice(List<ZdbmOption> options, String requestedDeliveryDate,
//      String pricingDate, String baumuster, String nst, String countryIsoCode, String targetMarket,
//      VehicleConfigDto initialConfig) {
//    log.info("Calling CCS for ccsNetPrice");
//    var model = ModelUtils.getModels(baumuster, nst);
//    var market = getMarket(GERMAN_LANGUAGE, countryIsoCode, targetMarket);
//    var configurations = buildConfigurationIdFromRequestOptions(
//        filterOutLegacyCodes(initialConfig, options));
//
//    try {
//      var config = ccsService.getVehicleConfig(model, configurations, requestedDeliveryDate,
//          pricingDate, market);
//      log.info("Got CCS response for ccsNetPrice");
//      return BigDecimal.valueOf(config.getBasePrice()
//                                      .getNetPrice());
//    } catch (ConfigurationNotFoundException e) {
//      log.info("Error when retrieving ccsNetPrice for the order. CcsNetPrice is null");
//      return null;
//    }
//  }

//  @SneakyThrows
//  private List<ZdbmOption> filterOutLegacyCodes(VehicleConfigDto initialConfiguration,
//      List<ZdbmOption> options) {
//    return options.stream()
//                  .filter(e -> !OmConstants.LEGACY_CODE_TYPES.contains(
//                      findInInitialConfiguration(e, initialConfiguration)))
//                  .toList();
//  }

//  private String findInInitialConfiguration(ZdbmOption optionToFind, VehicleConfigDto initConfig) {
//    return initConfig.getVehicleComponents()
//                     .stream()
//                     .filter(e -> e.getCode()
//                                   .equals(optionToFind.getZzk0012()))
//                     .findFirst()
//                     .map(e -> ofNullable(e.getLegacyCodeType())
//                         .orElse(BLANK))
//                     .orElse(BLANK);
//  }
*/
  private boolean validateRequest(ApiV1BwfpsOrderRequest request,
      Order existingOrder,
      boolean isValidRequestBasedOnStatus) {
    return validateRecepientNo(request)
           && validateExternalVehicleNumber(request, existingOrder, isValidRequestBasedOnStatus);
  }

  private boolean validateRequestBasedOnStatus(Order existingOrder) {
    var orderStatus = existingOrder != null ? existingOrder.getStatus()
                                                           .getColor() : null;
    var orderStatusDescription =
        existingOrder != null ? existingOrder.getStatus()
                                             .getDescription() : null;
    if (orderStatus == null) {
      return true;
    }
    log.info("Order Status Color: " + orderStatus);
    return (orderStatus.equals(RED) &&
            ("Vehicle not buildable".equals(orderStatusDescription)
             || "Invalid order".equals(orderStatusDescription))
           ) || orderStatus.equals(GREY) || orderStatus.equals(YELLOW);
  }

  private boolean validateRecepientNo(ApiV1BwfpsOrderRequest request) {
    if (request.getIdoc()
               .getE1edk01()
               .getRecipntNo() != bwfpsProperty.recipntNo()) {
      log.info("Recipient No Validation Failed");
      request.setTdIdAndErrorMessage(OmConstants.BWFPS_FALSCHER_EMPFANGER_TDID,
          OmConstants.BWFPS_RECIPIENT_CODE);
      return false;
    }
    log.info("Recipient No Validation Successful");
    return true;
  }

  private boolean validateExternalVehicleNumber(ApiV1BwfpsOrderRequest request,
      Order existingOrder,
      boolean isValidRequestBasedOnStatus) {
    var externalVehicleNumber = request.getIdoc()
                                       .getE1edp01()
                                       .getZdbmVehicleIDoc()
                                       .getBedarfNum();

    if (isNull(externalVehicleNumber)) {
      log.info("External reference number is not provided");
      request.setTdIdAndErrorMessage(OmConstants.BWFPS_EMPTY_BEDARF_NR_TDID,
          OmConstants.BWFPS_EMPTY_BEDARF_NR);
      return false;
    }

    if (buildableOrderExistsByExtVehicleNumber(externalVehicleNumber)) {
      log.info("Buildable order already exists for pkw with external reference number");
      request.setTdIdAndErrorMessage(OmConstants.BWFPS_EXISTING_BEDARF_NR_TDID,
          MessageFormat.format(OmConstants.BWFPS_EXISTING_BEDARF_NR,
              externalVehicleNumber.toString()));
      return false;
    }

    if (existingOrder != null && !isValidRequestBasedOnStatus) {
      log.info("Order already exists for same external reference number");
      request.setTdIdAndErrorMessage(OmConstants.BWFPS_EXISTING_BEDARF_NR_TDID,
          MessageFormat.format(OmConstants.BWFPS_EXT_REF_NUM_EXISTS,
              externalVehicleNumber.toString()));
      return false;
    }

    return true;
  }

  public boolean buildableOrderExistsByExtVehicleNumber(long externalVehicleNumber) {
    return repository.existsByExternalReferenceNumberAndPkwAndNumberIsNull(
        valueOf(externalVehicleNumber), true);
  }

  public boolean isPkw(String herstellerCode, long rcvprn, ApiV1BwfpsOrderRequest request) {
    log.info("Pkw check");
    if (pkwEcktypeService.existsByEcktype(herstellerCode)) {
      log.info("The order is for Personal Vehicle (PKW)");
      return partnersNumCheck(rcvprn, request);
    }

    return false;
  }

  public boolean passBasicCheck(MasterData masterData,
      Brand brand, long rcvprn, List<ZdbmOption> colourOptions,
      Set<String> abhCodes, ApiV1BwfpsOrderRequest request) {
    log.info("Basic check order request validation");
    return partnersNumCheck(rcvprn, request) &&
    		/***
           // TODO: 1/22/2024 check if it's still required
//                modelCheck(herstellerCode, request) &&
//                optionsKlasseCheck(colourOptions, request) &&
           // TODO: 1/22/2024 Waiting for the ALEX clarifications
//                pollsterCodeCheck(herstellerCode, pollsterCodes, request) &&*/
           validateColourCodes(colourOptions, request) &&
           validAbhCodesCheck(masterData.getBaumuster(), abhCodes, request);
  }

  public boolean partnersNumCheck(long rcvprn, ApiV1BwfpsOrderRequest request) {
    log.info("partnersNumCheck rcvprn: {}", rcvprn);
    if (rcvprn == bwfpsProperty.rcvprn()) {
      return true;
    }

    log.info("Didn't pass RCVPRN check");
    LogUtil.logEnd();
    request.setErrorMessage(OmConstants.BWFPS_FALSE_ADDRESS);
    request.setTdIdMessage(OmConstants.BWFPS_FALSCHER_EMPFANGER_TDID);

    throw new OrderCreationInterruptedException();
  }

  public boolean validateColourCodes(List<ZdbmOption> colourOptions,
      ApiV1BwfpsOrderRequest request) {
    log.info("colourCodes check: {}", colourOptions);
    colourOptions.stream()
                 .map(ZdbmOption::getZzk0012)
                 .filter(
                     option -> !Pattern.compile("^MB \\d{4}$")
                                       .matcher(option)
                                       .matches())
                 .findFirst()
                 .ifPresent(invalidOption -> {
                   log.info("Invalid colour code found: " + invalidOption);
                   LogUtil.logEnd();
                   request.setErrorMessage(
                       MessageFormat.format(OmConstants.BWFPS_FALSE_COLOR, invalidOption));
                   request.setTdIdMessage(OmConstants.BWFPS_LACK_PRUFEN_TDID);
                   throw new OrderCreationInterruptedException();
                 });
    return true;
  }

  public boolean validAbhCodesCheck(String baumuster, Set<String> abhCodes,
      ApiV1BwfpsOrderRequest request) {
    log.info("validAbhCodesCheck baumuster: {}, abhCodes: {}", baumuster, abhCodes);
    var matchedCodes = zwangsVerbindungService.findMatchedEntities(abhCodes, baumuster)
                                              .stream()
                                              .map(ZwangsVerbindung::getAbhCode)
                                              .toList();
    log.info("Matched ZwangsVerbindung codes: {}", matchedCodes);

    var invalidAbhCodes = abhCodes.stream()
                                  .filter(code -> !matchedCodes.contains(code))
                                  .toList();

    if (!invalidAbhCodes.isEmpty()) {
      var incorrectCodes = StringUtils.join(invalidAbhCodes, ", ");
      log.info(
          "Buildability check of abh codes failed. There are missing configured abh codes: [{}]",
          incorrectCodes);
      LogUtil.logEnd();
      request.setErrorMessage(
          MessageFormat.format(OmConstants.BWFPS_ERROR_ABH_NOT_ORDER_AVAILABLE, incorrectCodes));
      request.setTdIdMessage(OmConstants.BWFPS_ABH_NOT_ORDER_AVAILABLE);
      throw new OrderCreationInterruptedException();
    }

    var duplicateAbhCodes = matchedCodes.stream()
                                        .collect(groupingBy(code -> code,
                                            Collectors.counting()))
                                        .entrySet()
                                        .stream()
                                        .filter(entry -> entry.getValue() > 1)
                                        .map(Map.Entry::getKey)
                                        .toList();

    if (!duplicateAbhCodes.isEmpty()) {
      var duplicates = StringUtils.join(duplicateAbhCodes, ", ");
      log.info(
          "Buildability check of abh codes failed. There are duplicates abh codes configured: [{}]",
          duplicates);
      LogUtil.logEnd();
      request.setErrorMessage(OmConstants.BWFPS_INVALID_CCS_RESPONSE_MESSAGE);
      request.setTdIdMessage(OmConstants.BWFPS_INVALID_CCS_RESPONSE_TDID);
      throw new OrderCreationInterruptedException();
    }

    return true;
  }

  private BwfpsBuildabilityCheckResult orderBuildabilityCheck(ApiV1BwfpsOrderRequest request,
      List<VehicleConfigurationEquipmentDto> configurationEquipments, String pricingDate,
      LocalDate requestedDeliveryDate, Brand brand, MasterData portfolio,
      MasterData discountPortfolio, boolean ignoreRequestedDeliveryDate, String consumingMarket) {
    var herstellerCode = request.getIdoc()
                                .getE1edp01()
                                .getZdbmEkpoIdoc()
                                .getHerstBestCode();

    var rcvprn = request.getIdoc()
                        .getEdiDc40()
                        .getRcvprn();

    var colourOptions = request.getIdoc()
                               .getE1edp01()
                               .getZdbmOptionsIdoc()
                               .stream()
                               .filter(
                                   e -> OmConstants.BWFPS_COLOUR_CODE_TYPE.equals(e.getZzk0010()))
                               .toList();

    var abhCodes = request.getIdoc()
                          .getE1edp01()
                          .getZdbmOptionsIdoc()
                          .stream()
                          .filter(option -> BWFPS_GENERAL_CODE_TYPE.equals(option.getZzk0010()))
                          .map(ZdbmOption::getZzk0012)
                          .filter(zwangsVerbindungService::isAbhCode)
                          .collect(Collectors.toSet());

    var builder = BwfpsBuildabilityCheckResult.builder();

    if (pricingDate.isEmpty()) {
      log.info("Pricing date is empty");
      request.setErrorMessage(OmConstants.BWFPS_INVALID_CCS_RESPONSE_MESSAGE);
      request.setTdIdMessage(OmConstants.BWFPS_INVALID_CCS_RESPONSE_TDID);
      return builder.isBuildable(false)
                    .build();
    }

    if (isNull(portfolio)) {
      log.info(MASTERDATA_NOT_FOUND, herstellerCode);
      request.setErrorMessage(OmConstants.BWFPS_FALSE_VEHICLE_TYPE);
      request.setTdIdMessage(OmConstants.BWFPS_FALSCHER_FAHRZEUGTYP_TDID);

      throw new OrderCreationInterruptedException();
    }

    try {
      if (!passBasicCheck(portfolio, brand, rcvprn, colourOptions, abhCodes, request)) {
        log.info("Basic check order request validation failed");
        return builder.isBuildable(false)
                      .build();
      }
      log.info("Basic check order request validation completed");
      var buildabilityCheckResult = passBuildabilityCheck(request, configurationEquipments,
          requestedDeliveryDate, portfolio, discountPortfolio, brand, ignoreRequestedDeliveryDate);
      return builder.isBuildable(buildabilityCheckResult.isBuildable())
                    .state(buildabilityCheckResult.getState())
                    .validatedPrices(buildabilityCheckResult.getValidatedPrices())
                    .build();
    } catch (EntityNotFoundException e) {
      log.info("Error occurred: " + e);
      request.setErrorMessage(OmConstants.BWFPS_INVALID_CCS_RESPONSE_MESSAGE);
      request.setTdIdMessage(OmConstants.BWFPS_INVALID_CCS_RESPONSE_TDID);
      return builder.isBuildable(false)
                    .build();
    } catch (OrderCreationInterruptedException e) {
      log.info("Order can't be created");
      LogUtil.logEnd();
      throw e;
    }
  }

  @SneakyThrows
  private boolean updateDiscountableAndLegacyCodeTypeInfoInOptions(VehicleConfigDto config,
      Order order) {
    var vehicleComponents = config.getVehicleComponents();
    if (CollectionUtils.isEmpty(vehicleComponents)) {
      return false;
    }

    Map<String, Boolean> ccsDiscountableMap = new HashMap<>();
    Map<String, String> ccsLegacyCodeTypeMap = new HashMap<>();

    vehicleComponents.forEach(e -> {
          ccsDiscountableMap.put(e.getCode(), e.getRebatable());
          ccsLegacyCodeTypeMap.put(e.getCode(), e.getLegacyCodeType());
        }
    );

    order.getOptions()
         .forEach(e -> {
               if (e.getCodeType()
                    .equals(OmConstants.BWFPS_COLOUR_CODE_TYPE)) {
                 e.setRebatable(ccsDiscountableMap.get(e.getCode()
                                                        .replace("MB", BLANK)
                                                        .trim()));
               } else {
                 if (Boolean.TRUE.equals(ccsDiscountableMap.get(e.getCode()))) {
                   e.setRebatable(true);
                 }
               }
               e.setLegacyCodeType(ccsLegacyCodeTypeMap.get(e.getCode()));
             }
         );
    log.info("Updated discountable info for options");
    return true;
  }

  @Override
  public void setAfabProcessCount(Order order) {
    order.incrementAfabProcessCount();
    repository.save(order);
  }

  private String getOrSubstringOptionCode(String code) {
    if (code.startsWith(OmConstants.BWFPS_COLOUR_CODE_LEADING_CHARS)) {
      return code.substring(3);
    }

    return code;
  }

  private boolean getRelevantOptionCode(ZdbmOption option) {
    return ofNullable(option.getZz0068())
        .map(e -> !e.equalsIgnoreCase(OmConstants.BWFPS_IGNORE_OPTION))
        .orElse(true);
  }

  private boolean abhRelevantCheck(VehicleConfigDto vehicleConfig) {
    return vehicleConfig.getVehicleComponents()
                        .stream()
                        .filter(e -> ofNullable(e.getLegacyCodeType())
                            .orElse(BLANK)
                            .equals(OmConstants.ABH_LEGACY_CODE_TYPE))
                        .map(SelectableOptionCodeDto::getCode)
                        .anyMatch(this::abhCodeCheck);
  }

  private boolean abhCodeCheck(String code) {
    return zwangsVerbindungService.findAllABHCodesByAbhType(AbhType.GU)
                                  .contains(code)
        ;
  }

  private Double calculateBodybuilderWorkCost(VehicleConfigDto vehicleConfig, String baumuster,
      LocalDate requestedDeliveryDate) {
    log.info("Entering bodyBuilderWorkCost calculation...");

    var abhLegacyCodeCodes = vehicleConfig.getVehicleComponents()
                                          .stream()
                                          .filter(e -> OmConstants.ABH_LEGACY_CODE_TYPE.equals(
                                              ofNullable(e.getLegacyCodeType())
                                                  .orElse(BLANK)))
                                          .map(SelectableOptionCodeDto::getCode)
                                          .collect(Collectors.toList());

    return zwangsVerbindungService.findAllByBodyBuilderCriteria(
                                      abhLegacyCodeCodes,
                                      AbhType.GU,
                                      baumuster,
                                      requestedDeliveryDate
                                  )
                                  .values()
                                  .stream()
                                  .mapToDouble(e -> ofNullable(e)
                                      .orElse(0.0))
                                  .sum();
  }

  @Override
  public String generateCommissionNumber(String baumuster, Brand brand, int year) {

    log.info(
        "Entering commission number generation based on baumuster and commission number for the brand : {}",
        brand.getName());
    if (isEmpty(baumuster) || baumuster.length() < 3) {
      throw new IllegalArgumentException(
          "Cannot extract baumuster prefix because its length is less than 3 chars");
    }

    var prefix = baumuster.substring(0, 3);

    var nextSequence = switch (prefix) {
      case "447" -> this.getNextSequence(of("447"), brand, year);
      case "907", "910" -> this.getNextSequence(of("907", "910"), brand, year);
      case "420" -> this.getNextSequence(of("420"), brand, year);
      default -> throw new IllegalArgumentException(UNKNOWN_BAUMUSTER_PREFIX + prefix);
    };

    var firstDigit = switch (prefix) {
      case "447" -> '5';
      case "907", "910" -> '7';
      case "420" -> '8';
      default -> throw new IllegalArgumentException(UNKNOWN_BAUMUSTER_PREFIX + prefix);
    };

    return valueOf(firstDigit) +
           year % 10 +
           brand.getAfabAreaCode() +
           format("%05d", nextSequence);
  }

  public String generateCommissionNumber(String baumuster, Brand brand, int year, int sequence) {
    log.info("Entering commission number generation based on baumuster: {}, year: {}, sequence: {} for the brand : {}",
            baumuster, year, sequence, brand.getName());
    if (isEmpty(baumuster) || baumuster.length() < 3) {
      throw new IllegalArgumentException(
              "Cannot extract baumuster prefix because its length is less than 3 chars");
    }

    var prefix = baumuster.substring(0, 3);

    var firstDigit = switch (prefix) {
      case "447" -> '5';
      case "907", "910" -> '7';
      case "420" -> '8';
      default -> throw new IllegalArgumentException(UNKNOWN_BAUMUSTER_PREFIX + prefix);
    };

    return valueOf(firstDigit) +
            year % 10 +
            brand.getAfabAreaCode() +
            format("%05d", sequence);
  }

  @Override
  public Optional<Order> getForCommissionNumber(String commissionNumber) {
    return repository.findByNumber(commissionNumber);
  }

  @Override
  @Transactional
  public void updateSixtOrdersWithColorCodes() {
    var brand = brandService.findByName("Sixt");
    log.info("brand Sixt found");
    var orders = repository.findAllByActiveAndBrand_Id(ACTIVE, brand.getId())
                           .stream()
                           .filter(order ->
                               order.getVehicleConfiguration()
                                    .getVehicleConfigurationEquipments()
                                    .stream()
                                    .noneMatch(option -> option.getCodeType()
                                                               .equals(COLOUR_CODE_TYPE)))
                           .toList();

    log.info("Fetched all Sixt orders with missing color option");

    var portfolioIds = orders.stream()
                             .map(Order::getPortfolioId)
                             .collect(Collectors.toSet());

    Map<Long, SelectableOptionCodeDto> portfolioColorMap = masterDataService.findAllPortfoliosByIds(
                                                                                portfolioIds, brand.getId())
                                                                            .stream()
                                                                            .collect(
                                                                                Collectors.toMap(
                                                                                    MasterData::getPortfolioId,
                                                                                    portfolio -> portfolio.getConfiguration()
                                                                                                          .getOptions()
                                                                                                          .stream()
                                                                                                          .filter(
                                                                                                              option ->
                                                                                                                  option.getSelected()
                                                                                                                  && option.getCodeType()
                                                                                                                           .equals(
                                                                                                                               COLOUR_CODE_TYPE))
                                                                                                          .findFirst()
                                                                                                          .orElseThrow(
                                                                                                              () -> new RuntimeException(
                                                                                                                  "Color code is missing in portfolio:"
                                                                                                                  + portfolio.getPortfolioId())))
                                                                            );

    log.info("Portfolios fetched succesfully");

    orders.forEach(order ->
    {
      SelectableOptionCodeDto colorOption = ofNullable(
          portfolioColorMap.get(order.getPortfolioId()))
          .orElseThrow(() -> new RuntimeException(
              format(
                  "Portfolio with id %s doesn't exist",
                  order.getPortfolioId())));
      order.getVehicleConfiguration()
           .getVehicleConfigurationEquipments()
           .add(OptionMapper.INSTANCE.selectableToVehicleEquipment(colorOption));
    });

    log.info("All orders updated");

    saveAll(orders);
  }

  @Override
  @Transactional
  public void copyConfigurationForSixtOrders(String commissionNumberFrom,
      String commissionNumberTo) {
    var brand = brandService.findByName("Sixt");
    log.info("brand Sixt found");
    var orders = repository.findByBrandIdAndInCommissionNumberRange(brand.getId(),
                               parseLong(commissionNumberFrom),
                               parseLong(commissionNumberTo)
                           )
                           .stream()
                           .toList();
      log.info("Fetched all Sixt orders with required category size: " + orders.size());

    var portfolioIds = orders.stream()
                             .map(Order::getPortfolioId)
                             .collect(Collectors.toSet());

    var portfolios = masterDataService.findAllPortfoliosByIds(portfolioIds, brand.getId());

    orders.forEach(
        order -> {
          var vehicleConfig = order.getVehicleConfiguration();
          var portfolioId = order.getPortfolioId();
          var optionalMasterData = portfolios.stream()
                                             .filter(portfolio -> portfolio.getPortfolioId()
                                                                           .equals(portfolioId))
                                             .findFirst();
          if (optionalMasterData.isPresent()) {
            var masterData = optionalMasterData.get();
            var configuration = masterData.getConfiguration();
            var vehicleConfigurationEquipments = configuration.getOptions()
                                                              .stream()
                                                              .filter(
                                                                  SelectableOptionCodeDto::getSelected)
                                                              .filter(option -> !option.getHidden())
                                                              .map(
                                                                  OptionMapper.INSTANCE::selectableToVehicleEquipment)
                                                              .toList();
            vehicleConfig.setVehicleConfigurationEquipments(vehicleConfigurationEquipments);
            order.setInitConfig(vehicleConfig);
            order.setApprovedConfig(vehicleConfig);
            order.setVehicleConfiguration(vehicleConfig);
            log.info("save order:" + order.getNumber());
            repository.save(order);
          }
        }
    );
    log.info("copy config done for commission_number From:" + commissionNumberFrom
             + " commission_number To:" + commissionNumberTo);
  }

  @Override
  @Transactional
  public void toggleAddedOptions(long brandId,
      String commissionNumberFrom,
      String commissionNumberTo) {
    var brand = brandService.findById(brandId);
    log.info("brand found: " + brand.getName());
    var orders = (!commissionNumberFrom.isEmpty() && !commissionNumberTo.isEmpty()) ?
        repository.findByBrandIdAndInCommissionNumberRange(
            brand.getId(),
            parseLong(commissionNumberFrom),
            parseLong(commissionNumberTo)
        ) : repository.findAllByBrand_Id(brandId);
    orders = orders.stream()
                   .filter(order -> !order.getAddedOptions()
                                          .isEmpty())
                   .toList();

    log.info("Fetched " + orders.size() + " orders within provided range / all with added options");

    orders.forEach(
        order -> {
          var addedOptions = order.getAddedOptions()
                                  .stream()
                                  .map(option -> {
                                    option.setHidden(false);
                                    return option;
                                  })
                                  .toList();
          var vehicleConfig = order.getVehicleConfiguration();
          var vehicleConfigurationEquipments = order.getVehicleConfiguration()
                                                    .getVehicleConfigurationEquipments();
          var addedOptionsCodes = addedOptions.stream()
                                              .map(VehicleConfigurationEquipmentDto::getCode)
                                              .toList(); // fetching all added option codes

          vehicleConfigurationEquipments = vehicleConfigurationEquipments.stream()
                                                                         .map(
                                                                             option -> {
                                                                               if (addedOptionsCodes.contains(
                                                                                   option.getCode())) {
                                                                                 option.setHidden(
                                                                                     false);
                                                                               }
                                                                               return option;
                                                                             }
                                                                         )
                                                                         .collect(
                                                                             Collectors.toList()); // setting added options codes existing in vehicle config hidden flag as false

          var vehicleCodes = vehicleConfigurationEquipments.stream()
                                                           .map(
                                                               VehicleConfigurationEquipmentDto::getCode)
                                                           .toList(); // fetching all vehicle config option codes

          var codesMissingInVehicleConfig = addedOptions.stream()
                                                        .filter(option -> !vehicleCodes.contains(
                                                            option.getCode()))
                                                        .toList();
          if (!codesMissingInVehicleConfig.isEmpty()) {
            vehicleConfigurationEquipments.addAll(codesMissingInVehicleConfig);
          }
          vehicleConfig.setVehicleConfigurationEquipments(vehicleConfigurationEquipments);

          order.setAddedOptions(addedOptions);
          order.setVehicleConfiguration(vehicleConfig);
          order.setApprovedConfig(vehicleConfig);
          log.info("save order:" + order.getNumber());
          repository.save(order);
        }
    );
  }

  @Override
  public List<Order> getAllOrdersWithStatusOrange(String customerNumber) {
    var response = repository.findAllByBrand_CustomerNumberAndStatus_ColorAndActive(customerNumber,
        ORANGE, ACTIVE).stream().map(this::setVinAndStatus).toList();
    log.info("{} orders were retrieved", response.size());
    return response;
  }

  @Override
  public void updateOrangeOrderStatusByCommissionNumber(String commissionNumber,
      String customerNumber) {
    var order = repository.findByNumberAndBrand_CustomerNumberAndActive(commissionNumber,
                              customerNumber, true)
                          .orElseThrow(EntityNotFoundException::new);
    log.info("Order with id: {} is retrieved", order.getId());
    LogUtil.setTag("orderId", String.valueOf(order.getId()));

    if (order.getStatus()
             .getColor() != ORANGE) {
      throw new RegularBadRequestException("No approval possible for provided commission number.");
    }

    var previousState = order.getStatus()
                             .getState();
    log.info("Previous State: {}", previousState);

    if (previousState == StatusState.CONFIG_CHANGED) {
      order.setApprovedConfig(order.getVehicleConfiguration());
      order.setAddedOptions(null);
      order.setRemovedOptions(null);
    } else if (previousState == StatusState.DELIVERY_DATE_CHANGED) {
      order.setOldDeliveryDateQuota(null);
    }

    order.setStatus(orderStatusService.determineStatus(order));
    updateOrderConfirmationStatus(order, order.getStatus());
    repository.save(order);
    log.info("Update status by commission number completed");
  }

  @Override
  @Transactional
  public void updateOrangeOrdersStatus(Set<String> сommissionNumbers, String customerNumber) {
    var orders = CollectionUtils.isEmpty(сommissionNumbers) ?
        repository.findAllByBrand_CustomerNumberAndStatus_ColorAndActive(
            customerNumber, ORANGE, ACTIVE
        ) :
        repository.findAllByBrand_CustomerNumberAndStatus_ColorAndActiveAndNumberIn(
            customerNumber, ORANGE, ACTIVE, сommissionNumbers
        );
    log.info("{} orders were retrieved", orders.size());
    for (var order : orders) {
      var previousState = order.getStatus()
                               .getState();
      log.info("Previous State: {}", previousState);
      if (previousState == StatusState.CONFIG_CHANGED) {
        order.setApprovedConfig(order.getVehicleConfiguration());
        order.setAddedOptions(null);
        order.setRemovedOptions(null);
      } else if (previousState == StatusState.DELIVERY_DATE_CHANGED) {
        order.setOldDeliveryDateQuota(null);
      }
      order.setStatus(orderStatusService.determineStatus(order));
      updateOrderConfirmationStatus(order, order.getStatus());
    }
    repository.saveAll(orders);
    log.info("Update status by bulk completed");
  }


  private long getNextSequence(List<String> baumusterPrefixes, Brand brand, int year) {
    try {
      long sequence = ofNullable(
          repository.getNextSequence(baumusterPrefixes, brand.getId(), year))
          .map(commissionNumber -> parseLong(commissionNumber.substring(5))
                                   + 1)
          .orElse(0L);
      log.info("Sequence value from order table: {}", sequence);
      if (sequence <= 0) {
        String[] stringsequence = brandRepository.findCommissionNumberRangeById(brand.getId());
        sequence = parseLong(stringsequence[0]);
        log.info("Commission number range sequence value from brand table: {}",
            Arrays.toString(stringsequence));
      }

      return sequence;
    } catch (Exception e) {
      throw new IllegalArgumentException("Cannot find the commission number range");
    }
  }

  @Override
  public Order save(Order orders) {
    return repository.save(orders);
  }

  private LocalDate updateDeliveryDate(String ecktype, LocalDate deliveryDate, Brand brand,
      boolean isPkw, ApiV1BwfpsOrderRequest request) {
    if (isPkw) {
      return ofNullable(deliveryDate)
          .orElse(LocalDate.now());
    }

    long minDeliveryDays = getMinDeliveryDays(ecktype, brand, request);
    return ofNullable(deliveryDate)
        .filter(
            date -> ChronoUnit.DAYS.between(LocalDate.now(), date) >= minDeliveryDays)
        .orElseGet(() -> LocalDate.now()
                                  .plusDays(minDeliveryDays));
  }

  private long getMinDeliveryDays(String ecktype, Brand brand,
      ApiV1BwfpsOrderRequest request) {
    var ranges = masterDataService.findAllByCustomerModelName(ecktype, brand.getId())
                                  .stream()
                                  .map(MasterData::getRange)
                                  .distinct()
                                  .toList();

    if (CollectionUtils.isEmpty(ranges)) {
      log.error(MASTERDATA_NOT_FOUND, ecktype);
      request.setErrorMessage(OmConstants.BWFPS_FALSE_VEHICLE_TYPE);
      request.setTdIdMessage(OmConstants.BWFPS_FALSCHER_FAHRZEUGTYP_TDID);
      throw new BwfpsEcktypeNotFoundException();
    }

    if (ranges.size() == 1) {
      var range = ranges.get(0);
      var orderRequestValidation = orderRequestValidationRepository.findByRangeAndBrandIdAndActive(
          range,
          brand.getId(), ACTIVE);
      if (orderRequestValidation.isEmpty()) {
        log.error("No order request validation can be found for range: " + range);
        throw new EntityNotFoundException();
      }

      return orderRequestValidation
          .map(OrderRequestValidation::getRequestedDeliveryLeadTime)
          .orElseThrow(() -> {
            log.error("No requested delivery lead time was set for range: " + range);
            return new OrderRequestValidationInvalidException();
          });
    } else {
      throw new PortfolioValidationException("Range is ambiguous");
    }
  }
/***
//  private LocalDate updateDeliveryDate(String ecktype, LocalDate deliveryDate, Brand brand,
//      boolean isBbkp, boolean isPkw) {
//    if (isPkw) {
//      return deliveryDate;
//    }
//
//    long minDeliveryDays = getMinDeliveryDays(ecktype, brand, isBbkp);
//    return ofNullable(deliveryDate)
//        .filter(
//            date -> ChronoUnit.DAYS.between(LocalDate.now(), date) >= minDeliveryDays)
//        .orElseGet(() -> LocalDate.now()
//                                  .plusDays(minDeliveryDays));
//  }

//  private long getMinDeliveryDays(String ecktype, Brand brand, boolean isBbkp) {
//    var ranges = masterDataService.findAllByCustomerModelName(ecktype, brand.getId())
//                                  .stream()
//                                  .filter(MasterData::isActive)
//                                  .map(MasterData::getRange)
//                                  .distinct()
//                                  .toList();
//
//    if (CollectionUtils.isEmpty(ranges)) {
//      log.error(MASTERDATA_NOT_FOUND, ecktype);
//      throw new BwfpsEcktypeNotFoundException();
//    }
//
//    if (ranges.size() == 1) {
//      var range = ranges.get(0);
//      var orderRequestValidation = orderRequestValidationRepository.findByRangeAndBrandIdAndActive(
//          range,
//          brand.getId(), ACTIVE);
//      if (orderRequestValidation.isEmpty()) {
//        log.error("no order request validation can be found for range " + range);
//        throw new EntityNotFoundException();
//      }
//
//      return orderRequestValidation
//          .map(e -> isBbkp ? e.getBuildabilityCheckLeadTime() : e.getRequestedDeliveryLeadTime())
//          .orElseThrow(() -> {
//            log.error("no buildability check lead time was set for range " + range);
//            return new OrderRequestValidationInvalidException();
//          });
//    } else {
//      throw new PortfolioValidationException("Range is ambiguous");
//    }
//  }
*/
  @Override
  public Double calculateBodybuilderWorkCost(List<VehicleConfigurationEquipmentDto> options,
      String baumuster, LocalDate requestedDeliveryDateFrom) {
    log.info("Entering bodyBuilderWorkCost calculation for vanDC streaming...");
    var abhLegacyCodeCodes = options.stream()
                                    .filter(e -> OmConstants.ABH_LEGACY_CODE_TYPE.equals(
                                        ofNullable(e.getLegacyCodeType())
                                            .orElse(BLANK)))
                                    .map(VehicleConfigurationEquipmentDto::getCode)
                                    .collect(Collectors.toList());
    return zwangsVerbindungService.findAllByBodyBuilderCriteria(abhLegacyCodeCodes, AbhType.GU,
                                      baumuster, requestedDeliveryDateFrom)
                                  .values()
                                  .stream()
                                  .mapToDouble(e -> ofNullable(e)
                                      .orElse(0.0))
                                  .sum();
  }

  private Order findByBedarfnumIfExists(Long bedarfNum) {
    return repository.findAllByExternalReferenceNumber(valueOf(bedarfNum))
                     .stream()
                     .peek(order -> {
                       if (StringUtils.equals(valueOf(bedarfNum),
                           order.getExternalReferenceNumber())
                           && isFalse(order.isActive())) {
                         throw new RegularBadRequestException(
                             format("BEDARF_NR %s is archived. Contact KAM",
                                 order.getExternalReferenceNumber()));
                       }
                     })
                     .filter(order -> isTrue(order.isActive()) && StringUtils.equals(
                         order.getExternalReferenceNumber(), valueOf(bedarfNum)))
                     .findFirst()
                     .orElse(null);
  }

  private static MasterData extractCorrespondingBWFPSPortfolio(List<MasterData> portfolios,
      LocalDate deliveryDate,
      String herstellerCode) {
    return portfolios.stream()
                     .filter(e -> DateUtils.isBetween(deliveryDate, e.getValidFrom(),
                         e.getValidTo()))
                     .findFirst()
                     .orElseThrow(() -> new LiefDatNotBetweenPortfolioValidityException(
                         format(
                             "No portfolio found: %s for delivery date: %s.",
                             herstellerCode, deliveryDate)));
  }

  @Override
  public List<String> expandRanges(List<ExternalOrderId> externalOrderIds) {
    var ranges = externalOrderIds.stream()
                                 .flatMap(this::process)
                                 .sorted()
                                 .toList();

    var uniquesRanges = new LinkedHashSet<>(ranges);

    if (uniquesRanges.size() != ranges.size()) {
      throw new OrderValidationException(false, "Duplicate entrie(s) found");
    }

    return ranges;
  }

  private Stream<String> process(ExternalOrderId entry) {
    if (entry.isSingleElement()) {
      if (!OrderAmendmentValidator.isValidOrderNumber(entry.start())) {
        if (entry.start().length() > MAX_ORDER_NUMBER_LENGTH) {
          throw new OrderValidationException(false, "External Order ID(s) exceed(s) 34 characters");
        } else {
          throw new OrderValidationException(false, "Invalid Order ID: " + entry.start());
        }
      }

      return Stream.of(entry.start());
    }

    return expandRange(entry.start(), entry.end()).stream();
  }

	private Set<String> expandRange(String start, String end) {
		var startOfRange = OrderAmendmentValidator.getOrderRange(start);
		var endOfRange = OrderAmendmentValidator.getOrderRange(end);

		if (!StringUtils.equals(startOfRange.prefix(), endOfRange.prefix())) {
			throw new OrderValidationException(false, "Character mismatch between the first and last Ext Order ID");
		}

		if (Long.parseLong(startOfRange.suffix()) > Long.parseLong(endOfRange.suffix())) {
			throw new OrderValidationException(false, "Second Ext Order ID needs to be bigger than first Ext Order ID");
		}

		return rangeClosed(parseInt(startOfRange.suffix()), parseInt(endOfRange.suffix()))
				.mapToObj(i -> {
							var number = startOfRange.prefix() +
									format("%0" + startOfRange.suffix().length() + "d", i);
			if (number.length() > MAX_ORDER_NUMBER_LENGTH) {
				throw new OrderValidationException(false, "External Order ID(s) exceed(s) 34 characters");
			}
			return number;
		}).collect(Collectors.toCollection(LinkedHashSet::new));
	}

//	private OrderRange getOrderRange(String number) {
//		isLastCharacterContainsDigit(number);
//		var matcherStart = ORDER_NUMBER_PATTERN.matcher(number);
//		if (matcherStart.matches()) {
//			var num = matcherStart.group(2);
//			var v = num.length() > 4 ? 5 : num.length();
//			var exp = "^([A-Za-z0-9 -./_]*)([0-9]{" + v + "})$";
//			Pattern ORDER_NUMBER_PATTERN = Pattern.compile(exp);
//			var nummatcher = ORDER_NUMBER_PATTERN.matcher(number);
//			if (nummatcher.matches()) {
//				var prefixStart = nummatcher.group(1);
//				var suffix = nummatcher.group(2);
//				return new OrderRange(prefixStart, suffix);
//			}
//		}
//		throw new IllegalArgumentException("Invalid pattern");
//	}

  private boolean isLastCharacterContainsDigit(String number) {
	char lastChar = number.charAt(number.length()-1);
  	if(!Character.isDigit(lastChar)) {
  		throw new IllegalArgumentException("Last character of an Ext Order ID always needs to be a digit");
  	}
  	return true;
  }

  @Override
  public Optional<Order> findByOrderNumber(String orderNum) {
    return repository.findByExternalReferenceNumberAndActive(orderNum, ACTIVE);
  }

  @Override
  public Optional<Order> findByCommissionNumber(String commissionNumber) {
    return repository.findByNumberAndActiveTrue(commissionNumber);
  }

  @Override
  public CreateOrderRequestDto createOrderRequest(Long portfolioId) {
    MasterData masterData = masterDataService.findAllByPortfolioIdAndActive(portfolioId, ACTIVE);
    if (nonNull(masterData)) {
      var configuration = masterData.getConfiguration();
      var brand = masterData.getBrand();
      var tosKey = masterData.getDeliveryLocation()
                             .getTosKey();
      var basePrice = configuration.getBasePrice();
      var options = selectableToOrderOptions(configuration.getOptions());
      var additionalOptionsPrice = calculateAdditionalOptionPrice(options);
      var totalVehiclePrice = basePrice + additionalOptionsPrice;
      var deltaWeight = Optional.ofNullable(masterData)
                                .map(MasterData::getConfiguration)
                                .map(Configuration::getDeltaWeight)
                                .map(WeightDto::getAmount)
                                .orElse(OmConstants.ZERO);
      var contractPrice = configuration.getContractPrice();
      var vehicleContracts = VehicleContracts.builder()
                                             .contractParty(ContractPartyDto
                                                 .builder()
                                                 .contractPartyId(
                                                     brand.getCustomerNumber())
                                                 .build())
                                             .contractPrice(
                                                 PriceUtils.roundToHundredths(contractPrice))
                                             .build();
      var vehicleConfiguration = VehicleConfiguration.builder()
                                                     .vehicleConfigurationEquipments(
                                                         options.stream()
                                                                .filter(item -> nonNull(
                                                                    item.getCodeType()))
                                                                .filter(
                                                                    item -> nonNull(item.getCode()))
                                                                .filter(item -> nonNull(
                                                                    item.getSelected()))
                                                                .filter(e -> e.getSelected()
                                                                              .equals(true))
                                                                .toList())
                                                     .build();

      var order = Order.builder()
                       .portfolioId(masterData.getPortfolioId())
                       .externalReferenceNumber(BLANK)
                       .baseVehiclePrice(BigDecimal.valueOf(basePrice))
                       .totalVehiclePrice(PriceUtils.roundToHundredths(totalVehiclePrice))
                       .deltaWeight(deltaWeight)
                       .vehicleContracts(vehicleContracts)
                       .vehicleConfiguration(vehicleConfiguration)
                       .deliveryLocation(DeliveryLocation.builder()
                                                         .tosKey(tosKey)
                                                         .build())
                       .baumuster(masterData.getBaumuster())
                       .nst(masterData.getNst())
                       .build();

      return CreateOrderRequestDto.formOrderRequest(order);
    } else {
      log.error("No active portfolio is available for the ID: " + portfolioId);
      throw new EntityNotFoundException("No active portfolio is available for the ID: ",
          String.valueOf(portfolioId));
    }
  }

	@Override
	public void updateOrders(Long brandId, List<String> commissionNumbers) {
		log.info("Update orders price:{} : {} " + brandId, commissionNumbers);
		var orders =
		        isEmpty(commissionNumbers) ?
		            repository.findAllByBrandIdAndActive(brandId, ACTIVE) :
		            	repository.findAllByBrandIdAndActiveAndNumberIn(brandId, ACTIVE, commissionNumbers);
		
		if (nonNull(orders)) {
			orders.forEach(order -> {
				var options = order.getVehicleConfiguration()
                        .getVehicleConfigurationEquipments()
                        .stream()
                        .filter(option -> Optional.ofNullable(option.getSelected())
                                                  .orElse(false))
                        .toList();
				var baseVechiclePriceDiscount = SalesOrderUtils.calculateBaseVehiclePriceDiscount(options, 
		                order.getBaseVehiclePrice().doubleValue(), 
		             	order.getDiscountBaseVehicle());
				var totalOptionsPriceDiscount = SalesOrderUtils.calculateTotalOptionPriceDiscount(options ,order.getDiscountEquipment());
				var netVehiclePrice = SalesOrderUtils.
						calculateTotalVehiclePriceDiscount(baseVechiclePriceDiscount , totalOptionsPriceDiscount);
				order.setNetVehiclePrice(BigDecimal.valueOf(PriceUtils.roundToHundredths(netVehiclePrice)));
			});
			repository.saveAll(orders);
		} else {
			 log.error("No orders is available for the brand: " + brandId);
		      throw new EntityNotFoundException("No orders portfolio is available for the brand: ",brandId);
		}
		
	}

  @Override
  public void processOrders(Long brandId, String commissionNumberFrom, String commissionNumberTo, List<String> commissionNumbers) {
    var queueType = QueueType.CREATION;
    var delayTime = 1;
    var priority = 1L;
    if(!commissionNumbers.isEmpty()) {
      var orders = repository.findAllByBrandIdAndActiveAndNumberIn(brandId, ACTIVE, commissionNumbers);
      log.info(orders.size() + " orders got fetched for list");
      orders.forEach(
              order -> {
                var afabOrder = AfabOrderQueue.builder()
                        .orderId(order.getId())
                        .type(queueType)
                        .executionDelayInMinutes(delayTime)
                        .priority(priority)
                        .build();
                afabOrderQueueRepository.save(afabOrder);
              }
      );
    } else {
      var orders = repository.findByBrandIdAndInCommissionNumberRange(brandId, parseLong(commissionNumberFrom), parseLong(commissionNumberTo));
      log.info(orders.size() + " orders got fetched for range");
      orders.forEach(
              order -> {
                var afabOrder = AfabOrderQueue.builder()
                        .orderId(order.getId())
                        .type(queueType)
                        .executionDelayInMinutes(delayTime)
                        .priority(priority)
                        .build();
                afabOrderQueueRepository.save(afabOrder);
              }
      );
    }
  }

  @Override
  public void adjustCommissionNumbers(Long brandId, Long portfolioId, String baumuster, int seqStart, int seqEnd) {
    var orders = repository.findByBrandIdAndPortfolioIdAndBaumusterAndActiveTrueOrderById(brandId, portfolioId, baumuster);
    if(seqEnd - seqStart + 1 != orders.size()) {
      log.info("Orders count: " + orders.size() + " doesn't match sequence range(" + seqStart + " - " + seqEnd + ")") ;
    } else {
      var brand = brandService.findById(brandId);
      for (int idx = 0; seqStart <= seqEnd; seqStart++, idx++) {
        var order = orders.get(idx);
        var commissionNumber = generateCommissionNumber(baumuster, brand, LocalDate.now().getYear(), seqStart);
        log.info("Commission number: " + commissionNumber + " is generated for the order with id: " + order.getId());
        order.setNumber(commissionNumber);
        repository.save(order);
      }
      log.info("Successfully adjusted commission number for portfolioId: {}" , portfolioId);
    }
  }

	public Order preBookingOrderMatching(Order order, BrandAdditionalOrderInfo orderMatching, boolean isBulkOrder) {
		log.info("Entered to find Dummy NST Mapping If Applicable");
		var brand = order.getBrand();
		List<String> dummyNstList = new ArrayList<>();
		if (brand.getOrganization().getOrganizationLevel().equals(OrganizationLevel.ES)) {
			log.info("Dummy NST Mapping Applicable");
			dummyNstList = nstMappingService.findAllByRealNstAndBaumuster(order.getNst(), order.getBaumuster(), brand.getId());
			log.info("Size of Dummy NST Mapping List :: {}", dummyNstList.size());
			if (dummyNstList.isEmpty()) {
				log.info("No Dummy NST Mapping found for the NST " + order.getNst());
				order.setNumber(StringUtils.EMPTY);
				order.setStatus(statusService.findStatusByState(StatusState.NST_MATCHING_FAILED));
                order.setErrorReason("The NST " + order.getNst() + " is not present in the NST Mapping Table.");
				return isBulkOrder ? setStatusAndInsertForFailure(order) : repository.save(order);
			} else {
				return findPreBookingOrderWithMatchingCriteria(order, orderMatching, isBulkOrder, dummyNstList, true);
			}
		} else {
			log.info("Dummy NST Mapping Not Applicable");
			return findPreBookingOrderWithMatchingCriteria(order, orderMatching, isBulkOrder, dummyNstList, false);
		}
	}

	public Order findPreBookingOrderWithMatchingCriteria(Order order, BrandAdditionalOrderInfo orderMatching,
			boolean isBulkOrder, List<String> nstArray, boolean dummyNstPresent) {
		log.info("Entered to find a prebooking with order matching criteria");
		var brand = order.getBrand();
		boolean matched = false;
		boolean isEmptyPreBookings = true;
		var baumusterMatchingCriteria = OrderMatchingUtils.findMatchingBaumuster(orderMatching.getOrderMatching(), order.getBaumuster());
		if(!(baumusterMatchingCriteria.isEmpty())) {
		for(MatchingCriteria matchingCriteria : baumusterMatchingCriteria)
		{
			if ((matchingCriteria.getCode()== null || matchingCriteria.getCode().isBlank())
					&& (matchingCriteria.getPaint() == null || matchingCriteria.getPaint().isBlank())) {
				log.info("Finding a prebooking without code and paint criteria");
				var preBookingOrder = vanDCDataRepository
											.findAllPreBookingByBaumusterAndOrderingMarketAndModelYearIsNullOrEmpty(
													matchingCriteria.getBaumuster(), String.valueOf(brand.getAfabAreaCode()),
													orderMatching.getOrderMatching().getDeliveryDateAccuracy(),
													order.getRequestedDeliveryDateFrom(), brand.getCustomerNumber(), nstArray, dummyNstPresent, 1L);
				if (!preBookingOrder.isEmpty()) {
					isEmptyPreBookings = false;
                    var commissionNumber = preBookingOrder.get(0).getCommissionNumber();
					log.info("Prebooking found with Commission number: " + commissionNumber);
					order.setNumber(commissionNumber);
					order.setOrderMatched(true);
					matched = true;
					break;
				}
			} else {
				log.info("Finding a prebooking with code or paint criteria");
				var preBookingOrders = vanDCDataRepository
											.findAllByBaumusterAndOrderingMarketAndModelYearIsNullOrEmpty(
													matchingCriteria.getBaumuster(), String.valueOf(brand.getAfabAreaCode()),
													orderMatching.getOrderMatching().getDeliveryDateAccuracy(),
													order.getRequestedDeliveryDateFrom(), brand.getCustomerNumber(), nstArray, dummyNstPresent);
				log.info("Size of prebooking orders are with baumuster :: {} :: {}",
						matchingCriteria.getBaumuster(), preBookingOrders.size());
				if (!preBookingOrders.isEmpty()) {
					isEmptyPreBookings = false;
					var commissionNumber = OrderMatchingUtils.findCommissionNumberFromPreBookingOrder(
							preBookingOrders, matchingCriteria, order);
					if (!(commissionNumber == null)) {
						log.info("Prebooking order found with Commission number: " + commissionNumber);
						order.setNumber(commissionNumber);
						order.setOrderMatched(true);
						matched = true;
						break;
					}
				}
			}
		}
			if (matched) {
				return isBulkOrder ? setStatusAndInsert(order) : setStatusAndSave(order);
			} else {
                log.info("No orders found in vandc with matching criteria");
    			order.setNumber(StringUtils.EMPTY);
		   		order.setStatus(statusService.findStatusByState(StatusState.ORDER_MATCHING_FAILED));
		   		order.setErrorReason(isEmptyPreBookings ? "There is no available Quota for the Baumuster "+order.getBaumuster()+" in AFAB" : order.getErrorReason());
		        return isBulkOrder ? setStatusAndInsertForFailure(order) : repository.save(order);
    		}
       	} else {
            log.info("No matching criteria found for the baumuster "+order.getBaumuster() );
      		order.setNumber(StringUtils.EMPTY);
	   		order.setStatus(statusService.findStatusByState(StatusState.ORDER_MATCHING_FAILED));
	   		order.setErrorReason("The Baumuster "+order.getBaumuster()+" is not present in the order matching settings.");
	        return isBulkOrder ? setStatusAndInsertForFailure(order) : repository.save(order);
       	}
	}

	private Order setStatusAndInsertForFailure(Order order) {
		log.info("Status determination orders error reason: {}",
				Optional.ofNullable(order.getErrorReason()).orElse("no error"));
		StatelessSession statelessSession = null;
		Transaction tx = null;
		try {
			statelessSession = sessionFactory.openStatelessSession();
			tx = statelessSession.beginTransaction();

			order.setCreatedDate(ZonedDateTime.now());
			order.setLastModifiedBy(BULK_ORDER_REQUEST);
			order.setLastModifiedDate(ZonedDateTime.now());
			statelessSession.insert(order);
			tx.commit();
		} catch (Exception exp) {
			log.error("Exception occured while saving the orders in BulkOrder placement flow {}",
					Arrays.toString(exp.getStackTrace()));
			throw new PersistenceException();
		} finally {
			try {
				if (statelessSession != null)
					statelessSession.close();
			} catch (Exception e) {
				log.error("Failed to close session", e);
			}

		}
		return order;

	}

	private Order setStatusAndInsert(Order order) {
		log.info("Status determination orders error reason: {}",
				Optional.ofNullable(order.getErrorReason()).orElse("no error"));
		StatelessSession statelessSession = null;
		Transaction tx = null;
		try {
			statelessSession = sessionFactory.openStatelessSession();
			tx = statelessSession.beginTransaction();

			OrderStatus status = statusService.determineStatus(order);
			order.setStatus(status);

			order.setCreatedDate(ZonedDateTime.now());
			order.setLastModifiedBy(BULK_ORDER_REQUEST);
			order.setLastModifiedDate(ZonedDateTime.now());
			statelessSession.insert(order);
			tx.commit();
		} catch (Exception exp) {
			log.error("Exception occured while saving the orders in BulkOrder placement flow {}",
					Arrays.toString(exp.getStackTrace()));
			throw new PersistenceException();
		} finally {
			try {
				if (statelessSession != null)
					statelessSession.close();
			} catch (Exception e) {
				log.error("Failed to close session", e);
			}

		}
		return order;

	}

	private boolean isOrderMatchingFailed(Order order) {
		return StatusState.ORDER_MATCHING_FAILED.equals(order.getStatus().getState())
				|| StatusState.NST_MATCHING_FAILED.equals(order.getStatus().getState());
	}

	private boolean isValidOrderingMarketForOrderMatching(Integer areaCode) {
		return OmConstants.ORDER_MATCHING_ORDERING_MARKETS.contains(areaCode);
	}

	@Override
	public Optional<Order> getForCommissionNumberActive(String commissionNumber) {
		return repository.findByNumberAndActiveTrue(commissionNumber);
	}

	@Override
	public void executeOrderMatching(List<Long> orderIds) {
		log.info("Execution Started");
		var orders = repository.findByIdIn(orderIds);
		for (Order order : orders) {
			var brand = order.getBrand();
			var isPreBookingApplicable = brand.isPrebooking() && isValidOrderingMarketForOrderMatching(brand.getAfabAreaCode());
			if(isPreBookingApplicable) {
		        log.info(" The order is applicable for pre  booking.");
		        var brandAdditionalOrderInfo = brandOrderInfoService.getOrderTransmissionSettings(brand.getId());
		        if(brandAdditionalOrderInfo != null && brandAdditionalOrderInfo.getOrderMatching() != null) {
		          var automatedOrderMatching = brandAdditionalOrderInfo.getOrderMatching().getAutomatedOrderMatching();
		          var isOrderMatchingApplicable = automatedOrderMatching != null && automatedOrderMatching;
		          if (isOrderMatchingApplicable) {
		            log.info(ORDER_MATCHING_MSG);
		             preBookingOrderMatching(order, brandAdditionalOrderInfo,false);
		          }
		        }
		      }
		}
		repository.saveAll(orders);
		log.info("Execution Completed");
	}

    void resetStatusOfOrder(Order order){
      order.setCreatedInAfab(false);
      order.setAfabProcessCount(0L);
      order.setOrderMatched(false);
      order.setStatus(statusService.findStatusByState(StatusState.NEW_ORDER_REQUEST_RECEIVED));
      order.setNumber(null);
      order.setTransferRequestTimestamp(null);
      order.setTransferTimestamp(null);
      order.setMetadata(null);
      order.setCalculatedProductionDateTo(null);
      order.setChangeabilityDate(null);
      order.setPlannedDeliveryDate(null);
      order.setPlantId(null);
      order.setPlantName(null);
      order.setBankStatusFinal(null);
      order.setRegistrationCertificateNumber(null);
      order.setRegistrationCertificateDispatchDate(null);
      order.setNetOrderValue(null);
      order.setPdi(null);
      order.setDeliveryDateQuota(null);
      order.setOldDeliveryDateQuota(null);
      order.setTransportationCost(null);
      order.setAddedOptions(null);
      order.setRemovedOptions(null);
      order.setVehicleDispatchDate(null);
      order.setVehicleProductionEndDate(null);
      order.setVehicleProductionStartDate(null);
      order.setErrorReason(null);
      order.setInvoiceDate(null);
      order.setApprovedConfig(null);
      order.setInvoiceNo(null);
      order.setProductionNumber(null);
      order.setReplicationTimestamp(null);
      order.setVersionNumber(null);
      order.setSource(null);
      order.setTransmissionFailure(null);
    }

    @Override
    public void reconcileOrderConfigs(List<String> commissionNumbers) {
        for (String commissionNumber : commissionNumbers) {
          try {
            boolean priceChangeDetected = false;
            var order = repository.findByNumberAndActiveTrue(commissionNumber)
                    .orElseThrow(() -> new EntityNotFoundException("Active Order not found for commission number: " + commissionNumber));

            if (order.getVehicleConfiguration() != null && order.getInitConfig() != null) {
              Set<String> initCodes = order.getInitialOptions().stream()
                      .map(VehicleConfigurationEquipmentDto::getCode)
                      .collect(Collectors.toSet());

              List<VehicleConfigurationEquipmentDto> addedCodes = order.getOptions().stream()
                      .filter(code -> !initCodes.contains(code.getCode()))
                      .collect(Collectors.toList());

              if (!addedCodes.isEmpty()) {
                Brand brand = order.getBrand();
                String date = order.getVehicleContracts().getRequestedDeliveryDateFrom().toString();
                String pricingDate = (order.getBrand().isOrganizationLevelDE() && Objects.nonNull(order.getPricingDate())) ?
                        order.getPricingDate().toString() : date;
                String targetMarket = !brand.isOrganizationLevelDE() ? brand.getTargetMarket() :
                        MarketUtils.getMarket(DEFAULT_LANGUAGE, brand.getParsedCountryIsoCode(), brand.getParsedTargetMarket());
                String models = ModelUtils.getModels(order.getBaumuster(), order.getNst());

                String vehicleId = ConfigurationUtils.buildVehicleIdForVehicleConfigurationEquipment(
                        models, targetMarket, order.getOptions());
                VehicleConfigDto ccsConfig = ccsService.getVehicleConfig(vehicleId, date, pricingDate);

                for (VehicleConfigurationEquipmentDto addedCode : addedCodes) {
                  PriceInformationDto addedCodePriceInfo = addedCode.getPriceInformation();
                  Double addedCodeNetPrice = Optional.ofNullable(addedCodePriceInfo)
                          .map(PriceInformationDto::getNetPrice)
                          .orElse(0.0);

                  PriceInformationDto ccsPriceInfo = ccsConfig.getVehicleComponents().stream()
                          .filter(component -> component.getCode().equals(addedCode.getCode()))
                          .findFirst()
                          .map(SelectableOptionCodeDto::getPriceInformation)
                          .orElse(null);

                  Double ccsPrice = Optional.ofNullable(ccsPriceInfo)
                          .map(PriceInformationDto::getNetPrice)
                          .orElse(0.0);

                  double priceDifference = ccsPrice - addedCodeNetPrice;
                  if(Math.abs(priceDifference) > 0.01) {
                    log.info("Price change detected for order: {}  code: {}. Old Price: {}, New Price: {}",
                             commissionNumber, addedCode.getCode(), addedCodeNetPrice, ccsPrice);
                    addedCode.setPriceInformation(ccsPriceInfo);
                    priceChangeDetected = true;
                  }
                }
              }
            }
            if(priceChangeDetected){
              updatePriceDetails(order);
              repository.save(order);
            }
          } catch (Exception e) {
            log.warn("Skipping order with commission number {} due to exception: {}", commissionNumber, e.getMessage());
          }
        }
    }
    
	@Override
	public List<Order> getAllOrdersFromCommissionNumber(List<String> commissionNumbers, Long brandId) {
		log.info("Get all commission numbers from the given range,  CommisionNumbers: {}" ,commissionNumbers);
		return repository.findByNumbersAndActiveTrue(commissionNumbers,brandId);
	}
	
	@Override
	public List<Order> getAllOrdersFromExtOrderId(List<String> extOrderIds,Long brandId) {
		log.info("Get all commission numbers from the given range,  ExternalOrderIds: {}" ,extOrderIds);
		return repository.findByExtOrderIdndActiveTrue(extOrderIds,brandId);
	}
	
	@Override
	public List<Order> getAllOrdersFromOrderDate(List<LocalDate> dates,Long brandId) {		
			return repository.findByOrderDateAndActiveTrue(dates, brandId);	
	}

  @Override
  public void updatePriceDetails(Order order) {
    log.info("Updating price details for order id: {}", order.getId());
    Brand brand = order.getBrand();
    var isUkBrand = brand.isOrganizationLevelUk();
    if (!isUkBrand) {
      var options = order.getVehicleConfiguration()
              .getVehicleConfigurationEquipments()
              .stream()
              .filter(option -> Optional.ofNullable(option.getSelected())
                      .orElse(false))
              .toList();
      var additionalOptionsPrice = calculateAdditionalOptionPrice(options);
      BigDecimal baseVehiclePrice = order.getBaseVehiclePrice();
      var totalVehiclePrice = baseVehiclePrice.doubleValue() + additionalOptionsPrice;
      var baseVehiclePriceDiscount = SalesOrderUtils.calculateBaseVehiclePriceDiscount(options,
              baseVehiclePrice.doubleValue(),
              order.getDiscountBaseVehicle());

      var totalOptionsPriceDiscount = SalesOrderUtils
              .calculateTotalOptionPriceDiscount(options, order.getDiscountEquipment());

      order.setNetVehiclePrice(
              calculateNetVehiclePrice(baseVehiclePriceDiscount, totalOptionsPriceDiscount));
      order.setAdditionalOptionsPrice(PriceUtils.roundToHundredths(additionalOptionsPrice));
      order.setTotalVehiclePrice(PriceUtils.roundToHundredths(totalVehiclePrice));

      if (OmConstants.BWFPS.equals(brand.getName())) {
        order.setBodybuilderWorkCost(order.getAbhRelevant()
                ? calculateBodybuilderWorkCost(
                options,
                order.getBaumuster(),
                order.getRequestedDeliveryDateFrom())
                : order.getBodybuilderWorkCost());

      }
    }
  }

  private static BigDecimal calculateNetVehiclePrice(double baseVehiclePriceDiscount,
                                                     double totalOptionsPriceDiscount) {
    Double totalVehiclePriceDiscount = SalesOrderUtils
            .calculateTotalVehiclePriceDiscount(baseVehiclePriceDiscount, totalOptionsPriceDiscount);
    return BigDecimal.valueOf(PriceUtils.roundToHundredths(totalVehiclePriceDiscount));
  }
}


