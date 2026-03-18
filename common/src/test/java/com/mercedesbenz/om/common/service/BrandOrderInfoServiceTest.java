package com.mercedesbenz.om.common.service;


import static com.mercedesbenz.om.common.util.OmConstants.BAUMUSTER_VALIDATION_ERROR_MSG;
import static com.mercedesbenz.om.common.util.OmConstants.CODE_VALIDATION_ERROR_MSG;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.mercedesbenz.om.common.dto.MatchingCriteriaDto;
import com.mercedesbenz.om.common.dto.OrderMatchingDto;
import com.mercedesbenz.om.common.dto.ordertransmission.CommercialInfo;
import com.mercedesbenz.om.common.dto.ordertransmission.CountryInfo;
import com.mercedesbenz.om.common.dto.ordertransmission.CustomerInfo;
import com.mercedesbenz.om.common.dto.ordertransmission.FinalDispatchInfo;
import com.mercedesbenz.om.common.dto.ordertransmission.MatchingCriteria;
import com.mercedesbenz.om.common.dto.ordertransmission.OrderIndicationDeliveryDate;
import com.mercedesbenz.om.common.dto.ordertransmission.OrderMatching;
import com.mercedesbenz.om.common.dto.ordertransmission.OrderTransmission;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.BrandAdditionalOrderInfo;
import com.mercedesbenz.om.common.entity.OrderCommercialInfo;
import com.mercedesbenz.om.common.entity.OrderCountryInfo;
import com.mercedesbenz.om.common.entity.OrderCustomerInfo;
import com.mercedesbenz.om.common.entity.OrderFinalDispatchInfo;
import com.mercedesbenz.om.common.entity.OrderIndicationOfDeliveryDate;
import com.mercedesbenz.om.common.exception.DuplicateValueException;
import com.mercedesbenz.om.common.repository.BrandOrderInfoRepository;
import com.mercedesbenz.om.common.service.impl.BrandOrderInfoServiceImpl;

@ExtendWith(MockitoExtension.class)
class BrandOrderInfoServiceTest {
	
	private static final String BAUMUSTER = "91004013";
	private static final String BAUMUSTER_1 = "91004014";
	private static final String CODE = "ABC, DEF";
	private static final String PAINT = "123/456";
	private static final long BRAND_ID = 9L;

  @Mock
  private BrandOrderInfoRepository brandOrderInfoRepository;

  @InjectMocks
  private BrandOrderInfoServiceImpl brandOrderInfoService;
  @Mock
  private SteeringCodeService steeringCodeService;

  @BeforeEach
  void setup() {
       brandOrderInfoService = new BrandOrderInfoServiceImpl(brandOrderInfoRepository, steeringCodeService);
  }

  

  @Test
  void should_getBrandOrderTransmission() {
    var mock = mock();
    when(brandOrderInfoRepository.findByBrand_Id((BRAND_ID))).thenReturn(mock);
    var result = brandOrderInfoService.getOrderTransmissionSettings(9L);
    assertEquals(mock.getId(), result.getId());
    assertEquals(mock.getOrderTransmission()
                     .getCompanyName(), result.getOrderTransmission()
                                              .getCompanyName());
  }

  @Test
  void whenUpdateOne_thenReturnUpdated() {
    when(brandOrderInfoRepository.findByBrand_Id(BRAND_ID)).thenReturn(mock());
    var newData = mock();
    newData.getOrderTransmission()
           .setCompanyName("new company name");
    when(brandOrderInfoRepository.save(any())).thenReturn(newData);

    var updatePk = brandOrderInfoService.updateOrderTransmissionSettings(newData, BRAND_ID);
    assertEquals(1L, updatePk);
  }

  @Test
  void should_getOrderInfoMetadata() {
    var mock = mock();
    when(brandOrderInfoRepository.findAllCountryInfoByLanguageCode("DE")).thenReturn(
        mockOrderCountryInfo());
    when(brandOrderInfoRepository.findAllCommercialInfoByLanguageCode("DE")).thenReturn(
        mockOrderCommercialInfo());
    when(brandOrderInfoRepository.findAllOrderIndicationInfoByLanguageCode("DE")).thenReturn(
        mockOrderIndicationOfDeliveryDate());
    when(brandOrderInfoRepository.findAllCustomerInfoByLanguageCode("DE")).thenReturn(
        mockOrderCustomerInfo());
    when(brandOrderInfoRepository.findAllFinalDispatchInfoByLanguageCode("DE")).thenReturn(
        mockOrderFinalDispatchInfo());
    var result = brandOrderInfoService.getOrderTransmissionMetadata("DE");
    assertEquals("bbUse", result.getBbUseOptions()
                                .get(0)
                                .getBbUse());
    assertEquals("A", result.getCountryOptions()
                            .get(0)
                            .getCode());
    assertEquals("E", result.getIndicationOfDeliveryDateOptions()
                            .get(0)
                            .getCode());
    assertEquals("C", result.getStockCodeOptions()
                            .get(0)
                            .getStockCode());
    assertEquals("D", result.getRegistrationCertControlOptions()
                            .get(0)
                            .getCode());
  }

