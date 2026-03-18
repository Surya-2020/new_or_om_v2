package com.mercedesbenz.om.common.service;

import com.mercedesbenz.om.common.OrderAmendmentSessionRequest;
import com.mercedesbenz.om.common.dto.amend.AmendOrderRequest;
import com.mercedesbenz.om.common.dto.amend.OrderRequestId;
import com.mercedesbenz.om.common.dto.ccsconfiguration.WeightDto;
import com.mercedesbenz.om.common.dto.orderamendment.OrderAmendmentConfigOverviewDto;
import com.mercedesbenz.om.common.dto.session.SessionAlternative;
import com.mercedesbenz.om.common.dto.session.SessionAlternatives;
import com.mercedesbenz.om.common.dto.session.SessionChangeOptions;
import com.mercedesbenz.om.common.dto.session.SessionView;

public interface OrderAmendmentSessionService {

	Long init(OrderAmendmentSessionRequest request);

	SessionView retrieve(Long sessionId, String language, boolean buildability);

	long updateConfigurationId(long id, SessionAlternative alternative);

	SessionAlternatives alternatives(long id, SessionChangeOptions options);

	OrderAmendmentConfigOverviewDto getConfigOverview(Long sessionId);

	Long updateDeltaWeight(long id, WeightDto weight);

	Long amendOrder(AmendOrderRequest amendOrderRequest);

	void restoreOrder(OrderRequestId orderRequestId);

	void updateExternalOrderId(AmendOrderRequest amendOrderRequest);
}
