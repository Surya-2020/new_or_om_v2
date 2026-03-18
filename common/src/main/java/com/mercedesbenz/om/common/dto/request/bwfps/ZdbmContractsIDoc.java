package com.mercedesbenz.om.common.dto.request.bwfps;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ZdbmContractsIDoc {
    @JsonProperty("VBEZ")
    private String vbez;
    @JsonProperty("LAUFZEIT")
    private String laufZeit;
    @JsonProperty("LAUFLEIST")
    private String laufLeist;
    @JsonProperty("PCOUNT_U")
    private String pcountU;
    @JsonProperty("KPREIS")
    private Double kpreis;
    @JsonProperty("RATE")
    private Double rate;
    @JsonProperty("SRATE")
    private String srate;
    @JsonProperty("SDIENTSL")
    private String sdientsl;
    @JsonProperty("SRLEVEL")
    private String srlevel;
    @JsonProperty("CURR")
    private String curr;
    @JsonProperty("RW")
    private String rw;
    @JsonProperty("RE_P")
    private String rep;
}
