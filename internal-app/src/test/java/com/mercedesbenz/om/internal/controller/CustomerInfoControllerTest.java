package com.mercedesbenz.om.internal.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.mercedesbenz.om.common.config.GsonConfig;
import com.mercedesbenz.om.common.entity.CustomerInfo;
import com.mercedesbenz.om.common.security.helper.AuthorityHelper;
import com.mercedesbenz.om.common.service.CustomerInfoService;
import com.mercedesbenz.om.common.util.OmConstants;
import com.mercedesbenz.om.internal.common.AbstractControllerTest;
import com.mercedesbenz.om.internal.config.MockedDataSource;
import com.mercedesbenz.om.internal.contoller.CustomerInfoController;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;

@SpringBootTest
@ContextConfiguration(classes = {MockedDataSource.class, GsonConfig.class})
class CustomerInfoControllerTest extends AbstractControllerTest {

  public static final String API_CUSTOMER_V_1 = "/api/customer-info/v1";
  private static final long BRAND_ID = 3;
  private static final long ID = 123;
  private static final String DEALER = "Dealer";
  private static final String VEHICLE_USAGE = "12";
  private static final String BILLING_ACCOUNT = "AC1231";
  private static final String FINAL_DESTINATION = "DEST";
  private static ObjectMapper objectMapper;

  @Mock
  private CustomerInfoService customerInfoService;
  @Mock
  private AuthorityHelper authorityHelper;

  @Override
  public Object getController() {
    return new CustomerInfoController(customerInfoService, authorityHelper);
  }

  @BeforeAll
  static void setUp() {
    objectMapper = new ObjectMapper();
    objectMapper.registerModule(new JavaTimeModule());
  }

  @Test
  void findContactInfoByBrandId() throws Exception {
    CustomerInfo mock = mock();
    when(customerInfoService.getCustomerInfoByBrandId(BRAND_ID))
        .thenReturn(mock);
    mockMvc.perform(get(API_CUSTOMER_V_1)
               .param("brandId", String.valueOf(BRAND_ID))
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.id").value(ID))
           .andExpect(jsonPath("$.dealer").value(DEALER))
           .andExpect(jsonPath("$.vehicleUsage").value(VEHICLE_USAGE))
           .andExpect(jsonPath("$.billingAccount").value(BILLING_ACCOUNT))
           .andExpect(jsonPath("$.finalDestination").value(FINAL_DESTINATION));
  }

  @Test
  void createTest() throws Exception {
    CustomerInfo mock = mock();
    when(customerInfoService.createCustomerInfo(mock)).thenReturn(mock);

    mockMvc.perform(post(API_CUSTOMER_V_1)
                    .param("brandId", String.valueOf(BRAND_ID))
               .content(objectMapper.writeValueAsString(mock))
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE)
               .characterEncoding(OmConstants.UTF8))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.id").value(ID))
           .andExpect(jsonPath("$.dealer").value(DEALER))
           .andExpect(jsonPath("$.vehicleUsage").value(VEHICLE_USAGE))
           .andExpect(jsonPath("$.billingAccount").value(BILLING_ACCOUNT))
           .andExpect(jsonPath("$.finalDestination").value(FINAL_DESTINATION));
  }

  @Test
  void updateTest() throws Exception {
    CustomerInfo mock = mock();
    when(customerInfoService.updateCustomerInfo(mock)).thenReturn(mock);

    mockMvc.perform(put(API_CUSTOMER_V_1)
                    .param("brandId", String.valueOf(BRAND_ID))
               .content(objectMapper.writeValueAsString(mock))
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE)
               .characterEncoding(OmConstants.UTF8))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.id").value(ID))
           .andExpect(jsonPath("$.dealer").value(DEALER))
           .andExpect(jsonPath("$.vehicleUsage").value(VEHICLE_USAGE))
           .andExpect(jsonPath("$.billingAccount").value(BILLING_ACCOUNT))
           .andExpect(jsonPath("$.finalDestination").value(FINAL_DESTINATION));
  }

  private CustomerInfo mock() {
    return CustomerInfo.builder()
                       .id(ID)
                       .dealer(DEALER)
                       .vehicleUsage(VEHICLE_USAGE)
                       .billingAccount(BILLING_ACCOUNT)
                       .finalDestination(FINAL_DESTINATION)
                       .build();
  }
}
