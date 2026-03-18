package com.mercedesbenz.om.common.dto.request.bwfps;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.lang.Nullable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({"bedarfNum", "fzgGroup", "hersteller",
    "upeFzg", "npFzg", "zdbmkText1"
})
public class ZdbmVehicleIDoc {

  @JacksonXmlProperty(isAttribute = true, localName = "SEGMENT")
  private final String segment = "1";

  @JsonProperty("ZDBM_K_TEXT_1")
  private ZdbmKText1 zdbmkText1;
  @JsonProperty("BEDARF_NR")
  private Long bedarfNum;
  @JsonProperty("FZG_GRUPPE")
  private String fzgGroup;
  @NotNull
  @JsonProperty("HERSTELLER")
  private String hersteller;
  @JsonInclude(JsonInclude.Include.NON_NULL)
  @JsonProperty("UPE_FZG")
  private Double upeFzg;
  @JsonInclude(JsonInclude.Include.NON_NULL)
  @JsonProperty("NP_FZG")
  private Double npFzg;
  //    @JsonProperty("MC_EXT")
//    private String mcExt;
  @JsonProperty(value = "LEASFAKTOR", access = JsonProperty.Access.WRITE_ONLY)
  private String leasefaktor;
  @JsonProperty(value = "FAKTOR", access = JsonProperty.Access.WRITE_ONLY)
  private String faktor;
  //    @JsonProperty("RATE")
//    private String rate;
  @Nullable
  @JsonProperty("LIEFDAT")
  @JsonFormat(pattern = "yyyyMMdd")
//    @JsonView(View.BESTLOG.class)
  private LocalDate date;

  @JsonProperty("KENNZ")
  @JsonInclude(JsonInclude.Include.NON_NULL)
  private String kennz;
}
