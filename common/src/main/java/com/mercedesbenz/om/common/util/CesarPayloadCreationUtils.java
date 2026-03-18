package com.mercedesbenz.om.common.util;

import static com.mercedesbenz.om.common.util.OmConstants.COLOUR_CODE_TYPE;
import static com.mercedesbenz.om.common.util.OmConstants.ES_PLANT_ID;
import static com.mercedesbenz.om.common.util.OmConstants.LEGACY_CODE;
import static com.mercedesbenz.om.common.util.OmConstants.LEGACY_ES_CODE_TYPES;
import static com.mercedesbenz.om.common.util.OmConstants.OR_SYSTEM_ID;
import static com.mercedesbenz.om.common.util.OmConstants.PERCENT_ZERO_TEN_DEE;
import static com.mercedesbenz.om.common.util.OmConstants.SELECTED;
import static com.mercedesbenz.om.common.util.OmConstants.STANDARD;
import static com.mercedesbenz.om.common.util.OmConstants.VARIENT_KEY_1;
import static com.mercedesbenz.om.common.util.OmConstants.VARIENT_KEY_2;
import static com.mercedesbenz.om.common.util.OmConstants.VARIENT_KEY_3;
import static com.mercedesbenz.om.common.util.OmConstants.VARIENT_KEY_CODES;
import static com.mercedesbenz.om.common.util.OmConstants.ZERO_CODE_TYPE;
import static com.mercedesbenz.om.common.util.OmConstants.ZERO_VALUE;
import static java.lang.Integer.parseInt;
import static java.lang.String.format;
import static java.util.Objects.nonNull;
import static java.util.Optional.ofNullable;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;

import com.mercedesbenz.om.common.dto.ConfigurationInfo;
import com.mercedesbenz.om.common.dto.Options;
import com.mercedesbenz.om.common.dto.OrderInfo;
import com.mercedesbenz.om.common.dto.OrderRequestDto;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfiguration;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.dto.ordertransmission.OrderMatching;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.BrandAdditionalOrderInfo;
import com.mercedesbenz.om.common.entity.Configuration;
import com.mercedesbenz.om.common.entity.Country;
import com.mercedesbenz.om.common.entity.CustomerInfo;
import com.mercedesbenz.om.common.entity.MasterData;
import com.mercedesbenz.om.common.entity.Order;

public class CesarPayloadCreationUtils {

	public static OrderRequestDto createCesarOrderRequest(Order order, CustomerInfo customerInfo, MasterData portfolio,BrandAdditionalOrderInfo brandInfo) {
		boolean isOrderMatchingApplicable = OrderMatchingUtils.isOrderMatchingApplicable(order.getBrand(), brandInfo);
		var orderRequest = OrderRequestDto.builder().systemID(OR_SYSTEM_ID)
				.country(ofNullable(portfolio.getCountry()).map(Country::getIsoCountryCode).orElse(null))
				.plant(ES_PLANT_ID)
				.orderInfo(
						OrderInfo
								.builder().customerOrderNumber(
										order.getExternalReferenceNumber())
								.refCommissionNumber(order.getNumber())
								.orderCurrencyUnit(
										getCurrency(order.getVehicleConfiguration()))
								.languageKey(getLanguageKey(order.getBrand()))
								.customerSoldToParty(ofNullable(customerInfo).map(
										customer -> format(PERCENT_ZERO_TEN_DEE, parseInt(customerInfo.getDealer())))
										.orElse(null))
								.shipToParty(
										ofNullable(customerInfo).map(customer -> format(PERCENT_ZERO_TEN_DEE,
												parseInt(customerInfo.getStockFlc()))).orElse(
														null))
								.billToParty(
										ofNullable(customerInfo)
												.map(customer -> format(PERCENT_ZERO_TEN_DEE,
														parseInt(customerInfo.getBillingAccount())))
												.orElse(null))
								.payer(ofNullable(customerInfo).map(
										customer -> format(PERCENT_ZERO_TEN_DEE, parseInt(customerInfo.getDealer())))
										.orElse(null))
								.vehicleUsage(ofNullable(customerInfo).map(CustomerInfo::getVehicleUsage).orElse(null))
								.rpdDate(order.getRequestedDeliveryDateFrom())
								.rhdFrom(setRequestedDeliveryDateFrom(isOrderMatchingApplicable, order, brandInfo))
								.rhdTo(setRequestedDeliveryDateTo(isOrderMatchingApplicable, order, brandInfo))
								.dealerOrderNumber(Optional.of(order)
										.map(dealerOrder -> String.valueOf(order.getDealerOrderNumber())).orElse(null))
								.weightOfAdditionalEquipment(getDeltaWeight(portfolio.getConfiguration()))
								.pricingDate(ofNullable(portfolio).map(MasterData::getPricingDate).orElse(null))
								.build())
				.configurationInfo(ConfigurationInfo.builder().baumuster(portfolio.getBaumuster())
						.nationalExtension(portfolio.getNst()).baumusterDescription(trimCharacters(order.getSalesReferenceName()))
						.baumusterPrice(ofNullable(portfolio.getConfiguration())
								.filter(f -> nonNull(portfolio.getConfiguration().getBasePrice()))
								.map(config -> config.getBasePrice()).orElse(null))
						.options(getOptions(order.getVehicleConfiguration())).build())

				.build();
		return orderRequest;
	}

	private static String trimCharacters(String description) {
		if (StringUtils.isNotBlank(description)) {
			if (description.length() > 40)
				return description.substring(0, 40);
			else
				return description;
		}
		return null;
	}
	
