package com.mercedesbenz.om.common.service.impl;

import com.mercedesbenz.om.common.dto.ccsconfiguration.ComponentCategoryDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.ProductStructureDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.SelectableConfigurationDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.SelectableOptionCodeDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.VehicleBodyDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.VehicleClassDto;
import com.mercedesbenz.om.common.entity.Configuration;
import com.mercedesbenz.om.common.exception.EntityNotFoundException;
import com.mercedesbenz.om.common.repository.ConfigurationRepository;
import com.mercedesbenz.om.common.service.CcsService;
import com.mercedesbenz.om.common.service.ConfigurationService;
import com.mercedesbenz.om.common.util.OmConstants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

import static com.mercedesbenz.om.common.util.OmConstants.HILFSCODE_LEGACY_CODE_TYPE;
import static java.util.stream.Collectors.groupingBy;

@Slf4j
@Service
public record ConfigurationServiceImpl(CcsService ccsService,
                                       ConfigurationRepository repository) implements ConfigurationService {

    @Override
    public Configuration fetchConfiguration(String date, String targetMarketId,
                                            String marketModel, String deModel) {
        var technicalInitialConfiguration = ccsService.getTechnicalConfig(marketModel, date,
                date, targetMarketId);
        var initialConfigurationOptions = technicalInitialConfiguration.getVehicleComponents();
        var initialCcsConfig = buildCcsConfiguration(initialConfigurationOptions);
        var filteredInitialCcsConfig = excludeLegacyCodeType(initialConfigurationOptions);
        log.info("Got first call config (initial tech config)");
        var configFromTheSecondCall = ccsService.getSelectablesConfig(marketModel, initialCcsConfig,
                date, date, targetMarketId);
        log.info("Got second call config (selected)");
        var configFromTheThirdCall = ccsService.getSelectablesConfig(deModel, filteredInitialCcsConfig,
                date, date, targetMarketId);
        log.info("Got third call config (pricing)");
        var configFromTheForthCall = ccsService.getSalesRefConfiguration(date, date, deModel, targetMarketId);
        log.info("Got forth call config (sales ref name mbvd)");
        var basePriceFromTheFifthCall = ccsService.getTechnicalConfig(deModel, date,
                date, targetMarketId);
        log.info("Got fifth call config for base price");

        var configuration = Configuration.builder()
                .vehicleModelName(technicalInitialConfiguration.getInternalModelSeries())
                .basePrice(basePriceFromTheFifthCall.getBasePrice().getNetPrice())
                .active(OmConstants.ACTIVE)
                .options(getOptionsWithCorrectPricesAndSecondLevelAttr(configFromTheSecondCall, configFromTheThirdCall))
                .productStructure(Optional.ofNullable(configFromTheForthCall.getProductStructure())
                        .map(ProductStructureDto::getName).orElse(null))
                .vehicleClass(Optional.ofNullable(configFromTheForthCall.getVehicleClass())
                        .map(VehicleClassDto::getClassName)
                        .orElse(null))
                .vehicleBody(Optional.ofNullable(configFromTheForthCall.getVehicleBody())
                        .map(VehicleBodyDto::getBodyName)
                        .orElse(null))
                .build();
        return repository.save(configuration);
    }

    @Override
    public Configuration findById(long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(id));
    }

    @Override
    public Configuration save(Configuration configuration) {
        return repository.save(configuration);
    }

    private String excludeLegacyCodeType(List<SelectableOptionCodeDto> options) {
        var filteredOptions = options.stream()
                .filter(e -> Optional.ofNullable(e.getLegacyCodeType()).isEmpty())
                .toList();
        return buildCcsConfiguration(filteredOptions);
    }

    private String buildCcsConfiguration(List<SelectableOptionCodeDto> options) {
        var groupedOptions = options.stream()
                .collect(groupingBy(SelectableOptionCodeDto::getCodeType,
                        Collectors.mapping(SelectableOptionCodeDto::getCode, Collectors.toList())));
        return groupByCodeTypes(groupedOptions);
    }

    private String groupByCodeTypes(Map<String, List<String>> listOfCodesPerCodeType) {
        return listOfCodesPerCodeType.keySet()
                .stream()
                .map(key -> key + "-" + String.join("-", listOfCodesPerCodeType.get(key)))
                .collect(Collectors.joining("_"));
    }

    private List<SelectableOptionCodeDto> getOptionsWithCorrectPricesAndSecondLevelAttr(SelectableConfigurationDto baseConfiguration,
                                                                                        SelectableConfigurationDto priceConfiguration) {
        var options = getOptionsWithSecondLevelAttr(baseConfiguration);
        var vehicleComponents = new ArrayList<>(priceConfiguration.getVehicleComponents().values());

        options.forEach(e -> findOptionAndSetPrice(e, vehicleComponents));

        return options;
    }

    public List<SelectableOptionCodeDto> getOptionsWithSecondLevelAttr(SelectableConfigurationDto config) {
        var vehicleComponentsList = new ArrayList<>(config.getVehicleComponents().values());

        config.getComponentCategories()
                .forEach(parentNode -> parentNode.getSubcategories()
                        .forEach(secondLevelNode -> findContainedOptionsAndSetSecondLevelAttr(vehicleComponentsList, secondLevelNode)));

        return vehicleComponentsList;
    }

    private void findContainedOptionsAndSetSecondLevelAttr(List<SelectableOptionCodeDto> options, ComponentCategoryDto secondComponent) {
        var categoryName = secondComponent.getCategoryName();
        var categorySortId = secondComponent.getCategorySortId();
        var allRelatedOptions = secondComponent.getAllOptions();
        allRelatedOptions.forEach(nodeOption -> options
                .stream()
                .filter(vc -> vc.getId().equals(nodeOption))
                .findFirst()
                .ifPresent(vc -> {
                            vc.setSecondLevelCategoryName(categoryName);
                            vc.setSecondLevelCategorySortId(categorySortId);
                        }
                )
        );
    }

    private void findOptionAndSetPrice(SelectableOptionCodeDto option, List<SelectableOptionCodeDto> priceList) {
        priceList.stream()
                .filter(e -> e.getCode().equals(option.getCode()))
                .findFirst()
                .map(SelectableOptionCodeDto::getPriceInformation)
                .ifPresent(e -> {
                            var price = option.getPriceInformation();
                            price.setPrice(e.getPrice());
                            price.setNetPrice(e.getNetPrice());
                            price.setCurrency(e.getCurrency());
                        }
                );
    }
}
