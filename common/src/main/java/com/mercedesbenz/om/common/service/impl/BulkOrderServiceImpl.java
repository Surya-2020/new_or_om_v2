package com.mercedesbenz.om.common.service.impl;

import static com.mercedesbenz.om.common.util.OmConstants.ACTIVE;
import static com.mercedesbenz.om.common.util.OmConstants.BULK_ORDER_REQUEST;
import static com.mercedesbenz.om.common.util.OmConstants.EXT;
import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;
import static org.apache.commons.collections4.CollectionUtils.isNotEmpty;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import com.mercedesbenz.om.common.entity.*;
import org.hibernate.SessionFactory;
import org.hibernate.StatelessSession;
import org.hibernate.Transaction;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.mercedesbenz.om.common.dto.SettingToggleDto;
import com.mercedesbenz.om.common.dto.bulkorder.BulkOrderDetailsDto;
import com.mercedesbenz.om.common.dto.bulkorder.BulkOrderDto;
import com.mercedesbenz.om.common.dto.bulkorder.BulkOrderTemplate;
import com.mercedesbenz.om.common.dto.session.SessionAlternative;
import com.mercedesbenz.om.common.dto.session.SessionAlternatives;
import com.mercedesbenz.om.common.dto.session.SessionRequest;
import com.mercedesbenz.om.common.entity.enumerated.BulkOrderStatus;
import com.mercedesbenz.om.common.entity.enumerated.ConfigValidationStatus;
import com.mercedesbenz.om.common.entity.enumerated.StatusState;
import com.mercedesbenz.om.common.entity.json.TargetCountry;
import com.mercedesbenz.om.common.enumeration.MasterDataType;
import com.mercedesbenz.om.common.enumeration.SessionOrigin;
import com.mercedesbenz.om.common.exception.BulkOrderFileException;
import com.mercedesbenz.om.common.exception.BulkOrderNotExistsException;
import com.mercedesbenz.om.common.exception.BulkOrderValidationException;
import com.mercedesbenz.om.common.exception.IncompleteCustomerInfoException;
import com.mercedesbenz.om.common.exception.OrderValidationException;
import com.mercedesbenz.om.common.repository.BulkOrderDetailsRepository;
import com.mercedesbenz.om.common.repository.BulkOrderMasterRepository;
import com.mercedesbenz.om.common.repository.CustomerInfoRepository;
import com.mercedesbenz.om.common.repository.OrderRepository;
import com.mercedesbenz.om.common.security.helper.AuthorityHelper;
import com.mercedesbenz.om.common.service.AutomatedOrderTransmissionService;
import com.mercedesbenz.om.common.service.BrandService;
import com.mercedesbenz.om.common.service.BuildabilityService;
import com.mercedesbenz.om.common.service.BulkOrderService;
import com.mercedesbenz.om.common.service.CountryService;
import com.mercedesbenz.om.common.service.DeliveryLocationService;
import com.mercedesbenz.om.common.service.MasterDataService;
import com.mercedesbenz.om.common.service.NotificationSettingService;
import com.mercedesbenz.om.common.service.OrderStatusService;
import com.mercedesbenz.om.common.service.PriceProtectionService;
import com.mercedesbenz.om.common.service.SessionService;
import com.mercedesbenz.om.common.service.UserNotificationService;
import com.mercedesbenz.om.common.util.BulkOrderUtils;
import com.mercedesbenz.om.common.util.OmConstants;
import com.mercedesbenz.om.common.util.SessionUtils;

