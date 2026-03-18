package com.mercedesbenz.om.common.repository;

import com.mercedesbenz.om.common.entity.StockVehicleCommissionNumber;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StockVehicleCommissionNumberRepository extends JpaRepository<StockVehicleCommissionNumber, Long> {

    Optional<StockVehicleCommissionNumber> findByCommissionNumber(String commissionNum);

    Optional<StockVehicleCommissionNumber> findByStockVehicleNumberAndActive(String stockVehicleNumber, boolean active);

    List<StockVehicleCommissionNumber> findAllByBrand_Id(long brandId);

}
