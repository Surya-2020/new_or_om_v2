package com.mercedesbenz.om.common.service.impl;

import static com.mercedesbenz.om.common.dto.session.SessionView.from;
import static com.mercedesbenz.om.common.util.MarketUtils.getMarket;
import static com.mercedesbenz.om.common.util.OmConstants.ACTIVE;
import static com.mercedesbenz.om.common.util.OmConstants.ORDER_CONFIRMATION_KEY;
import static com.mercedesbenz.om.common.util.OmConstants.AMENDMENT_INITIAL_VERSION_NO;
import static com.mercedesbenz.om.common.util.OmConstants.DEFAULT_LANGUAGE;
import static com.mercedesbenz.om.common.util.OmConstants.PLUS;
import static com.mercedesbenz.om.common.util.OmConstants.DISPOSITIVE_EQUALS_PRODUCTIVE_KEY;
import static com.mercedesbenz.om.common.util.OmConstants.RETURN_CODE_KEY;
import static com.mercedesbenz.om.common.util.OmConstants.WORKBOX_KEY;
import static com.mercedesbenz.om.common.util.OmConstants.POSITIVE_RETURN_CODE;
import static com.mercedesbenz.om.common.util.OmConstants.ZERO_CODE_TYPE;
import static com.mercedesbenz.om.common.util.OrderCreationUtils.calculateAdditionalOptionPrice;
import static com.mercedesbenz.om.common.util.OmConstants.TRUE;
import static com.mercedesbenz.om.common.util.PriceUtils.formatToGerman;
import static java.util.Comparator.comparing;
import static java.util.Objects.nonNull;
import static java.util.Optional.ofNullable;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import com.mercedesbenz.om.common.enumeration.AmendmentSessionOrigin;
import com.mercedesbenz.om.common.enumeration.ConfirmationStatus;
import com.mercedesbenz.om.common.validator.OrderAmendmentValidator;