	private static LocalDate setRequestedDeliveryDateTo(boolean isOrderMatchingApplicable, Order order,
			BrandAdditionalOrderInfo brandInfo) {
		if (isOrderMatchingApplicable && nonNull(brandInfo.getOrderMatching())) {
			var deliveryDateValue = getDeliveryDateAdjust(brandInfo.getOrderMatching());
			if (nonNull(deliveryDateValue)) {
				if (deliveryDateValue < 0) {
					return order.getRequestedDeliveryDateFrom();
				} else if (deliveryDateValue > 0) {
					return order.getRequestedDeliveryDateFrom().plusDays(deliveryDateValue);
				} else {
					return order.getRequestedDeliveryDateTo();
				}
			}
		}
		return order.getRequestedDeliveryDateTo();
	}

	private static LocalDate setRequestedDeliveryDateFrom(boolean isOrderMatchingApplicable, Order order,
			BrandAdditionalOrderInfo brandInfo) {
		if (isOrderMatchingApplicable && nonNull(brandInfo.getOrderMatching())) {
			var deliveryDateValue = getDeliveryDateAdjust(brandInfo.getOrderMatching());
			if (nonNull(deliveryDateValue)) {
				if (deliveryDateValue < 0) {
					return order.getRequestedDeliveryDateFrom().plusDays(deliveryDateValue);
				} else if (deliveryDateValue >= 0) {
					return order.getRequestedDeliveryDateFrom();
				}
			}
		}
		return order.getRequestedDeliveryDateFrom();
	}

	private static Integer getDeliveryDateAdjust(OrderMatching orderMatching) {
		var deliveryDateAdjust = orderMatching.getDeliveryDateAdjust();
		return getIntegerValue(deliveryDateAdjust);
	}

	private static Integer getIntegerValue(String deliveryDateAdjust) {
		if (nonNull(deliveryDateAdjust)) {
			return Integer.valueOf(deliveryDateAdjust);
		}
		return ZERO_VALUE;
	}

	private static List<Options> getOptions(VehicleConfiguration vehicleConfiguration) {
		if (nonNull(vehicleConfiguration.getVehicleConfigurationEquipments())
				&& !vehicleConfiguration.getVehicleConfigurationEquipments().isEmpty()) {
			var options = vehicleConfiguration.getVehicleConfigurationEquipments();
			return options.stream().filter(option -> nonNull(option))
					.map(option -> Options.builder().optionCode(option.getCode()).optionCodeType(getCodeType(option))
							.optionDescription(trimCharacters(option.getName())).optionCodePrice(getOptionCodePrice(option))
							.optionSeries(getOptionSeries(option)).build())
					.collect(Collectors.toList());
		}
		return Collections.emptyList();

	}

	private static String getOptionSeries(VehicleConfigurationEquipmentDto option) {
		String optionSeries = null;
		if (Objects.nonNull(option.getStandard()) && Objects.nonNull(option.getSelected())) {
			if (Boolean.TRUE.equals(option.getStandard())) {
				optionSeries = STANDARD;
			} else {
				optionSeries = SELECTED;
			}
			if (nonNull(option.getLegacyCodeType()) && VARIENT_KEY_CODES.contains(option.getLegacyCodeType())) {
				optionSeries += VARIENT_KEY_1;
			} else if (COLOUR_CODE_TYPE.equals(option.getCodeType())) {
				optionSeries += VARIENT_KEY_2;
			} else if (LEGACY_CODE.equals(option.getLegacyCodeType()) && optionSeries.equals(SELECTED)) {
				optionSeries += VARIENT_KEY_3;
			}
		}
		return optionSeries;
	}

	private static Double getOptionCodePrice(VehicleConfigurationEquipmentDto option) {
		if (nonNull(option.getPriceInformation()) && nonNull(option.getPriceInformation().getNetPrice())) {
			return option.getPriceInformation().getNetPrice();
		}
		return null;
	}

	private static String getCodeType(VehicleConfigurationEquipmentDto option) {
		if (Objects.nonNull(option.getCodeType()) && Objects.nonNull(option.getLegacyCodeType())
				&& ZERO_CODE_TYPE.equals(option.getCodeType())
				&& LEGACY_ES_CODE_TYPES.contains(option.getLegacyCodeType())) {
			return option.getLegacyCodeType();
		} else {
			return option.getCodeType();
		}
	}

	private static String getLanguageKey(Brand brand) {
		if (nonNull(brand) && nonNull(brand.getTargetMarket())) {
			return brand.getTargetMarket().split(OmConstants.UNDERSCORE)[0];
		}
		return null;
	}

	private static String getDeltaWeight(Configuration configuration) {
		if (nonNull(configuration) && nonNull(configuration.getDeltaWeight())
				&& nonNull(configuration.getDeltaWeight().getAmount())) {
			Long weight = configuration.getDeltaWeight().getAmount().longValue();
			return weight.toString();
		}
		return ZERO_CODE_TYPE;
	}

	private static String getCurrency(VehicleConfiguration vehicleConfiguration) {
		if (nonNull(vehicleConfiguration) && nonNull(vehicleConfiguration.getVehicleConfigurationEquipments())) {
			Optional<String> cuurency = vehicleConfiguration.getVehicleConfigurationEquipments().stream()
					.filter(f -> nonNull(f.getPriceInformation())).map(v -> v.getPriceInformation().getCurrency())
					.findFirst();
			if (cuurency.isPresent()) {
				return cuurency.get();
			}
		}
		return null;
	}

}
