package com.mercedesbenz.om.common.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import com.mercedesbenz.om.common.dto.request.bwfps.IDoc;
import com.mercedesbenz.om.common.dto.request.bwfps.ZdbmKText1;
import com.mercedesbenz.om.common.dto.request.bwfps.ZdbmText2;
import com.mercedesbenz.om.common.dto.request.bwfps.ZdbmVehicleIDoc;
import com.mercedesbenz.om.common.util.OmConstants;
import jakarta.validation.Valid;
import java.text.MessageFormat;
import java.util.Objects;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@JacksonXmlRootElement(localName = "ORDERS02")
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiV1BwfpsOrderRequest {
    @Valid
    @JsonProperty("IDOC")
    private IDoc idoc;

    @JsonIgnore
    public void setTdIdAndErrorMessage(int tdId, String message) {
        if (Objects.isNull(idoc
                .getE1edp01()
                .getZdbmVehicleIDoc())) {
            idoc
                    .getE1edp01()
                    .setZdbmVehicleIDoc(
                            ZdbmVehicleIDoc.builder().build()
                    );
        }

        idoc
                .getE1edp01()
                .getZdbmVehicleIDoc()
                .setZdbmkText1(
                        ZdbmKText1.builder()
                                  .tdId(tdId)
                                  .build()
                );

        idoc
                .getE1edp01()
                .getZdbmVehicleIDoc()
                .getZdbmkText1()
                .setZdbmText2(
                        ZdbmText2.builder()
                                 .tdLine(message)
                                 .build());
    }

    @JsonIgnore
    public void setErrorMessage(String message) {
        var zdbmVehicleIDocDto = idoc
                .getE1edp01()
                .getZdbmVehicleIDoc();

        if (Objects.isNull(zdbmVehicleIDocDto)) {
            idoc
                    .getE1edp01()
                    .setZdbmVehicleIDoc(ZdbmVehicleIDoc.builder()
                            .zdbmkText1(ZdbmKText1.builder()
                                    .zdbmText2(ZdbmText2.builder()
                                            .tdLine(message)
                                            .build())
                                    .build())
                            .build());
        } else {
            if (Objects.isNull(zdbmVehicleIDocDto
                    .getZdbmkText1())) {
                zdbmVehicleIDocDto.setZdbmkText1(ZdbmKText1.builder()
                        .zdbmText2(ZdbmText2.builder()
                                .tdLine(message)
                                .build())
                        .build());
            } else {
                zdbmVehicleIDocDto
                        .getZdbmkText1()
                        .setZdbmText2(ZdbmText2.builder()
                                .tdLine(message)
                                .build());
            }
        }
    }

    @JsonIgnore
    public void setTdIdMessage(int code) {
        var zdbmVehicleIDocDto = idoc
                .getE1edp01()
                .getZdbmVehicleIDoc();

        if (Objects.isNull(zdbmVehicleIDocDto)) {
            idoc
                    .getE1edp01()
                    .setZdbmVehicleIDoc(ZdbmVehicleIDoc.builder()
                            .zdbmkText1(ZdbmKText1.builder()
                                    .tdId(code)
                                    .build())
                            .build());
        } else {
            if (Objects.isNull(zdbmVehicleIDocDto
                    .getZdbmkText1())) {
                zdbmVehicleIDocDto.setZdbmkText1(ZdbmKText1.builder()
                        .tdId(code)
                        .build());
            } else {
                zdbmVehicleIDocDto.getZdbmkText1().setTdId(code);
            }
        }
    }

    @JsonIgnore
    public void addTDLine(String text, String elements) {
        String errorTextWithCodes = MessageFormat.format(text, elements);

        if (Objects.isNull(idoc
                .getE1edp01()
                .getZdbmVehicleIDoc()
                .getZdbmkText1())) {
            setErrorMessage(errorTextWithCodes);
        } else {
            setErrorMessage(idoc
                    .getE1edp01()
                    .getZdbmVehicleIDoc()
                    .getZdbmkText1()
                    .getZdbmText2()
                    .getTdLine() + "; " + errorTextWithCodes);
        }
    }

    @JsonIgnore
    public void setStaticValues() {
        var vehicleIDoc = idoc
                .getE1edp01()
                .getZdbmVehicleIDoc();

        var bedarfNum = idoc
                .getE1edp01()
                .getZdbmVehicleIDoc()
                .getBedarfNum();

        if (vehicleIDoc.getZdbmkText1() == null) {
            vehicleIDoc.setZdbmkText1(ZdbmKText1.builder()
                    .bedarfNr(bedarfNum)
                    .build());
        } else {
            vehicleIDoc.getZdbmkText1().setBedarfNr(bedarfNum);
        }

        idoc
                .getEdiDc40()
                .setMesType(OmConstants.MESTYPE);
    }
}
