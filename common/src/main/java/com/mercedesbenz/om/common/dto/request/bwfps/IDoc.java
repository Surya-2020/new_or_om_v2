package com.mercedesbenz.om.common.dto.request.bwfps;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.mercedesbenz.om.common.dto.request.bwfps.e1ed.k.E1edk01;
import com.mercedesbenz.om.common.dto.request.bwfps.e1ed.k.E1edk02;
import com.mercedesbenz.om.common.dto.request.bwfps.e1ed.k.E1edk03;
import com.mercedesbenz.om.common.dto.request.bwfps.e1ed.k.E1edk17;
import com.mercedesbenz.om.common.dto.request.bwfps.e1ed.k.E1edk18;
import com.mercedesbenz.om.common.dto.request.bwfps.e1ed.k.E1edka1;
import com.mercedesbenz.om.common.dto.request.bwfps.e1ed.k.E1edka14;
import com.mercedesbenz.om.common.dto.request.bwfps.e1ed.p.E1edp01;
import com.mercedesbenz.om.common.dto.request.bwfps.e1ed.s.E1eds01;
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
@JsonPropertyOrder({"ediDc40", "e1edk01", "e1edp01"})
public class IDoc {

    @JacksonXmlProperty(isAttribute = true, localName = "BEGIN")
    private final String begin = "1";

    @JsonProperty("EDI_DC40")
    private Edidc40 ediDc40;

    @Valid
    @JsonProperty("E1EDP01")
    private E1edp01 e1edp01;

    @JsonProperty("E1EDK01")
    private E1edk01 e1edk01;

    @JsonProperty("E1EDK14")
    @JacksonXmlElementWrapper(useWrapping = false)
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private List<E1edka14> e1Edka14;

    @JsonProperty("E1EDK03")
    @JacksonXmlElementWrapper(useWrapping = false)
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private List<E1edk03> e1Edk03;

    @JsonProperty("E1EDKA1")
    @JacksonXmlElementWrapper(useWrapping = false)
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private List<E1edka1> e1edka01;

    @JsonProperty("E1EDK02")
    @JacksonXmlElementWrapper(useWrapping = false)
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private List<E1edk02> e1Edk02;

    @JsonProperty("E1EDK17")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private E1edk17 e1Edk17;

    @JsonProperty("E1EDK18")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private E1edk18 e1Edk18;

    @JsonProperty("E1EDS01")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private E1eds01 e1Eds01;
}
