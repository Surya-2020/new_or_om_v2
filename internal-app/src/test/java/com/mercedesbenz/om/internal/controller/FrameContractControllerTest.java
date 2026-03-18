package com.mercedesbenz.om.internal.controller;

import static com.mercedesbenz.om.common.util.OmConstants.ACTIVE;
import static com.mercedesbenz.om.common.util.OmConstants.UTF8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.google.gson.Gson;
import com.mercedesbenz.om.common.config.GsonConfig;
import com.mercedesbenz.om.common.entity.FrameContract;
import com.mercedesbenz.om.common.exception.EntityNotFoundException;
import com.mercedesbenz.om.common.security.helper.AuthorityHelper;
import com.mercedesbenz.om.common.service.FrameContractService;
import com.mercedesbenz.om.internal.common.AbstractControllerTest;
import com.mercedesbenz.om.internal.config.MockData;
import com.mercedesbenz.om.internal.config.MockedDataSource;
import com.mercedesbenz.om.internal.contoller.FrameContractController;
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
class FrameContractControllerTest extends AbstractControllerTest {

  public static final String API_FRAME_CONTRACT_V_1 = "/api/frame-contract/v1";
  private static final long BRAND_ID = 1L;
  private static final long ID = 1L;
  private static final long NOT_EXISTING_ID = 2L;
  private static final int YEAR = 2000;
  @Autowired
  private final MockData mockData = new MockData();
  @Autowired
  private final Gson gson = new Gson();
  @Mock
  private FrameContractService frameContractService;
  @Mock
  private AuthorityHelper authorityHelper;

  @Override
  public Object getController() {
    return new FrameContractController(frameContractService, authorityHelper);
  }

  @Test
  void searchTest() throws Exception {
    var mock = mockData.getFrameContract();
    var response = List.of(mock);
    when(frameContractService.search(BRAND_ID, "abc", ACTIVE))
        .thenReturn(response);
    mockMvc.perform(get(API_FRAME_CONTRACT_V_1 + "/search")
               .param("brandId", String.valueOf(BRAND_ID))
               .param("query", "abc")
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.length()").value(response.size()))
           .andExpect(jsonPath("$.[0].id").value(mock.getId()))
           .andExpect(jsonPath("$.[0].frameContractName").value(mock.getFrameContractName()))
           .andExpect(jsonPath("$.[0].validFrom").value(mock.getValidFrom()
                                                            .toString()))
           .andExpect(jsonPath("$.[0].validTo").value(mock.getValidTo()
                                                          .toString()));
  }

  @Test
  void findAllByBrandIdTest() throws Exception {
    var mock = mockData.getFrameContract();
    var response = List.of(mock);
    when(frameContractService.findAllByYearAndBrandId(YEAR, BRAND_ID))
        .thenReturn(response);
    mockMvc.perform(get(API_FRAME_CONTRACT_V_1)
               .param("brandId", String.valueOf(BRAND_ID))
               .param("year", String.valueOf(YEAR))
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.length()").value(response.size()))
           .andExpect(jsonPath("$.[0].id").value(mock.getId()))
           .andExpect(jsonPath("$.[0].frameContractName").value(mock.getFrameContractName()));
  }

  @Test
  void findByIdTest() throws Exception {
    var mock = mockData.getFrameContract();
    when(frameContractService.findById(ID))
        .thenReturn(mock);
    mockMvc.perform(get(API_FRAME_CONTRACT_V_1 + "/"+ID)
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.id").value(mock.getId()))
           .andExpect(jsonPath("$.frameContractName").value(mock.getFrameContractName()));
  }

  @Test
  void createTest() throws Exception {
    var mock = mockData.getFrameContract();
    var captor = ArgumentCaptor.forClass(FrameContract.class);
    when(frameContractService.create(captor.capture()))
        .thenReturn(mock);
    when(frameContractService.create(mock))
        .thenReturn(mock);

    mockMvc.perform(post(API_FRAME_CONTRACT_V_1)
               .content(gson.toJson(mock))
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE)
               .characterEncoding(UTF8))
           .andExpect(status().isCreated())
           .andExpect(jsonPath("$.id").value(mock.getId()))
           .andExpect(jsonPath("$.frameContractName").value(mock.getFrameContractName()));

    assertEquals(mock.getId(), captor.getValue()
                                     .getId());
    assertEquals(mock.getFrameContractName(), captor.getValue()
                                                    .getFrameContractName());
    assertEquals(mock.getValidFrom(), captor.getValue()
                                            .getValidFrom());
    assertEquals(mock.getValidTo(), captor.getValue()
                                          .getValidTo());
    assertEquals(mock.isActive(), captor.getValue()
                                        .isActive());
  }

  @Test
  void createOrUpdateTest() throws Exception {
    var mock = mockData.getFrameContract();
    var frameContractCreateRequest = mockData.getFrameContractCreateRequest();
    when(frameContractService.createOrUpdate(frameContractCreateRequest))
        .thenReturn(mock.getId());

    mockMvc.perform(post(API_FRAME_CONTRACT_V_1 + "/create-or-update")
               .content(gson.toJson(frameContractCreateRequest))
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE)
               .characterEncoding(UTF8))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$").value(mock.getId()));
  }

  @Test
  void updateTest() throws Exception {
    var mock = mockData.getFrameContract();
    ArgumentCaptor<FrameContract> captor = ArgumentCaptor.forClass(FrameContract.class);
    when(frameContractService.update(eq(ID), captor.capture()))
        .thenReturn(mock);

    mockMvc.perform(put(API_FRAME_CONTRACT_V_1 + "/"+ID)
               .content(gson.toJson(mock))
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE)
               .characterEncoding(UTF8))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.id").value(mock.getId()))
           .andExpect(jsonPath("$.frameContractName").value(mock.getFrameContractName()));

    assertEquals(mock.getId(), captor.getValue()
                                     .getId());
    assertEquals(mock.getFrameContractName(), captor.getValue()
                                                    .getFrameContractName());
    assertEquals(mock.getValidFrom(), captor.getValue()
                                            .getValidFrom());
    assertEquals(mock.getValidTo(), captor.getValue()
                                          .getValidTo());
    assertEquals(mock.isActive(), captor.getValue()
                                        .isActive());

  }

  @Test
  void updateTest_NotFound() throws Exception {
    var mock = mockData.getFrameContract();
    when(frameContractService.update(NOT_EXISTING_ID, mock))
        .thenThrow(EntityNotFoundException.class);

    mockMvc.perform(put(API_FRAME_CONTRACT_V_1 + "/"+NOT_EXISTING_ID)
               .content(gson.toJson(mock))
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isNotFound());
  }

  @Test
  void deleteTest() throws Exception {
    var brandId = 2;
    var idSetRequest = mockData.getExportIdSetRequest();
    doNothing().when(frameContractService)
               .deleteOrUndoByIds(idSetRequest.getIds(), ACTIVE);

    mockMvc.perform(delete(API_FRAME_CONTRACT_V_1)
               .param("active", String.valueOf(ACTIVE))
               .param("brandId", String.valueOf(brandId))
               .content(gson.toJson(idSetRequest))
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk());

    verify(frameContractService, times(1)).deleteOrUndoByIds(idSetRequest.getIds(), ACTIVE);
  }
}
