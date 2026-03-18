package com.mercedesbenz.om.common.repository;

import com.mercedesbenz.om.common.entity.Brand;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import com.mercedesbenz.om.common.entity.enumerated.TransferPath;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface BrandRepository extends JpaRepository<Brand, Long> {

  List<Brand> findAllByActive(boolean active);

  Optional<Brand> findByName(String name);

  Optional<Brand> findByCustomerNumber(String customerNumber);

  List<Brand> findAllByOrganizationCodeIn(Set<String> orgCodes);

  @Query(value = "select nextval(:sequenceName)", nativeQuery = true)
  Integer getNextSequenceValue(@Param("sequenceName") String sequenceName);

  @Modifying
  @Transactional
  @Query(value = "alter sequence :sequenceName restart with :resetTo", nativeQuery = true)
  void resetSequence(@Param("sequenceName") String sequenceName, @Param("resetTo") int resetTo);

  Optional<Brand> findBySub(String sub);

  @Query(value = """
      select b.commission_number_range from order_management.brand b
      where b.id = :id
      """, nativeQuery = true)
  String[] findCommissionNumberRangeById(@Param("id") long id);

  Optional<Brand> findByMatrixFleetCode(String matrixFleetCode);

  @Query(value = """
      select b.name from brand b
      join "order" o on b.id = o.brand_id
      where o.commission_number = :commissionNumber
      """, nativeQuery = true)
  String findBrandNameForCommissionNumber(@Param("commissionNumber") String commissionNumber);

  List<Brand> findByTransferPath(TransferPath transferPath);
}
