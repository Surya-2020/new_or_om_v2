package com.mercedesbenz.om.common.repository;
import com.mercedesbenz.om.common.entity.OrderAmendmentSettings;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderAmendmentSettingsRepository extends JpaRepository<OrderAmendmentSettings, Long> {

    OrderAmendmentSettings findByBrand_Id(Long brandId);
}
