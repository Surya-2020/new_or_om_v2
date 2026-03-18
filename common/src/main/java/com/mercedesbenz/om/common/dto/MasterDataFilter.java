package com.mercedesbenz.om.common.dto;


import com.fasterxml.jackson.annotation.JsonInclude;
import com.mercedesbenz.om.common.repository.projection.MasterDataFilterOptionProjection;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class MasterDataFilter {
    private Set<Long> templateId;
    private Set<String> templateName;
    private Set<String> baumuster;
    private Set<String> nst;
    private Set<String> customerModelName;
    private Set<String> salesReferenceName;
    private Set<Double> basePrice;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private Range<LocalDate> configurationDate;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private Range<LocalDate> lastModifiedDate;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private Range<LocalDate> validityPeriod;
    private Boolean valid;

    public static MasterDataFilter from(List<MasterDataFilterOptionProjection> filterOptions) {
        return MasterDataFilter.builder()
                .templateId(filterOptions.stream()
                        .map(MasterDataFilterOptionProjection::getId)
                        .filter(Objects::nonNull)
                        .collect(Collectors.toSet()))
                .templateName(filterOptions.stream()
                        .map(MasterDataFilterOptionProjection::getName)
                        .filter(Objects::nonNull)
                        .collect(Collectors.toSet()))
                .baumuster(filterOptions.stream()
                        .map(MasterDataFilterOptionProjection::getBaumuster)
                        .filter(Objects::nonNull)
                        .collect(Collectors.toSet()))
                .nst(filterOptions.stream()
                        .map(MasterDataFilterOptionProjection::getNst)
                        .filter(Objects::nonNull)
                        .collect(Collectors.toSet()))
                .customerModelName(filterOptions.stream()
                        .map(MasterDataFilterOptionProjection::getCustomerModelName)
                        .filter(Objects::nonNull)
                        .collect(Collectors.toSet()))
                .salesReferenceName(filterOptions.stream()
                        .map(MasterDataFilterOptionProjection::getSalesReferenceName)
                        .filter(Objects::nonNull)
                        .collect(Collectors.toSet()))
                .build();
    }
}
