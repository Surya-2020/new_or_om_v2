package com.mercedesbenz.om.common.service.impl;


import static com.mercedesbenz.om.common.util.OmConstants.BAUMUSTER_VALIDATION_ERROR_MSG;
import static com.mercedesbenz.om.common.util.OmConstants.BAUMUSTER_VALIDATION_CONFLICT_ERROR_MSG;
import static com.mercedesbenz.om.common.util.OmConstants.CODE_VALIDATION_ERROR_MSG;
import static com.mercedesbenz.om.common.util.OmConstants.SPLIT;
import static com.mercedesbenz.om.common.util.OmConstants.SLASH_SPLIT;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import com.mercedesbenz.om.common.dto.MatchingCriteriaDto;
import com.mercedesbenz.om.common.dto.OrderMatchingDto;
import com.mercedesbenz.om.common.dto.ordertransmission.CommercialInfo;
import com.mercedesbenz.om.common.dto.ordertransmission.CountryInfo;
import com.mercedesbenz.om.common.dto.ordertransmission.CustomerInfo;
import com.mercedesbenz.om.common.dto.ordertransmission.FinalDispatchInfo;
import com.mercedesbenz.om.common.dto.ordertransmission.MatchingCriteria;
import com.mercedesbenz.om.common.dto.ordertransmission.OrderIndicationDeliveryDate;
import com.mercedesbenz.om.common.dto.ordertransmission.OrderInfoMetadata;
import com.mercedesbenz.om.common.dto.ordertransmission.OrderMatching;
import com.mercedesbenz.om.common.entity.BrandAdditionalOrderInfo;
import com.mercedesbenz.om.common.exception.DuplicateValueException;
import com.mercedesbenz.om.common.repository.BrandOrderInfoRepository;
import com.mercedesbenz.om.common.service.BrandOrderInfoService;
import com.mercedesbenz.om.common.service.SteeringCodeService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public record BrandOrderInfoServiceImpl(BrandOrderInfoRepository repository,
		SteeringCodeService steeringService) implements BrandOrderInfoService {

  private static final String language_DE = "DE";

  @Override
  public BrandAdditionalOrderInfo getOrderTransmissionSettings(Long brandId) {
    return repository.findByBrand_Id(brandId);
  }

  @Override
  public Long updateOrderTransmissionSettings(BrandAdditionalOrderInfo orderSettings, Long brandId) {
    BrandAdditionalOrderInfo transmissionSettings = getOrderTransmissionSettings(brandId);
    transmissionSettings.setOrderTransmission(orderSettings.getOrderTransmission());
    return repository.save(transmissionSettings).getId();
  }

  @Override
  public OrderInfoMetadata getOrderTransmissionMetadata(String languageCode) {
    List<CountryInfo> countryInfos = repository.findAllCountryInfoByLanguageCode(language_DE)
            .stream().map(orderCountryInfo -> {
      CountryInfo countryInfo = new CountryInfo();
      BeanUtils.copyProperties(orderCountryInfo, countryInfo);
      return countryInfo;
    }).toList();

    List<CustomerInfo> customerInfos = repository.findAllCustomerInfoByLanguageCode(languageCode)
            .stream().map(orderCustomerInfo -> {
      CustomerInfo customerInfo = new CustomerInfo();
      BeanUtils.copyProperties(orderCustomerInfo, customerInfo);
      return customerInfo;
    }).toList();

    List<CommercialInfo> commercialInfos = repository.findAllCommercialInfoByLanguageCode(language_DE)
            .stream().map(orderCommercialInfo -> {
      CommercialInfo commercialInfo = new CommercialInfo();
      BeanUtils.copyProperties(orderCommercialInfo, commercialInfo);
      return commercialInfo;
    }).toList();

    List<FinalDispatchInfo> dispatchInfos = repository.findAllFinalDispatchInfoByLanguageCode(languageCode)
            .stream().map(finalDispatchInfo -> {
      FinalDispatchInfo dispatchInfo = new FinalDispatchInfo();
      BeanUtils.copyProperties(finalDispatchInfo, dispatchInfo);
      return dispatchInfo;
    }).toList();

    List<OrderIndicationDeliveryDate> deliveryDates = repository.findAllOrderIndicationInfoByLanguageCode(language_DE)
            .stream().map(orderIndicationDeliveryDate -> {
      OrderIndicationDeliveryDate indicationDeliveryDate = new OrderIndicationDeliveryDate();
      BeanUtils.copyProperties(orderIndicationDeliveryDate, indicationDeliveryDate);
      return indicationDeliveryDate;
    }).toList();

    return OrderInfoMetadata.builder()
            .countryOptions(countryInfos)
            .bbUseOptions(customerInfos)
            .stockCodeOptions(commercialInfos)
            .registrationCertControlOptions(dispatchInfos)
            .indicationOfDeliveryDateOptions(deliveryDates).build();
  }

	@Override
	public OrderMatching getOrderMatchingSettings(Long brandId) {
		return repository.findByBrand_Id(brandId).getOrderMatching();
	}

	@Override
	public void saveOrUpdateOrderMatching(OrderMatchingDto orderMatchingDto) {
		log.info("Entering update OrderMatchingSetting");
		var codeList = orderMatchingDto.getOrderMatching().getMatchingCriteria().stream()
				.filter(criteria -> criteria.getCode()!= null && !criteria.getCode().isEmpty())
				.flatMap(matching -> Stream.of(matching.getCode().split(SPLIT)))
				.toList();
		var paintList = orderMatchingDto.getOrderMatching().getMatchingCriteria().stream()
				.filter(criteria -> criteria.getPaint()!= null && !criteria.getPaint().isEmpty())
				.flatMap(matching -> Stream.of(matching.getPaint().split(SLASH_SPLIT)))
				.toList();
		List<String> combinedPaintCode =Stream
				.concat(codeList.stream(), paintList.stream())
				.collect(Collectors.toCollection(ArrayList::new));
		validateCodes(combinedPaintCode);
		var brandAdditionalInfo = repository.findByBrand_Id(orderMatchingDto.getBrandId());
		var orderMatchingData = brandAdditionalInfo.getOrderMatching();
		if (orderMatchingData == null) {
			orderMatchingData = new OrderMatching();
			orderMatchingData.setAutomatedOrderMatching(false);
			orderMatchingData.setMatchingCriteria(new ArrayList<>());
		   }
		var orderMatching = OrderMatching.builder().automatedOrderMatching(orderMatchingDto.getOrderMatching().getAutomatedOrderMatching())
												   .deliveryDateAccuracy(orderMatchingDto.getOrderMatching().getDeliveryDateAccuracy())
												   .deliveryDateAdjust(orderMatchingDto.getOrderMatching().getDeliveryDateAdjust())
												   .matchingCriteria(orderMatchingDto.getOrderMatching().getMatchingCriteria())
												   .orderShift(orderMatchingDto.getOrderMatching().getOrderShift())
												   .build();
		brandAdditionalInfo.setOrderMatching(orderMatching);
		repository.save(brandAdditionalInfo);
		
	}

	@Override
	public void addMatchingCriteria(MatchingCriteriaDto matchingCriteria) {
		log.info("Entering Adding new matching criteria in OrderMatchingSetting");
		var codeList = matchingCriteria.getMatchingCriteria().stream()
				.filter(criteria -> criteria.getCode()!= null && !criteria.getCode().isEmpty())
				.flatMap(matching -> Stream.of(matching.getCode().split(SPLIT)))
				.toList();
		var paintList = matchingCriteria.getMatchingCriteria().stream()
				.filter(criteria -> criteria.getPaint()!= null && !criteria.getPaint().isEmpty())
				.flatMap(matching ->Stream.of(matching.getPaint().split(SLASH_SPLIT)))
				.toList();
		List<String> combinedPaintCode = Stream
				.concat(codeList.stream(), paintList.stream())
				.collect(Collectors.toCollection(ArrayList::new));
		findDuplicateCode(combinedPaintCode);
		validateCodes(combinedPaintCode);
		var brandAdditionalInfo = repository.findByBrand_Id(matchingCriteria.getBrandId());
		var orderMatchingData = brandAdditionalInfo.getOrderMatching();
		if (orderMatchingData == null) {
			orderMatchingData = new OrderMatching();
			orderMatchingData.setMatchingCriteria(new ArrayList<>());
			brandAdditionalInfo.setOrderMatching(orderMatchingData);
		   }
		var existingmatchingCriteria = orderMatchingData.getMatchingCriteria();
		validateBaumuster(existingmatchingCriteria, matchingCriteria.getMatchingCriteria());
		existingmatchingCriteria.addAll(matchingCriteria.getMatchingCriteria());
		brandAdditionalInfo.getOrderMatching().setMatchingCriteria(existingmatchingCriteria);	
		repository.save(brandAdditionalInfo);
	}


	@Override
	public void editMatchingCriteria(MatchingCriteriaDto updatedCriteria) {
		log.info("Entering edit matching criteria in OrderMatchingSetting");
		var codeList = updatedCriteria.getMatchingCriteria().stream()
				.filter(criteria -> criteria.getCode()!= null && !criteria.getCode().isEmpty())
				.flatMap(matching -> Stream.of(matching.getCode().split(SPLIT)))
				.toList();
		var paintList = updatedCriteria.getMatchingCriteria().stream()
				.filter(criteria -> criteria.getPaint()!= null && !criteria.getPaint().isEmpty())
				.flatMap(matching -> Stream.of(matching.getPaint().split(SLASH_SPLIT)))
				.toList();
		List<String> combinedPaintCode = Stream
				.concat(codeList.stream(), paintList.stream())
				.collect(Collectors.toCollection(ArrayList::new));
		findDuplicateCode(combinedPaintCode);
		validateCodes(combinedPaintCode);
		var orderMatchingdata = repository.findByBrand_Id(updatedCriteria.getBrandId());
		var matchingCriteria = orderMatchingdata.getOrderMatching();
		MatchingCriteria previousMatchingCreteria = updatedCriteria.getPreviousMatchingCriteria().get(0);
	    MatchingCriteria newMatchingCreteria = updatedCriteria.getMatchingCriteria().get(0);
	    if(newMatchingCreteria.getBaumuster().equals(previousMatchingCreteria.getBaumuster())) {
		for (MatchingCriteria matchingCreteria : updatedCriteria.getMatchingCriteria()) {
			matchingCriteria.getMatchingCriteria().stream()
	                   .filter(criteria -> criteria.getBaumuster().equals(matchingCreteria.getBaumuster()))
	                   .findFirst()
	                   .ifPresentOrElse(
	                           existingCriteria ->
							{
								existingCriteria.setCode(matchingCreteria.getCode());
								existingCriteria.setPaint(matchingCreteria.getPaint());
							},
	                           () -> {
	                               throw new IllegalArgumentException("Baumuster not found: " + matchingCreteria.getBaumuster());
	                           });
	       }
	    } else {
	    	validateBaumuster(matchingCriteria.getMatchingCriteria(), updatedCriteria.getMatchingCriteria());
	    	matchingCriteria.getMatchingCriteria()
	                   .forEach(c -> {
	                       if (c.getBaumuster().equals(previousMatchingCreteria.getBaumuster())) {
	                           c.setBaumuster(newMatchingCreteria.getBaumuster());
	                           c.setCode(newMatchingCreteria.getCode());
							   c.setPaint(newMatchingCreteria.getPaint());
	                       }
	                   });
	       }
		orderMatchingdata.getOrderMatching().setMatchingCriteria(matchingCriteria.getMatchingCriteria());	
		repository.save(orderMatchingdata);
	}
	
	@Override
	public void deleteMatchingCriteria(MatchingCriteriaDto deleteCriteria) {
		log.info("Entering delete matching criteria in OrderMatchingSetting");
		var orderMatchingdata = repository.findByBrand_Id(deleteCriteria.getBrandId());
		var matchingCriteria = orderMatchingdata.getOrderMatching().getMatchingCriteria();
		deleteCriteria.getMatchingCriteria().forEach(criteriaToDelete ->
			matchingCriteria.removeIf(existingCriteria ->
					existingCriteria.getBaumuster().equals(criteriaToDelete.getBaumuster())
		       )
		   );	
		orderMatchingdata.getOrderMatching().setMatchingCriteria(matchingCriteria);	
		repository.save(orderMatchingdata);
	}
	
	private void findDuplicateCode(List<String> codeList) {
		log.debug("Entering duplication check for matchingCriteria codes  :: {}", codeList);
		Set<String> uniqueCodeSet = new HashSet<>();
		var duplicateCodeList = codeList.stream()
										.filter(e -> !uniqueCodeSet.add(e))
										.collect(Collectors.toSet());
		if (!duplicateCodeList.isEmpty()) {
			throw new DuplicateValueException("Duplicate values found "+duplicateCodeList+". Please provide unique values.");
		}

	}

	private void validateCodes(List<String> codes) {
		log.info("Entering validattion of matchingCriteria codes for OrderMatchingSetting :: {}", codes);
		var steerinCodeMatch = steeringService.findMatchingCodes(codes);
		if (!steerinCodeMatch.isEmpty()) {
			throw new IllegalArgumentException(CODE_VALIDATION_ERROR_MSG + steerinCodeMatch);
		}
	}
	
	private void validateBaumuster(List<MatchingCriteria> existingmatchingCriteria,
			List<MatchingCriteria> newMatchingCriteria) {
		log.info("Entering validattion of matchingCriteria baumuster for OrderMatchingSetting");
		List<String> existingBaumusters = existingmatchingCriteria.stream()
																  .map(MatchingCriteria::getBaumuster)
																  .toList();
		List<String> duplicateBaumusters = newMatchingCriteria.stream()
															.map(MatchingCriteria::getBaumuster)
															.filter(existingBaumusters::contains)
															.toList();
		if (!duplicateBaumusters.isEmpty()) {
			throw new DuplicateValueException(BAUMUSTER_VALIDATION_ERROR_MSG);
		}
		
		List<String> prefixConflicts = newMatchingCriteria.stream().map(MatchingCriteria::getBaumuster)
				.filter(newBaumuster -> !duplicateBaumusters.contains(newBaumuster))
				.filter(newBaumuster -> existingBaumusters.stream()
						.anyMatch(existingBaumuster -> (newBaumuster.length() == 8 && existingBaumuster.length() == 4
								&& newBaumuster.startsWith(existingBaumuster))
								|| (newBaumuster.length() == 4 && existingBaumuster.length() == 8
										&& existingBaumuster.startsWith(newBaumuster))))
				.toList();
		
		if (!prefixConflicts.isEmpty()) {
			throw new DuplicateValueException(BAUMUSTER_VALIDATION_CONFLICT_ERROR_MSG);
		}
	}

}
