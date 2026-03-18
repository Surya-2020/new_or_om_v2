package com.mercedesbenz.om.internal.controller;

import static com.mercedesbenz.om.common.util.OmConstants.ACTIVE;
import static com.mercedesbenz.om.common.util.OmConstants.UTF8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.google.gson.Gson;
import com.mercedesbenz.om.common.config.GsonConfig;
import com.mercedesbenz.om.common.dto.ZwangsVerbindungDto;
import com.mercedesbenz.om.common.exception.EntityNotFoundException;
import com.mercedesbenz.om.common.service.ZwangsVerbindungService;
import com.mercedesbenz.om.internal.common.AbstractControllerTest;
import com.mercedesbenz.om.internal.config.MockData;
import com.mercedesbenz.om.internal.config.MockedDataSource;
import com.mercedesbenz.om.internal.contoller.ZwangsVerbindungController;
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
class ZwangsVerbindungControllerTest extends AbstractControllerTest {

  public static final String API_ABH_DETAILS_V_1 = "/api/abh-details/v1";
  private static final long ID = 1111_1111L;
  private static final long NOT_EXISTING_ID = -999999L;
  private static final String MB_CODE = "B06R";
  private static final String BAUMUSTER = "6111666";
  private static final String BW_CODE = "FZG-BASIS";
  private static final String BW_DESCRIPTION = "FZG-BASIS";
  @Autowired
  private final Gson gson = new Gson();
  @Autowired
  private final MockData mockData = new MockData();
  @Mock
  private ZwangsVerbindungService zwangsVerbindungService;

  @Override
  public Object getController() {
    return new ZwangsVerbindungController(zwangsVerbindungService);
  }

  @Test
  void allTest() throws Exception {
    var response = List.of(mock());
    when(zwangsVerbindungService.all(anyLong(), anyString()))
        .thenReturn(response);
    mockMvc.perform(get(API_ABH_DETAILS_V_1)
               .param("brandId", String.valueOf(ID))
               .param("query", "")
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$").isArray())
           .andExpect(jsonPath("$.length()").value(response.size()))
           .andExpect(jsonPath("$.[0].id").value(ID))
           .andExpect(jsonPath("$.[0].mbCode").value(MB_CODE))
           .andExpect(jsonPath("$.[0].baumuster").value(BAUMUSTER))
           .andExpect(jsonPath("$.[0].bwCode").value(BW_CODE))
           .andExpect(jsonPath("$.[0].bwDescription").value(BW_DESCRIPTION))
           .andExpect(jsonPath("$.[0].active").value(String.valueOf(ACTIVE)));
  }

  @Test
  void findByIdTest() throws Exception {
    when(zwangsVerbindungService.findById(ID))
        .thenReturn(mock());
    mockMvc.perform(get(API_ABH_DETAILS_V_1 + "/"+ID)
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.id").value(ID))
           .andExpect(jsonPath("$.mbCode").value(MB_CODE))
           .andExpect(jsonPath("$.baumuster").value(BAUMUSTER))
           .andExpect(jsonPath("$.bwCode").value(BW_CODE))
           .andExpect(jsonPath("$.bwDescription").value(BW_DESCRIPTION))
           .andExpect(jsonPath("$.active").value(String.valueOf(ACTIVE)));
  }

  @Test
  void deleteByIdTest() throws Exception {
    var idSetRequest = mockData.getExportIdSetRequest();
    doNothing().when(zwangsVerbindungService)
               .deleteByIds(idSetRequest.getIds());

    mockMvc.perform(delete(API_ABH_DETAILS_V_1)
               .content(gson.toJson(idSetRequest))
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk());
  }

  @Test
  void createTest() throws Exception {
    var captor = ArgumentCaptor.forClass(ZwangsVerbindungDto.class);

    when(zwangsVerbindungService.create(captor.capture()))
        .thenReturn(mock());

    mockMvc.perform(post(API_ABH_DETAILS_V_1)
               .content(gsonMock())
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE)
               .characterEncoding(UTF8))
           .andExpect(status().isCreated())
           .andExpect(jsonPath("$.id").value(ID))
           .andExpect(jsonPath("$.mbCode").value(MB_CODE))
           .andExpect(jsonPath("$.baumuster").value(BAUMUSTER))
           .andExpect(jsonPath("$.bwCode").value(BW_CODE))
           .andExpect(jsonPath("$.bwDescription").value(BW_DESCRIPTION))
           .andExpect(jsonPath("$.active").value(String.valueOf(ACTIVE)));

    assertEquals(ID, captor.getValue()
                           .getId());
    assertEquals(MB_CODE, captor.getValue()
                                .getMbCode());
    assertEquals(BAUMUSTER, captor.getValue()
                                  .getBaumuster());
    assertEquals(BW_CODE, captor.getValue()
                                .getBwCode());
    assertEquals(BW_DESCRIPTION, captor.getValue()
                                       .getBwDescription());
    assertEquals(ACTIVE, captor.getValue()
                               .getActive());
  }

  @Test
  void createOrUpdateTest() throws Exception {
    var response = List.of(mock());
    when(zwangsVerbindungService.create(anyList()))
        .thenReturn(response);

    mockMvc.perform(post(API_ABH_DETAILS_V_1 + "/create-or-update")
               .content(gson.toJson(List.of(mock())))
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE)
               .characterEncoding(UTF8))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$").isArray())
           .andExpect(jsonPath("$.length()").value(response.size()))
           .andExpect(jsonPath("$.[0].id").value(ID))
           .andExpect(jsonPath("$.[0].mbCode").value(MB_CODE))
           .andExpect(jsonPath("$.[0].baumuster").value(BAUMUSTER))
           .andExpect(jsonPath("$.[0].bwCode").value(BW_CODE))
           .andExpect(jsonPath("$.[0].bwDescription").value(BW_DESCRIPTION))
           .andExpect(jsonPath("$.[0].active").value(String.valueOf(ACTIVE)));
  }

