package com.mercedesbenz.om.common.dto.request.bwfps.e1ed.p;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.mercedesbenz.om.common.dto.request.bwfps.ZdbmContractsIDoc;
import com.mercedesbenz.om.common.dto.request.bwfps.ZdbmOption;
import com.mercedesbenz.om.common.dto.request.bwfps.ZdbmPreisIDoc;
import com.mercedesbenz.om.common.dto.request.bwfps.ZdbmVehicleIDoc;
import com.mercedesbenz.om.common.dto.request.bwfps.Zdbmekpod;
import jakarta.validation.Valid;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonPropertyOrder({"posex", "zdbmVehicleIDoc",
        "zdbmEkpoIdoc", "zdbmOptionsIdoc"})
public class E1edp01 {

    @JacksonXmlProperty(isAttribute = true, localName = "SEGMENT")
    private final String segment = "1";

    @Valid
    @JsonProperty("ZDBM_VEHICLE_IDOC")
    private ZdbmVehicleIDoc zdbmVehicleIDoc;

    @JsonProperty("ZDBM_EKPO_IDOC")
    private Zdbmekpod zdbmEkpoIdoc;

    @Valid
    @JsonProperty("ZDBM_OPTIONS_IDOC")
    @JacksonXmlElementWrapper(useWrapping = false)
    private List<ZdbmOption> zdbmOptionsIdoc;

    @JsonProperty("POSEX")
    private Integer posex;

    @JsonProperty("ACTION")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String action;
    @JsonProperty("PSTYP")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String pstyp;
    @JsonProperty("KZABS")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String kzabs;
    @JsonProperty("MENGE")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String menge;
    @JsonProperty("MENEE")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String menee;
    @JsonProperty("BMNG2")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String bmng2;
    @JsonProperty("PMENE")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String pmene;
    @JsonProperty("VPREI")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String vprei;
    @JsonProperty("PREINH")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String preinh;
    @JsonProperty("NETWR")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String netwr;
    @JsonProperty("GEWEI")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String gewei;
    @JsonProperty("MATKL")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String matkl;
    @JsonProperty("BPUMN")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String brumn;
    @JsonProperty("BPUMZ")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String brumz;
    @JsonProperty("ZDBM_CONTRACTS_IDOC")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private ZdbmContractsIDoc zdbmContractsIDoc;
    @Valid
    @JsonProperty("ZDBM_PREIS_IDOC")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private ZdbmPreisIDoc zdbmPreisIDoc;
    @JsonProperty("E1EDP20")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private E1edp20 e1Edp20;
    @JsonProperty("E1EDPA1")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private E1edpa1 e1Edpa1;
    @JsonProperty("E1EDP19")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private E1edp19 e1Edp19;
    @JsonProperty("E1EDPT1")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private E1edpt1 e1Edpt1;
}


