package com.mercedesbenz.om.internal.controller;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;

import com.google.gson.Gson;
import com.mercedesbenz.om.common.config.GsonConfig;
import com.mercedesbenz.om.common.dto.MatchingCriteriaDto;
import com.mercedesbenz.om.common.dto.OrderMatchingDto;
import com.mercedesbenz.om.common.dto.ordertransmission.MatchingCriteria;
import com.mercedesbenz.om.common.dto.ordertransmission.OrderMatching;
import com.mercedesbenz.om.common.service.BrandOrderInfoService;
import com.mercedesbenz.om.internal.common.AbstractControllerTest;
import com.mercedesbenz.om.internal.config.MockData;
import com.mercedesbenz.om.internal.config.MockedDataSource;
import com.mercedesbenz.om.internal.contoller.OrderMatchingController;

@SpringBootTest
@ContextConfiguration(classes = {MockedDataSource.class, GsonConfig.class})
class OrderMatchingControllerTest extends AbstractControllerTest {


	public static final String API_ORDER_MATCHING_V1 = "/api/order-matching/v1";
	public static final String API_MATCHING_CRITERIA_V1 = "/api/order-matching/v1/matching-criteria";
	private static final long BRAND_ID = 2L;
	private static final String ACCURACY = "Month";
	private static final String BAUMUSTER = "91004013";
	private static final String CODE = "ABC";
	@Mock
	private BrandOrderInfoService service;
	
	@Autowired
	private final Gson gson = new Gson();

    @Override
    public Object getController() {
        return new OrderMatchingController(service);
    }
    
    @Test
    void testGetOrderMatchingSettings_first() throws Exception {
      mockMvc.perform(get(API_ORDER_MATCHING_V1)
    		  			.param("brandId", String.valueOf(BRAND_ID))
    		  			.contentType(MediaType.APPLICATION_JSON)
    	                 .accept(MediaType.APPLICATION_JSON_VALUE))
                        .andExpect(status().isNoContent());
      verify(service, times(1)).getOrderMatchingSettings(BRAND_ID);
    }
    
    @Test
    void testGetOrderMatchingSettings_second() throws Exception {
      OrderMatching mock = gerOrderMatching();      
      when(service.getOrderMatchingSettings(BRAND_ID))
      .thenReturn(mock);
      mockMvc.perform(get(API_ORDER_MATCHING_V1)
    		  			.param("brandId", String.valueOf(BRAND_ID))
    		  			.contentType(MediaType.APPLICATION_JSON)
    	                 .accept(MediaType.APPLICATION_JSON_VALUE))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.automatedOrderMatching").value(true))
                        .andExpect(jsonPath("$.deliveryDateAccuracy").value(ACCURACY))
                        .andExpect(jsonPath("$.orderShift").value(false))
                        .andExpect(jsonPath("$.matchingCriteria[0].baumuster").value(BAUMUSTER))
                        .andExpect(jsonPath("$.matchingCriteria[0].code").value(CODE));
      verify(service, times(1)).getOrderMatchingSettings(BRAND_ID);
    }
    
    @Test
    void saveOrUpdateOrderMatchingTest() throws Exception {
      OrderMatchingDto mock = gerOrderMatchingDto();  
      mockMvc.perform(put(API_ORDER_MATCHING_V1)
    		  	 .content(gson.toJson(mock))
                 .contentType(MediaType.APPLICATION_JSON)
                 .accept(MediaType.APPLICATION_JSON_VALUE))                 
                 .andExpect(status().isCreated());
      verify(service, times(1)).saveOrUpdateOrderMatching(mock);
            
    }
    
    @Test
    void addMatchingCriteriaTest() throws Exception {
    	MatchingCriteriaDto mock = gerMatchingDto();  
      mockMvc.perform(post(API_MATCHING_CRITERIA_V1)
    		  	 .content(gson.toJson(mock))
                 .contentType(MediaType.APPLICATION_JSON)
                 .accept(MediaType.APPLICATION_JSON_VALUE))                 
                 .andExpect(status().isCreated());
      verify(service, times(1)).addMatchingCriteria(mock);
            
    }
    
    @Test
    void editMatchingCriteriaTest() throws Exception {
      MatchingCriteriaDto mock = gerMatchingDto();
      mockMvc.perform(put(API_MATCHING_CRITERIA_V1)
    		  	 .content(gson.toJson(mock))
                 .contentType(MediaType.APPLICATION_JSON)
                 .accept(MediaType.APPLICATION_JSON_VALUE))                 
                 .andExpect(status().isOk());
      verify(service, times(1)).editMatchingCriteria(mock);
            
    }
    
    @Test
    void deleteMatchingCriteriaTest() throws Exception {
      MatchingCriteriaDto mock = gerMatchingDto(); 
      mockMvc.perform(delete(API_MATCHING_CRITERIA_V1)
    		  	 .content(gson.toJson(mock))
                 .contentType(MediaType.APPLICATION_JSON)
                 .accept(MediaType.APPLICATION_JSON_VALUE))                 
                 .andExpect(status().isNoContent());
      verify(service, times(1)).deleteMatchingCriteria(mock);
            
    }
       
    public OrderMatching gerOrderMatching() {
        return OrderMatching.builder()
                         .automatedOrderMatching(true)
                         .deliveryDateAccuracy(ACCURACY)
                         .orderShift(false)
                         .deliveryDateAdjust("10")
                         .matchingCriteria(List.of(getMatchingCriteria()))
                         .build();
      }
    
    public OrderMatchingDto gerOrderMatchingDto() {
		var ordermatching = gerOrderMatching();
		return OrderMatchingDto.builder()
				.brandId(BRAND_ID)
				.orderMatching(ordermatching)
				.build();
      }
    
    public MatchingCriteria getMatchingCriteria() {
		return MatchingCriteria.builder()
				.baumuster(BAUMUSTER)
				.code(CODE)
				.build();
      }
    
    public MatchingCriteriaDto gerMatchingDto() {
		return MatchingCriteriaDto.builder()
				.brandId(BRAND_ID)
				.matchingCriteria(List.of(getMatchingCriteria()))
				.previousMatchingCriteria(List.of(getMatchingCriteria()))
				.build();
      }
}