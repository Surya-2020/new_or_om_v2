package com.mercedesbenz.om.common.service;

import com.mercedesbenz.om.common.entity.Country;
import com.mercedesbenz.om.common.exception.EntityNotFoundException;
import com.mercedesbenz.om.common.mapper.CountryMapper;
import com.mercedesbenz.om.common.repository.CountryRepository;
import com.mercedesbenz.om.common.service.impl.CountryServiceImpl;
import com.mercedesbenz.om.common.util.OmConstants;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static com.mercedesbenz.om.common.util.OmConstants.ACTIVE;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@Slf4j
@ExtendWith(MockitoExtension.class)
class CountryServiceTest {

    @Mock
    private CountryRepository countryRepository;
    private static final long ID = 1L;
    private static final String COUNTRY_NAME = "DE";
    private static final String COUNTRY_CODE = "DE";

    @InjectMocks
    private CountryServiceImpl countryService;

    @Test
    void verifyMapping() {
        var country = mock();
        var dto = CountryMapper.INSTANCE.toDto(country);
        assertEquals(country.getCountryName(), dto.getCountryName());
    }

    @Test
    void testAll() {
        int page = 0;
        int pageSize = 10;
        var countryList = List.of(mock());
        var expectedPage = new PageImpl<>(countryList, PageRequest.of(page, pageSize, Sort.by(Sort.Direction.ASC, "en_country_name")), 1);
        when(countryRepository.findAllByActive(ACTIVE, PageRequest.of(page, pageSize, Sort.by(Sort.Direction.ASC, "en_country_name"))))
                .thenReturn(expectedPage);
        var result = countryService.all(page, pageSize);
        assertEquals(expectedPage, result);
        verify(countryRepository).findAllByActive(ACTIVE, PageRequest.of(page, pageSize, Sort.by(Sort.Direction.ASC, "en_country_name")));
    }

    @Test
    void testFindById() {
        var mock = mock();
        when(countryRepository.findById(ID)).thenReturn(Optional.of(mock));
        var result = countryService.findById(ID);
        assertEquals(mock, result);
        verify(countryRepository).findById(ID);
    }

    @Test
    void testFindById_EntityNotFoundException() {
        when(countryRepository.findById(ID)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> countryService.findById(ID));
        verify(countryRepository).findById(ID);
    }

    @Test
    void testDeleteOrUndoByIds() {
        var mock = mock();
        var ids = Collections.singletonList(ID);
        var countryList = Collections.singletonList(mock);
        when(countryRepository.findAllById(ids)).thenReturn(countryList);
        countryService.deleteOrUndoByIds(ids, OmConstants.DISABLED);
        verify(countryRepository).findAllById(ids);
        verify(countryRepository).saveAll(countryList);
        assertNotEquals(ACTIVE, mock.isActive());
    }

    @Test
    void testCreate() {
        var mock = mock();
        when(countryRepository.save(mock)).thenReturn(mock);
        var result = countryService.create(mock);
        assertEquals(mock, result);
        verify(countryRepository).save(mock);
    }

    @Test
    void testUpdate() {
        var mock = mock();
        when(countryRepository.findById(ID)).thenReturn(Optional.of(mock));
        when(countryRepository.save(mock)).thenReturn(mock);
        var result = countryService.update(ID, mock);
        assertEquals(mock, result);
        verify(countryRepository).findById(ID);
        verify(countryRepository).save(mock);
    }

    @Test
    void testUpdate_EntityNotFoundException() {
        var mock = mock();
        when(countryRepository.findById(ID)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> countryService.update(ID, mock));
        verify(countryRepository).findById(ID);
    }

    @Test
    void testCreateOrUpdate() {
        var source = List.of(mock());
        when(countryRepository.saveAll(source)).thenReturn(source);
        var result = countryService.createOrUpdate(source);
        assertEquals(source, result);
        verify(countryRepository).saveAll(source);
    }

    private Country mock() {
        return Country.builder()
                .id(ID)
                .active(ACTIVE)
                .countryCode(COUNTRY_CODE)
                .countryName(COUNTRY_NAME)
                .build();
    }
}
