package com.mercedesbenz.om.common.repository.projection;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class YearProjection {
    private Integer validFrom;
    private Integer validTo;
}
