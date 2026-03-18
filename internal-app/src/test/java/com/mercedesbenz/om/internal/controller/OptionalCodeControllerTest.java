package com.mercedesbenz.om.internal.controller;

import static com.mercedesbenz.om.common.util.OmConstants.ACTIVE;
import static com.mercedesbenz.om.common.util.OmConstants.UTF8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.google.gson.Gson;
import com.mercedesbenz.om.common.config.GsonConfig;
import com.mercedesbenz.om.common.dto.OptionalCodeDto;
import com.mercedesbenz.om.common.exception.EntityNotFoundException;
import com.mercedesbenz.om.common.service.OptionalCodeService;
import com.mercedesbenz.om.internal.common.AbstractControllerTest;
import com.mercedesbenz.om.internal.config.MockData;
import com.mercedesbenz.om.internal.config.MockedDataSource;
import com.mercedesbenz.om.internal.contoller.OptionalCodeController;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;

@SpringBootTest
@ContextConfiguration(classes = {MockedDataSource.class, GsonConfig.class})
class OptionalCodeControllerTest extends AbstractControllerTest {

  public static final String API_OPTIONAL_CODE_V_1 = "/api/optional-codes/v1";
  private static final long ID = 1111_1111L;
  private static final long NOT_EXISTING_ID = -999999L;
  private static final String MB_OPTIONAL_CODE = "B06R";
  private static final String BAUMUSTER = "6111666";
  private static final String BWFPS_CODE = "FZG-BASIS";
  private static final String BWFPS_CODE_DESCRIPTION = "FZG-BASIS";
  @Autowired
  private final Gson gson = new Gson();
  @Autowired
  private final MockData mockData = new MockData();
  @Mock
  private OptionalCodeService optionalCodeService;

  @Override
  public Object getController() {
    return new OptionalCodeController(optionalCodeService);
  }

  @Test
  void allTest() throws Exception {
    var response = List.of(mock());
    when(optionalCodeService.all(anyLong(), anyString()))
        .thenReturn(response);
    mockMvc.perform(get(API_OPTIONAL_CODE_V_1)
               .param("brandId", String.valueOf(ID))
               .param("query", "")
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$").isArray())
           .andExpect(jsonPath("$.length()").value(response.size()))
           .andExpect(jsonPath("$.[0].id").value(ID))
           .andExpect(jsonPath("$.[0].mbOptionalCode").value(MB_OPTIONAL_CODE))
           .andExpect(jsonPath("$.[0].baumuster").value(BAUMUSTER))
           .andExpect(jsonPath("$.[0].bwfpsCode").value(BWFPS_CODE))
           .andExpect(jsonPath("$.[0].bwfpsCodeDescription").value(BWFPS_CODE_DESCRIPTION))
           .andExpect(jsonPath("$.[0].active").value(String.valueOf(ACTIVE)));
  }

  @Test
  void findByIdTest() throws Exception {
    when(optionalCodeService.findById(ID))
        .thenReturn(mock());
    mockMvc.perform(get(API_OPTIONAL_CODE_V_1 + "/"+ID)
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.id").value(ID))
           .andExpect(jsonPath("$.mbOptionalCode").value(MB_OPTIONAL_CODE))
           .andExpect(jsonPath("$.baumuster").value(BAUMUSTER))
           .andExpect(jsonPath("$.bwfpsCode").value(BWFPS_CODE))
           .andExpect(jsonPath("$.bwfpsCodeDescription").value(BWFPS_CODE_DESCRIPTION))
           .andExpect(jsonPath("$.active").value(String.valueOf(ACTIVE)));
  }

  @Test
  void deleteByIdTest() throws Exception {
    var idSetRequest = mockData.getExportIdSetRequest();
    doNothing().when(optionalCodeService)
               .deleteByIds(idSetRequest.getIds());

    mockMvc.perform(delete(API_OPTIONAL_CODE_V_1)
               .content(gson.toJson(idSetRequest))
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk());
  }

  @Test
  void createTest() throws Exception {
    var captor = ArgumentCaptor.forClass(OptionalCodeDto.class);

    when(optionalCodeService.create(captor.capture()))
        .thenReturn(mock());

    mockMvc.perform(post(API_OPTIONAL_CODE_V_1)
               .content(gsonMock())
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE)
               .characterEncoding(UTF8))
           .andExpect(status().isCreated())
           .andExpect(jsonPath("$.id").value(ID))
           .andExpect(jsonPath("$.mbOptionalCode").value(MB_OPTIONAL_CODE))
           .andExpect(jsonPath("$.baumuster").value(BAUMUSTER))
           .andExpect(jsonPath("$.bwfpsCode").value(BWFPS_CODE))
           .andExpect(jsonPath("$.bwfpsCodeDescription").value(BWFPS_CODE_DESCRIPTION))
           .andExpect(jsonPath("$.active").value(String.valueOf(ACTIVE)));

    assertEquals(ID, captor.getValue()
                           .getId());
    assertEquals(MB_OPTIONAL_CODE, captor.getValue()
                                         .getMbOptionalCode());
    assertEquals(BAUMUSTER, captor.getValue()
                                  .getBaumuster());
    assertEquals(BWFPS_CODE, captor.getValue()
                                   .getBwfpsCode());
    assertEquals(BWFPS_CODE_DESCRIPTION, captor.getValue()
                                               .getBwfpsCodeDescription());
    assertEquals(ACTIVE, captor.getValue()
                               .getActive());
  }

  @Test
  void createOrUpdateTest() throws Exception {
    var response = List.of(mock());
    when(optionalCodeService.createOrUpdate(any()))
        .thenReturn(response);

    mockMvc.perform(post(API_OPTIONAL_CODE_V_1 + "/create-or-update")
               .content(gson.toJson(List.of(mock())))
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE)
               .characterEncoding(UTF8))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$").isArray())
           .andExpect(jsonPath("$.length()").value(response.size()))
           .andExpect(jsonPath("$.[0].id").value(ID))
           .andExpect(jsonPath("$.[0].mbOptionalCode").value(MB_OPTIONAL_CODE))
           .andExpect(jsonPath("$.[0].baumuster").value(BAUMUSTER))
           .andExpect(jsonPath("$.[0].bwfpsCode").value(BWFPS_CODE))
           .andExpect(jsonPath("$.[0].bwfpsCodeDescription").value(BWFPS_CODE_DESCRIPTION))
           .andExpect(jsonPath("$.[0].active").value(String.valueOf(ACTIVE)));
  }

