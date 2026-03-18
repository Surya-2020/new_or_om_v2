package com.mercedesbenz.om.common.service;

import com.mercedesbenz.om.common.entity.SteeringCode;

import java.util.List;

public interface SteeringCodeService {
    boolean isSteeringCode(String code);
    List<SteeringCode> getSteeringCodes();
    List<SteeringCode> createSteeringCodes(String steeringCodes);
    void deleteSteeringCode(SteeringCode steeringCode);
    List<String> findMatchingCodes(List<String> codes);
}
