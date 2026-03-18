package com.mercedesbenz.om.common.service.impl;

import com.mercedesbenz.om.common.entity.Role;
import com.mercedesbenz.om.common.repository.RoleRepository;
import com.mercedesbenz.om.common.service.RoleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;

@Slf4j
@Service
public record RoleServiceImpl(RoleRepository repository) implements RoleService {
    @Override
    public Set<Role> all() {
        return new HashSet<>(repository.findAll());
    }
}
