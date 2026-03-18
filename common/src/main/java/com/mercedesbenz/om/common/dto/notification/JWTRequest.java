package com.mercedesbenz.om.common.dto.notification;

import java.io.Serializable;
import java.util.List;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Data
public class JWTRequest implements Serializable {

    private List<String> authorization_group;

    private List<String> scoped_entitlement;

    private String sub;

}
