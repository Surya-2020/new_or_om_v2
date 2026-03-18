package com.mercedesbenz.om.common.dto;

import com.mercedesbenz.om.common.entity.TechData;
import com.mercedesbenz.om.common.enumeration.TechDataAttributes;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.mercedesbenz.om.common.util.OmConstants.BLANK;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class TechDataDetailsDto {
    private Long id;
    private List<TechDataItem> techDataList;

    public static TechDataDetailsDto fromTechData(TechData techData) {
        return TechDataDetailsDto.builder()
                .id(techData.getId())
                .techDataList(getCompletedDataList(techData))
                .build();
    }

    private static List<TechDataItem> getCompletedDataList(TechData techData) {
        return Arrays.stream(TechDataAttributes.values())
                .map(e -> TechDataItem.builder()
                        .property(e.name())
                        .value(Optional.ofNullable(TechDataAttributes.getAttributeValue(techData, e))
                                .orElse(BLANK))
                        .description(e.getDescription())
                        .build())
                .collect(Collectors.toList());
    }

}
