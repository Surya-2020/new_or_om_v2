package com.mercedesbenz.om.common.service.impl;

import static com.mercedesbenz.om.common.util.OmConstants.ACTIVE;

import com.mercedesbenz.om.common.entity.Country;
import com.mercedesbenz.om.common.exception.EntityNotFoundException;
import com.mercedesbenz.om.common.repository.CountryRepository;
import com.mercedesbenz.om.common.service.CountryService;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public record CountryServiceImpl(CountryRepository repository) implements CountryService {

    @Override
    public Page<Country> all(int page, int pageSize) {
        return repository.findAllByActive(ACTIVE, PageRequest.of(page, pageSize, Sort.by(Sort.Direction.ASC, "en_country_name")));
    }

    @Override
    public Country findById(long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(id));
    }

    @Override
    public Country findByCountryCode(String countryCode) {
        return repository.findByCountryCode(countryCode)
                .orElseThrow(() -> new EntityNotFoundException(countryCode + " country"));
    }

    @Override
    public void deleteOrUndoByIds(List<Long> ids, boolean active) {
        var models = repository.findAllById(ids);
        models.forEach(country -> country.setActive(active));
        repository.saveAll(models);
    }

    @Override
    public Country create(Country source) {
        return repository.save(source);
    }

    @Override
    public Country update(long id, Country source) {
        source.setId(findById(id).getId());
        return repository.save(source);
    }

    @Override
    public List<Country> createOrUpdate(List<Country> source) {
        return repository.saveAll(source);
    }

	@Override
	public List<Country> findByIsoCountryCode(String isoCountryCode) {
		 return repository.findByIsoCountryCode(isoCountryCode);
	}

	@Override
	public List<String> findAllCountryCode() {	
		return repository.findAllCountryCode();
	}
	

}
