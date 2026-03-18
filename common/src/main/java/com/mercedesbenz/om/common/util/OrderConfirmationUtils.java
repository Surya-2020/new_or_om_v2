package com.mercedesbenz.om.common.util;

import static com.mercedesbenz.om.common.util.OmConstants.MAX_ORDER_NUMBER_LENGTH;
import static com.mercedesbenz.om.common.util.OmConstants.ORDER_CONFIRMATION_KEY;
import static com.mercedesbenz.om.common.util.OmConstants.ELIGIBLE_STATUS;
import static com.mercedesbenz.om.common.util.OmConstants.ELIGIBLE_STATUSES;
import static com.mercedesbenz.om.common.util.OmConstants.FINAL_ELIGIBLE_STATUS_1;
import static com.mercedesbenz.om.common.util.OmConstants.FINAL_ELIGIBLE_STATUS_2;
import static com.mercedesbenz.om.common.util.OmConstants.FINAL_ELIGIBLE_STATUS_3;
import static com.mercedesbenz.om.common.util.OmConstants.FINAL_ELIGIBLE_STATUS_4;
import static com.mercedesbenz.om.common.util.OmConstants.INITIAL_ELIGIBLE_STATUS_1;
import static com.mercedesbenz.om.common.util.OmConstants.INITIAL_ELIGIBLE_STATUS_2;
import static com.mercedesbenz.om.common.util.OmConstants.INITIAL_ELIGIBLE_STATUS_3;
import static com.mercedesbenz.om.common.util.OmConstants.INITIAL_ELIGIBLE_STATUS_4;
import static java.lang.Long.parseLong;
import static java.lang.Integer.parseInt;
import static com.mercedesbenz.om.common.util.OmConstants.SPACE;
import static java.lang.String.format;
import static java.util.stream.LongStream.rangeClosed;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import static java.util.Objects.nonNull;

import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;

