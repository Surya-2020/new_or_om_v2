package com.mercedesbenz.om.common.repository;

import com.mercedesbenz.om.common.entity.RolePermission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Set;

public interface RolePermissionRepository extends JpaRepository<RolePermission, Long> {
    List<RolePermission> findAllByPermission_NameIn(Set<String> permissions);
}