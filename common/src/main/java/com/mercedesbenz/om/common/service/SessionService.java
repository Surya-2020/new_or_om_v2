package com.mercedesbenz.om.common.service;

import com.mercedesbenz.om.common.dto.ccsconfiguration.OnlineCode;
import com.mercedesbenz.om.common.dto.ccsconfiguration.SelectableOptionCodeDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.WeightDto;
import com.mercedesbenz.om.common.dto.request.LineItems;
import com.mercedesbenz.om.common.dto.session.PortfolioCreateOrEditRequest;
import com.mercedesbenz.om.common.dto.session.SessionAlternative;
import com.mercedesbenz.om.common.dto.session.SessionAlternatives;
import com.mercedesbenz.om.common.dto.session.SessionChangeOptions;
import com.mercedesbenz.om.common.dto.session.SessionRequest;
import com.mercedesbenz.om.common.dto.session.SessionView;
import com.mercedesbenz.om.common.entity.BulkOrderDetails;
import com.mercedesbenz.om.common.entity.MasterData;
import com.mercedesbenz.om.common.entity.Session;
import java.time.LocalDate;
import java.util.List;

public interface SessionService {

  long init(long brandId, SessionRequest request);

  long bulkSessionInit(SessionRequest request, BulkOrderDetails detail);

  SessionView retrieve(long id, Long portfolioId, String language, boolean buildability);

  OnlineCode retrieveOnlineCode(long id);

  SessionAlternatives alternatives(long sessionId, SessionChangeOptions options);

  SessionAlternatives buildabilityCheck(long id, LocalDate buildabilityDate);

  Session findById(long id);

  long updateWeight(long id, WeightDto weight);

  long updateConfigurationId(long id, SessionAlternative alternative);

  long option(long id, SelectableOptionCodeDto option);

  long updatePossibleConfiguratorOptions(long id, String toggle, boolean activated,
      List<String> codes);

  long patch(long id, String jsonNode);

  MasterData createPortfolio(long id, Long portfolioId, PortfolioCreateOrEditRequest request);

  MasterData createTemplate(long portfolioId, long sessionId, String templateName);

  MasterData savePortfolio(long id, long portfolioId, LineItems lineItem);
}
