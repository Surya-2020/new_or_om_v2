package com.mercedesbenz.om.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.mercedesbenz.om.common.entity.DeliveryLocation;
import com.mercedesbenz.om.common.util.BaumusterUtils;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DeliveryLocationOverviewDto {
    private Long id;
    private String tosKey;
    private String name;
    private String baumuster;

    public static DeliveryLocationOverviewDto fromModel(DeliveryLocation source) {
        return DeliveryLocationOverviewDto.builder()
                .id(source.getId())
                .tosKey(source.getTosKey())
                .name(source.getName())
                .baumuster(source.getBaumuster())
                .build();
    }
}
