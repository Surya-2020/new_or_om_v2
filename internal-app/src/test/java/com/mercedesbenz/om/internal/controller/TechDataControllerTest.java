package com.mercedesbenz.om.internal.controller;

import static com.mercedesbenz.om.common.util.OmConstants.UTF8;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.google.gson.Gson;
import com.mercedesbenz.om.common.config.GsonConfig;
import com.mercedesbenz.om.common.dto.PortfolioModelDto;
import com.mercedesbenz.om.common.dto.TechDataDetailsDto;
import com.mercedesbenz.om.common.entity.TechData;
import com.mercedesbenz.om.common.service.TechDataService;
import com.mercedesbenz.om.internal.common.AbstractControllerTest;
import com.mercedesbenz.om.internal.config.MockedDataSource;
import com.mercedesbenz.om.internal.contoller.TechDataController;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;

@SpringBootTest
@ContextConfiguration(classes = {MockedDataSource.class, GsonConfig.class})
class TechDataControllerTest extends AbstractControllerTest {

    public static final String API_TECH_DATA_V_1 = "/api/tech-data/v1/";
    private static final long ID = 1111_1111L;
    private static final String MCODECS = "MCODECS";
    private static final String MODLINE = "MODLINE";
    @Mock
    private TechDataService techDataService;
    @Autowired
    private final Gson gson = new Gson();
    @Override
    public Object getController() {
        return new TechDataController(techDataService);
    }

    @Test
    void getTechDetailsTest() throws Exception {
      var response = mock();
        when(techDataService.getTechDataDetailsById(anyLong(), anyString()))
                .thenReturn(response);
        mockMvc.perform(get(API_TECH_DATA_V_1+ID)
                        .param("query", "")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ID))
                .andExpect(jsonPath("$.techDataList.length()").value(39))
                .andExpect(jsonPath("$.techDataList.[0].value").value(MCODECS))
                .andExpect(jsonPath("$.techDataList.[1].value").value(MODLINE));
    }

    @Test
    void editTest() throws Exception {
      var response = mock();
        when(techDataService.edit(ID, response))
                .thenReturn(response);
        mockMvc.perform(put(API_TECH_DATA_V_1 + ID)
                        .content(gsonMock())
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON_VALUE)
                        .characterEncoding(UTF8))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ID))
                .andExpect(jsonPath("$.techDataList.length()").value(39))
                .andExpect(jsonPath("$.techDataList.[0].value").value(MCODECS))
                .andExpect(jsonPath("$.techDataList.[1].value").value(MODLINE));
    }

    @Test
    void getPortfolioModelsTest() throws Exception {
      var portfolioModelDtos = List.of(
                PortfolioModelDto.builder().id(1L).name("Portfolio Model Test").build()
        );
        when(techDataService.getPortfolioModels(ID))
                .thenReturn(portfolioModelDtos);

        mockMvc.perform(get(API_TECH_DATA_V_1 + "models")
                        .param("brandId", String.valueOf(ID))
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.[0].id").value(1L))
                .andExpect(jsonPath("$.[0].name").value("Portfolio Model Test"));
    }

    TechDataDetailsDto mock() {
        return TechDataDetailsDto.fromTechData(
                TechData.builder().id(ID).mcodecs(MCODECS).modline(MODLINE).build()
        );
    }

    String gsonMock() {
        return gson.toJson(mock());
    }
}