import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import com.mercedesbenz.om.common.OrderAmendmentSessionRequest;
import com.mercedesbenz.om.common.dto.SessionPriceProtectionDto;
import com.mercedesbenz.om.common.dto.amend.AmendOrderRequest;
import com.mercedesbenz.om.common.dto.amend.OrderRequestId;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.PriceInformationDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.SelectableOptionCodeDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.TechnicalConfigurationDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.WeightDto;
import com.mercedesbenz.om.common.dto.orderamendment.ConfigurationChangesDto;
import com.mercedesbenz.om.common.dto.orderamendment.FullConfigurationDto;
import com.mercedesbenz.om.common.dto.orderamendment.OrderAmendmentConfigOverviewDto;
import com.mercedesbenz.om.common.dto.orderamendment.OrderAmendmentOptionsOverviewDto;
import com.mercedesbenz.om.common.dto.orderamendment.OrderAmendmentPortfolioDto;
import com.mercedesbenz.om.common.dto.session.SessionAlternative;
import com.mercedesbenz.om.common.dto.session.SessionAlternatives;
import com.mercedesbenz.om.common.dto.session.SessionChangeOptions;
import com.mercedesbenz.om.common.dto.session.SessionView;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.MasterData;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.entity.OrderAmendment;
import com.mercedesbenz.om.common.entity.OrderAmendmentSession;
import com.mercedesbenz.om.common.entity.Session;
import com.mercedesbenz.om.common.entity.enumerated.StatusState;
import com.mercedesbenz.om.common.entity.json.TargetCountry;
import com.mercedesbenz.om.common.exception.ConfigurationNotFoundException;
import com.mercedesbenz.om.common.exception.EntityNotFoundException;
import com.mercedesbenz.om.common.exception.RegularBadRequestException;
import com.mercedesbenz.om.common.repository.OrderAmendmentRepository;
import com.mercedesbenz.om.common.repository.OrderAmendmentSessionRepository;
import com.mercedesbenz.om.common.repository.OrderConfirmationStatusRepository;
import com.mercedesbenz.om.common.repository.TransportationCostRepository;
import com.mercedesbenz.om.common.service.CcsService;
import com.mercedesbenz.om.common.service.CcsSessionService;
import com.mercedesbenz.om.common.service.CountryService;
import com.mercedesbenz.om.common.service.MasterDataService;
import com.mercedesbenz.om.common.service.OrderAmendmentSessionService;
import com.mercedesbenz.om.common.service.OrderAmendmentSettingsService;
import com.mercedesbenz.om.common.service.OrderService;
import com.mercedesbenz.om.common.service.OrderTransferService;
import com.mercedesbenz.om.common.service.PriceProtectionService;
import com.mercedesbenz.om.common.util.ApplicationContextUtil;
import com.mercedesbenz.om.common.util.CustomerAuthorizationUtils;
import com.mercedesbenz.om.common.util.ModelUtils;
import com.mercedesbenz.om.common.util.NetPriceCalculatorUtil;
import com.mercedesbenz.om.common.util.PriceUtils;
import com.mercedesbenz.om.common.util.SessionUtils;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderAmendmentSessionServiceImpl implements OrderAmendmentSessionService{
	private final CountryService countryService;
	private final CcsService ccsService;
	private final OrderService orderService;
	private final MasterDataService masterDataService;
	private final OrderAmendmentSessionRepository orderAmendmentRepo;
	private final OrderAmendmentRepository orderAmendmentRepository;
	private final PriceProtectionService priceProtectionService;
	private final ApplicationContextUtil applicationContextUtil;
	private final CcsSessionService ccsSessionService;
	private final OrderAmendmentSettingsService orderAmendmentSettingsService;
	private final OrderTransferService orderTransferService;
	private final OrderAmendmentValidator orderAmendmentValidator;
	private final TransportationCostRepository transportationCostRepository;
	private final OrderConfirmationStatusRepository orderConfirmationStatusRepository;

	@Override
	public Long init(OrderAmendmentSessionRequest request) {
		Order order = orderService.findById(request.getOrderId());
		MasterData portfolio = masterDataService.findPortfolioByPortfolioId(request.getMasterDataId());
		String orderMarket = request.getOrigin().equals(AmendmentSessionOrigin.TARGET_COUNTRY_CHANGE) ?
				request.getNewTargetCountry() : order.getConsumingMarket();
		var country = countryService.findByCountryCode(orderMarket);
		var options = SessionUtils.setAmendmentSessionOptions(request.getOrigin(), portfolio, order);
		var model = ModelUtils.getModels(portfolio.getBaumuster(), portfolio.getNst());
		var brand = portfolio.getBrand();
		LocalDate configurationDate = ofNullable(order.getConfigurationDate()).orElse(LocalDate.now());
		LocalDate pricingDate = ofNullable(order.getPricingDate()).orElse(LocalDate.now());
		String market =!brand.isOrganizationLevelDE() ? brand.getTargetMarket(): getMarket(request.getLanguage(), country.getIsoCountryCode(), brand.getParsedTargetMarket());
		TechnicalConfigurationDto initialConfiguration = ccsService.getTechnicalConfig(model, configurationDate.toString(), pricingDate.toString(), market);
		 var amendmentSession= orderAmendmentRepo.save(OrderAmendmentSession.builder()
				 .order(order)
				 .masterData(portfolio)
				 .options(options)
                 .configurationDate(ofNullable(order.getConfigurationDate()).orElse(LocalDate.now()))
                 .salesReferenceName(portfolio.getSalesReferenceName())
                 .dataLanguage(request.getLanguage())
                 .baumuster(portfolio.getBaumuster())
                 .nst(portfolio.getNst())
                 .typeRestrictions(portfolio.getTypeRestrictions())
                 .range(portfolio.getRange())
                 .targetCountry(List.of(TargetCountry.builder()
						 .countryName(request.getLanguage().equals("DE")? country.getCountryName() : country.getEnCountryName())
						 .countryCode(country.getCountryCode())
						 .build()))
                 .country(country)
                 .active(ACTIVE)
                 .requestDeliveryDate(ofNullable(order.getConfigurationDate()).orElse(LocalDate.now()))
                 .brand(portfolio.getBrand())
                 .user(CustomerAuthorizationUtils.getCurrentUser())
                 .origin(request.getOrigin().getId())
                 .deltaWeight(WeightDto.builder()
						 .amount(order.getDeltaWeight())
						 .unit("kg").build())
				 .vehicleId(initialConfiguration.getVehicleId())
				 .basePrice(initialConfiguration.getBasePrice())
                 .build());
		 
		 
		 if(checkOrderInGreenState (order)){
				saveInitialOrderState(order,request.getOrigin().getId(),amendmentSession);
			}
		return amendmentSession.getId();
	}
	
	private boolean checkOrderInGreenState(Order order) {
		return getAmendmentConfirmed(order) || StatusState.FACTORY_ORDER_CONFIRMED.equals(order.getStatus().getState());		
	}

	private boolean getAmendmentConfirmed(Order order) {
		return StatusState.AMENDMENT_CONFIRMED.equals(order.getStatus().getState());
	}

	@Override
	public SessionView retrieve(Long sessionId, String language, boolean buildability) {
		OrderAmendmentSession session = orderAmendmentRepo.getReferenceById(sessionId);
		Order order = session.getOrder();
		MasterData portfolio = session.getMasterData();
		LocalDate configurationDate = ofNullable(order.getConfigurationDate()).orElse(LocalDate.now());
		LocalDate pricingDate = ofNullable(order.getPricingDate()).orElse(LocalDate.now());
		Brand brand = session.getBrand();
		String model = session.getModel();
		String market =!brand.isOrganizationLevelDE() ? brand.getTargetMarket(): getMarket(language, session.getCountry().getIsoCountryCode(), brand.getParsedTargetMarket());
		SessionPriceProtectionDto sessionPriceProtectionDto = priceProtectionService.getPriceProtectionDetails(brand, session.getRequestDeliveryDate(), LocalDate.now());
		String salesReferenceName =  portfolio.getSalesReferenceName();
		PriceInformationDto basePrice = session.getBasePrice();
		List<SelectableOptionCodeDto> enrichedOptions = buildability ? this.getSelectablesConfigLongDescription(model, market,
								session.getConfigurationId(), configurationDate.toString(), pricingDate.toString())
						.stream()
						.filter(o -> SessionUtils.isApplicable(o, brand))
						.sorted(comparing(SelectableOptionCodeDto::getCode))
						//Do not remove this Collectors.toList() because we need to mutate the list
						.collect(Collectors.toList()) : session.getOptions();
		var deltaList = new ArrayList<SelectableOptionCodeDto>();
		if(buildability)
			SessionUtils.populateOptions(enrichedOptions, session.getOptions(),deltaList);
		session.setDeltaOptions(deltaList);
		String buildabilityMarket = !brand.isOrganizationLevelDE() ? brand.getTargetMarket() : getMarket(DEFAULT_LANGUAGE, session.getCountry().getIsoCountryCode(), brand.getParsedTargetMarket());
		String vehicleId = session.getVehicleId(session.getModel(), buildabilityMarket);
		SessionAlternatives alternatives = ccsSessionService.buildabilityCheck(session.getBrand(),
						vehicleId, session.getOrder().getConfigurationDate(), session.getOrder().getPricingDate(),
						session.getCodes(), session.getMandatoryCodes(), session.getInvalidCodes(), session.getOptions());
		Session sessionView = new Session();
     	BeanUtils.copyProperties(session, sessionView);

     	Double transportationCost =null;
    	if (nonNull(portfolio) && nonNull(portfolio.getRange()) && brand.isOrganizationLevelEs()) {
    		 transportationCost = transportationCostRepository.findByRangeAndActiveTrue(portfolio.getRange()).getTransportationCost();
    	}

		var view = from(sessionView, portfolio, alternatives, basePrice,
				enrichedOptions, sessionPriceProtectionDto, salesReferenceName,
				applicationContextUtil.isExternalApp(), true,transportationCost);
		var orderAmendmentSettings = orderAmendmentSettingsService.getOrderAmendmentSettings(brand.getId());

		SessionUtils.checkCodesForGrayOut(orderAmendmentSettings,view);
		session.setBaseVehiclePrice(basePrice.getNetPrice());
		session.setNetVehiclePrice(view.getNetPriceValue());
		session.setAdditionalOptionsPrice(view.getAdditionalOptionsPriceValue());
		session.setTotalVehiclePrice(view.getGrossPriceValue());

		session.setOptions(enrichedOptions);
		orderAmendmentRepo.save(session);

		 view.setExternalOrderId(order.getExternalOrderId());
		return view;
	}

	private List<SelectableOptionCodeDto> getSelectablesConfigLongDescription(String model,
																			  String market, String configurationId, String configurationDate, String pricingDate) {
		return ccsService.getOptionsWithSecondLevelAttr(
				ccsService.getSelectablesConfigLongDescription(market, configurationId, configurationDate,
						pricingDate, model));
	}

	@Override
	public SessionAlternatives alternatives(long id, SessionChangeOptions options) {
		OrderAmendmentSession session = orderAmendmentRepo.getReferenceById(id);
		var configurationDate = session.getOrder().getConfigurationDate();
		var pricingDate = session.getOrder().getPricingDate();
		return ccsSessionService.getAlternatives(session.getModel(), session.getConfigurationId(),
				configurationDate, pricingDate, session.getMarket(), options,
				session.getMandatoryCodes(), session.getInvalidCodes());
	}

	@Override
	public long updateConfigurationId(long id, SessionAlternative alternative) {
		try {
			var session = orderAmendmentRepo.getReferenceById(id);
			var brand = session.getBrand();
			var order = session.getOrder();
			var model = ModelUtils.getModels(session.getBaumuster(), session.getNst());
			var market = !brand.isOrganizationLevelDE() ? brand.getTargetMarket() : getMarket(session.getDataLanguage(), session.getCountry().getIsoCountryCode(), brand.getParsedTargetMarket());
			if (nonNull(session.getDeltaOptions()) && !session.getDeltaOptions().isEmpty()) {
				session.setOptions(SessionUtils.removeDeltaOptions(session.getDeltaOptions(), session.getOptions()));
			}
			//This service will update options with the correct selected flag
			ccsSessionService.applyAlternatives(session.getCodes(), alternative, model, market,
					order.getConfigurationDate(), order.getPricingDate(), session.getOptions());
			log.info("Applying alternative to session id: {}, alternative: {}", id, alternative);
			return orderAmendmentRepo.save(session).getId();
		} catch (EntityNotFoundException exception) {
			throw new EntityNotFoundException(id);
		} catch (ConfigurationNotFoundException exception) {
			throw new RegularBadRequestException("CCS call failed for session with id: " + id);
		} catch (Exception exception) {
			throw new RegularBadRequestException("Error occurred while applying alternatives");
		}
	}

	@Override
	public OrderAmendmentConfigOverviewDto getConfigOverview(Long sessionId) {
		OrderAmendmentSession session = orderAmendmentRepo.getReferenceById(sessionId);
		MasterData oldPortfolio = masterDataService.findPortfolioByPortfolioId(session.getOrder().getPortfolioId());
		return OrderAmendmentConfigOverviewDto.builder()
				.configChange(getConfigChangeFromSession(session))
				.fullConfig(getFullConfigChangeFromSession(session, oldPortfolio))
				.build();
	}

	ConfigurationChangesDto getConfigChangeFromSession(OrderAmendmentSession session){
		var portfolio = OrderAmendmentPortfolioDto.builder()
						.baumuster(session.getBaumuster())
						.nst(session.getNst())
						.portfolioId(session.getMasterData().getPortfolioId())
						.totalVehiclePrice(formatToGerman(session.getTotalVehiclePrice()))
						.totalVehiclePriceDiscount(formatToGerman(session.getNetVehiclePrice()))
						.typeRestriction(nonNull(session.getTypeRestrictions()) ? String.join(PLUS, session.getTypeRestrictions()) :null)
						.build();

		return ConfigurationChangesDto.builder()
				.portfolio(portfolio)
				.addedComponents(SessionUtils.setAddedComponents(session.getOptions(),session.getOrder().getOptions()))
				.removedComponents(SessionUtils.setRemovedComponents(session.getOptions(),session.getOrder().getOptions()))
				.build();
	}

	FullConfigurationDto getFullConfigChangeFromSession(OrderAmendmentSession session, MasterData orderMasterData){
		Order order = session.getOrder();
		OrderAmendmentPortfolioDto oldPortfolio = OrderAmendmentPortfolioDto.builder()
				.baumuster(order.getBaumuster())
				.nst(order.getNst())
				.portfolioId(order.getPortfolioId())
				.totalVehiclePrice(formatToGerman(order.getTotalVehiclePrice()))
				.totalVehiclePriceDiscount(formatToGerman(order.getNetVehiclePrice()))
				.typeRestriction(nonNull(orderMasterData.getTypeRestrictions()) ? String.join(PLUS, orderMasterData.getTypeRestrictions()) :null)
				.build();

		OrderAmendmentOptionsOverviewDto oldConfiguration = OrderAmendmentOptionsOverviewDto.builder()
				.standard(SessionUtils.getVisibleSelectedStandardOptions(SessionUtils.orderToSessionOption(order.getOptions())))
				.options(SessionUtils.getVisibleSelectedOptions(SessionUtils.orderToSessionOption(order.getOptions())))
				.build();

		OrderAmendmentPortfolioDto newPortfolio = OrderAmendmentPortfolioDto.builder()
				.baumuster(session.getBaumuster())
				.nst(session.getNst())
				.typeRestriction(nonNull(session.getTypeRestrictions()) ? String.join(PLUS, session.getTypeRestrictions()) :null)
				.portfolioId(session.getMasterData().getPortfolioId())
				.totalVehiclePrice(formatToGerman(session.getTotalVehiclePrice()))
				.totalVehiclePriceDiscount(formatToGerman(session.getNetVehiclePrice()))
				.build();

		OrderAmendmentOptionsOverviewDto newConfiguration = OrderAmendmentOptionsOverviewDto.builder()
				.standard(SessionUtils.getVisibleSelectedStandardOptions(session.getOptions()))
				.options(SessionUtils.getVisibleSelectedOptions(session.getOptions()))
				.build();

		return FullConfigurationDto.builder()
				.oldPortfolio(oldPortfolio)
				.newPortfolio(newPortfolio)
				.oldConfigOptions(oldConfiguration)
				.newConfigOptions(newConfiguration)
				.build();
	}

	@Override
	public Long updateDeltaWeight(long sessionId, WeightDto weight) {
		var orderAmendSession = orderAmendmentRepo.getReferenceById(sessionId);
		return orderAmendmentRepo.save(orderAmendSession.toBuilder().deltaWeight(weight).build()).getId();
	}

	@Override
	public Long amendOrder(AmendOrderRequest amendOrderRequest) {
		var orderAmendSession = orderAmendmentRepo.getReferenceById(amendOrderRequest.getId());
		if (StringUtils.isNotBlank(amendOrderRequest.getExternalOrderId()))
			orderAmendmentValidator.validateAmendmentExternalOrderId(orderAmendSession.getOrder().getId(),
					amendOrderRequest.getExternalOrderId());
		orderAmendSession.setExternalOrderId(StringUtils.isNotBlank(amendOrderRequest.getExternalOrderId()) ? amendOrderRequest.getExternalOrderId() :null);
		orderAmendmentRepo.save(orderAmendSession);
		var order = orderAmendSession.getOrder();
		OrderAmendment orderAmendment = null;
		if(checkOrderInGreenState(order)) {
			orderAmendment = orderAmendmentRepository.getOrderAmendmentBySessionId(amendOrderRequest.getId());
			var amendedConfig = getAmendedConfig(orderAmendSession);
			order.getVehicleConfiguration().setVehicleConfigurationEquipments(amendedConfig);
			order.getApprovedConfig().setVehicleConfigurationEquipments(amendedConfig);
			updateOrderAndSaveAmendmentChanges(orderAmendment, orderAmendSession, order, orderAmendSession.getMasterData());
			transferOrderToBDI(order);
			if(isAOCTrigger(order)) {
				log.info("The order with CommissionNumber {} is eligible for AOC trigger as CDOA feature is triggered", order.getNumber());
				order.setIsAOCTriggerEligible(true);			
			}
		    orderService.setStatusAndSave(order);
		}
		return nonNull(orderAmendment) ?orderAmendment.getId():null;
				
	}

	private boolean isAOCTrigger(Order order) {
		return String.valueOf(true).equals(
				MapUtils.emptyIfNull(order.getMetadata()).getOrDefault(ORDER_CONFIRMATION_KEY, StringUtils.EMPTY));
	}

	private void transferOrderToBDI(Order order) {
		order.setMetadata(setOrderConfirmationKey(order.getMetadata()));
		order.setAfabProcessCount(0l);
		order.setAmendmentTimestamp(Instant.now());
		orderTransferService.transfer(order);
	}

	private Map<String, String> setOrderConfirmationKey(Map<String, String> metadata) {
		Map<String, String> newMetadata = null;
		if (metadata.containsKey(ORDER_CONFIRMATION_KEY)) {
			newMetadata = new HashMap<>();
			newMetadata.put(ORDER_CONFIRMATION_KEY, TRUE);
		}
		return newMetadata;
	}

	private void updateOrderAndSaveAmendmentChanges(OrderAmendment orderAmendment, OrderAmendmentSession orderAmendSession,
			Order order, MasterData masterData) {
		var baumuster = orderAmendSession.getBaumuster();
		var nst = orderAmendSession.getNst();
		var deltaWeight = orderAmendSession.getDeltaWeight().getAmount();
		var externalOrderId = orderAmendSession.getExternalOrderId();
		var customerModelName = masterData.getCustomerModelName();
		var portfolioId = masterData.getPortfolioId();
		var baseVehiclePrice = BigDecimal.valueOf(PriceUtils.roundToHundredths(orderAmendSession.getBaseVehiclePrice()));
		var additionalOptionPrice = PriceUtils.roundToHundredths(orderAmendSession.getAdditionalOptionsPrice());
		var totalVehiclePrice = PriceUtils.roundToHundredths(orderAmendSession.getTotalVehiclePrice());
		var netVehiclePrice = BigDecimal.valueOf(orderAmendSession.getNetVehiclePrice());
        var discountEquipment=masterData.getDiscountEquipment();
        var discountBaseVehicle=masterData.getDiscountBaseVehicle();
        var contractPrice=NetPriceCalculatorUtil.calculateNetPriceFromSelectables(orderAmendSession.getBaseVehiclePrice(),
        		orderAmendSession.getOptions());
		var consumingMarket = orderAmendSession.getCountry().getCountryCode();

		order.setBaumuster(baumuster);
		order.setNst(nst);
		order.setDeltaWeight(deltaWeight);
		order.setExternalOrderId(externalOrderId);
		order.setCustomerModelName(customerModelName);
		order.setPortfolioId(portfolioId);
		order.setBaseVehiclePrice(baseVehiclePrice);
		order.setAdditionalOptionsPrice(additionalOptionPrice);
		order.setTotalVehiclePrice(totalVehiclePrice);
		order.setNetVehiclePrice(netVehiclePrice);
		order.setDiscountBaseVehicle(discountBaseVehicle);
		order.setDiscountEquipment(discountEquipment);
		order.setEnablePriceInfo(false);
		order.setConsumingMarket(consumingMarket);
		var vehicleContracts= order.getVehicleContracts();
        vehicleContracts.setContractPrice(contractPrice);
        
		orderAmendment.setBaumusterChanged(baumuster);
		orderAmendment.setNstChanged(nst);
		orderAmendment.setDeltaWeightChanged(deltaWeight);
		orderAmendment.setAmendedConfiguration(order.getVehicleConfiguration());
		orderAmendment.setExternalOrderIdChanged(externalOrderId);
		orderAmendment.setCustomerModelNameChanged(customerModelName);
		orderAmendment.setPortfolioIdChanged(portfolioId);
		orderAmendment.setBaseVehiclePriceChanged(baseVehiclePrice);
		orderAmendment.setDiscountEquipmentChanged(discountEquipment);
		orderAmendment.setDiscountBaseVehicleChanged(discountBaseVehicle);
		orderAmendment.setNetVehiclePriceChanged(netVehiclePrice);		
		orderAmendment.setSendToAfab(true);
		orderAmendment.setConsumingMarketChanged(consumingMarket);

		orderAmendmentRepository.save(orderAmendment);
	}

	private List<VehicleConfigurationEquipmentDto> getAmendedConfig(OrderAmendmentSession orderAmendSession) {
		return orderAmendSession.getOptions().stream().filter(f-> Boolean.TRUE.equals(f.getSelected())).map(option-> {
			VehicleConfigurationEquipmentDto dto=new VehicleConfigurationEquipmentDto();
			BeanUtils.copyProperties(option, dto);
			return dto;
			}).toList();	
	}

	private OrderAmendment saveInitialOrderState(Order order, int amendmentType,OrderAmendmentSession orderAmendmentSession) {
		var orderAmendment=OrderAmendment.builder().order(order).session(orderAmendmentSession).baumuster(order.getBaumuster()).nst(order.getNst()).deltaWeight(order.getDeltaWeight())
				.externalOrderId(StringUtils.isNotBlank(order.getExternalOrderId()) ? order.getExternalOrderId() :null).initConfig(order.getInitConfig()).amendmentType((long)amendmentType)
				.vehicleConfiguration(order.getVehicleConfiguration())
				.amendmentActive(true)
				.version(getLatestVersionNumber(order.getId()))
				.isAmended(getAmendmentConfirmed(order))
				.customerModelName(order.getCustomerModelName())
				.portfolioId(order.getPortfolioId())
				.baseVehiclePrice(order.getBaseVehiclePrice())
				.discountBaseVehicle(order.getDiscountBaseVehicle())
				.discountEquipment(order.getDiscountEquipment())
				.netVehiclePrice(order.getNetVehiclePrice())
				.consumingMarket(order.getConsumingMarket())
				.orderConfirmationStatus(nonNull(order.getOrderConfirmationStatus()) ? order.getOrderConfirmationStatus().getConfirmationStatus():null)
				.build();
		
		orderAmendmentRepository.save(orderAmendment);
		return orderAmendment;
		}
	
	private Long getLatestVersionNumber(Long orderId) {
		Optional<OrderAmendment> orderAmend=orderAmendmentRepository.getOrderAmendmentByOrderId(orderId);
		Long version=null;
		if(orderAmend.isPresent()) {
			version= orderAmend.get().getVersion() +1;
		}else {
			version=AMENDMENT_INITIAL_VERSION_NO;
		}
		return version;
	}

	@Override
	public void restoreOrder(OrderRequestId orderRequestId) {
		var orderAmendment=orderAmendmentRepository.getPreviousOrderState(orderRequestId.getOrderId());
		var order=orderAmendment.getOrder();
		restoreOrder(order,orderAmendment);
		orderService.setStatusAndSaveForRestoreAmendment(order);
	}

	private void restoreOrder(Order order, OrderAmendment orderAmendment) {
		order.setVehicleConfiguration(orderAmendment.getVehicleConfiguration());
		order.setApprovedConfig(orderAmendment.getVehicleConfiguration());
		order.setBaumuster(orderAmendment.getBaumuster());
		order.setNst(orderAmendment.getNst());
		order.setExternalOrderId(orderAmendment.getExternalOrderId());
		order.setDeltaWeight(orderAmendment.getDeltaWeight());
		order.setEnablePriceInfo(true);
		order.setDiscountBaseVehicle(orderAmendment.getDiscountBaseVehicle());
		order.setDiscountEquipment(orderAmendment.getDiscountEquipment());
		order.setBaseVehiclePrice(orderAmendment.getBaseVehiclePrice()); 
		order.setConsumingMarket(orderAmendment.getConsumingMarket());
		var options=orderAmendment.getVehicleConfiguration().getVehicleConfigurationEquipments();
		var contractPrice=NetPriceCalculatorUtil.calculateNetPriceFromOrder(orderAmendment.getBaseVehiclePrice().doubleValue(), options);
		var vehicleContracts= order.getVehicleContracts();
	    vehicleContracts.setContractPrice(contractPrice);
	        
		order.setAdditionalOptionsPrice(PriceUtils.roundToHundredths(calculateAdditionalOptionPrice(options)));
		order.setTotalVehiclePrice(PriceUtils.roundToHundredths(
				orderAmendment.getBaseVehiclePrice().doubleValue() + calculateAdditionalOptionPrice(options)));
		order.setNetVehiclePrice(orderAmendment.getNetVehiclePrice());
		
		if (!orderAmendment.getIsAmended()) {
			order.setAmendmentTimestamp(null);
		}
		if (nonNull(orderAmendment.getOrderConfirmationStatus()))
			order.setOrderConfirmationStatus(orderConfirmationStatusRepository
					.findByConfirmationStatus(orderAmendment.getOrderConfirmationStatus()));
		
		order.setMetadata(getMetaData(order.getMetadata()));
	}

	private Map<String, String> getMetaData(Map<String, String> map) {	
		Map<String,String> metadata=new HashMap<>();
		if(map.containsKey(ORDER_CONFIRMATION_KEY) ) {
			metadata.put(ORDER_CONFIRMATION_KEY, TRUE);
		}
	
		metadata.put(DISPOSITIVE_EQUALS_PRODUCTIVE_KEY, TRUE);
		metadata.put(RETURN_CODE_KEY, POSITIVE_RETURN_CODE);
		metadata.put(WORKBOX_KEY,ZERO_CODE_TYPE );
		return metadata;
	}

	@Override
	public void updateExternalOrderId(AmendOrderRequest amendOrderRequest) {
		var order=orderService.findById(amendOrderRequest.getId());
		if (StringUtils.isNotBlank(amendOrderRequest.getExternalOrderId()))
			orderAmendmentValidator.validateAmendmentExternalOrderId(order.getId(),
					amendOrderRequest.getExternalOrderId());
		var orderAmendment=saveInitialOrderState(order, amendOrderRequest.getOrigin().getId(), null);
		updateExternalOrderId(orderAmendment,order,amendOrderRequest.getExternalOrderId());
		transferOrderToBDI(order);
	    orderService.setStatusAndSave(order);
	}

	private void updateExternalOrderId(OrderAmendment orderAmendment, Order order, String extOrderId) {
		var extId = StringUtils.isNotBlank(extOrderId) ? extOrderId : null;
		orderAmendment.setExternalOrderIdChanged(extId);
		orderAmendment.setSendToAfab(true);
		orderAmendmentRepository.save(orderAmendment);
		order.setExternalOrderId(extId);
	}	
	
}