  @Test
  void updateTest() throws Exception {
    var captor = ArgumentCaptor.forClass(OptionalCodeDto.class);
    when(optionalCodeService.update(eq(ID), captor.capture()))
        .thenReturn(mock());

    mockMvc.perform(put(API_OPTIONAL_CODE_V_1 + "/"+ID)
               .param("id", String.valueOf(ID))
               .content(gsonMock())
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE)
               .characterEncoding(UTF8))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.id").value(ID))
           .andExpect(jsonPath("$.mbOptionalCode").value(MB_OPTIONAL_CODE))
           .andExpect(jsonPath("$.baumuster").value(BAUMUSTER))
           .andExpect(jsonPath("$.bwfpsCode").value(BWFPS_CODE))
           .andExpect(jsonPath("$.bwfpsCodeDescription").value(BWFPS_CODE_DESCRIPTION))
           .andExpect(jsonPath("$.active").value(String.valueOf(ACTIVE)));

    assertEquals(ID, captor.getValue()
                           .getId());
    assertEquals(MB_OPTIONAL_CODE, captor.getValue()
                                         .getMbOptionalCode());
    assertEquals(BAUMUSTER, captor.getValue()
                                  .getBaumuster());
    assertEquals(BWFPS_CODE, captor.getValue()
                                   .getBwfpsCode());
    assertEquals(BWFPS_CODE_DESCRIPTION, captor.getValue()
                                               .getBwfpsCodeDescription());
    assertEquals(ACTIVE, captor.getValue()
                               .getActive());
  }

  @Test
  void update_NotFoundTest() throws Exception {
    when(optionalCodeService.update(eq(NOT_EXISTING_ID), any()))
        .thenThrow(EntityNotFoundException.class);

    mockMvc.perform(put(API_OPTIONAL_CODE_V_1 + NOT_EXISTING_ID)
               .content(gsonMock())
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isNotFound());
  }

  OptionalCodeDto mock() {
    return OptionalCodeDto.builder()
                          .id(ID)
                          .mbOptionalCode(MB_OPTIONAL_CODE)
                          .baumuster(BAUMUSTER)
                          .bwfpsCode(BWFPS_CODE)
                          .bwfpsCodeDescription(BWFPS_CODE_DESCRIPTION)
                          .active(ACTIVE)
                          .build();
  }

  String gsonMock() {
    return gson.toJson(mock());
  }
}
