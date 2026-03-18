package com.mercedesbenz.om.common.util;

import static com.mercedesbenz.om.common.util.OmConstants.BAUMUSTER_PREFIX_LEN;
import static com.mercedesbenz.om.common.util.OmConstants.SLASH_SPLIT;
import static com.mercedesbenz.om.common.util.OmConstants.SPLIT;
import static com.mercedesbenz.om.common.util.OmConstants.ES_MARKET_CODE;
import static java.util.Objects.nonNull;

import java.time.LocalDate;
import java.time.temporal.WeekFields;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.dto.ordertransmission.MatchingCriteria;
import com.mercedesbenz.om.common.dto.ordertransmission.OrderMatching;
import com.mercedesbenz.om.common.dto.vandc.OrderConfigEquipment;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.BrandAdditionalOrderInfo;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.entity.VanDCData;
import com.mercedesbenz.om.common.entity.enumerated.OrganizationLevel;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class OrderMatchingUtils {

	public static List<VanDCData> filterPreBookingOrdersByDateAccuracy(List<VanDCData> preBookingOrders,
			OrderMatching orderMatching, LocalDate requestedDeliveryDateFrom) {
		var deliveryDateAccuracy = orderMatching.getDeliveryDateAccuracy();
		if (deliveryDateAccuracy == null || deliveryDateAccuracy.isBlank()) {
			return List.of();
		}
		if (OmConstants.MONTHLY.equalsIgnoreCase(deliveryDateAccuracy)) {
			return preBookingOrders.stream()
					.filter(order -> isMonthlyMatch(LocalDate.parse(order.getDeliveryPeriod()), requestedDeliveryDateFrom))
					.filter(order -> nonNull(order.getCommissionNumber())).collect(Collectors.toList());
		} else if (OmConstants.WEEKLY.equalsIgnoreCase(deliveryDateAccuracy)) {
			return preBookingOrders.stream()
					.filter(order -> isWeeklyMatch(LocalDate.parse(order.getDeliveryPeriod()), requestedDeliveryDateFrom))
					.filter(order -> nonNull(order.getCommissionNumber())).collect(Collectors.toList());
		}
		return List.of();
	}


	public static boolean isMonthlyMatch(LocalDate deliveryDateQuota, LocalDate requestedDeliveryDateFrom) {
		return (deliveryDateQuota != null && requestedDeliveryDateFrom != null)
				&& deliveryDateQuota.getMonth() == requestedDeliveryDateFrom.getMonth()
				&& deliveryDateQuota.getYear() == requestedDeliveryDateFrom.getYear();
	}

	public static boolean isWeeklyMatch(LocalDate deliveryDateQuota, LocalDate requestedDeliveryDateFrom) {
		WeekFields weekFields = WeekFields.of(Locale.GERMANY);
		int orderWeek = deliveryDateQuota.get(weekFields.weekOfYear());
		int requestedWeek = requestedDeliveryDateFrom.get(weekFields.weekOfYear());

		return (deliveryDateQuota != null && requestedDeliveryDateFrom != null)
				&& deliveryDateQuota.getYear() == requestedDeliveryDateFrom.getYear()
				&& deliveryDateQuota.getMonth() == requestedDeliveryDateFrom.getMonth() && orderWeek == requestedWeek;
	}

	public static List<MatchingCriteria> findMatchingBaumuster(OrderMatching orderMatchingJson, String baumuster) {
		return orderMatchingJson.getMatchingCriteria()
				.stream()
				.filter(criteria -> {
						var criteriaBaumuster =  criteria.getBaumuster();
						return baumuster.equals(criteriaBaumuster) || 
								(criteriaBaumuster.length() == BAUMUSTER_PREFIX_LEN && baumuster.startsWith(criteriaBaumuster));
				})
				.sorted(Comparator.comparingInt(criteria -> criteria.getBaumuster().length() == 8 ? 0 : 1))
				.collect(Collectors.toList());
	}

	@SuppressWarnings({ "unchecked"})
	public static String findCommissionNumberFromPreBookingOrder(List<VanDCData> preBookingOrders,
			MatchingCriteria baumusterMatchingCriteria, Order newOrder) {
		log.info("Entered OrderMatchingUtils to find commission number from prebooking");
		var matchingCriteriaCodes = !((nonNull(baumusterMatchingCriteria.getCode()) && baumusterMatchingCriteria.getCode().isBlank())
									|| (baumusterMatchingCriteria.getCode() == null))
									? Arrays.asList(baumusterMatchingCriteria.getCode().split(SPLIT))
									: Collections.EMPTY_LIST;
		var matchingCriteriaPaint = !((nonNull(baumusterMatchingCriteria.getPaint()) && baumusterMatchingCriteria.getPaint().isBlank())
									|| (baumusterMatchingCriteria.getPaint() == null))
									? Arrays.asList(baumusterMatchingCriteria.getPaint().split(SLASH_SPLIT))
									: Collections.EMPTY_LIST;
		Set<String> combinedPaintCode = (Set<String>) Stream
										.concat(matchingCriteriaCodes.stream(), matchingCriteriaPaint.stream())
										.collect(Collectors.toCollection(HashSet::new));
		var orderMatchingCodes = getMatchingCodes(newOrder, combinedPaintCode);
		log.info("Order MatchedCodes :: {}", orderMatchingCodes);
		boolean isPaintPresent = matchingCriteriaPaint.stream().anyMatch(orderMatchingCodes::contains);
		Set<String> notMatchedCodes = new HashSet<>(combinedPaintCode);
		notMatchedCodes.removeAll(orderMatchingCodes);
		notMatchedCodes.removeAll(matchingCriteriaPaint);
		var matchedPaintCode = getMatchedPaint(matchingCriteriaPaint, orderMatchingCodes,
																isPaintPresent);
		log.info("Order MatchedPaint :: {}", matchedPaintCode);
		var notMatchedPaintCode = getNotMatchedPaint(matchingCriteriaPaint,
																isPaintPresent, notMatchedCodes);
		log.info("Order NotMatchedPaint :: {}", notMatchedPaintCode);
		log.info("Order NotMatchedCodes :: {}", notMatchedCodes);
		var commissionNumber = preBookingOrders.stream().filter(preBookingOrder -> {
			return isMatchingOrder(preBookingOrder.getOrderConfigEquipments(), preBookingOrder.getPaint(),
					orderMatchingCodes, notMatchedCodes, matchingCriteriaPaint,
					matchedPaintCode, notMatchedPaintCode);
		}).findFirst().map(order -> order.getCommissionNumber()).orElse(null);
		if (commissionNumber == null) {
			if(!matchingCriteriaPaint.isEmpty()){
				updatePaintInCodeLists(orderMatchingCodes, notMatchedCodes, matchedPaintCode,notMatchedPaintCode, 
						isPaintPresent, baumusterMatchingCriteria.getPaint());
			}
			newOrder.setErrorReason(buildErrorMessage(sort(orderMatchingCodes), sort(notMatchedCodes)));
		}		
		return commissionNumber;
	}

	private static String getNotMatchedPaint(List<String> matchingCriteriaPaint,
		 boolean isPaintPresent, Set<String> notMatchedCodes) {
		if (!matchingCriteriaPaint.isEmpty()) {
			if (!isPaintPresent) {
			var notMatchedPaint = matchingCriteriaPaint.stream()
														.findFirst()
														.orElse(null);
			notMatchedCodes.add(notMatchedPaint);
			return notMatchedPaint;
			}
		}
		return null;
	}

	private static String getMatchedPaint(List<String> matchingCriteriaPaint, Set<String> orderMatchingCodes,
			boolean isPaintPresent) {
		if (!matchingCriteriaPaint.isEmpty()) {
			if (isPaintPresent) {
				return orderMatchingCodes.stream()
										.filter(matchingCriteriaPaint::contains)
										.findFirst()
										.orElse(null);
			}
		}
		return null;
	}
	
	public static void updatePaintInCodeLists(Set<String> orderMatchingCodes, Set<String> notMatchedCodes,
			String matchedPaintCode, String notMatchedPaintCode, boolean isPaintPresent,
			String matchingCriteriaPaintValue) {
		if (isPaintPresent) {
			orderMatchingCodes.remove(matchedPaintCode);
			orderMatchingCodes.add(matchingCriteriaPaintValue);
		} else {

			notMatchedCodes.remove(notMatchedPaintCode);
			notMatchedCodes.add(matchingCriteriaPaintValue);
		}
	}

	public static boolean isMatchingOrder(List<OrderConfigEquipment> configurationEquipments, String paint,
			Set<String> orderMatchingCodes, Set<String> notMatchedCodes, List<String> matchingCriteriaPaint,
		 String matchedPaintCode, String notMatchedPaintCode) {
		if (paint != null && !paint.trim().isEmpty()) {
			var paintCode = Arrays.stream(paint.split(OmConstants.SEMI_COLON))
									.map(String::trim)
									.filter(code -> !code.isEmpty())
									.findFirst().orElse(null);
			if (paintCode != null) {
				boolean isPaintCodeInMatchingCriteria = matchingCriteriaPaint.contains(paintCode);
				var adjustedPaintCode = isPaintCodeInMatchingCriteria
							? matchedPaintCode != null ? matchedPaintCode
								: notMatchedPaintCode != null ? notMatchedPaintCode 
								: paintCode 
						: paintCode;
				configurationEquipments.add(new OrderConfigEquipment(adjustedPaintCode, OmConstants.COLOUR_CODE_TYPE));
			}
		}
		var preBookingOrderCodes = configurationEquipments.stream().map(OrderConfigEquipment::getCode)
				.collect(Collectors.toSet());
		return !orderMatchingCodes.isEmpty()
				? Collections.disjoint(preBookingOrderCodes, notMatchedCodes)
						&& preBookingOrderCodes.containsAll(orderMatchingCodes)
				: Collections.disjoint(preBookingOrderCodes, notMatchedCodes);
	}

	public static Set<String> getMatchingCodes(Order order, Set<String> combinedPaintCode) {
		Set<String> orderCodes = order.getVehicleConfiguration()
				.getVehicleConfigurationEquipments()
				.stream()
				.map(VehicleConfigurationEquipmentDto::getCode)
				.collect(Collectors.toSet());
		orderCodes.retainAll(combinedPaintCode);
		return orderCodes;
	}
	
	 private static String buildErrorMessage(Set<String> matchedCodes, Set<String> notMatchedCodes) {
	       String errorMessage;
	       if (!matchedCodes.isEmpty() && notMatchedCodes.isEmpty()) {
	           errorMessage = String.format(
	               "No prebooking order found that include the codes %s.",
	               matchedCodes
	           );
	       } else if (!matchedCodes.isEmpty() && !notMatchedCodes.isEmpty()) {
	           errorMessage = String.format(
	               "No prebooking order found that include the codes %s and exclude the codes %s.",
	               matchedCodes,
	               notMatchedCodes
	           );
	       } else {//if(matchedCodes.isEmpty() && !notMatchedCodes.isEmpty()) {
	           errorMessage = String.format(
	               "No prebooking order found that exclude the codes %s.",
	               notMatchedCodes
	           );
	       }
	       return errorMessage;
	   }
	 
	 private static Set<String> sort(Set<String> codes){
		 return codes.stream().sorted(Comparator.comparingInt(String::length).reversed()).collect(Collectors.toCollection(LinkedHashSet::new));
	 }
	 
		public static boolean isOrderMatchingApplicable(Brand brand,BrandAdditionalOrderInfo brandAdditionalOrderInfo) {
			var isPreBookingApplicable = brand.isPrebooking() && (brand.getAfabAreaCode().equals(ES_MARKET_CODE));
			if (isPreBookingApplicable) {
				log.info("The orders are eligible for pre booking order matching.");
				if (brandAdditionalOrderInfo != null && brandAdditionalOrderInfo.getOrderMatching() != null) {
					var automatedOrderMatching = brandAdditionalOrderInfo.getOrderMatching()
							.getAutomatedOrderMatching();
					var isOrderMatchingApplicable = automatedOrderMatching != null && automatedOrderMatching;
					log.info("The order is applicable for pre booking through order matching :: {}",
							isOrderMatchingApplicable);
					return isOrderMatchingApplicable;
				}
			}
			return false;
		}

}