import jakarta.persistence.PersistenceException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class BulkOrderServiceImpl implements BulkOrderService {

	private final BulkOrderMasterRepository bulkOrderMasterRepository;
	private final BulkOrderDetailsRepository bulkOrderDetailsRepository;
	private final OrderServiceImpl orderServiceImpl;
	private final OrderRepository orderRepository;
	private final BuildabilityService buildabilityService;
	private final BrandService brandService;
	private final SessionService sessionService;
	private final MasterDataService masterDataService;
	private final CountryService countryService;
	private final UserNotificationService userNotificationService;
	private final AutomatedOrderTransmissionService automatedOrderTransmissionService;
	private final NotificationSettingService notificationSettingService;
	private final SessionFactory sessionFactory;
	private final AuthorityHelper authorityHelper;
	private final DeliveryLocationService deliveryLocationService;
	private final OrderStatusService statusService;
	private final PriceProtectionService priceProtectionService;
	private final CustomerInfoRepository customerInfoRepository;
	private final BulkOrderCreationServiceImpl bulkOrderCreationServiceImpl;

	@Override
	@Transactional
	public Long processExcel(MultipartFile file, long brandId, String language, String userId) {
		if (!BulkOrderUtils.isExcelFile(file.getOriginalFilename()))
			throw new BulkOrderFileException("Please upload an excel file");
		List<BulkOrderTemplate> parsedOrders = BulkOrderUtils.mapExcelToTemplate(file);
		validateExtOrderIds(parsedOrders);
		validateTargetCountryCode(parsedOrders);
		var brand = brandService.findById(brandId);
		var bulkOrderMaster = BulkOrderMaster.builder().brand(brand).language(language).isActive(true).build();

		var optionalBulkOrderMaster = bulkOrderMasterRepository.findByBrandIdAndIsActiveTrue(brandId);
		optionalBulkOrderMaster.ifPresent(orderMaster -> disableActiveBulkMaster(orderMaster));

		var master = bulkOrderMasterRepository.save(bulkOrderMaster);
		subscribeToBulkNotification(brandId, userId);
		List<BulkOrderDetails> details = new ArrayList<>();
		for (var order : parsedOrders) {
			var portfolioId = order.getPortfolioId();
			var countryCode = order.getCountryCode();
			try {
				var portfolio = masterDataService.findByPortfolioIdAndBrandIdAndActiveAndType(portfolioId, brandId, ACTIVE, MasterDataType.SALES_TYPES.getTypeId());
				if (disabledForOrder(portfolio))
					throw new BulkOrderValidationException("Make sure the portfolio and country code is present");
				var country = countryService.findByCountryCode(countryCode);

				var detail = BulkOrderDetails.builder().bulkOrderMaster(master).masterData(portfolio)
						.paint(order.getPaint()).codes(order.getCodes())
						.requestedDeliveryDate(order.getRequestedDeliveryDate()).country(country)
						.orderingVolume(order.getOrderingVolume()).comment(order.getComment())
						.externalOrderId(order.getExternalOrderId()).validationStatus(ConfigValidationStatus.CREATED).deltaWeight(order.getDeltaWeight())						
						.isActive(true).build();
				var pricingDate = brand.isOrganizationLevelUk() ? portfolio.getPricingDate()
						: priceProtectionService.getPricingDate(brand, detail.getRequestedDeliveryDate(),
								LocalDate.now());
				detail.setPricingDate(pricingDate);
				details.add(detail);
			} catch (IllegalArgumentException exp) {
				throw new BulkOrderValidationException("Make sure price protection is present for the portfolio");
			} catch (Exception exception) {
				throw new BulkOrderValidationException("Make sure the portfolio and country code is present");
			}
		}
		bulkOrderDetailsRepository.saveAll(details);
		return master.getId();
	}

	private void validateTargetCountryCode(List<BulkOrderTemplate> parsedOrders) {
		List<String> countryCodes=countryService.findAllCountryCode();
		for(var order:parsedOrders) {
			if(nonNull(order.getCountryCode()) && !countryCodes.contains(order.getCountryCode())) {
				log.error("Target country code {} is not valid", order.getCountryCode());
				throw new BulkOrderValidationException("Please provide a valid country code");
			}
		}
		
	}

	private void subscribeToBulkNotification(long brandId, String userId) {
		var notificationTypeIds = notificationSettingService.getCurrentSettings(brandId, userId, EXT);
		if (isNull(notificationTypeIds) || notificationTypeIds.isEmpty()) {
			notificationSettingService.toggleSettings(getSettings(), brandId, userId, EXT);
		} else if (notContainsBothBulkNotificationIds(notificationTypeIds)) {
			notificationSettingService.toggleSettings(getSettings(), brandId, userId, EXT);
		} else if (notificationTypeIds.contains(23L) && !notificationTypeIds.contains(24L)) {
			notificationSettingService.toggleSettings(getSettingsFor24(), brandId, userId, EXT);
		} else if (notificationTypeIds.contains(24L) && !notificationTypeIds.contains(23L)) {
			notificationSettingService.toggleSettings(getSettingsFor23(), brandId, userId, EXT);
		}
	}

	private List<SettingToggleDto> getSettingsFor24() {
		return List.of(SettingToggleDto.builder().id(24L).enable(true).build());

	}

	private List<SettingToggleDto> getSettingsFor23() {
		return List.of(SettingToggleDto.builder().id(23L).enable(true).build());
	}

	private List<SettingToggleDto> getSettings() {
		return List.of(SettingToggleDto.builder().id(23L).enable(true).build(),
				SettingToggleDto.builder().id(24L).enable(true).build());
	}

	private boolean notContainsBothBulkNotificationIds(List<Long> notificationTypeIds) {
		return !notificationTypeIds.contains(23L) && !notificationTypeIds.contains(24L);
	}

	private void validateExtOrderIds(List<BulkOrderTemplate> parsedOrders) {
		Set<String> seenExtOrderIds = new HashSet<>();
		for (BulkOrderTemplate order : parsedOrders) {
			List<String> extOrderIds = expandExtOrdIds(order.getExternalOrderId());
			for (String extOrderId : extOrderIds) {
				if (!seenExtOrderIds.add(extOrderId))
					throw new BulkOrderValidationException(
							"Duplicate External order id " + order.getExternalOrderId() + " found in excel");
			}
		}
	}

	private List<String> expandExtOrdIds(String externalOrderId) {
		try {
			var orderIds = SessionUtils.getExternalOrderId(externalOrderId);
			return orderServiceImpl.expandRanges(orderIds);
		} catch (Exception e) {
			throw new BulkOrderValidationException(e.getMessage() + " - " + externalOrderId);
		}
	}

	private static boolean disabledForOrder(MasterData portfolio) {
		return Boolean.FALSE.equals(portfolio.isActive()) || Boolean.TRUE.equals(portfolio.isHidden())
				|| Boolean.TRUE.equals(portfolio.getForceHidden());
	}

	@Override
	public BulkOrderDto getUploadStatus(Long brandId) {
		var optionalBulkOrderMaster = bulkOrderMasterRepository.findByBrandIdAndIsActiveTrue(brandId);
		if (optionalBulkOrderMaster.isEmpty())
			return BulkOrderDto.builder().bulkOrderDetailsDto(Collections.emptyList()).build();

		var bulkOrderMaster = optionalBulkOrderMaster.get();
		var bulkOrderDetailList = bulkOrderDetailsRepository
				.findByBulkOrderMasterIdAndActiveTrue(bulkOrderMaster.getId());
		var bulkOrderDetailsDtoList = bulkOrderDetailList.stream().map(details -> {
			BulkOrderDetailsDto bulkOrderDetailsDto = mapDetailsToDto(details);
			return bulkOrderDetailsDto;
		}).toList();
		return BulkOrderDto.builder().bulkOrderDetailsDto(bulkOrderDetailsDtoList)
				.isBuildable(isBuildable(bulkOrderMaster)).build();

	}

	private BulkOrderDetailsDto mapDetailsToDto(BulkOrderDetails details) {
		var portfolio = details.getMasterData();
		BulkOrderDetailsDto bulkOrderDetailsDto = new BulkOrderDetailsDto();

		BeanUtils.copyProperties(details, bulkOrderDetailsDto);
		bulkOrderDetailsDto
				.setRequestedDeliveryDate(OmConstants.DATE_FORMATTER.format(details.getRequestedDeliveryDate()));
		bulkOrderDetailsDto.setPortfolioId(portfolio.getPortfolioId());
		bulkOrderDetailsDto.setCountryCode(details.getCountry().getCountryCode());
		bulkOrderDetailsDto.setBaumuster(portfolio.getBaumuster());
		bulkOrderDetailsDto.setMasterDataId(portfolio.getId());
		bulkOrderDetailsDto.setCodeString(String.join(", ", details.getCodes()));
		bulkOrderDetailsDto.setNst(portfolio.getNst());
		bulkOrderDetailsDto.setShowErrorMsg(BulkOrderUtils.isErrorMessageValidForUi(details.getErrorMsg()));

		return bulkOrderDetailsDto;
	}

	@Override
	public Boolean isBuildable(BulkOrderMaster bulkOrderMaster) {
		var lastBuildabilityCheckDate = bulkOrderMaster.getLastBuildabilityCheckDate();
		ZonedDateTime previousDate = nonNull(lastBuildabilityCheckDate) ? lastBuildabilityCheckDate
				: bulkOrderMaster.getCreatedDate();
		var currentDate = ZonedDateTime.now(ZoneOffset.UTC);
		log.info("Previous Date time : {} , Current Date time : {} ", previousDate, currentDate);
		return previousDate.toLocalDate().isEqual(currentDate.toLocalDate());

	}

	@Override
	public void saveLastBuildabilityCheckDate(BulkOrderMaster bulkOrderMaster) {
		var currentDate = ZonedDateTime.now(ZoneOffset.UTC);
		bulkOrderMaster.setLastBuildabilityCheckDate(currentDate);
		bulkOrderMasterRepository.save(bulkOrderMaster);
	}

	@Override
	public BulkOrderMaster deleteDetail(Long detailId) {
		var optionalDetail = bulkOrderDetailsRepository.findById(detailId);
		BulkOrderMaster bulkMaster=null;
		if (optionalDetail.isPresent()) {
			var details = optionalDetail.get();
			details.setIsActive(false);
			bulkOrderDetailsRepository.save(details);
			bulkMaster = details.getBulkOrderMaster();
			disableBulkMasterIfAllDetailsDisabled(bulkMaster);
		}
		return bulkMaster;
	}

	private void disableBulkMasterIfAllDetailsDisabled(BulkOrderMaster bulkOrderMaster) {
		var detailsCount = bulkOrderDetailsRepository.getBulkOrderDetailsCount(bulkOrderMaster.getId());
		var disableCount = bulkOrderDetailsRepository.getBulkOrderDetailsCountAndInActive(bulkOrderMaster.getId());
		if (disableCount == detailsCount) {
			bulkOrderMaster.setIsActive(false);
			bulkOrderMasterRepository.save(bulkOrderMaster);
		}
	}

	@Override
	public void processBuildabilityCheck(BulkOrderDetails detail, BulkOrderMaster bulkMaster) {
		StatelessSession statelessSession = null;
		Transaction tx = null;
		try {
			statelessSession = sessionFactory.openStatelessSession();
			tx = statelessSession.beginTransaction();
			var country = detail.getCountry();
			var brand = bulkMaster.getBrand();
			var portfolio = detail.getMasterData();
			var sessionRequest = SessionRequest.builder().baumuster(portfolio.getBaumuster()).nst(portfolio.getNst())
					.language(bulkMaster.getLanguage()).masterDataId(portfolio.getId())
					.requestDeliveryDate(detail.getRequestedDeliveryDate()).range(portfolio.getRange())
					.salesReferenceName(portfolio.getSalesReferenceName())
					.configurationDate(detail.getRequestedDeliveryDate()).origin(SessionOrigin.BULK_ORDER)
					.typeRestrictions(portfolio.getTypeRestrictions()).countryList(List.of(TargetCountry.builder()
							.countryCode(country.getCountryCode()).countryName(country.getCountryName()).build()))
					.build();
			var sessionId = sessionService.bulkSessionInit(sessionRequest, detail);
			detail.setSession(sessionService.findById(sessionId));
			if (!validateDetail(detail, brand, portfolio)) {
				detail.setValidationStatus(ConfigValidationStatus.RED);
			} else {
				setValidationStatus(detail, sessionId);
			}

			if (bulkOrderDetailsRepository.existsById(detail.getId())) {
				detail.setLastModifiedBy(authorityHelper.extractUser());
				detail.setLastModifiedDate(ZonedDateTime.now());
				statelessSession.update(detail);
				tx.commit();
				setBuildabilityLogTrue(bulkMaster);
			}
		}catch (Exception e){
			log.error("Error during bulk process buildability check for detail id {}", detail.getId());
			throw e;
		}finally {
			try {
				if (statelessSession != null)
					statelessSession.close();
			}catch (Exception e)
			{
				log.error("Failed to close session", e);
			}
		}
	}

	@Override
	public void saveErrorMessageForOrderPlacement(BulkOrderDetails details, String errorMsg) {
		bulkOrderDetailsRepository.saveErrorForOrderPlacement(details.getId() ,errorMsg);
	}

	@Override
	public void saveErrorMessageForBuildabilityCheck(BulkOrderDetails details, String errorMsg) {
		bulkOrderDetailsRepository.saveErrorForBuildabilityCheck(details.getId(), errorMsg);
	}

	@Override
	public List<Long> getAllUniqueBulkMasterFromDetails() {
		return bulkOrderDetailsRepository.getAllBulkOrderMasterFromDetails();
	}

	private void setValidationStatus(BulkOrderDetails detail, long sessionId) {
		try {
			var sessionAlternatives = sessionService.buildabilityCheck(sessionId, detail.getRequestedDeliveryDate());
			if (nonNull(sessionAlternatives.getAlternatives()) && sessionAlternatives.getAlternatives().isEmpty()) {
				detail.setValidationStatus(ConfigValidationStatus.GREEN);
			} else {
				detail.setValidationStatus(ConfigValidationStatus.YELLOW);
			}
		} catch (Exception exception) {
			detail.setValidationStatus(ConfigValidationStatus.RED);
			detail.setErrorMsg("CCS Call Failed");
		}
	}

	private boolean validateDetail(BulkOrderDetails detail, Brand brand, MasterData portfolio) {
		var orderingVolume = detail.getOrderingVolume();
		var orderIds = SessionUtils.getExternalOrderId(detail.getExternalOrderId());
		var isUk = brand.isOrganizationLevelUk();
		if (portfolio.getPlannedVolume() != null && portfolio.getPlannedVolume() > 0) {
			var consumedVolume = portfolio.getConsumedVolume();
			var remainingVolume = portfolio.getPlannedVolume() - consumedVolume;

			if (detail.getOrderingVolume() > remainingVolume) {
				setErrorMsg(detail,
						"No volumes left for the current portfolio model. Please contact your key account manager.");
				return false;
			}
		}

		try {
			var externalOrderIds = orderServiceImpl.expandRanges(orderIds);

			var count = orderRepository.countAllByExternalOrderIdIn(externalOrderIds);
			if (count > 0) {
				setErrorMsg(detail, "External Order ID(s) already exist(s) in the system");
				return false;
			}

			if (isNotEmpty(orderIds) && externalOrderIds.size() != orderingVolume) {
				setErrorMsg(detail, "Mismatch between External Order ID(s) and volume");
				return false;
			}

			detail.setExternalOrderIds(externalOrderIds);

			buildabilityService.validateRequestedDeliveryDate(brand.getId(), portfolio.getRange(),
					detail.getRequestedDeliveryDate());

			if (!isUk) {
				try {
					orderServiceImpl.resolveActiveDeliveryLocation(portfolio.getDeliveryLocation(),
							portfolio.getBaumuster(), brand.getId());
				} catch (Exception e) {
					setErrorMsg(detail,"Order cannot be placed due to missing delivery location, please contact your KAM.");
					return false;
				}
			}

			if (isUk) {
				var customerInfo = customerInfoRepository.findByBrandId(brand.getId());
				if (!orderServiceImpl.validateCustomerInfo(customerInfo)) {
					throw new IncompleteCustomerInfoException();
				}
			}

		} catch (Exception exception) {
			setErrorMsg(detail, exception.getMessage());
			return false;
		}
		return true;
	}

	private void setErrorMsg(BulkOrderDetails detail, String errorMsg) {
		detail.setErrorMsg(errorMsg);
		log.error(errorMsg);
	}

	@Override
	public List<BulkOrderDetails> getBulkOrderDetailsByMasterId(Long masterId) {
		return bulkOrderDetailsRepository.findByBulkOrderMasterIdAndActiveTrue(masterId);
	}

	@Override
	public BulkOrderMaster getBulkOrderMasterFromBrandId(Long brandId) {
		return bulkOrderMasterRepository.getBulkOrderMasterFromBrandId(brandId);
	}

	@Override
	public List<BulkOrderDetails> getBulkOrderDetailsForBuildabilityCheck() {
		return bulkOrderDetailsRepository.getBulkOrderDetailsForBuildabilityCheck();
	}

	@Override
	public List<BulkOrderDetails> getBulkOrderDetailsForOrderPlacement() {
		return bulkOrderDetailsRepository.getBulkOrderDetailsForOrderPlacement();
	}

	private Long disableActiveBulkMaster(BulkOrderMaster bulkOrderMaster) {
		setActiveFalseForBulkOrder(bulkOrderMaster.getId());
		disableBulkMaster(bulkOrderMaster);
		return bulkOrderMaster.getId();
	}

	private void setActiveFalseForBulkOrder(Long masterId) {
		bulkOrderDetailsRepository.disableActiveBulkOrder(masterId);
	}

	private void disableBulkMaster(BulkOrderMaster bulkOrderMaster) {
		bulkOrderMaster.setIsActive(false);
		bulkOrderMasterRepository.save(bulkOrderMaster);

	}

	@Override
	public Long placeBulkOrders(Long brandId) {
		var bulkOrderMaster = getBulkOrderMasterFromBrandId(brandId);
		setOrderStatusToPlaced(bulkOrderMaster.getId());
		return bulkOrderMaster.getId();
	}

	private void setOrderStatusToPlaced(Long id) {
		bulkOrderDetailsRepository.updateOrderStatusToPlaced(id, BulkOrderStatus.PLACED.toString());
	}

	private void transmitOrdersToBdi(List<Order> orderList, Long brandId) {
		log.info("Orders of size {}" + " is ready to be transmitted via BDI", orderList.size());
		var transmitOrders = orderList.stream().filter(order -> !isOrderMatchingFailed(order))
				.collect(Collectors.toList());
		automatedOrderTransmissionService.transmitOrdersUsingStatelessSession(brandId, transmitOrders,true);
	}

	private boolean isOrderMatchingFailed(Order order) {
		return StatusState.ORDER_MATCHING_FAILED.equals(order.getStatus().getState());
	}

	@Override
	public Long disableBulkOrderMasterFromBrandId(Long brandId) {
		var optionalBulkOrderMaster = bulkOrderMasterRepository.findByBrandIdAndIsActiveTrue(brandId);
		if (optionalBulkOrderMaster.isEmpty())
			throw new BulkOrderNotExistsException();
		return disableActiveBulkMaster(optionalBulkOrderMaster.get());
	}

	@Override
	public void refreshBuildabilityCheck(List<BulkOrderDetails> bulkDetails) {
		for (var detail : bulkDetails) {
			StatelessSession statelessSession = sessionFactory.openStatelessSession();
			Transaction tx = statelessSession.beginTransaction();
			var sessionId = detail.getSession().getId();
			setValidationStatus(detail, sessionId);
			detail.setLastModifiedBy(authorityHelper.extractUser());
			detail.setLastModifiedDate(ZonedDateTime.now());
			statelessSession.update(detail);
			tx.commit();
			statelessSession.close();
		}
	}

	@Override
	public void populateNotificationAfterBulkOrderPlacement(Long brandId, int bulkMasterId) {
		log.info("Notification triggering for bulk order placement has started");
		userNotificationService.saveNotification(23L, brandId, "Bulk Order Placement", String.valueOf(bulkMasterId), 4);
	}

	@Override
	public Long updateConfigurationId(BulkOrderDetails details, SessionAlternative alternative) {
		try {
			return sessionService.updateConfigurationId(details.getSession().getId(), alternative);
		} catch (Exception exception) {
			log.error("Exception occured during alternatives apply {} ", exception.getMessage());
		}
		return 0L;

	}

	@Override
	public SessionAlternatives buildabilityCheck(Long detailId) {
		var optionalDetail = bulkOrderDetailsRepository.findById(detailId);
		if (optionalDetail.isPresent()) {
			var detail = optionalDetail.get();
			var sessionId = detail.getSession().getId();
			return sessionService.buildabilityCheck(sessionId, detail.getRequestedDeliveryDate());
		}
		return null;
	}

	@Override
	public Long retrieve(Long detailId) {
		var optionalDetail = bulkOrderDetailsRepository.findById(detailId);
		if (optionalDetail.isPresent()) {
			var detail = optionalDetail.get();
			return detail.getSession().getId();
		}
		return null;
	}

	@Override
	public void setBuildabilityNotificationFlag(BulkOrderMaster bulkMaster) {
		bulkMaster.setBuildabilityNotification(true);
		bulkOrderMasterRepository.save(bulkMaster);
	}

	@Override
	public Optional<BulkOrderMaster> getBulkOrderMaster(Long brandId) {
		return bulkOrderMasterRepository.findByBrandIdAndIsActiveTrue(brandId);

	}

	@Override
	public void setOrderNotificationFlag(BulkOrderMaster bulkMaster) {
		bulkMaster.setOrderNotification(true);
		bulkOrderMasterRepository.save(bulkMaster);
	}

	@Override
	public boolean areAllBulkOrderDetailsInGreen(Long masterId) {
		return bulkOrderDetailsRepository.getDetailCountForAllGreen(masterId, ConfigValidationStatus.GREEN
				.toString()) == bulkOrderDetailsRepository.getBulkOrderDetailsCountAndActive(masterId);
	}

	@Override
	public List<BulkOrderDetails> getBulkOrderDetails(Long masterId) {
		return bulkOrderDetailsRepository.findByBulkOrderMasterIdAndActiveTrue(masterId);
	}

	@Override
	public long getBulkOrderDetailsCountAndActive(Long masterId) {
		return bulkOrderDetailsRepository.getBulkOrderDetailsCountAndActive(masterId);
	}

	@Override
	public long getCountForBulkOrderDetailsProcessed(Long masterId) {
		return bulkOrderDetailsRepository.getCountForBulkOrderDetailsProcessed(masterId,
				List.of(BulkOrderStatus.CREATED.toString(), BulkOrderStatus.FAILED.toString()));
	}

	@Override
	public Optional<BulkOrderDetails> getBulkDetail(Long detailId) {
		return bulkOrderDetailsRepository.findByIdAndIsActiveTrue(detailId);
	}

	@Override
	public void processBulkOrderPlacement(BulkOrderDetails detail, BulkOrderMaster bulkMaster) {
		List<Order> orderList = null;
		var request = SessionUtils.createSessionOrderRequest(detail);
		var brand = bulkMaster.getBrand();
		if (!brand.isSellingOrganizationMOC()) {
			orderList = bulkOrderCreationServiceImpl.createBulkOrdersForDE(request);
			orderList.forEach(this::setStatusAndInsert);
			transmitOrdersToBdi(orderList, bulkMaster.getBrand().getId());
		} else {
			orderList = bulkOrderCreationServiceImpl.createBulkOrdersForMOC(request);
			orderList.forEach(order -> {
				order.setExternalReferenceNumber(UUID.randomUUID().toString());
			});
			CustomerInfo customerInfo = customerInfoRepository.findByBrandId(brand.getId());
			var orderReqDtos = orderServiceImpl.prepareCesarOrderRequest(customerInfo, detail.getSession(),
					detail.getMasterData(), orderList, request);

			orderList.forEach(this::setStatusAndInsert);
			orderServiceImpl.validateRequest(orderReqDtos, request, detail.getMasterData(), null);
			orderServiceImpl.triggerCesar(orderReqDtos);
		}

		detail.setOrderStatus(BulkOrderStatus.CREATED);
		detail.setOrderIds(orderList.stream().map(Order::getId).toList());
		saveDetail(detail);
		setOrderPlacmentLogTrue(bulkMaster);
	}

	
	private void saveDetail(BulkOrderDetails detail) {
		StatelessSession statelessSession = null;
		Transaction tx = null;
		try {
			statelessSession = sessionFactory.openStatelessSession();
			tx = statelessSession.beginTransaction();
			detail.setLastModifiedBy(authorityHelper.extractUser());
			detail.setLastModifiedDate(ZonedDateTime.now());
			statelessSession.update(detail);
			tx.commit();
		} catch (Exception exp) {
			log.error("Exception occured while saving the details in BulkOrder placement flow {}" , Arrays.toString(exp.getStackTrace()));
		    throw new PersistenceException();
		} finally {
			try {
				if (statelessSession != null)
					statelessSession.close();
			} catch (Exception e) {
				log.error("Failed to close session", e);
			}
		}

	}

	private void setStatusAndInsert(Order order) {
		log.info("Status determination orders error reason: {}",
				Optional.ofNullable(order.getErrorReason()).orElse("no error"));
		StatelessSession statelessSession = null;
		Transaction tx = null;
		if (isNull(order.getStatus())) {
			try {
				statelessSession = sessionFactory.openStatelessSession();
				tx = statelessSession.beginTransaction();

				OrderStatus status = statusService.determineStatus(order);
				log.info("Order with id={} has status={}", order.getId(), status.getState());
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
		}
	}

	private void setBuildabilityLogTrue(BulkOrderMaster bulkOrderMaster) {
		bulkOrderMaster.setIsbuildabilityLog(true);
		bulkOrderMasterRepository.save(bulkOrderMaster);
	}

	private void setOrderPlacmentLogTrue(BulkOrderMaster bulkOrderMaster) {
		bulkOrderMaster.setIsOrderPlacementLog(true);
		bulkOrderMasterRepository.save(bulkOrderMaster);
	}

	@Override
	public BulkOrderDto getOrderStatus(Long brandId, Long masterId) {
		var optionalBulkOrderMaster = bulkOrderMasterRepository.findById(masterId);
		if (optionalBulkOrderMaster.isEmpty())
			return BulkOrderDto.builder().bulkOrderDetailsDto(Collections.emptyList()).build();

		var bulkOrderMaster = optionalBulkOrderMaster.get();
		var bulkOrderDetailList = bulkOrderDetailsRepository.findProcessedBulkOrderDetails(bulkOrderMaster.getId(),
				ConfigValidationStatus.GREEN.toString());
		var orderIds = new ArrayList<Long>();
		var bulkOrderDetailsDtoList = bulkOrderDetailList.stream().map(details -> {
			BulkOrderDetailsDto bulkOrderDetailsDto = mapDetailsToDto(details);
			getOrderIds(orderIds, details);
			return bulkOrderDetailsDto;
		}).toList();
		return BulkOrderDto.builder().bulkOrderDetailsDto(bulkOrderDetailsDtoList).orderIds(orderIds).build();

	}

	@Override
	public Optional<BulkOrderMaster> getBulkOrderMasterFromMasterId(Long masterId) {
		return bulkOrderMasterRepository.findById(masterId);
	}
	private void getOrderIds(List<Long> orderIds, BulkOrderDetails details) {
		var orderId = details.getOrderIds();
		if (nonNull(orderId))
			orderIds.addAll(orderId);
	}

}
