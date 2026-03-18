package com.mercedesbenz.om.internal.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.google.gson.Gson;
import com.mercedesbenz.om.common.config.GsonConfig;
import com.mercedesbenz.om.common.service.AbhScopeService;
import com.mercedesbenz.om.common.util.OmConstants;
import com.mercedesbenz.om.internal.common.AbstractControllerTest;
import com.mercedesbenz.om.internal.config.MockData;
import com.mercedesbenz.om.internal.config.MockedDataSource;
import com.mercedesbenz.om.internal.contoller.AbhController;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;

@SpringBootTest
@ContextConfiguration(classes = {MockedDataSource.class, GsonConfig.class})
class AbhControllerTest extends AbstractControllerTest {


    public static final String API_ABH_V_1 = "/api/abh/v1/";
    @Mock
    private AbhScopeService abhScopeService;
    @Autowired
    private final MockData mockData = new MockData();
  @Autowired
  private final Gson gson = new Gson();

    @Override
    public Object getController() {
        return new AbhController(abhScopeService);
    }

    @Test
    void saveAbhDetailsTest() throws Exception {
      var mock = mockData.getAbhDetailsRequest();

      mockMvc.perform(post(API_ABH_V_1 + "abh-details")
                 .content(gson.toJson(mock))
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON_VALUE)
                        .characterEncoding(OmConstants.UTF8))
                .andExpect(status().isCreated());
    }
}