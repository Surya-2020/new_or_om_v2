package com.mercedesbenz.om.common.util;

import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.Usr;
import com.mercedesbenz.om.common.exception.UserUnauthorizedException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

@Slf4j
public class CustomerAuthorizationUtils {

    public static String getCustomerNumber() {
        return SecurityContextHolder.getContext()
                .getAuthentication()
                .getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("User has no authorities"));
    }
    public static Brand getBrand() {
        return (Brand) SecurityContextHolder.getContext()
                .getAuthentication()
                .getPrincipal();
    }

    public static void validateCustomer(String customerNumber, String partyId) {
        if (!StringUtils.equals(customerNumber, partyId)) {
            log.error("Authorization failed: user has customer number " + customerNumber);
            LogUtil.logEnd();
            throw new UserUnauthorizedException();
        }
    }

    public static Usr getCurrentUser() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (Optional.ofNullable(authentication).isPresent()
                && authentication.getPrincipal() instanceof Usr usr)
            return usr;
        return null;
    }
}
