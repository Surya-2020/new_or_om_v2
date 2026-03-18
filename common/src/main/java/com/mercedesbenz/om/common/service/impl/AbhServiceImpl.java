package com.mercedesbenz.om.common.service.impl;

import com.mercedesbenz.om.common.client.AbhClient;
import com.mercedesbenz.om.common.dto.abh.AbhInquiry;
import com.mercedesbenz.om.common.service.AbhService;
import org.springframework.stereotype.Service;

@Service
public record AbhServiceImpl(AbhClient client) implements AbhService {

    @Override
    public AbhInquiry fetch(String gcApprovalNumber) {
        return client.sendRequest(gcApprovalNumber);
    }

    @Override
    public String getHealth() {
        return client.getHealth();
    }
}



