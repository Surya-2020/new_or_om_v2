package com.mercedesbenz.om.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.mercedesbenz.om.common.swagger.dto.constraint.response.ContextCO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(value = JsonInclude.Include.NON_NULL)
public class ApiV1ConstraintsResponse {
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "Contextual details about the configuration.", implementation = ContextCO.class)
    private Context context;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 255, description = "Minimal string that identifies a model.", example = "91004013_R5B")
    private String modelId;
    @Schema(description = "List of constraints")
    private List<Constraint> constraints;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class Context {
        private Market market;
        private String salesLevel;
        private String configurationDate;
        private String pricingDate;
        private String mdsCreator;

        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        @JsonInclude(JsonInclude.Include.NON_NULL)
        public static class Market {
            private String country;
            private String marketId;
            private String language;
        }
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class Constraint {
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 255, description = "ID of the relevant component", example = "BH1")
        private String componentCode;
        @Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, description = "List of code constraints", example = "['Z4H']")
        private List<String> codeConstraints;
        @Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, description = "List of price constraints")
        private List<PriceConstraint> priceConstraints;
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 255, description = "Validation condition of the particular component code", example = "{true}")
        private String validationConstraints;
        @Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, maxLength = 255, description = "Details on standard status of particular component code", example = "(Z6G/Z7G/Z8G)+-P2F")
        private String standardConstraints;

        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        @JsonInclude(JsonInclude.Include.NON_NULL)
        public static class PriceConstraint {
            @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "Net price of component code for the constraint", example = "277.0")
            private double netPrice;
            @Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, maxLength = 255, description = "The constraint for which the net price incurs", example = "-CM9")
            private String constraint;
        }
    }
}

