package com.mercedesbenz.om.common.repository;

import com.mercedesbenz.om.common.entity.ZwangsVerbindung;
import com.mercedesbenz.om.common.enumeration.AbhType;
import com.mercedesbenz.om.common.repository.criteria.ZwangsVerbindungCriteriaRepository;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;

public interface ZwangsVerbindungRepository extends JpaRepository<ZwangsVerbindung, Long>,
    ZwangsVerbindungCriteriaRepository {

  List<ZwangsVerbindung> findByAbhId(@Param("abhId") String abhId);

  List<ZwangsVerbindung> findAllByAbhCodeIn(@Param("ACodes") Set<String> aCodes);

  Optional<ZwangsVerbindung> findTopByAbhCodeAndMbCodeIsNull(String abhCode);

  Optional<ZwangsVerbindung> findTopByAbhCodeAndMbCodeIsNullAndBaumusterInAndActive(String abhCode,
      List<String> baumusterPrefixes, boolean active);

  List<ZwangsVerbindung> findAllByActiveEqualsAndBrandIdAndMbCodeIsNull(boolean active,
      long brandId);

  List<ZwangsVerbindung> findAllByBaumusterInAndActive(List<String> baumusterPrefixes,
      boolean active);

  List<ZwangsVerbindung> findAllByBaumusterInAndActiveAndOrderAvailable(
      List<String> baumusterPrefixes, boolean active, boolean orderAvailable);

  List<ZwangsVerbindung> findAllByAbhTypeAndActive(AbhType abhType, boolean active);

  boolean existsByAbhCode(String code);

  List<ZwangsVerbindung> findAllByAbhCodeInAndActiveAndOfferValidFromNotNullAndOfferValidToNotNullAndMbCodeIsNullAndBaumusterIn(
      Set<String> codes, boolean active, List<String> baumusterPrefixes);

  boolean existsByAbhCodeAndOrderAvailable(String code, boolean orderAvailable);

  List<ZwangsVerbindung> findAllByActive(boolean active);

  List<ZwangsVerbindung> findAllByActiveAndIdNot(boolean active, long id);

  List<ZwangsVerbindung> findAllByAbhTypeIsAndAbhCodeInAndActiveIsTrueAndBaumusterIn(
      AbhType abhType, List<String> codes, List<String> baumusterPrefixes);

  List<ZwangsVerbindung>
  findAllByMbCodeIsNullAndAbhCodeInAndActiveTrueAndOfferValidFromNotNullAndOfferValidToNotNullAndBaumusterIn(
      Set<String> codes, List<String> prefixes);

  List<ZwangsVerbindung> findAllAbhCodesByBrandId(long id);
}