  private BrandAdditionalOrderInfo mock() {
    return BrandAdditionalOrderInfo.builder()
                                   .id(1L)
                                   .brand(Brand.builder()
                                               .id(BRAND_ID)
                                               .build())
                                   .orderTransmission(OrderTransmission.builder()
                                                                       .companyName("company")
                                                                       .build())
                                   .orderMatching(getOrderMatching())
                                   .build();
  }

  private List<CountryInfo> mockCountryInfo() {
    return List.of(CountryInfo.builder()
                              .code("A")
                              .name("ARUBA")
                              .build());
  }

  private List<CustomerInfo> mockCustomerInfo() {
    return List.of(CustomerInfo.builder()
                               .bbUse("bbUse")
                               .name("B")
                               .build());
  }

  private List<CommercialInfo> mockCommercialInfo() {
    return List.of(CommercialInfo.builder()
                                 .name("comm")
                                 .stockCode("C")
                                 .build());
  }

  private List<FinalDispatchInfo> mockFinalDispatchInfo() {
    return List.of(FinalDispatchInfo.builder()
                                    .code("D")
                                    .name("dispatchInfo")
                                    .build());
  }

  private List<OrderIndicationDeliveryDate> mockOrderIndicationDeliveryDate() {
    return List.of(OrderIndicationDeliveryDate.builder()
                                              .code("E")
                                              .name("deliveryDateIndication")
                                              .build());
  }


  private List<OrderCountryInfo> mockOrderCountryInfo() {
    return List.of(OrderCountryInfo.builder()
                                   .code("A")
                                   .name("ARUBA")
                                   .build());
  }

  private List<OrderCustomerInfo> mockOrderCustomerInfo() {
    return List.of(OrderCustomerInfo.builder()
                                    .bbUse("bbUse")
                                    .name("B")
                                    .build());
  }

  private List<OrderCommercialInfo> mockOrderCommercialInfo() {
    return List.of(OrderCommercialInfo.builder()
                                      .name("comm")
                                      .stockCode("C")
                                      .build());
  }

  private List<OrderFinalDispatchInfo> mockOrderFinalDispatchInfo() {
    return List.of(OrderFinalDispatchInfo.builder()
                                         .code("D")
                                         .name("dispatchInfo")
                                         .build());
  }

  private List<OrderIndicationOfDeliveryDate> mockOrderIndicationOfDeliveryDate() {
    return List.of(OrderIndicationOfDeliveryDate.builder()
                                                .code("E")
                                                .name("deliveryDateIndication")
                                                .build());
  }
  
	@Test
	void should_getOrderMatchingSettings() {
		var mock = mock();
		when(brandOrderInfoRepository.findByBrand_Id(BRAND_ID)).thenReturn(mock);
		var result = brandOrderInfoService.getOrderMatchingSettings(9L);
		assertEquals(mock.getOrderMatching().getAutomatedOrderMatching(), result.getAutomatedOrderMatching());
		assertEquals(mock.getOrderMatching().getDeliveryDateAccuracy(), result.getDeliveryDateAccuracy());
		assertEquals(mock.getOrderMatching().getMatchingCriteria(), result.getMatchingCriteria());
	}

	@Test
	void test_saveOrUpdateOrderMatching() {
		var mock = gerOrderMatchingDto();
		var mock1 = mock();
		when(steeringCodeService.findMatchingCodes(anyList())).thenReturn(List.of());
		when(brandOrderInfoRepository.findByBrand_Id(BRAND_ID)).thenReturn(mock1);
		brandOrderInfoService.saveOrUpdateOrderMatching(mock);
		verify(steeringCodeService, times(1)).findMatchingCodes(anyList());
		verify(brandOrderInfoRepository, times(1)).findByBrand_Id(BRAND_ID);
		verify(brandOrderInfoRepository, times(1)).save(mock1);
		assertNotNull(mock1.getOrderMatching());
		assertEquals(BRAND_ID, mock.getBrandId());
	}
	
	@Test
	void test_saveOrUpdateOrderMatching_WithNullOrderMathing_AndPaint() {
		var mock = gerOrderMatchingDtoWithoutPaint();
		var mock1 = mockFirst();
		when(steeringCodeService.findMatchingCodes(anyList())).thenReturn(List.of());
		when(brandOrderInfoRepository.findByBrand_Id(BRAND_ID)).thenReturn(mock1);
		brandOrderInfoService.saveOrUpdateOrderMatching(mock);
		verify(steeringCodeService, times(1)).findMatchingCodes(anyList());
		verify(brandOrderInfoRepository, times(1)).findByBrand_Id(BRAND_ID);
		verify(brandOrderInfoRepository, times(1)).save(mock1);
		assertEquals(BRAND_ID, mock.getBrandId());
	}
	
