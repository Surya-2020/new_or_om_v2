package com.mercedesbenz.om.common.service;

import com.mercedesbenz.om.common.dto.MatchingCriteriaDto;
import com.mercedesbenz.om.common.dto.OrderMatchingDto;
import com.mercedesbenz.om.common.dto.ordertransmission.OrderInfoMetadata;
import com.mercedesbenz.om.common.dto.ordertransmission.OrderMatching;
import com.mercedesbenz.om.common.entity.BrandAdditionalOrderInfo;

public interface BrandOrderInfoService {

  BrandAdditionalOrderInfo getOrderTransmissionSettings(Long brandId);

  Long updateOrderTransmissionSettings(BrandAdditionalOrderInfo orderSettings, Long brandId);

  OrderInfoMetadata getOrderTransmissionMetadata(String languageCode);
 
  OrderMatching getOrderMatchingSettings(Long brandId);
  void saveOrUpdateOrderMatching(OrderMatchingDto orderMatchingDto);
  void addMatchingCriteria(MatchingCriteriaDto newCriteria);
  void editMatchingCriteria(MatchingCriteriaDto updatedCriteria);
  void deleteMatchingCriteria(MatchingCriteriaDto deleteCriteria);
  
} 
