package com.mercedesbenz.om.common.repository;

import com.mercedesbenz.om.common.dto.notification.masterdata.MasterDataDto;
import com.mercedesbenz.om.common.entity.MasterData;
import com.mercedesbenz.om.common.enumeration.MasterDataType;
import com.mercedesbenz.om.common.repository.criteria.MasterDataCriteriaRepository;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface MasterDataRepository extends JpaRepository<MasterData, Long>,
    MasterDataCriteriaRepository {

  List<MasterData> findAllByActive(boolean active);

  @Query(value = "select new com.mercedesbenz.om.common.dto.notification.masterdata.MasterDataDto(id, brand, isValid, optionalCodeUpdate, validTo) from MasterData where active=true and type=1")
  List<MasterDataDto> fetchAllActivePortfolios();

  List<MasterData> findByPortfolioIdAndBrand_IdAndParentMasterDataIsNull(long portfolioId,
      long brandId);

  List<MasterData> findAllByActiveEqualsAndIdIn(boolean active, List<Long> list);

  List<MasterData> findByPortfolioIdAndParentMasterDataIsNull(long portfolioId);

  List<MasterData> findAllByTypeAndParentMasterData_Id(long type, long parentMasterDataId);

  List<MasterData> findAllByActiveAndBrand_IdAndTypeAndPortfolioIdIn(boolean active, long brandId,
      int type, Set<Long> ids);

  Optional<MasterData> findTopByPortfolioIdAndActiveAndBrand_Id(long portfolioId, boolean active,
      long brandId);

  boolean existsByDealNumberAndActive(String dealNumber, boolean active);

  @Query(value = """
      select count(*) from order_management.master_data md
      where substring(md.baumuster, 1,4) in (:baumuster)
       and md.brand_id = :brandId
       and md.active = true
      """,
      nativeQuery = true)
  Long countAllByBaumusterAndBrandIdAndActive(@Param("baumuster") List<String> baumuster,
      @Param("brandId") long brandId);

  List<MasterData> findAllByActiveAndBrand_IdAndIdNotAndType(boolean active, long brandId, long id, int typeId);

  List<MasterData> findAllByActiveAndTypeAndParentMasterData_Id(boolean active, int typeId, Long id);

  MasterData findByPortfolioIdAndActive(Long portfolioId, boolean active);
  Optional<MasterData> findByPortfolioIdAndBrandIdAndActive(Long portfolioId, Long brandId, boolean active);

  List<MasterData> findAllByBrandIdAndActive(Long brandId, boolean active);

  List<MasterData> findAllByBrandIdAndActiveAndPortfolioIdIn(Long brandId, boolean active, List<Long> portfolioId);
  
  @Query(value = "SELECT m FROM MasterData m WHERE m.dealNumber = :dealNumber")
  MasterData findByDealNumber(String dealNumber);
  
  MasterData findByPortfolioIdAndBrandIdAndActiveAndType(Long portfolioId, long brandId, boolean active,
			int typeId);

  List<MasterData> findAllByBrandIdAndBaumusterStartingWith(
          Long brandId,
          String baumusterPrefix
  );

  @Query("SELECT m FROM MasterData m WHERE m.brand.id = :brandId " +
         "AND (m.baumuster LIKE CONCAT(:baumusterPrefix1, '%') OR m.baumuster LIKE CONCAT(:baumusterPrefix2, '%'))")
  List<MasterData> findAllByBrandIdAndBaumusterStartingWithTwoPrefixes(
          @Param("brandId") Long brandId,
          @Param("baumusterPrefix1") String baumusterPrefix1,
          @Param("baumusterPrefix2") String baumusterPrefix2
  );

  MasterData findByPortfolioIdAndBrandIdAndType(Long portfolioId, long brandId, int typeId);

  List<MasterData> findAllByBaumusterAndBrandIdAndActive(String baumuster, Long brandId, boolean active);
}
