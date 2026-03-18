package com.mercedesbenz.om.common.service;


import com.mercedesbenz.om.common.dto.SystemStatusDto;

public interface SystemStatusService {

    SystemStatusDto getCurrentSystemStatus();

    void validateSystemStatus();
}
