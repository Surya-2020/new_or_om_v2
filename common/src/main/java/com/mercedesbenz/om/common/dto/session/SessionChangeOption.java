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
public class SessionChangeOption {
    private SessionOptionType type;
    private SessionComponent changedComponent;

    @JsonIgnore
    public String getComponent() {
        return type.getType().concat(changedComponent.getCodeId());
    }
}
