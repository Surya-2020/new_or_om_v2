package com.mercedesbenz.om.common.service.impl;

import com.mercedesbenz.om.common.entity.CesarData;
import com.mercedesbenz.om.common.entity.CesarReplyData;
import com.mercedesbenz.om.common.repository.CesarReplicationDataRepository;
import com.mercedesbenz.om.common.repository.CesarResponseRepository;
import com.mercedesbenz.om.common.service.CesarMessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Service
public class CesarMessageServiceImpl implements CesarMessageService {

  private final CesarReplicationDataRepository cesarReplicationRepository;
  private final CesarResponseRepository cesarResponseRepository;

  @Transactional(propagation = Propagation.REQUIRES_NEW)
  @Override
  public void save(CesarReplyData replyData) {
    cesarResponseRepository.save(replyData);
  }

  @Transactional(propagation = Propagation.REQUIRES_NEW)
  @Override
  public void save(CesarData cesarData) {
    cesarReplicationRepository.save(cesarData);
  }
}
