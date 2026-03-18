package com.mercedesbenz.om.common.service.impl;

import com.mercedesbenz.om.common.entity.RolePermission;
import com.mercedesbenz.om.common.repository.RolePermissionRepository;
import com.mercedesbenz.om.common.service.RolePermissionService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
public record RolePermissionServiceImpl(RolePermissionRepository repository) implements RolePermissionService {
    @Override
    public List<RolePermission> findByNames(Set<String> name) {
        return repository.findAllByPermission_NameIn(name);
    }
}
