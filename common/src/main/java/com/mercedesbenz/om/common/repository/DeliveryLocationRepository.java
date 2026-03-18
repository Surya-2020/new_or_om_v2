package com.mercedesbenz.om.common.repository;

import com.mercedesbenz.om.common.entity.DeliveryLocation;
import com.mercedesbenz.om.common.repository.criteria.DeliveryLocationCriteriaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface DeliveryLocationRepository extends JpaRepository<DeliveryLocation, Long>, DeliveryLocationCriteriaRepository {
    Page<DeliveryLocation> findAllByActiveAndBrandId(boolean active, long brandId, Pageable pageable);

    List<DeliveryLocation> findAllByBrandIdAndActiveAndBaumusterStartingWith( long brandId, boolean active, String baumuster);

    Optional<DeliveryLocation> findTopByTosKeyAndBrandIdAndBaumusterAndActiveOrderByCreatedDateDesc(String tosKey, long brandId, String baumuster, boolean active);

    DeliveryLocation findFirstByBrandIdAndActiveTrue( long brandId);

    Long countByBaumusterAndBrandIdAndActive(String baumuster, Long brandId, boolean active);
    
    @Query("SELECT d FROM DeliveryLocation d WHERE d.brand.id = :brandId " +
           "AND d.active = true " +
           "AND d.baumuster LIKE CONCAT(:baumusterPrefix, '%') " +
           "AND d.name IS NOT NULL AND d.name <> ''")
    List<DeliveryLocation> findAllByBrandIdAndActiveTrueAndBaumusterStartingWithAndNameIsNotNull(
            @Param("brandId") Long brandId,
            @Param("baumusterPrefix") String baumusterPrefix
    );
    
    
    @Query("SELECT d FROM DeliveryLocation d WHERE d.brand.id = :brandId " +
            "AND d.active = true " +
            "AND (d.baumuster LIKE CONCAT(:baumusterPrefix1, '%') OR d.baumuster LIKE CONCAT(:baumusterPrefix2, '%') )" +
            "AND d.name IS NOT NULL AND d.name <> ''")
     List<DeliveryLocation> findAllByBrandIdAndActiveTrueAndBaumusterStartingWith2Prefixes(
             @Param("brandId") Long brandId,
             @Param("baumusterPrefix1") String baumusterPrefix1, @Param("baumusterPrefix2") String baumusterPrefix2
     );
}
