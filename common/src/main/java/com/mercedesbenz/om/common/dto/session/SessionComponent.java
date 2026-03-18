package com.mercedesbenz.om.common.dto.session;


import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SessionComponent {
    private String code;
    private String codeType;

    @JsonIgnore
    public String getCodeId() {
        return codeType.concat("-").concat(code);
    }
}