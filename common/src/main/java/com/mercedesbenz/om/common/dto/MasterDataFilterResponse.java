package com.mercedesbenz.om.common.dto;


import com.fasterxml.jackson.annotation.JsonInclude;
import com.mercedesbenz.om.common.repository.projection.MasterDataFilterOptionProjection;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class MasterDataFilterResponse {
    private Set<Long> templateId;
    private Set<String> templateName;
    private Set<String> baumuster;
    private Set<String> nst;
    private Set<String> customerModelName;
    private Set<String> salesReferenceName;
    private Set<Double> basePrice;
    private Set<String> configurationDate;
    private Set<String> lastModifiedDate;
    private Set<Range<String>> validityDate;

    public static MasterDataFilterResponse from(List<MasterDataFilterOptionProjection> filterOptions) {
        return MasterDataFilterResponse.builder()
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
                .basePrice(filterOptions.stream()
                        .map(MasterDataFilterOptionProjection::getBasePrice)
                        .filter(Objects::nonNull)
                        .collect(Collectors.toSet()))
                .configurationDate(filterOptions.stream()
                        .filter(Objects::nonNull)
                        .map(MasterDataFilterOptionProjection::getConfigurationDate)
                        .map(LocalDate::toString)
                        .collect(Collectors.toSet()))
                .lastModifiedDate(filterOptions.stream()
                        .filter(Objects::nonNull)
                        .map(MasterDataFilterOptionProjection::getLastModifiedDate)
                        .map(ZonedDateTime::toOffsetDateTime)
                        .map(OffsetDateTime::toString)
                        .collect(Collectors.toSet()))
                .validityDate(filterOptions.stream()
                        .filter(Objects::nonNull)
                        .map(e -> Range.<String>builder()
                                .min(e.getValidFrom().toString())
                                .max(e.getValidTo().toString())
                                .build())
                        .collect(Collectors.toSet()))
                .build();
    }
}
