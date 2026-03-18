package com.mercedesbenz.om.common.service;

import com.mercedesbenz.om.common.entity.Country;
import java.util.List;
import org.springframework.data.domain.Page;

public interface CountryService {

  Page<Country> all(int page, int pageSize);

  Country findById(long id);

  Country findByCountryCode(String countryCode);

  void deleteOrUndoByIds(List<Long> ids, boolean active);

  Country create(Country source);

  Country update(long id, Country source);

  List<Country> createOrUpdate(List<Country> source);

  List<Country> findByIsoCountryCode(String isoCountryCode);
  
  List<String> findAllCountryCode();
}
