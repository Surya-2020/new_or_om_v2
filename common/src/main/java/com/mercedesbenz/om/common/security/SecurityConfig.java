package com.mercedesbenz.om.common.security;

import com.mercedesbenz.om.common.security.converter.JwtAuthenticationConverter;
import com.mercedesbenz.om.common.service.BrandService;
import com.mercedesbenz.om.common.service.UserService;
import com.mercedesbenz.om.common.util.OmConstants;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.core.GrantedAuthorityDefaults;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;

import java.io.Serializable;

@Slf4j
@Configuration
@Profile("i3")
@EnableWebSecurity
@EnableMethodSecurity(
        securedEnabled = true,
        jsr250Enabled = true)
@RequiredArgsConstructor
public class SecurityConfig {

    private final BrandService brandService;
    //    private final RolePermissionService rolePermissionService;
    private final UserService userService;

    @Bean
    @SneakyThrows
    public SecurityFilterChain filterChain(HttpSecurity http) {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers(
                                "/actuator/**",
                                "/v3/api-docs/**",
                                "/swagger-ui/**",
                                "/api/user/v1/**"
                        ).permitAll()
                        .anyRequest()
                        .authenticated()
                )
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter(
                                brandService,
//                                rolePermissionService,
                                userService))))
                .exceptionHandling(exceptionHandling -> exceptionHandling
                        .authenticationEntryPoint(new JwtAuthenticationEntryPoint()));
        return http.build();
    }

    @Bean
    public Converter<Jwt, AbstractAuthenticationToken> jwtAuthenticationConverter(BrandService brandService,
//                                                                                  RolePermissionService rolePermissionService,
                                                                                  UserService userService) {
        return new JwtAuthenticationConverter(
                brandService,
//                rolePermissionService,
                userService);
    }

    @Bean
    static GrantedAuthorityDefaults grantedAuthorityDefaults() {
        return new GrantedAuthorityDefaults(OmConstants.PREFIX_INSTEAD_OF_DEFAULT_ROLE);
    }
}

@Slf4j
class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint, Serializable {

    @Override
    @SneakyThrows
    public void commence(HttpServletRequest req,
                         HttpServletResponse res,
                         AuthenticationException ex) {

        log.error("Unauthorized request: {" + req.getPathInfo() + "}", ex);
        res.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized: " + ex.getMessage());
    }
}
