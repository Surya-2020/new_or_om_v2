package com.mercedesbenz.om.common.service;

import com.mercedesbenz.om.common.entity.RolePermission;

import java.util.List;
import java.util.Set;

public interface RolePermissionService {
    List<RolePermission> findByNames(Set<String> name);
}
