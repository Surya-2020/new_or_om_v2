package com.mercedesbenz.om.common.service.impl;

import com.mercedesbenz.om.common.repository.PkwEcktypeRepository;
import com.mercedesbenz.om.common.service.PkwEcktypeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public record PkwEcktypeServiceImpl(PkwEcktypeRepository repository) implements PkwEcktypeService {

    @Override
    public boolean existsByEcktype(String ecktype) {
        return repository.existsByEcktype(ecktype);
    }
}