  @Test
  void updateTest() throws Exception {
    var captor = ArgumentCaptor.forClass(ZwangsVerbindungDto.class);
    when(zwangsVerbindungService.update(eq(ID), captor.capture()))
        .thenReturn(mock());

    mockMvc.perform(patch(API_ABH_DETAILS_V_1 + "/"+ID)
               .content(gsonMock())
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE)
               .characterEncoding(UTF8))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.id").value(ID))
           .andExpect(jsonPath("$.mbCode").value(MB_CODE))
           .andExpect(jsonPath("$.baumuster").value(BAUMUSTER))
           .andExpect(jsonPath("$.bwCode").value(BW_CODE))
           .andExpect(jsonPath("$.bwDescription").value(BW_DESCRIPTION))
           .andExpect(jsonPath("$.active").value(String.valueOf(ACTIVE)));

    assertEquals(ID, captor.getValue()
                           .getId());
    assertEquals(MB_CODE, captor.getValue()
                                .getMbCode());
    assertEquals(BAUMUSTER, captor.getValue()
                                  .getBaumuster());
    assertEquals(BW_CODE, captor.getValue()
                                .getBwCode());
    assertEquals(BW_DESCRIPTION, captor.getValue()
                                       .getBwDescription());
    assertEquals(ACTIVE, captor.getValue()
                               .getActive());
  }

  @Test
  void update_NotFoundTest() throws Exception {
    when(zwangsVerbindungService.update(eq(NOT_EXISTING_ID), any()))
        .thenThrow(EntityNotFoundException.class);

    mockMvc.perform(patch(API_ABH_DETAILS_V_1 + "/"+NOT_EXISTING_ID)
               .content(gsonMock())
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isNotFound());
  }

  @Test
  void toggleTest() throws Exception {
    var response = List.of(mock());
    @SuppressWarnings("unchecked")
    ArgumentCaptor<List<ZwangsVerbindungDto>> captor = ArgumentCaptor.forClass(List.class);

    when(zwangsVerbindungService.toggle(captor.capture())).thenReturn(response);

    mockMvc.perform(patch(API_ABH_DETAILS_V_1 + "/toggle")
               .content(gson.toJson(response))
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.[0].id").value(response.get(0)
                                                         .getId()))
           .andExpect(jsonPath("$.[0].baumuster").value(response.get(0)
                                                                .getBaumuster()));

    assertEquals(response.get(0)
                         .getId(), captor.getValue()
                                         .get(0)
                                         .getId());
    assertEquals(response.get(0)
                         .getMbCode(), captor.getValue()
                                             .get(0)
                                             .getMbCode());
    assertEquals(response.get(0)
                         .getBaumuster(), captor.getValue()
                                                .get(0)
                                                .getBaumuster());
  }

  ZwangsVerbindungDto mock() {
    return ZwangsVerbindungDto.builder()
                              .id(ID)
                              .mbCode(MB_CODE)
                              .baumuster(BAUMUSTER)
                              .bwCode(BW_CODE)
                              .bwDescription(BW_DESCRIPTION)
                              .active(ACTIVE)
                              .build();
  }

  String gsonMock() {
    return gson.toJson(mock());
  }
}