	@Test
	void test_saveOrUpdateOrderMatching_WithSteeringCode() {
		var mock = gerOrderMatchingDtoWithSteeringCode();
		when(steeringCodeService.findMatchingCodes(anyList())).thenReturn(List.of("132"));
		var result = assertThrows(IllegalArgumentException.class, () -> {
			brandOrderInfoService.saveOrUpdateOrderMatching(mock);
		});
		assertEquals(CODE_VALIDATION_ERROR_MSG + "[132]", result.getMessage());
	}
	
	
	@Test
	void test_addOrderMatching() {
		var mock = gerMatchingDto1();
		var brandOrderInfoMock = mock();
		when(steeringCodeService.findMatchingCodes(anyList())).thenReturn(List.of());
		when(brandOrderInfoRepository.findByBrand_Id(BRAND_ID)).thenReturn(brandOrderInfoMock);
		brandOrderInfoService.addMatchingCriteria(mock);
		verify(steeringCodeService, times(1)).findMatchingCodes(anyList());
		verify(brandOrderInfoRepository, times(1)).findByBrand_Id(BRAND_ID);
		verify(brandOrderInfoRepository, times(1)).save(brandOrderInfoMock);
		assertNotNull(brandOrderInfoMock.getOrderMatching());
		assertEquals(BRAND_ID, mock.getBrandId());
	}
	
	@Test
	void test_addOrderMatching_WithNullOrderMatching() {
		var mock = gerMatchingDto1();
		var brandOrderInfoMock = mockFirst();
		when(steeringCodeService.findMatchingCodes(anyList())).thenReturn(List.of());
		when(brandOrderInfoRepository.findByBrand_Id(BRAND_ID)).thenReturn(brandOrderInfoMock);
		brandOrderInfoService.addMatchingCriteria(mock);
		verify(steeringCodeService, times(1)).findMatchingCodes(anyList());
		verify(brandOrderInfoRepository, times(1)).findByBrand_Id(BRAND_ID);
		verify(brandOrderInfoRepository, times(1)).save(brandOrderInfoMock);
		assertNotNull(brandOrderInfoMock.getOrderMatching());
		assertEquals(BRAND_ID, mock.getBrandId());
	}
	
	@Test
	void test_addOrderMatching_WithDuplicateBaumuster() {
		var mock = gerMatchingDto();
		var brandOrderInfoMock = mock();
		when(brandOrderInfoRepository.findByBrand_Id(BRAND_ID)).thenReturn(brandOrderInfoMock);
		var result = assertThrows(DuplicateValueException.class, () -> {
			brandOrderInfoService.addMatchingCriteria(mock);
		});
		assertEquals(BAUMUSTER_VALIDATION_ERROR_MSG, result.getMessage());
	}
	
	@Test
	void test_addOrderMatching_WithDuplicateCodes() {
		var mock = gerMatchingDto_WithduplicateCode();
		var result = assertThrows(DuplicateValueException.class, () -> {
			brandOrderInfoService.addMatchingCriteria(mock);
		});
		assertEquals("Duplicate values found "+"[ABC]"+". Please provide unique values.", result.getMessage());
	}
	
	@Test
	void test_editOrderMatching() {
		var mock = gerMatchingDto();
		var brandOrderInfoMock = mock();
		when(steeringCodeService.findMatchingCodes(anyList())).thenReturn(List.of());
		when(brandOrderInfoRepository.findByBrand_Id(BRAND_ID)).thenReturn(brandOrderInfoMock);
		brandOrderInfoService.editMatchingCriteria(mock);
		verify(steeringCodeService, times(1)).findMatchingCodes(anyList());
		verify(brandOrderInfoRepository, times(1)).findByBrand_Id(BRAND_ID);
		verify(brandOrderInfoRepository, times(1)).save(brandOrderInfoMock);
		assertNotNull(brandOrderInfoMock.getOrderMatching());
		assertEquals(BRAND_ID, mock.getBrandId());
	}
	
	@Test
	void test_editOrderMatching_WithDifferentBaumuster() {
		var mock = gerMatchingDto1();
		var brandOrderInfoMock = mock();
		when(steeringCodeService.findMatchingCodes(anyList())).thenReturn(List.of());
		when(brandOrderInfoRepository.findByBrand_Id(BRAND_ID)).thenReturn(brandOrderInfoMock);
		brandOrderInfoService.editMatchingCriteria(mock);
		verify(steeringCodeService, times(1)).findMatchingCodes(anyList());
		verify(brandOrderInfoRepository, times(1)).findByBrand_Id(BRAND_ID);
		verify(brandOrderInfoRepository, times(1)).save(brandOrderInfoMock);
		assertNotNull(brandOrderInfoMock.getOrderMatching());
		assertEquals(BRAND_ID, mock.getBrandId());
	}
	
	
	
