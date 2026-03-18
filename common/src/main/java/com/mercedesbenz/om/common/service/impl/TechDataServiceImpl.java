package com.mercedesbenz.om.common.service.impl;

import com.mercedesbenz.om.common.dto.PortfolioModelDto;
import com.mercedesbenz.om.common.dto.TechDataDetailsDto;
import com.mercedesbenz.om.common.dto.TechDataItem;
import com.mercedesbenz.om.common.enumeration.MasterDataType;
import com.mercedesbenz.om.common.enumeration.TechDataAttributes;
import com.mercedesbenz.om.common.exception.EntityNotFoundException;
import com.mercedesbenz.om.common.repository.MasterDataRepository;
import com.mercedesbenz.om.common.repository.TechDataRepository;
import com.mercedesbenz.om.common.service.TechDataService;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.mercedesbenz.om.common.util.OmConstants.ACTIVE;
import static com.mercedesbenz.om.common.util.OmConstants.TECH_DATA;

@Service
public record TechDataServiceImpl(TechDataRepository repository,
                                  MasterDataRepository masterDataRepository) implements TechDataService {

    @Override
    public TechDataDetailsDto getTechDataDetailsById(Long id, String query) {
        var entity = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(TECH_DATA));


        TechDataDetailsDto techDataDetailsDto = TechDataDetailsDto.fromTechData(entity);
        techDataDetailsDto.setTechDataList(
                techDataDetailsDto.getTechDataList().stream().filter(
                        e -> matchedWithQuery(e, query) || e.getProperty().equals(TechDataAttributes.MCODECS.name())
                ).toList()
        );
        return techDataDetailsDto;
    }

    private boolean matchedWithQuery(TechDataItem techDataItem, String query) {
        return techDataItem.getProperty().toLowerCase().contains(query.toLowerCase()) ||
                techDataItem.getValue().toLowerCase().contains(query.toLowerCase()) ||
                techDataItem.getDescription().toLowerCase().contains(query.toLowerCase());
    }

    @Override
    public TechDataDetailsDto edit(long id, TechDataDetailsDto dto) {
        var techData = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(id));
        dto.getTechDataList().stream()
                .filter(e -> !e.getProperty().equals(TechDataAttributes.MCODECS.name()))
                .forEach(e -> TechDataAttributes.setTechDataField(techData, TechDataAttributes.valueOf(e.getProperty()), e.getValue()));
        return TechDataDetailsDto.fromTechData(repository.save(techData));
    }

    @Override
    public List<PortfolioModelDto> getPortfolioModels(Long brandId) {
        var availableModels =masterDataRepository.findPortfolioModelNamesByBrandIdAndActiveAndType
        		(brandId, ACTIVE, MasterDataType.SALES_TYPES.getTypeId());

        Map<String, Long> techDataMap = new HashMap<>();
        availableModels.forEach(
                availableModel -> techDataMap.put(availableModel, -1L)
        );

        repository.findAllByActiveAndBrandId(ACTIVE, brandId).forEach(
                techData -> {
                    if (availableModels.contains(techData.getCustomerModelName())) {
                        techDataMap.put(techData.getCustomerModelName(), techData.getId());
                    }
                }
        );

        return techDataMap.entrySet().stream()
                .map(entry -> PortfolioModelDto.builder()
                        .id(entry.getValue())
                        .name(entry.getKey())
                        .build()
                )
                .sorted(Comparator.comparing(PortfolioModelDto::getName))
                .toList();
    }
}
