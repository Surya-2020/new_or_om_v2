package com.mercedesbenz.om.common.service;

import com.mercedesbenz.om.common.dto.ZwangsVerbindungDto;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.dto.rpa.ZwangVerbindungPriceDTO;
import com.mercedesbenz.om.common.entity.ZwangsVerbindung;
import com.mercedesbenz.om.common.enumeration.AbhType;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.springframework.data.repository.query.Param;

public interface ZwangsVerbindungService {

  List<ZwangsVerbindung> findAllByAbhCodeIn(Set<String> ACodes);

  List<ZwangsVerbindung> findAllByAbhId(@Param("abhId") String abhId);

  List<String> findAllABHCodes();

  ZwangsVerbindungDto findByABHCodeAndEmptyMBCode(String abhCode);

  List<ZwangsVerbindungDto> all(long brandId, String query);

  ZwangsVerbindungDto findById(long id);

  void deleteByIds(List<Long> ids);

  ZwangsVerbindungDto create(ZwangsVerbindungDto dto);

  ZwangsVerbindungDto update(long id, ZwangsVerbindungDto dto);

  List<ZwangsVerbindungDto> create(List<ZwangsVerbindungDto> dtos);

  List<ZwangsVerbindungDto> findAll();

  List<ZwangsVerbindungDto> findAllThatMatchBaumuster(String baumuster, LocalDate referenceDate);

  List<ZwangsVerbindungDto> findAllThatMatchBaumusterAndAbhOrderAvailable(String baumuster);

  Optional<ZwangsVerbindung> findByAbhCodeAndMbCodeIsNullThatMatchBaumuster(
      String abhCode, String baumuster);

  List<String> findAllABHCodesByAbhType(AbhType abhType);

  Map<String, Double> findAllByBodyBuilderCriteria(List<String> abhLegacyCodeCodes, AbhType abhType,
      String baumuster, LocalDate requestedDeliveryDate);

  List<String> findMatchedAbhCodes(Set<String> codes, String baumuster);

  boolean isAbhCode(String code);

  boolean isAbhCodeAndOrderNotAvailable(String option, boolean orderAvailable);

  Optional<Double> getN3CodesRelatedPrice(List<VehicleConfigurationEquipmentDto> options,
      LocalDate orderDate, String baumuster);

  List<ZwangVerbindungPriceDTO> getN3CodesRelatedPrices(List<VehicleConfigurationEquipmentDto> options,
      LocalDate orderDate, String baumuster);

  List<ZwangsVerbindungDto> findAllByAbhCodeInValidForOrder(
      Set<String> options, LocalDate localDate, String baumuster);

  List<ZwangsVerbindung> findMatchedEntities(Set<String> codes, String baumuster);

  List<ZwangsVerbindungDto> toggle(List<ZwangsVerbindungDto> dtos);
}
