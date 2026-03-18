package com.mercedesbenz.om.common.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Builder.Default;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class SessionOrderRequest {
    @NotNull
    private Long id;
    @Min(1)
    private int vehiclesToOrder;
    @NotEmpty
    private String language;

    private String comment;
    
    @Default
    private Boolean isBulkOrder=false;

    private List<ExternalOrderId> externalOrderId;
    
    private LocalDate pricingDate;
}

