package com.mercedesbenz.om.common.service;

import com.mercedesbenz.om.common.entity.CesarData;
import com.mercedesbenz.om.common.entity.CesarReplyData;

public interface CesarMessageService {

  void save(CesarReplyData replyData);

  void save(CesarData cesarData);
}