import com.mercedesbenz.om.common.dto.CommissionNumberRange;
import com.mercedesbenz.om.common.dto.ExternalOrderId;
import com.mercedesbenz.om.common.dto.OrderDateRange;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.entity.enumerated.StatusState;
import com.mercedesbenz.om.common.exception.OrderValidationException;
import com.mercedesbenz.om.common.exception.ValidationException;
import com.mercedesbenz.om.common.validator.OrderAmendmentValidator;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class OrderConfirmationUtils {

	public static List<String> expandCommissionNumRange(List<CommissionNumberRange> commissionNumRange) {
		return commissionNumRange.stream().flatMap(commissionNum -> processCommissionNumRange(commissionNum)).sorted()
				.toList();
	}

	private static Stream<String> processCommissionNumRange(CommissionNumberRange commissionNum) {
		if (commissionNum.isSingleElement()) {
			return Stream.of(commissionNum.start());
		}
		return expandCNRange(commissionNum.start(), commissionNum.end()).stream();
	}

	private static Set<String> expandCNRange(String start, String end) {
		if (parseLong(end) > parseLong(start)) {
			return rangeClosed(parseLong(start), parseLong(end)).mapToObj(m -> String.valueOf(m))
					.collect(Collectors.toCollection(LinkedHashSet::new));
		} else {
			throw new ValidationException("Second Commission number needs to be bigger than first Commission number");
		}

	}

	public static List<String> expandExtOrderIdRange(List<ExternalOrderId> externalOrderIds) {
		return externalOrderIds.stream().flatMap(extOrdId -> processExtOrderIdRange(extOrdId)).sorted().toList();
	}

	public static List<LocalDate> expandOrderDateRanges(OrderDateRange orderDateRange) {
		if(orderDateRange.start().equals(orderDateRange.end())) {
			return List.of(orderDateRange.start());
		}
		return orderDateRange.start().datesUntil(orderDateRange.end().plusDays(1)).collect(Collectors.toList());
	}
	
	
	public static void validate(List<String> s1, List<String> s2, String origin, Map<String, List<String>> ordersMap) {
		List<String> diff = new ArrayList<>(s1);
		diff.removeAll(s2);
		if (!diff.isEmpty()) {
			throw new ValidationException("The " + origin + SPACE + String.join(", ", diff) + " is not present in the SOD");
		}
		validateOrderState(ordersMap);
	}

	public static void validateOrderState(Map<String, List<String>> ordersMap) {
		var notEligible = new ArrayList<String>();
		
		for (Map.Entry<String, List<String>> orders : ordersMap.entrySet()) {
			if(checkIfNull(orders.getValue())) {
				throw new ValidationException("The commission number(s) is empty or null");
			}
			if (checkOrderNotInEligibleState(orders.getKey())) {
				notEligible.addAll(orders.getValue());
			}
			
		}
		if (nonNull(ordersMap))
			ordersMap.clear();
		if (!notEligible.isEmpty()) {
			String msg = String.join(", ", notEligible);
			notEligible.clear();
			throw new ValidationException("The commission numbers " + msg + " is not in eligible state.");
		}
	}

	private static boolean checkIfNull(List<String> value) {		
		return value.stream().anyMatch(m-> StringUtils.isEmpty(m));
	}

	private static boolean checkOrderNotInEligibleState(String status) {
		return ELIGIBLE_STATUSES.stream().noneMatch(s->  s.equals(status));
	}

	private static Stream<String> processExtOrderIdRange(ExternalOrderId entry) {
		if (entry.isSingleElement()) {
			return Stream.of(entry.start());
		}
		return expandRange(entry.start(), entry.end()).stream();
	}

	private static Set<String> expandRange(String start, String end) {
		var startOfRange = OrderAmendmentValidator.getOrderRange(start);
		var endOfRange = OrderAmendmentValidator.getOrderRange(end);

		if (!StringUtils.equals(startOfRange.prefix(), endOfRange.prefix())) {
			throw new OrderValidationException(false, "Character mismatch between the first and last Ext Order ID");
		}

		if (Long.parseLong(startOfRange.suffix()) > Long.parseLong(endOfRange.suffix())) {
			throw new OrderValidationException(false, "Second Ext Order ID needs to be bigger than first Ext Order ID");
		}

		return rangeClosed(parseInt(startOfRange.suffix()), parseInt(endOfRange.suffix())).mapToObj(i -> {
			var number = startOfRange.prefix() + format("%0" + startOfRange.suffix().length() + "d", i);
			if (number.length() > MAX_ORDER_NUMBER_LENGTH) {
				throw new OrderValidationException(false, "External Order ID(s) exceed(s) 34 characters");
			}
			return number;
		}).collect(Collectors.toCollection(LinkedHashSet::new));
	}
	
	public static boolean isOrderConfirmationEnabled(Order order) {
		return String.valueOf(true).equals(
				MapUtils.emptyIfNull(order.getMetadata()).getOrDefault(ORDER_CONFIRMATION_KEY, StringUtils.EMPTY));
	}

	public static boolean checkStatusAOCTrigger(StatusState initialState, StatusState finalState) {
	    if (Objects.isNull(initialState) || Objects.isNull(finalState)) {
	        return false;
	    }
	  return isEligibleStatusTransition(initialState, finalState);
	         
	}

	private static boolean isEligibleStatusTransition(StatusState initial, StatusState finalState) {
	    return ELIGIBLE_STATUS.contains(initial) && ELIGIBLE_STATUS.contains(finalState)
	        && isValidTransitionPair(initial, finalState);
	}

	private static boolean isValidTransitionPair(StatusState initial, StatusState finalState) {
	    return (INITIAL_ELIGIBLE_STATUS_1.contains(initial) && FINAL_ELIGIBLE_STATUS_1.contains(finalState))
	        || (INITIAL_ELIGIBLE_STATUS_2.contains(initial) && FINAL_ELIGIBLE_STATUS_2.contains(finalState))
	        || (INITIAL_ELIGIBLE_STATUS_3.contains(initial) && FINAL_ELIGIBLE_STATUS_3.contains(finalState))
	        || (INITIAL_ELIGIBLE_STATUS_4.contains(initial) && FINAL_ELIGIBLE_STATUS_4.contains(finalState));
	}

}
