package com.mercedesbenz.om.common.repository;

import com.mercedesbenz.om.common.entity.Usr;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<Usr, Long> {
    Optional<Usr> findByLogin(String login);
}
