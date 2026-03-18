package com.mercedesbenz.om.common.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import com.mercedesbenz.om.common.entity.DeliveryLocation;
import org.springframework.data.domain.Page;

import com.mercedesbenz.om.common.dto.ApiV1ConstraintsResponse;
import com.mercedesbenz.om.common.dto.PortfolioOptionalCodesDto;
import com.mercedesbenz.om.common.dto.page.PageableRequest;
import com.mercedesbenz.om.common.dto.session.PortfolioCreateOrEditRequest;
import com.mercedesbenz.om.common.entity.MasterData;
import com.mercedesbenz.om.common.enumeration.FileType;
import com.mercedesbenz.om.common.enumeration.MasterDataType;

public interface MasterDataService {

  Page<MasterData> search(long brandId, MasterDataType type, String language, boolean current,
      PageableRequest pageableRequest);

  MasterData findById(long id);

  void delete(List<Long> ids, boolean active, long brandId, MasterDataType type);

  void toggleHidden(long brandId, List<Long> ids);

  boolean validateById(long id);

  void validate();

  MasterData patch(long id, String patch);

  MasterData save(MasterData masterData);

  Set<Integer> years(long brandId);

  List<MasterData> findAllByBrandIdAndTypeAndActiveAndYear(long brandId, MasterDataType type,
      boolean active, LocalDate validFrom, LocalDate validTo);

  List<MasterData> findAllById(List<Long> ids);

  Page<MasterData> findAllByActiveAndCustomerNumber(boolean active, String customerNumber, int page,
      int pageSize, String sort, String direction);

  long generatePortfolioId();

  Set<String> getTemplateNames(long brandId);

  MasterData fetchPortfolioByPortfolioIdAndBrandId(long portfolioId, long brandId);

  MasterData retrieveByPortfolioId(long portfolioId, String customerNumber, String language);

  ApiV1ConstraintsResponse getConstraints(String baumuster, String nst, LocalDate configurationDate,
      LocalDate pricingDate, String salesLevel, String customerNumber, String consumingMarket, LocalDate validFrom, LocalDate validTo);

  Set<String> getPortfolioModelNames(long brandId);

  byte[] export(long brandId, MasterDataType type, String language, boolean current,
      List<Long> ids, FileType fileType, String brandName);

  long getCountByPortfolioModelNameAndValidity(String customerModelName, LocalDate validFrom,
      LocalDate validTo, long brandId, boolean active);

  long getCountByPortfolioModelNameAndValidityPeriod(String customerModelName, LocalDate validFrom,
      LocalDate validTo, long brandId, boolean active);

  List<MasterData> findAllByCustomerModelName(String customerModelName, long brandId);

  List<PortfolioOptionalCodesDto> getOptionalCodes(long brandId);

  MasterData findPortfolioByPortfolioId(long portfolioId);

  void optionalCodeJob();

  List<PortfolioOptionalCodesDto> updateOptionalCodes(
      List<PortfolioOptionalCodesDto> optionalCodes);

  void notify(LocalDate referenceDate, List<Long> ids);

  long editPortfolio(long masterDataId, PortfolioCreateOrEditRequest request);

  List<String> getFilterOptions(long brandId, MasterDataType type, boolean current,
      String columnName);

  Long getExistingBaumusterCount(List<String> baumuster, long brandId);

  List<MasterData> findAllPortfoliosByIds(Set<Long> ids, long brandId);

  void mddNotificationJob();

  MasterData findAllByPortfolioIdAndActive(Long portfolioId, boolean active);
  MasterData findByPortfolioIdAndBrandIdAndActive(Long portfolioId, Long brandId, boolean active);

  void updateMasterData(Long brandId, List<Long> portfolioId);

  MasterData findByDealNumber(String dealNumber);

  MasterData findByPortfolioIdAndBrandIdAndActiveAndType(Long portfolioId, long brandId, boolean active, int typeId);

  long getOnlineCodeConfiguration(String onlineCode,long brandId);

  void updatePortfoliosWithLatestDeliveryLocation(DeliveryLocation deliveryLocation, List<DeliveryLocation> delvList);

  void updatePortfolios(String baumuster,List<DeliveryLocation> delvList,Long brandId);
  
  List<MasterData> getActivePortfoliosForBaumuster(long brandId, String baumuster);
}
