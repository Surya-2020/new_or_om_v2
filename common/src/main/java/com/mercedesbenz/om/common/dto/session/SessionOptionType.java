package com.mercedesbenz.om.common.dto.session;


import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum SessionOptionType {
    ADDED("+"),
    REMOVED("-");

    private final String type;
}