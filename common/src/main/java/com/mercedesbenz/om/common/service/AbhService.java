package com.mercedesbenz.om.common.service;

import com.mercedesbenz.om.common.dto.abh.AbhInquiry;

public interface AbhService {
    AbhInquiry fetch(String gcApprovalNumber);
    String getHealth();
}
