package com.mercedesbenz.om.common.security.token;

import com.mercedesbenz.om.common.entity.Brand;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;

import static java.util.stream.Collectors.toSet;

public class I3Token extends JwtAuthenticationToken {

    @Getter
    private final Map<Brand, Collection<GrantedAuthority>> rolesPerBrand;

    public I3Token(Jwt jwt,
                   String name,
                   Map<Brand, Collection<GrantedAuthority>> rolesPerBrand) {
        super(jwt,
                rolesPerBrand.values().stream()
                        .flatMap(Collection::stream)
                        .collect(toSet()),
                name);
        this.rolesPerBrand = rolesPerBrand;
        DateTimeFormatter customFormatter = DateTimeFormatter.ofPattern("MM/dd/yyyy HH:mm:ss z");
        this.setDetails(Map.of(
                "issuedAt", Optional.ofNullable(jwt.getIssuedAt())
                        .map(instant -> instant.atZone(ZoneId.systemDefault()).format(customFormatter))
                        .orElse(null),
                "expiresAt", Optional.ofNullable(jwt.getExpiresAt())
                        .map(instant -> instant.atZone(ZoneId.systemDefault()).format(customFormatter))
                        .orElse(null)
        ));
        setAuthenticated(true);
    }
}
