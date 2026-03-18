package com.mercedesbenz.om.common.security.converter;

import static com.mercedesbenz.om.common.util.OmConstants.JWT_AUTHORIZATION_GROUP;
import static com.mercedesbenz.om.common.util.OmConstants.JWT_ROLE_NAME;
import static com.mercedesbenz.om.common.util.OmConstants.ROLE_DELIMITER;
import static java.util.Optional.ofNullable;
import static java.util.function.Predicate.not;
import static java.util.regex.Pattern.quote;
import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.mapping;
import static java.util.stream.Collectors.toMap;
import static java.util.stream.Collectors.toSet;
import static org.apache.commons.lang3.StringUtils.isBlank;

import com.mercedesbenz.om.common.exception.AccessDeniedException;
import com.mercedesbenz.om.common.exception.MissingRequiredArgumentException;
import com.mercedesbenz.om.common.security.token.I3Token;
import com.mercedesbenz.om.common.service.BrandService;
import com.mercedesbenz.om.common.service.UserService;
import com.mercedesbenz.om.common.util.OmConstants;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.core.convert.converter.Converter;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

@Slf4j
@RequiredArgsConstructor
public class JwtAuthenticationConverter implements Converter<Jwt, AbstractAuthenticationToken> {

  private final BrandService brandService;
  //    private final RolePermissionService rolePermissionService;
  private final UserService userService;

  @Override
  public AbstractAuthenticationToken convert(@NonNull final Jwt jwt) {
    if (isBlank(jwt.getClaimAsString(JWT_AUTHORIZATION_GROUP))) {
      log.error("No login permission for user: {}", jwt.getSubject());
      throw new AccessDeniedException(jwt.getSubject());
    }

//    log.debug("User service values: {}", userService.get(jwt.getSubject()));
    var permissionsPerOrgCode = ofNullable(userService.get(jwt.getSubject()))
        .filter(not(Map::isEmpty))
        .orElseGet(
            () -> jwt.getClaimAsStringList(
                         JWT_ROLE_NAME)
                     .stream()
                     .map(str -> str.split(quote(ROLE_DELIMITER)))
                     .filter(arr -> arr.length == 2)
                     .collect(groupingBy(
                         key -> key[1],
                         mapping(value -> parse(value[0]), toSet()))
                     ));

//    log.debug("Available subject: {}, claims: {}", jwt.getSubject(), permissionsPerOrgCode);
    var brands = brandService.findAllByOrgCodes(permissionsPerOrgCode.keySet());
    var rolesPerBrand = permissionsPerOrgCode.entrySet()
                                             .stream()
                                             .filter(entry -> brands.stream()
                                                                    .anyMatch(
                                                                        brand ->
                                                                            brand.getOrganizationCode()
                                                                                 .equals(
                                                                                     entry.getKey())))
                                             .collect(toMap(
                                                     entry -> brands.stream()
                                                                    .filter(
                                                                        brand ->
                                                                            brand.getOrganizationCode()
                                                                                 .equals(
                                                                                     entry.getKey()))
                                                                    .findFirst()
                                                                    .orElseThrow(
                                                                        MissingRequiredArgumentException::new),
                                                     entry -> findRoles(entry.getValue())
                                                 )
                                             );
//        log.debug("Roles per brand: {}", rolesPerBrand);
    return new I3Token(jwt, jwt.getSubject(), rolesPerBrand);
  }

  private String parse(String value) {
    return value.substring(value.indexOf(OmConstants.ROLE_PREFIX_DELIMITER) + 1);
  }

  private Collection<GrantedAuthority> findRoles(Set<String> permissions) {
//        return rolePermissionService.findByNames(permissions)
//                .stream()
//                .map(RolePermission::getRole)
//                .map(Role::getName)
    return permissions.stream()
                      .filter(StringUtils::isNotBlank)
                      .map(SimpleGrantedAuthority::new)
                      .collect(Collectors.toCollection(ArrayList::new));
  }
}