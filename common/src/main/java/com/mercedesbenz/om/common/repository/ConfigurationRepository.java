package com.mercedesbenz.om.common.repository;

import com.mercedesbenz.om.common.entity.Configuration;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConfigurationRepository extends JpaRepository<Configuration, Long> {
}
