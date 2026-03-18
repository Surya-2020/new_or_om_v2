package com.mercedesbenz.om.common.service;


import com.mercedesbenz.om.common.dto.Model;
import com.mercedesbenz.om.common.dto.page.PageableRequest;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ModelService {

  Optional<Model> loadModelByBaumusterAndNst(long brandId, String language,
      LocalDate configurationDate, String baumuster, String nst);

  List<Model> loadModels(long brandId, String language, LocalDate configurationDate);

  List<Model> loadModels(long brandId, String language, LocalDate configurationDate,
      PageableRequest pageableRequest);

  List<String> getFilterOptions(long brandId, String language, LocalDate configurationDate,
      String columnName);
}
