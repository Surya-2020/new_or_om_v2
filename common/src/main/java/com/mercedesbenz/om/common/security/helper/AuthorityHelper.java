package com.mercedesbenz.om.common.security.helper;

import static com.mercedesbenz.om.common.util.OmConstants.ACTIVE;

import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.exception.MissingRequiredArgumentException;
import com.mercedesbenz.om.common.security.token.I3Token;
import com.mercedesbenz.om.common.service.BrandService;

import java.time.Instant;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.core.env.Environment;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class AuthorityHelper {

    private final Environment environment;
    private final BrandService brandService;
//    private final RoleService roleService;

    public static final Set<String> AVAILABLE_USER_ROLES = Set.of(
            "OR_WRITE_BASIC",
            "OR_KPI",
            "OR_WRITE_FULL",
            "OR_WRITE_SO_EXT",
            "OR_STOCK_VEHICLE",
            "OR_READ_STOCK_VEHICLE",
            "OR_LOGIN_EXT",
            "OR_READ_DP",
            "OR_READ_SO_EXT",
            "OR_READ_DP_EXT",
            "OR_API",
            "OR_WRITE_MD_EXT",
            "OR_WRITE_STOCK_VEHICLE",
            "OR_WRITE",
            "OR_WRITE_DP",
            "OR_READ",
            "OR_READ_MDS_PORT_INT",
            "OR_WRITE_MDS_PORT_INT",
            "OR_READ_MD_BASIC_EXT",
            "OR_READ_MD_FULL_EXT",
            "OR_READ_MDS_PORT_EXT",
            "OR_WRITE_MDS_PORT_EXT"
    );

    public boolean hasSameBrandId(long brandId, String... role) {
        return extractBrandsPerAuthorities().entrySet().stream()
                .anyMatch(e -> Optional.ofNullable(e.getKey().getId())
                        .filter(brand -> brand.equals(brandId))
                        .isPresent() &&
                        e.getValue().stream()
                                .map(GrantedAuthority::getAuthority)
                                .anyMatch(authority -> Arrays.asList(role).contains(authority)));
    }

    public Map<Brand, Collection<GrantedAuthority>> extractBrandsPerAuthorities() {
        if (Arrays.stream(environment.getActiveProfiles()).noneMatch(
                env -> (env.equalsIgnoreCase("insecure")))) {
            return Optional.ofNullable(SecurityContextHolder.getContext())
                    .map(SecurityContext::getAuthentication)
                    .map(e -> (I3Token) e)
                    .map(I3Token::getRolesPerBrand)
                    .orElse(Collections.emptyMap());
        }

        var brands = brandService.all(ACTIVE);
        Collection<GrantedAuthority> roles =
//                roleService.all()
//                .map(Role::getName)
                AVAILABLE_USER_ROLES.stream()
                        .filter(StringUtils::isNotBlank)
                        .map(SimpleGrantedAuthority::new)
                        .collect(Collectors.toCollection(ArrayList::new));

        return brands.stream()
                .collect(Collectors.toMap(
                        brand -> brand,
                        brand -> roles,
                        (existingRoles, newRoles) -> roles,
                        HashMap::new
                ));
    }

    public String extractUser() {
        if (Arrays.stream(environment.getActiveProfiles()).noneMatch(
                env -> (env.equalsIgnoreCase("insecure")))) {
            return Optional.ofNullable(SecurityContextHolder.getContext())
                    .map(SecurityContext::getAuthentication)
                    .map(e -> (I3Token) e)
                    .map(I3Token::getName)
                    .orElse("SYSTEM");
        }
        return "SYSTEM";
    }

    public Map<String, String> getTokenDetails() {
        if (Arrays.stream(environment.getActiveProfiles()).noneMatch(
                env -> (env.equalsIgnoreCase("insecure")))) {
            return (Map<String, String>) Optional.ofNullable(SecurityContextHolder.getContext())
                    .map(SecurityContext::getAuthentication)
                    .map(e -> (I3Token) e)
                    .map(I3Token::getDetails)
                    .orElse(null);
        }
        return null;
    }
    public Set<Brand> extractBrands() {
        return extractBrandsPerAuthorities().keySet();
    }

    public Set<Long> extractBrandIds(String... role) {
        return extractBrandsPerAuthorities().entrySet().stream()
                .filter(e -> e.getValue().stream()
                        .map(GrantedAuthority::getAuthority)
                        .anyMatch(authority ->
                                Optional.ofNullable(role)
                                        .map(Arrays::asList)
                                        .filter(roles -> !roles.isEmpty())
                                        .map(list -> list.contains(authority))
                                        .orElse(true)))
                .map(Map.Entry::getKey)
                .map(Brand::getId)
                .collect(Collectors.toSet());
    }

    public Brand findFirstBrand() {
        return extractBrands().stream()
                .findFirst()
                .orElseThrow(MissingRequiredArgumentException::new);
    }
}
