package com.mercedesbenz.om.internal.controller;

import static com.mercedesbenz.om.common.util.OmConstants.UTF8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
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
import com.mercedesbenz.om.common.dto.response.AssignResponse;
import com.mercedesbenz.om.common.entity.IbisNumberMapping;
import com.mercedesbenz.om.common.exception.EntityNotFoundException;
import com.mercedesbenz.om.common.security.helper.AuthorityHelper;
import com.mercedesbenz.om.common.service.IbisNumberMappingService;
import com.mercedesbenz.om.internal.common.AbstractControllerTest;
import com.mercedesbenz.om.internal.config.MockData;
import com.mercedesbenz.om.internal.config.MockedDataSource;
import com.mercedesbenz.om.internal.contoller.IbisNumberMappingController;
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
class IbisNumberMappingControllerTest extends AbstractControllerTest {

    @Mock
    private IbisNumberMappingService ibisNumberMappingService;
    @Mock
    private AuthorityHelper authorityHelper;
  public static final String API_IBIS_NUMBER_V_1 = "/api/ibis-number-mapping/v1";
  private static final long BRAND_ID = 1L;
  private static final long ID = 1L;
  private static final long NOT_EXISTING_ID = 2L;
  @Autowired
  private final MockData mockData = new MockData();
  @Autowired
  private final Gson gson = new Gson();

    @Override
    public Object getController() {
        return new IbisNumberMappingController(ibisNumberMappingService, authorityHelper);
    }

