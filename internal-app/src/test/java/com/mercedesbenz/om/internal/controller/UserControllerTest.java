package com.mercedesbenz.om.internal.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.mercedesbenz.om.common.dto.UserCreateRequest;
import com.mercedesbenz.om.common.service.UserService;
import com.mercedesbenz.om.common.util.OmConstants;
import com.mercedesbenz.om.internal.common.AbstractControllerTest;
import com.mercedesbenz.om.internal.config.MockedDataSource;
import com.mercedesbenz.om.internal.contoller.UserController;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;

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
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(jsonPath("$.read[0]").value("file1"))
           .andExpect(status().isOk());
  }

  @Test
  void deleteUserTest() throws Exception {
    mockMvc.perform(delete(API_USER_V_1)
               .param("subject", "user1")
               .characterEncoding(OmConstants.UTF8)
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk());
  }

  @Test
  void getUserTest() throws Exception {
    when(userService.get("user1")).thenReturn(getClaims());
    mockMvc.perform(get(API_USER_V_1)
               .param("subject", "user1")
               .characterEncoding(OmConstants.UTF8)
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk());
  }

  private Map<String, Set<String>> getClaims() {
    return Map.of("read", Set.of("file1"));
  }

  private UserCreateRequest request() {
    return UserCreateRequest.builder()
                            .subject("user1")
                            .claims(Map.of("read", Set.of("file1", "file2")))
                            .build();
  }
}