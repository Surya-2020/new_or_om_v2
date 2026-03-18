package com.mercedesbenz.om.external.controller;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;

import com.mercedesbenz.om.common.service.CountryService;
import com.mercedesbenz.om.external.common.AbstractControllerTest;
import com.mercedesbenz.om.external.config.MockData;
import com.mercedesbenz.om.external.config.MockedDataSource;
import com.mercedesbenz.om.external.contoller.CountryController;

@SpringBootTest
@ContextConfiguration(classes = MockedDataSource.class)
class CountryControllerTest extends AbstractControllerTest {

    private static final String API_COUNTRY_V_1 = "/api/country/v1";

    @Mock
    private CountryService countryService;
    
    @Autowired
    private MockData mockData;

    @Override
    public Object getController() {
        return new CountryController(countryService);
    }

    @Test
    void testAll() throws Exception {
        var mock = mockData.getCountry();
        var response = List.of(mock);
        var page = new PageImpl<>(response);
        when(countryService.all(anyInt(), anyInt()))
                .thenReturn(page);
        mockMvc.perform(get(API_COUNTRY_V_1)
                        .param("page", "0")
                        .param("pageSize", "25")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(response.size()))
                .andExpect(jsonPath("$.content[0].id").value(mock.getId()))
                .andExpect(jsonPath("$.content[0].countryName").value(mock.getCountryName()))
                .andExpect(jsonPath("$.content[0].countryCode").value(mock.getCountryCode()));
    }
}
