package com.mercedesbenz.om.common.service;

import com.mercedesbenz.om.common.dto.ApiV1ConstraintsResponse;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.OnlineCode;
import com.mercedesbenz.om.common.dto.ccsconfiguration.SalesRefConfigurationDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.SelectableConfigurationDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.SelectableOptionCodeDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.TechnicalConfigurationDto;
import com.mercedesbenz.om.common.dto.response.ApiV1AlternativesResponseElem;
import com.mercedesbenz.om.common.dto.response.CcsHealthResponse;
import com.mercedesbenz.om.common.dto.session.SessionAlternative;
import java.time.LocalDate;
import java.util.List;

public interface CcsService {

  OnlineCode getOnlineCode(String vehicleId);

  VehicleConfigDto getVehicleConfig(
      String models,
      String configuration,
      String configurationDate,
      String pricingDate,
      String marketId);

  SalesRefConfigurationDto getSalesRefConfiguration(
      String configurationDate,
      String pricingDate,
      String models,
      String market);

  SalesRefConfigurationDto getBaseVehicleInformation(
      String configurationDate,
      String pricingDate,
      String models,
      String markets);

  SelectableConfigurationDto getSelectablesConfig(
      String models,
      String configuration,
      String configurationDate,
      String pricingDate,
      String marketId);

  SelectableConfigurationDto getSelectablesConfigLongDescription(
      String models,
      String configuration,
      String configurationDate,
      String pricingDate,
      String marketId);

  TechnicalConfigurationDto getTechnicalConfig(
      String models,
      String configurationDate,
      String pricingDate,
      String marketId);

  ApiV1ConstraintsResponse getConstraints(
      String markets,
      String models,
      LocalDate configurationDate,
      LocalDate pricingDate,
      String salesLevel,
      LocalDate validFrom, 
      LocalDate validTo);

  List<SalesRefConfigurationDto> getModels(
      String targetMarket,
      String configurationDate,
      String pricingDate);

  List<SessionAlternative> getAlternatives(
      String models,
      String configuration,
      String configurationDate,
      String pricingDate,
      String marketId,
      String option);

  List<SelectableOptionCodeDto> getOptionsFromTechnicalConfig(
      String models,
      String marketId,
      String requestDeliveryDate);

  List<ApiV1AlternativesResponseElem> getAlternativesPublicApi(
      String models,
      String configuration,
      String configurationDate,
      String pricingDate,
      String marketId,
      String alternativesId);

  CcsHealthResponse getHealth();

  List<SelectableOptionCodeDto> getOptionsWithSecondLevelAttr(
      SelectableConfigurationDto config);

  VehicleConfigDto getVehicleConfig(
		String vehicleId, 
		String configurationDate,
		String pricingDate);

  VehicleConfigDto getOnlineCodeConfiguration(String onlineCode);
}
