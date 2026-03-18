package com.mercedesbenz.om.external.controller;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.mercedesbenz.om.common.security.helper.AuthorityHelper;
import com.mercedesbenz.om.common.service.FrameContractService;
import com.mercedesbenz.om.external.common.AbstractControllerTest;
import com.mercedesbenz.om.external.config.MockData;
import com.mercedesbenz.om.external.config.MockedDataSource;
import com.mercedesbenz.om.external.contoller.FrameContractController;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ContextConfiguration;

@SpringBootTest
@ContextConfiguration(classes = MockedDataSource.class)
class FrameContractControllerTest extends AbstractControllerTest {

  @Mock
  private FrameContractService frameContractService;

  @Mock
  private AuthorityHelper authorityHelper;

  @Autowired
  private MockData mockData;

  private static final String URL = "/api/frame-contract/v1";
  private static final int YEAR = 2020;
  private static final long ID = 1L;
  private static final int INCORRECT_YEAR = 1800;


  @Override
  public Object getController() {
    return new FrameContractController(frameContractService, authorityHelper);
  }

  @Test
  void testSuccessGetCall() throws Exception {
    var frameContractList = mockData.getFrameContract();
    var frameContractDtoList = mockData.getFrameContractDto();
    when(frameContractService.findAllByYearAndBrandId(anyInt(), anyLong())).thenReturn(
        frameContractList);
    mockMvc.perform(get(URL).param("brandId", String.valueOf(ID))
                            .param("year", String.valueOf(YEAR)))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$[0].id").value(frameContractDtoList.get(0)
                                                                    .getId()))
           .andExpect(jsonPath("$[0].frameContractName").value(frameContractDtoList.get(0)
                                                                                   .getFrameContractName()))
           .andExpect(jsonPath("$[0].validFrom").value(frameContractDtoList.get(0)
                                                                           .getValidFrom()))
           .andExpect(jsonPath("$[0].validTo").value(frameContractDtoList.get(0)
                                                                         .getValidTo()))
           .andExpectAll(jsonPath("$[0].brand.name").value(frameContractDtoList.get(0)
                                                                               .getBrand()
                                                                               .getName()))
           .andExpect(jsonPath("$[0].brand.organization.organizationLevel")
               .value(frameContractList.get(0)
                                       .getBrand()
                                       .getOrganization().getOrganizationLevel()
                                       .name()));

  }

  @Test
  void testFailureGetCall() throws Exception {
    var frameContractList = mockData.getFrameContract();
    when(frameContractService.findAllByYearAndBrandId(anyInt(), anyLong())).thenReturn(
        frameContractList);
    mockMvc.perform(get(URL).param("brandId", String.valueOf(ID))
                            .param("year", String.valueOf(INCORRECT_YEAR)))
           .andExpect(status().isBadRequest());

  }


}
