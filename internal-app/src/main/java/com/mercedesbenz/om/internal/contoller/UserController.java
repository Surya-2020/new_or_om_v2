package com.mercedesbenz.om.internal.contoller;


import com.mercedesbenz.om.common.dto.UserCreateRequest;
import com.mercedesbenz.om.common.security.token.I3Token;
import com.mercedesbenz.om.common.service.UserService;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.http.MediaType;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/api/user/v1", produces = MediaType.APPLICATION_JSON_VALUE)
public class UserController {

    private final UserService userService;

    @GetMapping("/whoami")
    public Map<String, Object> getPrincipalInfo(JwtAuthenticationToken principal) {

        List<String> authorities = principal.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                                            .toList();

        Map<String, Object> info = new HashMap<>();
        info.put("name", principal.getName());
        info.put("authorities", authorities);
        info.put("tokenAttributes", principal.getTokenAttributes());
        log.info("JWT Token:" + principal.getToken().getTokenValue());
        if (principal instanceof I3Token i3) {
            info.put("account", i3.getRolesPerBrand());
        }

        return info;
    }
    @GetMapping("/whoami/token")
    public String getTokenValue(JwtAuthenticationToken principal) {
        String tokenValue = principal.getToken().getTokenValue();
        return tokenValue;
    }
    @GetMapping
    @Profile("!prod")
    public Map<String, Set<String>> get(@RequestParam String subject) {
        log.info("User get: {}", subject);
        return userService.get(subject);
    }

    @PostMapping
    @Profile("!prod")
    public Map<String, Set<String>> create(@RequestBody UserCreateRequest request) {
        log.info("User create: {}", request);
        return userService.create(request);
    }

    @DeleteMapping
    @Profile("!prod")
    public void remove(@RequestParam String subject) {
        log.info("User remove: {}", subject);
        userService.remove(subject);
    }
}
