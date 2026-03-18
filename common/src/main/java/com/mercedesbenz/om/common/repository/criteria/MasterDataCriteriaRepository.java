package com.mercedesbenz.om.common.repository.criteria;

import com.mercedesbenz.om.common.dto.page.PageableRequest;
import com.mercedesbenz.om.common.entity.MasterData;
import com.mercedesbenz.om.common.entity.OrderAmendmentSettings;
import com.mercedesbenz.om.common.enumeration.MasterDataType;
import com.mercedesbenz.om.common.repository.projection.MasterDataFilterOptionProjection;
import com.mercedesbenz.om.common.repository.projection.YearProjection;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface MasterDataCriteriaRepository {

  List<MasterData> findAllByIdOrParentId(List<Long> ids);

  List<MasterData> findAllByBrandIdAndTypeAndActive(long brandId, MasterDataType type,
      boolean active);

  Page<MasterData> findAllByBrandIdAndTypeAndActiveAndQuery(long brandId, MasterDataType type,
      boolean active, PageableRequest pageableRequest);

  List<MasterData> findAllBuildableActiveMasterData(long brandId, MasterDataType type,
      boolean active, boolean isValid);

  Set<YearProjection> findYears(long brandId, boolean active);

  List<MasterData> findAllByBranIdAndTypeAndActiveAndValidFromAndValidTo(long brandId,
      MasterDataType type, boolean active, LocalDate validFrom, LocalDate validTo);

  Page<MasterData> findAllByActiveAndBrandCustomerNumber(boolean active, String customerNumber,
      Pageable pageable);

  List<MasterDataFilterOptionProjection> findAllDistinctBySalesTypeAndBrandIdAndQuery(
      MasterDataType salesType, long brandId, String query, boolean active);

  Long getNextSequenceValue(String sequenceName);

  Set<String> findTemplateNamesByBrandIdAndActive(long brandId, boolean active);

  List<MasterData> findAllByConstraintsRequestAndActive(String baumuster, String nst,
                                                         long brandId, boolean active);

  Set<String> findPortfolioModelNamesByBrandIdAndActiveAndType(long brandId, boolean active,
      int type);

  long getCountByCustomerModelNameAndValidityRangeAndBrandIdAndActive(String customerModelName,
      LocalDate validFrom, LocalDate validTo, long brandId, boolean active);

  long getCountByCustomerModelNameAndValidFromAndValidToAndBrandIdAndActive(
      String customerModelName,
      LocalDate validFrom, LocalDate validTo, long brandId, boolean active);

  Optional<MasterData> findByPortfolioIdAndDate(Long portfolioId, LocalDate date, long brandId,
      boolean active);

  List<MasterData> findAllByCustomerModelName(String customerModelName, long brandId);

  List<String> getDistinctValuesByColumnNameAndMasterDateTypeAndActiveAndBrand_Id(String columnName,
      MasterDataType type,
      boolean current, long brandId);

  List<MasterData> findAllByIdInAndBrandIdAndTypeAndActive(List<Long> ids, long brandId,
      MasterDataType type, boolean current);

  Page<MasterData> getTypeChangePortfolios(MasterData portfolio, long brandId, MasterDataType type,
                                           boolean active, OrderAmendmentSettings orderAmendmentSettings, PageableRequest pageableRequest);

  List<String> getTypeChangeFilters(MasterData portfolio, String columnName, MasterDataType type, boolean active,
                                    long brandId, OrderAmendmentSettings orderAmendmentSettings);
}
