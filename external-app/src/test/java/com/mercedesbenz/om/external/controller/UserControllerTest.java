package com.mercedesbenz.om.external.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.mercedesbenz.om.common.dto.UserCreateRequest;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.security.token.I3Token;
import com.mercedesbenz.om.common.service.UserService;
import com.mercedesbenz.om.common.util.OmConstants;
import com.mercedesbenz.om.external.common.AbstractControllerTest;
import com.mercedesbenz.om.external.config.MockedDataSource;
import com.mercedesbenz.om.external.contoller.UserController;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;

import java.time.Instant;
import java.util.*;
import java.util.List;
import java.util.Collection;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@SpringBootTest
@ContextConfiguration(classes = MockedDataSource.class)
@ActiveProfiles("test")
class UserControllerTest extends AbstractControllerTest {

    public static final String API_USER_V_1 = "/api/user/v1";
    private static ObjectMapper objectMapper;
    @Mock
    private UserService userService;

    @BeforeAll
    static void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

    }
    @Override
    public Object getController() {
        return new UserController(userService);
    }

    @Test
    void createUserTest() throws Exception {
        when(userService.create(request())).thenReturn(getClaims());
        mockMvc.perform(post(API_USER_V_1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk());
    }

    @Test
    void deleteUserTest() throws Exception {
        mockMvc.perform(delete(API_USER_V_1 )
                        .param("subject", String.valueOf("user1"))
                        .characterEncoding(OmConstants.UTF8)
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk());
    }

    @Test
    void getUserTest() throws Exception {
        when(userService.get("user1")).thenReturn(getClaims());
        mockMvc.perform(get(API_USER_V_1 )
                        .param("subject", String.valueOf("user1"))
                        .characterEncoding(OmConstants.UTF8)
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk());
    }

    @Test
    void whoamiTest_WithRegularJwtToken() throws Exception {
        // Create a mock JWT token
        Jwt jwt = createMockJwt();

        // Create authorities
        Collection<GrantedAuthority> authorities = Arrays.asList(
                new SimpleGrantedAuthority("ROLE_USER"),
                new SimpleGrantedAuthority("ROLE_ADMIN")
        );

        // Create JwtAuthenticationToken
        JwtAuthenticationToken token = new JwtAuthenticationToken(jwt, authorities, "testuser");

        // Perform the test
        mockMvc.perform(get(API_USER_V_1 + "/whoami")
                        .principal(token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("testuser"))
                .andExpect(jsonPath("$.authorities").isArray())
                .andExpect(jsonPath("$.authorities[0]").value("ROLE_USER"))
                .andExpect(jsonPath("$.authorities[1]").value("ROLE_ADMIN"))
                .andExpect(jsonPath("$.tokenAttributes").exists());
    }

    @Test
    void whoamiTest_WithI3Token() throws Exception {
        Jwt jwt = createMockJwt();

        Brand brand = Brand.builder()
                .id(1L)
                .name("TestBrand")
                .customerNumber("111")
                .nstPrefixes(List.of("E"))
                .active(true)
                .build();

        Collection<GrantedAuthority> brandAuthorities = List.of(
                new SimpleGrantedAuthority("ROLE_USER"),
                new SimpleGrantedAuthority("ROLE_BRAND_ADMIN")
        );

        Map<Brand, Collection<GrantedAuthority>> rolesPerBrand = Map.of(brand, brandAuthorities);

        I3Token i3Token = new I3Token(jwt, "i3user", rolesPerBrand);

        mockMvc.perform(get(API_USER_V_1 + "/whoami")
                        .principal(i3Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("i3user"))
                .andExpect(jsonPath("$.authorities").isArray())
                .andExpect(jsonPath("$.tokenAttributes").exists())
                .andExpect(jsonPath("$.account").exists());
    }

    private Jwt createMockJwt() {
        Map<String, Object> headers = new HashMap<>();
        headers.put("alg", "RS256");
        headers.put("typ", "JWT");

        Map<String, Object> claims = new HashMap<>();
        claims.put("sub", "testuser");
        claims.put("aud", "test-audience");
        claims.put("iss", "test-issuer");
        claims.put("exp", Instant.now().plusSeconds(3600));
        claims.put("iat", Instant.now());

        return new Jwt(
                "mock-token-value",
                Instant.now(),
                Instant.now().plusSeconds(3600),
                headers,
                claims
        );
    }

    private Map<String, Set<String>> getClaims(){
        return Map.of("read" , Set.of("file1","file2"));
    }

    private UserCreateRequest request() {
        return UserCreateRequest.builder().subject("user1").claims(Map.of("read" , Set.of("file1","file2"))).build();
    }
}
