package com.mercedesbenz.om.common.dto.request.rmh;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class BaseVehicleOption {
    @NotNull
    private String baseVehicleOptionsCode;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @EqualsAndHashCode.Exclude
    private String baseVehicleOptionsDescription;
    @NotNull
    @Valid
    private Price baseVehicleOptionsPrice;
    @NotNull
    private Boolean discountable;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @EqualsAndHashCode.Exclude
    private List<IncludedOption> includedOptions;
}
