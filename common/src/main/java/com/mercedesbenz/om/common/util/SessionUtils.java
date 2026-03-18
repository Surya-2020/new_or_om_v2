package com.mercedesbenz.om.common.util;

import com.mercedesbenz.om.common.dto.ExternalOrderId;
import com.mercedesbenz.om.common.dto.SessionOrderRequest;
import com.mercedesbenz.om.common.dto.bbc.HealingComponentDto;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.PriceInformationDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.SelectableOptionCodeDto;
import com.mercedesbenz.om.common.dto.orderamendment.OrderAmendmentOptionsOverviewDto;
import com.mercedesbenz.om.common.dto.session.SessionAlternative;
import com.mercedesbenz.om.common.dto.session.SessionChangeOption;
import com.mercedesbenz.om.common.dto.session.SessionView;
import com.mercedesbenz.om.common.dto.session.SessionView.Option;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.BulkOrderDetails;
import com.mercedesbenz.om.common.entity.MasterData;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.entity.OrderAmendmentSettings;
import com.mercedesbenz.om.common.enumeration.AmendmentSessionOrigin;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.apache.commons.lang3.StringUtils;
import static org.apache.commons.lang3.StringUtils.EMPTY;
import org.springframework.beans.BeanUtils;
import static java.util.Objects.nonNull;
import java.util.*;
import java.util.stream.Collectors;

import static com.mercedesbenz.om.common.util.OmConstants.COLOUR_CODE_TYPE;
import static com.mercedesbenz.om.common.util.OmConstants.LEGACY_CODE_TYPES;
import static com.mercedesbenz.om.common.util.OmConstants.COMMA;
import static com.mercedesbenz.om.common.util.OmConstants.DEALER_FITTED_OPTIONS;
import static com.mercedesbenz.om.common.util.OmConstants.HYPEN_WITH_SPACE;
import static java.util.Optional.ofNullable;
import static org.apache.commons.collections4.CollectionUtils.isEmpty;
import static org.apache.commons.lang3.StringUtils.startsWithIgnoreCase;

