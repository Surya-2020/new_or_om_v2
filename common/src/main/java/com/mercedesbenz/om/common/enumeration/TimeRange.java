package com.mercedesbenz.om.common.enumeration;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum TimeRange {
    COMPLETE("COMPLETE"),
    MONTHLY("MONTHLY");

    private final String timeRange;
}