  @Test
  void allTest() throws Exception {
    var mock = mockData.getIbisNumberMapping();
    var response = List.of(mock);
    when(ibisNumberMappingService.all(BRAND_ID))
        .thenReturn(response);
    mockMvc.perform(get(API_IBIS_NUMBER_V_1)
               .param("brandId", String.valueOf(BRAND_ID))
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.length()").value(response.size()))
           .andExpect(jsonPath("$.[0].id").value(mock.getId()))
           .andExpect(jsonPath("$.[0].ibisNumber").value(mock.getIbisNumber()))
           .andExpect(jsonPath("$.[0].active").value(mock.getActive()))
           .andExpect(jsonPath("$.[0].maximumVehicleLimit").value(mock.getMaximumVehicleLimit()))
           .andExpect(jsonPath("$.[0].vehiclesLeft").value(mock.getVehiclesLeft()))
           .andExpect(jsonPath("$.[0].validFrom").value(mock.getValidFrom()
                                                            .toString()))
           .andExpect(jsonPath("$.[0].portfolioModelName").value(mock.getPortfolioModelName()));
  }

  @Test
  void findByIdTest() throws Exception {
    var mock = mockData.getIbisNumberMapping();
    when(ibisNumberMappingService.findById(ID))
        .thenReturn(mock);
    mockMvc.perform(get(API_IBIS_NUMBER_V_1 + "/"+ID)
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.id").value(mock.getId()))
           .andExpect(jsonPath("$.ibisNumber").value(mock.getIbisNumber()))
           .andExpect(jsonPath("$.active").value(mock.getActive()))
           .andExpect(jsonPath("$.maximumVehicleLimit").value(mock.getMaximumVehicleLimit()))
           .andExpect(jsonPath("$.vehiclesLeft").value(mock.getVehiclesLeft()))
           .andExpect(jsonPath("$.validFrom").value(mock.getValidFrom()
                                                        .toString()))
           .andExpect(jsonPath("$.portfolioModelName").value(mock.getPortfolioModelName()));
  }

  @Test
  void createTest() throws Exception {
    var mock = mockData.getIbisNumberMapping();
    ArgumentCaptor<IbisNumberMapping> captor = ArgumentCaptor.forClass(IbisNumberMapping.class);
    when(ibisNumberMappingService.create(captor.capture()))
        .thenReturn(mock);

    mockMvc.perform(post(API_IBIS_NUMBER_V_1)
               .content(gson.toJson(mock))
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE)
               .characterEncoding(UTF8))
           .andExpect(status().isCreated())
           .andExpect(jsonPath("$.id").value(mock.getId()))
           .andExpect(jsonPath("$.ibisNumber").value(mock.getIbisNumber()))
           .andExpect(jsonPath("$.portfolioModelName").value(mock.getPortfolioModelName()))
           .andExpect(jsonPath("$.active").value(mock.getActive()))
           .andExpect(jsonPath("$.maximumVehicleLimit").value(mock.getMaximumVehicleLimit()))
           .andExpect(jsonPath("$.vehiclesLeft").value(mock.getVehiclesLeft()))
           .andExpect(jsonPath("$.validFrom").value(mock.getValidFrom()
                                                        .toString()))
           .andExpect(jsonPath("$.validTo").value(mock.getValidTo()
                                                      .toString()));

    assertEquals(mock.getId(), captor.getValue()
                                     .getId());
    assertEquals(mock.getIbisNumber(), captor.getValue()
                                             .getIbisNumber());
    assertEquals(mock.getPortfolioModelName(), captor.getValue()
                                                     .getPortfolioModelName());
    assertEquals(mock.getActive(), captor.getValue()
                                         .getActive());
  }

  @Test
  void updateTest() throws Exception {
    var mock = mockData.getIbisNumberMapping();
    var captor = ArgumentCaptor.forClass(IbisNumberMapping.class);
    when(ibisNumberMappingService.update(eq(ID), captor.capture()))
        .thenReturn(mock);

    mockMvc.perform(put(API_IBIS_NUMBER_V_1 + "/"+ID)
               .content(gson.toJson(mock))
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE)
               .characterEncoding(UTF8))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.id").value(mock.getId()))
           .andExpect(jsonPath("$.ibisNumber").value(mock.getIbisNumber()))
           .andExpect(jsonPath("$.portfolioModelName").value(mock.getPortfolioModelName()))
           .andExpect(jsonPath("$.active").value(mock.getActive()))
           .andExpect(jsonPath("$.maximumVehicleLimit").value(mock.getMaximumVehicleLimit()))
           .andExpect(jsonPath("$.vehiclesLeft").value(mock.getVehiclesLeft()))
           .andExpect(jsonPath("$.validFrom").value(mock.getValidFrom()
                                                        .toString()))
           .andExpect(jsonPath("$.validTo").value(mock.getValidTo()
                                                      .toString()));

    assertEquals(mock.getId(), captor.getValue()
                                     .getId());
    assertEquals(mock.getIbisNumber(), captor.getValue()
                                             .getIbisNumber());
    assertEquals(mock.getPortfolioModelName(), captor.getValue()
                                                     .getPortfolioModelName());
    assertEquals(mock.getActive(), captor.getValue()
                                         .getActive());
  }

  @Test
  void updateTest_NotFound() throws Exception {
    var mock = mockData.getIbisNumberMapping();
    when(ibisNumberMappingService.update(NOT_EXISTING_ID, mock))
        .thenThrow(EntityNotFoundException.class);

    mockMvc.perform(put(API_IBIS_NUMBER_V_1 + "/"+NOT_EXISTING_ID)
               .content(gson.toJson(mock))
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isNotFound());
  }

  @Test
  void deleteTest() throws Exception {
    var idSetRequest = mockData.getExportIdSetRequest();
    doNothing().when(ibisNumberMappingService)
               .deleteByIds(idSetRequest.getIds());

    mockMvc.perform(delete(API_IBIS_NUMBER_V_1)
               .content(gson.toJson(idSetRequest))
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk());

    verify(ibisNumberMappingService, times(1)).deleteByIds(idSetRequest.getIds());
  }

    @Test
    void testAssign() throws Exception {
        doReturn(new AssignResponse("")).when(ibisNumberMappingService).assign();
      mockMvc.perform(put(API_IBIS_NUMBER_V_1 + "/assign")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

}


