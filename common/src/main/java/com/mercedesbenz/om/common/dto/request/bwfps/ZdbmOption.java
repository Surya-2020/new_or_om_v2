package com.mercedesbenz.om.common.dto.request.bwfps;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.lang.Nullable;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonPropertyOrder({"zzk0010", "zzk0012", "zz0023",
        "zz0024", "zz0025", "zz0068",
        "preisNach", "zdbmpText1", "zdbmpText2"})
public class ZdbmOption {

    @JacksonXmlProperty(isAttribute = true, localName = "SEGMENT")
    private final String segment = "1";

    @JsonProperty("ZZK0010")
    @Size(max = 1, message = "ZZK0010 code should have max {max} char(s)")
    private String zzk0010;
    @JsonProperty("ZZK0012")
    private String zzk0012;
    @JsonProperty("ZZ0023")
    private String zz0023;
    @JsonProperty("ZZ0024")
    private Double zz0024;
    @JsonProperty("ZZ0025")
    private String zz0025;
    @Nullable
    @Size(max = 1, message = "ZZK0068 code should have max {max} char(s)")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonProperty("ZZ0068")
    private String zz0068;
    @JsonProperty("PREIS_NACH")
    private Double preisNach;
    //    @JsonProperty("LEASFAKTOR")
//    private int leasfaktor;
//    @JsonProperty("FAKTOR")
//    private double faktor;
//    @JsonProperty("RATE")
//    private Double rate;
    @JsonProperty("ZDBM_P_TEXT_1")
    private ZdbmPText1 zdbmpText1;
}
