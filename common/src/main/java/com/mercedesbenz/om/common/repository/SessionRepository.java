package com.mercedesbenz.om.common.repository;

import com.mercedesbenz.om.common.entity.Session;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SessionRepository extends JpaRepository<Session, Long> {
}
