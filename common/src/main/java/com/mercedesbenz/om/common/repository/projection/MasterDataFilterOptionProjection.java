package com.mercedesbenz.om.common.repository.projection;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.ZonedDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MasterDataFilterOptionProjection {
    private Long id;
    private String name;
    private String baumuster;
    private String nst;
    private String customerModelName;
    private String salesReferenceName;
    private Double basePrice;
    private LocalDate configurationDate;
    private ZonedDateTime lastModifiedDate;
    private LocalDate validFrom;
    private LocalDate validTo;
}
