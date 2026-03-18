package com.mercedesbenz.om.internal.controller;

import static com.mercedesbenz.om.common.util.OmConstants.UTF8;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.google.gson.Gson;
import com.mercedesbenz.om.common.config.GsonConfig;
import com.mercedesbenz.om.common.dto.page.PageDto;
import com.mercedesbenz.om.common.dto.page.PageableRequest;
import com.mercedesbenz.om.common.security.helper.AuthorityHelper;
import com.mercedesbenz.om.common.service.ModelService;
import com.mercedesbenz.om.internal.common.AbstractControllerTest;
import com.mercedesbenz.om.internal.config.MockData;
import com.mercedesbenz.om.internal.config.MockedDataSource;
import com.mercedesbenz.om.internal.contoller.ModelController;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;

@SpringBootTest
@ContextConfiguration(classes = {MockedDataSource.class, GsonConfig.class})
class ModelControllerTest extends AbstractControllerTest {

  public static final String API_MODEL_V_1 = "/api/model/v1";
    private static final String LANGUAGE = "EN";
    private static final LocalDate CONFIG_DATE = LocalDate.now();
    private static final long BRAND_ID = 1L;
  private static final String COLUMN_NAME = "test-Nst";

    @Mock
    private ModelService modelService;
    @Mock
    private AuthorityHelper authorityHelper;
  @Autowired
  private final MockData mockData = new MockData();
  @Autowired
  private final Gson gson = new Gson();

    @Override
    public Object getController() {
        return new ModelController(modelService, authorityHelper);
    }

    @Test
    void searchTest() throws Exception {
      var modelsList = List.of(mockData.getModel());
        var response = new PageImpl<>(modelsList);

        when(modelService.loadModels(anyLong(), anyString(), any(), any()))
                .thenReturn(modelsList);
        var pageableRequest = new PageableRequest();
        var pageDto = new PageDto();
        pageDto.setPageNumber(0);
        pageDto.setPageSize(10);
        pageableRequest.setPageable(pageDto);
        mockMvc.perform(post(API_MODEL_V_1)
                        .param("brandId", String.valueOf(BRAND_ID))
                        .param("language", LANGUAGE)
                        .param("configurationDate", CONFIG_DATE.toString())
                        .content(gson.toJson(pageableRequest))
                        .characterEncoding(UTF8)
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(response.getTotalElements()));
    }

  @Test
  void filterOptionsTest() throws Exception {
    var modelsList = List.of("test-Filtered1", "test-Filtered2");

    when(modelService.getFilterOptions(anyLong(), anyString(), any(), any()))
        .thenReturn(modelsList);
    mockMvc.perform(get(API_MODEL_V_1 + "/"+"filter-options")
               .param("brandId", String.valueOf(BRAND_ID))
               .param("language", LANGUAGE)
               .param("configurationDate", CONFIG_DATE.toString())
               .param("columnName", COLUMN_NAME)
               .characterEncoding(UTF8)
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.length()").value(modelsList.size()));
    }

}

