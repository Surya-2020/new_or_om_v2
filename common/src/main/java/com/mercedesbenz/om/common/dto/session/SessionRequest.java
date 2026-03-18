package com.mercedesbenz.om.common.dto.session;

import com.mercedesbenz.om.common.entity.json.TargetCountry;
import com.mercedesbenz.om.common.enumeration.SessionOrigin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SessionRequest {
    @NotEmpty
    private String baumuster;

    @NotEmpty
    private String nst;

    @NotEmpty
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDate configurationDate;

    @NotEmpty
    private List<String> typeRestrictions;

    @NotEmpty
    private String range;

    @NotEmpty
    private String language;

    @NotEmpty
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDate requestDeliveryDate;

    private List<TargetCountry> countryList;

    @NotEmpty
    private String salesReferenceName;

    @NotNull
    private SessionOrigin origin;

    private Long masterDataId;
}
