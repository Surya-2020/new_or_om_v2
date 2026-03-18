package com.mercedesbenz.om.common.repository;

import com.mercedesbenz.om.common.entity.Country;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface CountryRepository extends JpaRepository<Country, Long> {

@Query(value = "SELECT * FROM country c1 WHERE c1.active = true AND c1.id IN " +
            "(SELECT MIN(c2.id) FROM country c2 WHERE c2.active = true GROUP BY c2.en_country_name)",
            nativeQuery = true)
    Page<Country> findAllByActive(boolean active, Pageable pageable);

  Optional<Country> findByCountryCode(String countryCode);

  List<Country> findAllByActive(boolean active);

  List<Country> findByIsoCountryCode(String isoCountryCode);
  
  @Query(value="Select distinct c.country_code from country c where c.active=true", nativeQuery = true)
  List<String> findAllCountryCode();
}
