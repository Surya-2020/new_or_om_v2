package com.mercedesbenz.om.common.dto.request.rmh;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Price {
    @NotNull
    private Double amount;
    @NotNull
    private String unit;
}
