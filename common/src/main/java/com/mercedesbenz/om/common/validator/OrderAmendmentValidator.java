package com.mercedesbenz.om.common.validator;

import com.mercedesbenz.om.common.dto.OrderRange;
import com.mercedesbenz.om.common.exception.OrderValidationException;
import com.mercedesbenz.om.common.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

@RequiredArgsConstructor
@Component
public class OrderAmendmentValidator {

    private final OrderRepository orderRepository;

    private static final int MAX_ORDER_NUMBER_LENGTH = 34;
    private static final Pattern ORDER_NUMBER_PATTERN = Pattern.compile("(^[A-Za-z0-9 -./_]*?([0-9]+))$");

    public void validateAmendmentExternalOrderId(Long orderId, String externalOrderId){
        long ordersWithSameExtId = orderRepository.countByExternalOrderId(orderId, externalOrderId);
        if(ordersWithSameExtId > 0)
            throw new OrderValidationException(false, "External Order ID(s) already exist(s) in the system");
        if(externalOrderId.contains(" - ") || externalOrderId.contains(","))
            throw new OrderValidationException(false, "Invalid Order ID: " + externalOrderId);
        if(!isValidOrderNumber(externalOrderId)) {
            if (externalOrderId.length() > MAX_ORDER_NUMBER_LENGTH) {
                throw new OrderValidationException(false, "External Order ID(s) exceed(s) 34 characters");
            } else {
                throw new OrderValidationException(false, "Invalid Order ID: " + externalOrderId);
            }
        }
    }

    public static boolean isValidOrderNumber(String orderNumber) {
        return orderNumber.length() <= MAX_ORDER_NUMBER_LENGTH && isLastCharacterContainsDigit(orderNumber) &&
                ORDER_NUMBER_PATTERN.matcher(orderNumber)
                        .matches();
    }

    public static boolean isLastCharacterContainsDigit(String number) {
        char lastChar = number.charAt(number.length()-1);
        if(!Character.isDigit(lastChar)) {
            throw new OrderValidationException(false, "Last character of an Ext Order ID always needs to be a digit");
        }
        return true;
    }
    
	public static OrderRange getOrderRange(String number) {
		isLastCharacterContainsDigit(number);
		var matcherStart = ORDER_NUMBER_PATTERN.matcher(number);
		if (matcherStart.matches()) {
			var num = matcherStart.group(2);
			var v = num.length() > 4 ? 5 : num.length();
			var exp = "^([A-Za-z0-9 -./_]*)([0-9]{" + v + "})$";
			Pattern ORDER_NUMBER_PATTERN = Pattern.compile(exp);
			var nummatcher = ORDER_NUMBER_PATTERN.matcher(number);
			if (nummatcher.matches()) {
				var prefixStart = nummatcher.group(1);
				var suffix = nummatcher.group(2);
				return new OrderRange(prefixStart, suffix);
			}
		}
		throw new OrderValidationException(false, "Invalid pattern");
	}
}
