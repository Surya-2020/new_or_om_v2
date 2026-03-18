package com.mercedesbenz.om.common.dto.abh;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AbhWrapper {
    @JsonProperty("inquiry")
    private AbhInquiry inquiry;
}


