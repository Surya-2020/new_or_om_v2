package com.mercedesbenz.om.common.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.mercedesbenz.om.common.util.OmConstants;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.Objects;

import static com.mercedesbenz.om.common.util.OmConstants.DEFAULT_LANGUAGE;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class MasterDataOrderRequest {
    @NotNull
    private Long masterDataId;
    @Builder.Default
    private String language = DEFAULT_LANGUAGE;
    @NotBlank
    private String targetCountry;
    @NotNull
    @JsonFormat(pattern = OmConstants.YYYY_MM_DD)
    private LocalDate requestedDeliveryDate;
    @Min(1)
    private Integer vehiclesToOrder;

    public Integer getVehiclesToOrder() {
        return Objects.requireNonNullElse(vehiclesToOrder, 1);
    }
}
