package com.mercedesbenz.om.common.repository;

import com.mercedesbenz.om.common.entity.PkwEcktype;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PkwEcktypeRepository extends JpaRepository<PkwEcktype, Long> {
    boolean existsByEcktype(String ecktype);
}
