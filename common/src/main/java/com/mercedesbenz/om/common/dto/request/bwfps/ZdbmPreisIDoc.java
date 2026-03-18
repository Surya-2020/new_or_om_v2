package com.mercedesbenz.om.common.dto.request.bwfps;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class ZdbmPreisIDoc {
    @NotNull
    @JsonProperty("DBM_MOD_PURCPRICE")
    private Double dbmModPurcPrice;
    @JsonProperty("DBM_MOD_PURCPRICE_C")
    private String dbmModPurcPriceC;
    @NotNull
    @JsonProperty("ZDBM_FLEET_NP_FZG")
    private Double zdbmFleetNpFzg;
}