	@Test
	void test_deleteOrderMatching() {
		var mock = gerMatchingDto();
		var brandOrderInfoMock = mock();
		when(brandOrderInfoRepository.findByBrand_Id(BRAND_ID)).thenReturn(brandOrderInfoMock);
		brandOrderInfoService.deleteMatchingCriteria(mock);
		verify(brandOrderInfoRepository, times(1)).findByBrand_Id(BRAND_ID);
		verify(brandOrderInfoRepository, times(1)).save(brandOrderInfoMock);
		assertEquals(BRAND_ID, mock.getBrandId());
	}
  
  public OrderMatching getOrderMatching() {
      return OrderMatching.builder()
                       .automatedOrderMatching(true)
                       .deliveryDateAccuracy("Month")
                       .orderShift(false)
                       .deliveryDateAdjust("10")
                       .matchingCriteria(new ArrayList<>(List.of(getMatchingCriteria())))
                       .build();
    }
  
  public MatchingCriteria getMatchingCriteria() {
		return MatchingCriteria.builder()
				.baumuster(BAUMUSTER)
				.code(CODE)
				.paint(PAINT)
				.build();
    }
  
  public MatchingCriteria getMatchingCriteriaWithoutPaint() {
		return MatchingCriteria.builder()
				.baumuster(BAUMUSTER)
				.code(CODE)
				.build();
  }
  
  public MatchingCriteriaDto gerMatchingDto() {
		return MatchingCriteriaDto.builder()
				.brandId(BRAND_ID)
				.matchingCriteria(List.of(getMatchingCriteria()))
				.previousMatchingCriteria(new ArrayList<>(List.of(getMatchingCriteria())))
				.build();
    }
  
  public MatchingCriteriaDto gerMatchingDto1() {
		return MatchingCriteriaDto.builder()
				.brandId(BRAND_ID)
				.matchingCriteria(new ArrayList<>(List.of(MatchingCriteria.builder()
						.baumuster(BAUMUSTER_1)
						.code(CODE)
						.paint(PAINT)
						.build())))
				.previousMatchingCriteria(new ArrayList<>(List.of(MatchingCriteria.builder()
						.baumuster(BAUMUSTER)
						.code(CODE)
						.paint(PAINT)
						.build())))
				.build();
  }
  
  public MatchingCriteriaDto gerMatchingDto_WithduplicateCode() {
		return MatchingCriteriaDto.builder()
				.brandId(BRAND_ID)
				.matchingCriteria(new ArrayList<>(List.of(MatchingCriteria.builder()
						.baumuster(BAUMUSTER_1)
						.code("ABC,ABC")
						.paint(PAINT)
						.build())))
				.build();
}
  
  public OrderMatchingDto gerOrderMatchingDto() {
		return OrderMatchingDto.builder()
				.brandId(BRAND_ID)
				.orderMatching(getOrderMatching())
				.build();
  }
  
  public OrderMatchingDto gerOrderMatchingDtoWithoutPaint() {
		return OrderMatchingDto.builder()
				.brandId(BRAND_ID)
				.orderMatching(OrderMatching.builder()
	                       .automatedOrderMatching(true)
	                       .deliveryDateAccuracy("Month")
	                       .orderShift(false)
	                       .deliveryDateAdjust("10")
	                       .matchingCriteria(new ArrayList<>(List.of(getMatchingCriteriaWithoutPaint())))
	                       .build())
				.build();
}
  
  public OrderMatchingDto gerOrderMatchingDtoWithSteeringCode() {
		return OrderMatchingDto.builder()
				.brandId(BRAND_ID)
				.orderMatching(OrderMatching.builder()
	                       .automatedOrderMatching(true)
	                       .deliveryDateAccuracy("Month")
	                       .orderShift(false)
	                       .deliveryDateAdjust("10")
	                       .matchingCriteria(new ArrayList<>(List.of(MatchingCriteria.builder()
	       						.baumuster(BAUMUSTER_1)
	    						.code("132")
	    						.paint(PAINT)
	    						.build())))
	                       .build())
				.build();
}
  
  private BrandAdditionalOrderInfo mockFirst() {
	    return BrandAdditionalOrderInfo.builder()
	                                   .id(1L)
	                                   .brand(Brand.builder()
	                                               .id(BRAND_ID)
	                                               .build())
	                                   .orderTransmission(OrderTransmission.builder()
	                                                                       .companyName("company")
	                                                                       .build())
	                                   .build();
	  }
}
