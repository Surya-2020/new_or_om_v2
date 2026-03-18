package com.mercedesbenz.om.common.service.impl;

import java.time.LocalDate;
import java.util.*;

import com.mercedesbenz.om.common.exception.CcsDataNotAvailableException;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

import com.mercedesbenz.om.common.client.CcsClient;
import com.mercedesbenz.om.common.dto.ApiV1ConstraintsResponse;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigDto;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.ComponentCategoryDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.OnlineCode;
import com.mercedesbenz.om.common.dto.ccsconfiguration.SalesRefConfigurationDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.SelectableConfigurationDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.SelectableOptionCodeDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.TechnicalConfigurationDto;
import com.mercedesbenz.om.common.dto.response.ApiV1AlternativesResponseElem;
import com.mercedesbenz.om.common.dto.response.CcsHealthResponse;
import com.mercedesbenz.om.common.dto.session.SessionAlternative;
import com.mercedesbenz.om.common.property.CcsProperty;
import com.mercedesbenz.om.common.property.CcsProperty.OnlineCodeConfig;
import com.mercedesbenz.om.common.service.CcsService;
import com.mercedesbenz.om.common.util.OmConstants;

import static java.util.Objects.isNull;

@Service
public record CcsServiceImpl(CcsClient ccsClient,
                             CcsProperty ccsProperty) implements CcsService {

  private UriComponentsBuilder buildUrl(String path,
      String configurationDate,
      String pricingDate,
      String views) {
    return UriComponentsBuilder.newInstance()
                               .scheme(ccsProperty.scheme())
                               .host(ccsProperty.baseUrl())
                               .path(path)
                               .queryParam(OmConstants.VIEWS, views)
                               .queryParam(OmConstants.CONFIGURATION_DATE, configurationDate)
                               .queryParam(OmConstants.PRICING_DATE, pricingDate)
                               .queryParam(OmConstants.SALES_LEVEL, ccsProperty.salesLevel());
  }

  @Override
  public OnlineCode getOnlineCode(String vehicleId) {
    OnlineCodeConfig onlineCodeConfig = ccsProperty.onlineCodeConfig();
    String url = buildUrl(onlineCodeConfig.url(), null, null, ccsProperty.views())
        .build()
        .toUriString();
    return ccsClient.postRequest(url, Map.of("vehicleId", vehicleId), OnlineCode.class)
                    .getBody();
  }

  @Override
  public VehicleConfigDto getVehicleConfig(String models, String configuration,
      String configurationDate, String pricingDate,
      String marketId) {
    var url = buildUrl(ccsProperty.buildabilityConfig()
                                  .url(), configurationDate, pricingDate, ccsProperty.views())
        .buildAndExpand(marketId, OmConstants.DATAVERSION, models, configuration)
        .toUriString();
    return ccsClient.sendRequest(url, VehicleConfigDto.class)
                    .getBody();
  }

  
  @Override
  public VehicleConfigDto getVehicleConfig(String vehicleId, String configurationDate, String pricingDate) {
    var url = buildUrl(ccsProperty.buildabilityVehicle()
                                  .url(), configurationDate, pricingDate, ccsProperty.views())
			        .buildAndExpand(vehicleId)
			        .toUriString();
    return Objects.requireNonNull(ccsClient.sendRequest(url, VehicleConfigurationDto.class)
            .getBody()).getVehicleConfiguration();
  }
  
  @Override
  public SalesRefConfigurationDto getSalesRefConfiguration(String configurationDate,
      String pricingDate,
      String models, String market) {
    var url = buildUrl(ccsProperty.masterDataConfig()
                                  .urlSalesRefName(), configurationDate, pricingDate,
        ccsProperty.views())
        .buildAndExpand(market, OmConstants.DATAVERSION, models)
        .toUriString();
    return ccsClient.sendRequest(url, SalesRefConfigurationDto.class)
                    .getBody();
  }

  @Override
  public SalesRefConfigurationDto getBaseVehicleInformation(String configurationDate,
      String pricingDate,
      String models, String markets) {
    var url = buildUrl(ccsProperty.masterDataConfig()
                                  .urlSalesRefName(), configurationDate, pricingDate,
        ccsProperty.views())
        .buildAndExpand(markets, OmConstants.DATAVERSION, models)
        .toUriString();
    return ccsClient.sendRequest(url, SalesRefConfigurationDto.class)
                    .getBody();
  }

  @Override
  public SelectableConfigurationDto getSelectablesConfig(String models, String configuration,
      String configurationDate, String pricingDate,
      String marketId) {
    var url = buildUrl(ccsProperty.masterDataConfig()
                                  .urlSelectables(), configurationDate, pricingDate,
        ccsProperty.views())
        .buildAndExpand(marketId, OmConstants.DATAVERSION, models, configuration)
        .toUriString();
    return ccsClient.sendRequest(url, SelectableConfigurationDto.class)
                    .getBody();
  }

  @Override
  public SelectableConfigurationDto getSelectablesConfigLongDescription(String models,
      String configuration,
      String configurationDate, String pricingDate,
      String marketId) {
    var url = buildUrl(ccsProperty.masterDataConfig()
                                  .urlSelectables(), configurationDate, pricingDate,
        ccsProperty.configuratorViews())
        .buildAndExpand(models, OmConstants.DATAVERSION, marketId, configuration)
        .toUriString();
    return ccsClient.sendRequest(url, SelectableConfigurationDto.class)
                    .getBody();
  }

  @Override
  public TechnicalConfigurationDto getTechnicalConfig(String models, String configurationDate,
      String pricingDate, String marketId) {
    var url = buildUrl(ccsProperty.masterDataConfig()
                                  .urlBaseConfig(), configurationDate, pricingDate,
        ccsProperty.views())
        .buildAndExpand(marketId, OmConstants.DATAVERSION, models)
        .toUriString();
    return ccsClient.sendRequest(url, TechnicalConfigurationDto.class)
                    .getBody();
  }

  @Override
  public ApiV1ConstraintsResponse getConstraints(String markets, String models, LocalDate configurationDate,
      LocalDate pricingDate, String salesLevel, LocalDate validFrom, LocalDate validTo) {
//    var url = UriComponentsBuilder.newInstance()
//                                  .scheme(ccsProperty.scheme())
//                                  .host(ccsProperty.baseUrl())
//                                  .path(ccsProperty.masterDataConfig()
//                                                   .urlConstraints())
//                                  .queryParam(OmConstants.CONFIGURATION_DATE, configurationDate.toString())
//                                  .queryParam(OmConstants.PRICING_DATE, pricingDate.toString())
//                                  .queryParam(OmConstants.SALES_LEVEL,
//                                      Optional.ofNullable(salesLevel)
//                                              .orElse(ccsProperty.salesLevel()))
//                                  .buildAndExpand(markets, models)
//                                  .toUriString();
		var uriBuilder = UriComponentsBuilder.newInstance()
				.scheme(ccsProperty.scheme())
				.host(ccsProperty.baseUrl())
				.path(ccsProperty.masterDataConfig()
						.urlConstraints());
		if (configurationDate != null && pricingDate != null) {
			uriBuilder.queryParam(OmConstants.CONFIGURATION_DATE, configurationDate.toString())
					  .queryParam(OmConstants.PRICING_DATE, pricingDate.toString());
		} else if (validFrom != null && validTo != null) {
			uriBuilder.queryParam(OmConstants.VALID_FROM, validFrom.toString())
					  .queryParam(OmConstants.VALID_TO, validTo.toString());
		}

		uriBuilder.queryParam(OmConstants.SALES_LEVEL,Optional.ofNullable(salesLevel).orElse(ccsProperty.salesLevel()));
		var url = uriBuilder.buildAndExpand(markets, models).toUriString();

		return ccsClient.sendRequest(url, ApiV1ConstraintsResponse.class).getBody();
	}

  @Override
  public List<SalesRefConfigurationDto> getModels(String targetMarket, String configurationDate,
      String pricingDate) {
    var url = buildUrl(ccsProperty.modelsConfig()
                                  .url(), configurationDate, pricingDate, ccsProperty.views())
        .buildAndExpand(targetMarket, OmConstants.DATAVERSION)
        .toUriString();
    return ccsClient.sendRequest(url,
                        new ParameterizedTypeReference<List<SalesRefConfigurationDto>>() {
                        })
                    .getBody();
  }

  @Override
  public List<SessionAlternative> getAlternatives(String models, String configuration,
      String configurationDate, String pricingDate,
      String marketId, String option) {
    var url = buildUrl(ccsProperty.alternatives()
                                  .url(), configurationDate, pricingDate, ccsProperty.views())
        .queryParam(OmConstants.MAX_ALTERNATIVES, OmConstants.MAX_ALTERNATIVES_COUNT)
        .buildAndExpand(marketId, OmConstants.DATAVERSION, models, configuration, option)
        .toUriString();
    return ccsClient.sendRequest(url, new ParameterizedTypeReference<List<SessionAlternative>>() {
                    })
                    .getBody();
  }

  @Override
  public List<SelectableOptionCodeDto> getOptionsFromTechnicalConfig(String models,
      String marketId, String requestDeliveryDate) {

    var technicalInitialConfiguration = getTechnicalConfig(models, requestDeliveryDate,
        requestDeliveryDate, marketId);
    if(isNull(technicalInitialConfiguration))
      throw new CcsDataNotAvailableException("Configuration is null");
    return this.getOptionsWithSecondLevelAttr(
        this.getSelectablesConfigLongDescription(marketId,
            technicalInitialConfiguration.getConfigurationId(), requestDeliveryDate,
            requestDeliveryDate, models));
  }

  @Override
  public List<ApiV1AlternativesResponseElem> getAlternativesPublicApi(String models,
      String configuration,
      String configurationDate, String pricingDate, String marketId, String alternativesId) {
    var url = buildUrl(ccsProperty.alternatives()
                                  .url(), configurationDate, pricingDate,
        ccsProperty.views())
        .queryParam(OmConstants.MAX_ALTERNATIVES, ccsProperty.alternatives()
                                                             .maxAlternatives())
        .buildAndExpand(marketId, OmConstants.DATAVERSION, models, configuration, alternativesId)
        .toUriString();
    return ccsClient.sendRequest(url,
                        new ParameterizedTypeReference<List<ApiV1AlternativesResponseElem>>() {
                        })
                    .getBody();
  }

  @Override
  public CcsHealthResponse getHealth() {
    var url = buildUrl(ccsProperty.healthUrl(), null, null, null).buildAndExpand()
                                                                 .toUriString();
    return ccsClient.sendRequest(url, CcsHealthResponse.class)
                    .getBody();
  }

  @Override
  public List<SelectableOptionCodeDto> getOptionsWithSecondLevelAttr(
      SelectableConfigurationDto config) {
    if(isNull(config))
      throw new CcsDataNotAvailableException("Configuration is null");
    var vehicleComponents = new ArrayList<>(config.getVehicleComponents()
                                                  .values());

    config.getComponentCategories()
          .forEach(parentNode -> parentNode.getSubcategories()
                                           .forEach(
                                               secondLevelNode -> findContainedOptionsAndSetSecondLevelAttr(
                                                   vehicleComponents, secondLevelNode)));

    return vehicleComponents;
  }

  private void findContainedOptionsAndSetSecondLevelAttr
      (List<SelectableOptionCodeDto> options, ComponentCategoryDto secondComponent) {
    var categoryName = secondComponent.getCategoryName();
    var categorySortId = secondComponent.getCategorySortId();
    secondComponent.getAllOptions()
                   .forEach(
                       nodeOption -> options
                           .stream()
                           .filter(vc -> vc.getId()
                                           .equals(nodeOption))
                           .findFirst()
                           .ifPresent(vc -> {
                                 vc.setSecondLevelCategoryName(categoryName);
                                 vc.setSecondLevelCategorySortId(categorySortId);
                               }
                           )
                   );
  }

	@Override
	public VehicleConfigDto getOnlineCodeConfiguration(String onlineCode) {
		OnlineCodeConfig onlineCodeConfig = ccsProperty.onlineCodeConfig();
		String url = UriComponentsBuilder.newInstance()
					.scheme(ccsProperty.scheme())
					.host(ccsProperty.baseUrl())
					.path(onlineCodeConfig.urlConfiguration())
                    .queryParam(OmConstants.SALES_LEVEL, ccsProperty.salesLevel())
					.buildAndExpand(onlineCode)
					.toUriString();
		return ccsClient.sendRequestForOnlineCode(url, VehicleConfigDto.class).getBody();
	}
}
