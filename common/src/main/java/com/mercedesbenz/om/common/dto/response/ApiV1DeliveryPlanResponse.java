package com.mercedesbenz.om.common.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiV1DeliveryPlanResponse {
    private int year;
    private List<VolumeByModel> volumesByModel;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class VolumeByModel {
        private String baumuster;
        private String nationalSalesType;
        private String basePrice;
        private String colorCode;
        private int plannedVolume;
        private List<VolumeByMonth> volumesByMonth;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class VolumeByMonth {
        private String month;
        private int volumesPlanned;
        private int orderNumberFrom;
        private int orderNumberTo;
    }
}

