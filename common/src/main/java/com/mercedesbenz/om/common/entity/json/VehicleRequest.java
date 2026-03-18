package com.mercedesbenz.om.common.entity.json;


import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class VehicleRequest {
    private String baumuster;
    private String nst;
    private String customerModelName;
    private String salesReferenceName;
    private int holdingPeriod = 0;
    private BigDecimal netPrice;
    @Transient
    private String netPriceFormatted;
    private String color;
    private int annualPlannedVolumes = 0;
    private String vehicleClass;
    private String vehicleBody;
    private long masterDataId;
    private List<MonthlyPlannedVolume> monthlyPlannedVolumes;
    private transient String currency;

    @JsonIgnore
    public int sumOfMonthlyPlannedVolumes() {
        return this.monthlyPlannedVolumes.stream()
                .mapToInt(MonthlyPlannedVolume::getVolume)
                .sum();
    }
}