@Slf4j
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class SessionUtils {

  public static List<SelectableOptionCodeDto> orderToSessionOption(List<VehicleConfigurationEquipmentDto> options){
      return options.stream().map(option -> {
          SelectableOptionCodeDto code = new SelectableOptionCodeDto();
          BeanUtils.copyProperties(option, code);
          return code;
      }).toList();
  }

  public static void populateOptions(List<SelectableOptionCodeDto> enrichedOptions, List<SelectableOptionCodeDto> options,
		List<SelectableOptionCodeDto> deltaList) {

	    options.forEach(
	        option -> enrichedOptions.stream()
	                                 .filter(enriched -> option.getCode()
	                                                           .equals(enriched.getCode()))
	                                 .findFirst()
	                                .ifPresentOrElse
	                                 (enriched -> {
	                                       enriched.setLocked(option.getLocked());
	                                       enriched.setValid(option.getValid());
	                                     }
	                                 ,
	                                     () -> {
	                                    	 enrichedOptions.add(option);
	                                    	 deltaList.add(option);
	                                     }
	                                 )
	    );


}


  public static SelectableOptionCodeDto healingToSelectable(HealingComponentDto component,
                                                      Set<String> existingCodes, Set<String> mandatoryCodes, Set<String> invalidCodes,
                                                      String currency) {
    return SelectableOptionCodeDto.builder()
            .code(component.getCode())
            .name(component.getName())
            .id(component.getId())
            .codeType(component.getCodeType())
            .valid(invalidCodes.stream()
                    .noneMatch(e -> component.getCode()
                            .equals(e)))
            .locked(mandatoryCodes.stream()
                    .anyMatch(e -> component.getCode()
                            .equals(e)))
            .existing(existingCodes.stream()
                    .noneMatch(e -> component.getCode()
                            .equals(e)))
            .priceInformation(PriceInformationDto.builder()
                    .currency(currency)
                    .price(0d)
                    .netPrice(0d)
                    .build())
            .build();
  }

  public static boolean hasConflicts(List<SessionAlternative> alternatives, Set<String> mandatoryCodes,
                                 Set<String> invalidCodes) {
        return alternatives.stream()
                .anyMatch(alternative ->
                        hasConflict(alternative.getAddedComponents(), invalidCodes) ||
                                hasConflict(alternative.getRemovedComponents(), mandatoryCodes)
                );
  }

  public static boolean hasConflict(List<SelectableOptionCodeDto> components, Set<String> codes) {
        return components.stream()
                .anyMatch(option -> codes.contains(option.getCode()));
  }


  public static List<SelectableOptionCodeDto> orderPortfolioConfigDelta(List<VehicleConfigurationEquipmentDto> orderConfigs,
                                                                    List<SelectableOptionCodeDto> portfolioConfigs) {
              List<SelectableOptionCodeDto> sessionOptions = new ArrayList<>();
              Set<String> orderOptionCodes = orderConfigs.stream().map(VehicleConfigurationEquipmentDto::getCode).collect(Collectors.toSet());
              Set<String> portfolioOptionCodes = portfolioConfigs.stream().map(SelectableOptionCodeDto::getCode).collect(Collectors.toSet());

              List<SelectableOptionCodeDto> commonOptions = getCommonOptionsOfOrderAndPortfolioAndSetSelected(portfolioConfigs,orderOptionCodes);
              List<SelectableOptionCodeDto> portfolioOptionDelta = getDeltaFoundInPortfolioOptions(portfolioConfigs, orderOptionCodes);
              //TODO Samuel to get back on error handling when order options are missing in portfolio.
              List<SelectableOptionCodeDto> orderOptionDelta=getDeltaFoundInOrderOptions(orderOptionCodes,portfolioOptionCodes,orderConfigs);

              log.info("Options present in both portfolio and order : {}", commonOptions.stream().map(SelectableOptionCodeDto::getCode).collect(Collectors.joining(", ")));
              log.info("Options present in portfolio but missing in order : {}", portfolioOptionDelta.stream().map(SelectableOptionCodeDto::getCode).collect(Collectors.joining(", ")));
              log.info("Options present in order but missing in portfolio : {}", orderOptionDelta.stream().map(SelectableOptionCodeDto::getCode).collect(Collectors.joining(", ")));
              sessionOptions.addAll(commonOptions);
              sessionOptions.addAll(portfolioOptionDelta);
              //sessionOptions.addAll(orderOptionDelta);
              return sessionOptions;
  }

  private static List<SelectableOptionCodeDto> getCommonOptionsOfOrderAndPortfolioAndSetSelected(List<SelectableOptionCodeDto> portfolioConfigs,Set<String> orderOptionCodes) {
	  List<SelectableOptionCodeDto> commonOptions = portfolioConfigs.stream().filter(config-> nonNull(config.getCode()) && orderOptionCodes.contains(config.getCode())).toList();
	  commonOptions.stream().filter(SelectableOptionCodeDto::getValid).forEach(config -> config.setSelected(true));
      return commonOptions;
}

private static List<SelectableOptionCodeDto> getDeltaFoundInPortfolioOptions(List<SelectableOptionCodeDto> portfolioConfigs, Set<String> orderOptionCodes) {
	 List<SelectableOptionCodeDto> uniquePortfolioCodes =  portfolioConfigs.stream().filter(config-> nonNull(config.getCode()) && !orderOptionCodes.contains(config.getCode())).toList();
     uniquePortfolioCodes.stream().filter(config -> !config.getLocked()).forEach(optionalConfig -> optionalConfig.setSelected(false));
     return uniquePortfolioCodes;
}

private static List<SelectableOptionCodeDto> getDeltaFoundInOrderOptions(Set<String> orderOptionCodes, Set<String> portfolioOptionCodes, List<VehicleConfigurationEquipmentDto> orderConfigs) {
	 List<String> deltaCodes= orderOptionCodes.stream().filter(code-> nonNull(code) && !portfolioOptionCodes.contains(code)).toList();
	 return orderConfigs.stream().filter(config-> nonNull(config.getCode()) && deltaCodes.contains(config.getCode())).map(option-> {
		 SelectableOptionCodeDto config = new SelectableOptionCodeDto();
         BeanUtils.copyProperties(option, config);
         config.setValid(true);
         config.setLocked(false);
         return config; 
	 }).toList();	
}

public static void addConflictedCodes(List<SelectableOptionCodeDto> components, Set<String> codes,
                                    Set<String> conflictedCodes) {
        components.stream()
                .map(SelectableOptionCodeDto::getCode)
                .filter(codes::contains)
                .forEach(conflictedCodes::add);
  }

  public static List<SessionAlternative> updateComponentName(List<SessionAlternative> alternatives, List<SelectableOptionCodeDto> options) {
        alternatives.forEach(alterNative -> alterNative.getRemovedComponents().stream()
                .filter(removedComponent ->  removedComponent.getName() == null || removedComponent.getName().isBlank())
                .forEach(removedComponent -> options.stream()
                        .filter(option -> option.getCode().equals(removedComponent.getCode())
                                && option.getCodeType().equals(removedComponent.getCodeType()))
                        .findFirst()
                        .ifPresent(option -> removedComponent.setName(option.getName())))
        );
        return alternatives;
  }

  public static List<SelectableOptionCodeDto> setAmendmentSessionOptions(AmendmentSessionOrigin origin, MasterData portfolio, Order order) {
        List<VehicleConfigurationEquipmentDto> orderConfigs = order.getOptions();
        List<SelectableOptionCodeDto> portfolioConfigs = portfolio.getConfiguration().getOptions()
                .stream().map(portfolioConfig -> {
                    SelectableOptionCodeDto code = new SelectableOptionCodeDto();
                    BeanUtils.copyProperties(portfolioConfig, code);
                    return code;
                }).toList();

        if(AmendmentSessionOrigin.TYPE_CHANGE_WITHOUT_CONFIG.equals(origin))
            return portfolioConfigs;
        else
            return SessionUtils.orderPortfolioConfigDelta(orderConfigs, portfolioConfigs);

  }

  public static boolean isApplicable(SelectableOptionCodeDto option, Brand brand) {
        if (option.getCode().length() >= 4
                && ofNullable(option.getLegacyCodeType()).map(LEGACY_CODE_TYPES::contains).orElse(false)) {
            return startsWithIgnoreCase(option.getCode(), brand.getNameFirstTypeChar());
        }
        return true;
  }

  public static boolean filterAlternatives(List<SelectableOptionCodeDto> components,
                                       SessionChangeOption option) {
        return !(isEmpty(components) &&
                components.size() == 1 &&
                isTheSameOption(components.get(0), option));
  }

  public static boolean isTheSameOption(SelectableOptionCodeDto alternativeOption,
                                    SessionChangeOption option) {
        return alternativeOption.getId()
                .equals(option.getChangedComponent()
                        .getCodeId());
  }

	public static OrderAmendmentOptionsOverviewDto setAddedComponents(List<SelectableOptionCodeDto> sessionOptions,
                                                                      List<VehicleConfigurationEquipmentDto> orderOptions) {
		List<String> orderCodes = orderOptions.stream().filter(option -> nonNull(option.getCode()))
				.map(options -> options.getCode()).toList();
		var addedComponents = sessionOptions.stream().filter(
				sessionOption -> nonNull(sessionOption.getCode()) && Boolean.TRUE.equals(sessionOption.getSelected()) && !orderCodes.contains(sessionOption.getCode()))
				.toList();
		var standardOptions = getVisibleSelectedStandardOptions(addedComponents);
		var options = getVisibleSelectedOptions(addedComponents);
		return OrderAmendmentOptionsOverviewDto.builder().standard(standardOptions).options(options).build();
	}

	public static List<SelectableOptionCodeDto> getVisibleSelectedOptions(List<SelectableOptionCodeDto> components) {
		return components.stream().filter(code-> nonNull(code) &&
                Boolean.TRUE.equals(code.getSelected()) &&
                Boolean.FALSE.equals(code.getStandard()) &&
                Boolean.FALSE.equals(code.getHidden())).toList();
	}

	public static List<SelectableOptionCodeDto> getVisibleSelectedStandardOptions(List<SelectableOptionCodeDto> components) {
		return components.stream().filter(code-> nonNull(code) &&
                        Boolean.TRUE.equals(code.getSelected()) &&
                        Boolean.TRUE.equals(code.getStandard()) &&
                        Boolean.FALSE.equals(code.getHidden())).toList();
	}

	public static OrderAmendmentOptionsOverviewDto setRemovedComponents(List<SelectableOptionCodeDto> sessionOptions,
                                                                        List<VehicleConfigurationEquipmentDto> orderOptions) {
		List<String> sessionCodes = sessionOptions.stream().filter(sessionOption -> nonNull(sessionOption.getCode()))
				.filter(SelectableOptionCodeDto::getSelected).map(option -> option.getCode()).toList();
		var removedComponents= orderOptions.stream().filter(orderOption -> nonNull(orderOption.getCode()) && !sessionCodes.contains(orderOption.getCode()))
				.map(option -> {
					SelectableOptionCodeDto config = new SelectableOptionCodeDto();
					BeanUtils.copyProperties(option, config);
					return config;
				}).toList();
		var standardOptions = getVisibleSelectedStandardOptions(removedComponents);
		var options = getVisibleSelectedOptions(removedComponents);
		return OrderAmendmentOptionsOverviewDto.builder().standard(standardOptions).options(options).build();
	}

    public static boolean hasMissingOptions(Set<String> sessionCodes, List<SelectableOptionCodeDto> addedCodes, List<SelectableOptionCodeDto> removedCodes){
        Set<String> addedOptions = addedCodes.stream().map(SelectableOptionCodeDto::getCode).collect(Collectors.toSet());
        Set<String> removedOptions = removedCodes.stream().map(SelectableOptionCodeDto::getCode).collect(Collectors.toSet());
        return !sessionCodes.containsAll(addedOptions) || !sessionCodes.containsAll(removedOptions);
    }
	public static void checkCodesForGrayOut(OrderAmendmentSettings orderAmendmentSettings, SessionView view) {		
		checkColorCodeForGrayOut(orderAmendmentSettings.getColorCodeChange(),view.getOptions());
		checkOptionCodesForGrayOut(orderAmendmentSettings.getOptionsCodeChange(), view.getOptions());
        checkDeltaWeightForGrayOut(orderAmendmentSettings.getDeltaWeightChange(), view);      
	}
	

	public static SessionOrderRequest createSessionOrderRequest(BulkOrderDetails order) {
		return SessionOrderRequest.builder().id(order.getSession().getId()).vehiclesToOrder(order.getOrderingVolume())
				.pricingDate(order.getPricingDate()).comment(order.getComment()).language(order.getSession().getDataLanguage()).isBulkOrder(true).build();
	}

	public static List<ExternalOrderId> getExternalOrderId(String externalOrderId) {
		List<ExternalOrderId> extOrderIds = new ArrayList<>();
		if(StringUtils.isNotBlank(externalOrderId)) {
			Arrays.stream(externalOrderId.split(COMMA)).forEach(extOrderId -> {
				if (extOrderId.contains(HYPEN_WITH_SPACE)) {
					var ids=extOrderId.split(HYPEN_WITH_SPACE);
					extOrderIds.add(new ExternalOrderId(ids[0].trim(), ids[1].trim()));
				} else {
					extOrderIds.add(new ExternalOrderId(extOrderId, EMPTY));
				}
			});
		}
		return extOrderIds;
	}


	private static void checkDeltaWeightForGrayOut(Boolean deltaWeightChange, SessionView view) {
		if(Boolean.FALSE.equals(deltaWeightChange)) {
		  	view.setDeltaWeightAmmendable(false);
        }else {
        	view.setDeltaWeightAmmendable(true);
        }
	}

	private static void checkOptionCodesForGrayOut(Boolean optionsCodeChange, List<Option> options) {
		if(Boolean.FALSE.equals(optionsCodeChange)) {
			getOptionCodes(options).forEach(option->{
				option.setAmendable(false);
			});
		}else {
			getOptionCodes(options).forEach(option->{
				option.setAmendable(true);
			});
		}
	}

	private static List<Option> getOptionCodes(List<Option> options) {
		return options.stream().filter(option-> !COLOUR_CODE_TYPE.equals(option.getCodeType())).toList();
	}

	private static void checkColorCodeForGrayOut(Boolean colorChange, List<Option> options) {
		if(Boolean.FALSE.equals(colorChange)) {
			getColorCodes(options).forEach(option->{
				option.setAmendable(false);
			});
		}else {
			getColorCodes(options).forEach(option->{
				option.setAmendable(true);
			});
		}
	}

	private static List<Option> getColorCodes(List<Option> options) {
		return options.stream().filter(option-> COLOUR_CODE_TYPE.equals(option.getCodeType())).toList();
	}

	public static List<SelectableOptionCodeDto> removeDeltaOptions(List<SelectableOptionCodeDto> deltaOptions,List<SelectableOptionCodeDto> options) {
		var deltaCodes = getDeltaCodes(deltaOptions);
		var optionList = new ArrayList<>(options);
		optionList.removeIf(sessionOption -> nonNull(sessionOption.getCode()) && deltaCodes.contains(sessionOption.getCode()));
		return optionList;
	}

	private  static List<String> getDeltaCodes(List<SelectableOptionCodeDto> deltaOptions) {
		return deltaOptions.stream().filter(option -> nonNull(option.getCode()) && !option.getCode().isBlank()).map(code -> code.getCode()).toList() ;
	}
	
	public static String getConfigurationId(List<SelectableOptionCodeDto> options) {
		return ConfigurationUtils.buildConfigurationIdForConfigurator(options.stream()
				.filter(e -> Optional.of(e.getSelected() && !DEALER_FITTED_OPTIONS.equals(e.getComponentType())).orElse(false))
				.toList());
	}
	
}
