package com.mercedesbenz.om.pub.security.jwt.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Date;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public record Jwt(String sub, boolean active, @JsonProperty("group_type") String groupType,
                  @JsonProperty("client_type") String clientType,
                  @JsonProperty("token_type") String tokenType, long exp, @JsonProperty("client_id") String clientId) {

    public boolean isExpired() {
        return getExp().before(new Date());
    }

    private Date getExp() {
        return new Date(exp * 1_000);
    }
}
