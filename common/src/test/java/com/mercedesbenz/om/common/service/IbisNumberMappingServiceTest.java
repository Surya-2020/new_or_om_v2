package com.mercedesbenz.om.common.service;

import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.IbisNumberMapping;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.entity.enumerated.Color;
import com.mercedesbenz.om.common.exception.EntityNotFoundException;
import com.mercedesbenz.om.common.exception.IbisNumberExistsException;
import com.mercedesbenz.om.common.repository.IbisNumberMappingRepository;
import com.mercedesbenz.om.common.repository.OrderRepository;
import com.mercedesbenz.om.common.service.impl.IbisNumberMappingServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.Collections;
import java.util.Optional;

import static com.mercedesbenz.om.common.util.OmConstants.ACTIVE;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IbisNumberMappingServiceTest {
    @Mock
    private OrderRepository orderRepository;
    @Mock
    private IbisNumberMappingRepository repository;
    @InjectMocks
    private IbisNumberMappingServiceImpl service;

    private static final long BRAND_ID = 3L;
    private static final long IBIS_NUMBER_MAPPING_ID = 1L;
    private static final String BRAND_NAME = "BWFPS";
    private IbisNumberMapping ibisNumberMapping;

    @BeforeEach
    void setUp() {
        var brand = Brand.builder()
                .id(BRAND_ID)
                .name(BRAND_NAME)
                .active(true)
                .build();
        ibisNumberMapping = IbisNumberMapping.builder()
                .id(IBIS_NUMBER_MAPPING_ID)
                .brand(brand)
                .active(ACTIVE)
                .build();
    }

    @Test
    void testAll() {
        var ibisNumberMappingList = Collections.singletonList(ibisNumberMapping);
        when(repository.findAllByActiveEqualsAndBrandId(ACTIVE, BRAND_ID))
                .thenReturn(ibisNumberMappingList);
        var result = service.all(BRAND_ID);
        assertEquals(ibisNumberMappingList.get(0).getIbisNumber(), result.get(0).getIbisNumber());
        verify(repository).findAllByActiveEqualsAndBrandId(ACTIVE, BRAND_ID);
    }

    @Test
    void testFindById() {
        when(repository.findById(IBIS_NUMBER_MAPPING_ID)).thenReturn(Optional.of(ibisNumberMapping));
        var result = service.findById(IBIS_NUMBER_MAPPING_ID);
        assertEquals(ibisNumberMapping, result);
        verify(repository).findById(IBIS_NUMBER_MAPPING_ID);
    }

    @Test
    void testFindById_EntityNotFoundException() {
        when(repository.findById(IBIS_NUMBER_MAPPING_ID)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> service.findById(IBIS_NUMBER_MAPPING_ID));
        verify(repository).findById(IBIS_NUMBER_MAPPING_ID);
    }

    @Test
    void testDeleteByIds() {
        var ids = Collections.singletonList(IBIS_NUMBER_MAPPING_ID);
        var ibisNumberMappingList = Collections.singletonList(ibisNumberMapping);
        when(repository.findAllById(ids)).thenReturn(ibisNumberMappingList);

        service.deleteByIds(ids);

        verify(repository).findAllById(ids);
        verify(repository).saveAll(ibisNumberMappingList);
        assertNotEquals(ACTIVE, ibisNumberMapping.getActive());
    }

    @Test
    void testUpdate_EntityNotFoundException() {
        var id = 2L;
        when(repository.findById(id)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> service.update(id, ibisNumberMapping));
        verify(repository).findById(id);
    }

    @Test
    void testAssignMethod() {
        var validFrom = LocalDate.now().minusDays(10);
        var validTo = LocalDate.now().plusDays(10);
        var brand = Brand.builder()
                .id(BRAND_ID)
                .name(BRAND_NAME)
                .active(true)
                .build();
        var ibisNumberMapping = IbisNumberMapping.builder()
                .id(IBIS_NUMBER_MAPPING_ID)
                .portfolioModelName("ModelA")
                .ibisNumber("IBIS123")
                .validFrom(validFrom)
                .validTo(validTo)
                .maximumVehicleLimit(10)
                .vehiclesLeft(5)
                .active(true)
                .brand(brand)
                .build();
        Order order = Order.builder()
                .id(1L)
                .customerModelName("ModelA")
                .build();
        order.setCreatedDate(ZonedDateTime.now().minusDays(5));

        when(orderRepository.findAllByIbisNumberMappingCriteria(BRAND_NAME, true, Color.RED))
                .thenReturn(Collections.singletonList(order));
        when(repository.findAllAvailableByBrand(true, BRAND_NAME))
                .thenReturn(Collections.singletonList(ibisNumberMapping));

        service.assign();

        verify(orderRepository).findAllByIbisNumberMappingCriteria(BRAND_NAME, true, Color.RED);
        verify(repository).findAllAvailableByBrand(true, BRAND_NAME);
        assertEquals("IBIS123", order.getIbisNumber());
        assertEquals(4, ibisNumberMapping.getVehiclesLeft());
    }

    @Test
    void testCreateIbisNumberMapping_ThrowsIbisNumberExistsException() {
        when(repository.findByIbisNumber(ibisNumberMapping.getIbisNumber()))
                .thenReturn(Optional.of(ibisNumberMapping));
        assertThrows(IbisNumberExistsException.class, () -> service.create(ibisNumberMapping));
        verify(repository).findByIbisNumber(ibisNumberMapping.getIbisNumber());
        verify(repository, never()).save(any(IbisNumberMapping.class));
    }


}
