package com.mercedesbenz.om.common.dto.bdi.reply;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
@Getter
@Setter
public class Afab {
    private String command;
    private String commissionNumber;
    private String statusBPP;
    private String statusMPP;
    private String workbox;
    private String booking;
    private String returnCode;
    private String versionNumber;
    private String confirmedProductionMonth;
    private String languageCode;
    private String plantID;
    private String notAmendable;
    @JsonProperty("AFABMessage")
    private List<AFABMessage> afabMessage;
    private String customerNumber;
    @JsonProperty("TOSKey")
    private String tOSKey;
    private String consumingMarket;
    private String totalBodymountingWeight;
    private String totalBodymountingWeightType;
    private boolean dispositiveEqualsProductive;
    private String nextAvailableHandoverDate;
    private String reject;
    private String productionNumber;
    private String annulment;
    private String plantManual;
    private String nationalSalesType;
    private String modelYear;
}
