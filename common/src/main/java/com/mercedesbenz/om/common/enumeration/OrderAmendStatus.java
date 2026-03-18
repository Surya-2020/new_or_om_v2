package com.mercedesbenz.om.common.enumeration;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

@Getter
@RequiredArgsConstructor
public enum OrderAmendStatus {
  AMENDABLE,
  NON_AMENDABLE,
  ALL
}
