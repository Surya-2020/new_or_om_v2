package com.mercedesbenz.om.common.service;

import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.OrderRequestValidation;
import com.mercedesbenz.om.common.mapper.OrderRequestValidationMapper;
import com.mercedesbenz.om.common.repository.OrderRequestValidationRepository;
import com.mercedesbenz.om.common.service.impl.OrderRequestValidationServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static com.mercedesbenz.om.common.util.OmConstants.ACTIVE;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderRequestValidationServiceTest {

    private static final long ID = 111_111L;
    private static final long BRAND_ID = 222_222L;
    private static final String RANGE = "test-range";
    private static final long REQUESTED_DELIVERY_LEAD_TIME = 80L;
    private static final long BUILDABILITY_CHECK_LEAD_TIME = 100L;
    @Mock
    private OrderRequestValidationRepository repository;
    @InjectMocks
    private OrderRequestValidationServiceImpl service;
    @Mock
    private BrandService brandService;

    @Test
    void verifyOrderRequestValidationMapping() {
        var orderRequestValidationEntity = orderRequestValidationMock();

        var dto = OrderRequestValidationMapper.INSTANCE.toDto(orderRequestValidationEntity);
        assertEquals(RANGE, dto.getRange());
        assertEquals(REQUESTED_DELIVERY_LEAD_TIME, dto.getRequestedDeliveryLeadTime());
        assertEquals(BUILDABILITY_CHECK_LEAD_TIME, dto.getBuildabilityCheckLeadTime());
    }

    @Test
    void whenFindAllWithQuery_thenReturnList() {
        when(repository.findAllByActiveEqualsAndBrandIdAndQuery(ACTIVE, BRAND_ID, ""))
                .thenReturn(List.of(orderRequestValidationMock()));
        when(repository.findAllByActiveEqualsAndBrandIdAndQuery(ACTIVE, BRAND_ID, "Query"))
                .thenReturn(new ArrayList<>());

        var dtos1 = service.all(BRAND_ID, "");
        assertFalse(dtos1.isEmpty());
        assertEquals(ID, dtos1.get(0).getId());
        assertEquals(RANGE, dtos1.get(0).getRange());
        assertEquals(REQUESTED_DELIVERY_LEAD_TIME, dtos1.get(0).getRequestedDeliveryLeadTime());
        assertEquals(BUILDABILITY_CHECK_LEAD_TIME, dtos1.get(0).getBuildabilityCheckLeadTime());

        var dtos2 = service.all(BRAND_ID, "Query");
        assertTrue(dtos2.isEmpty());
    }

    @Test
    void whenCreateOrUpdate_thenSaveAll() {
        OrderRequestValidation dto = OrderRequestValidation.builder()
                .id(ID)
                .range(RANGE)
                .requestedDeliveryLeadTime(REQUESTED_DELIVERY_LEAD_TIME)
                .buildabilityCheckLeadTime(BUILDABILITY_CHECK_LEAD_TIME)
                .active(true)
                .brand(Brand.builder()
                        .id(BRAND_ID)
                        .build())
                .build();

        when(brandService.findById(BRAND_ID))
                .thenReturn(Brand.builder().id(BRAND_ID).build());
        when(repository.save(any()))
                .thenReturn(orderRequestValidationMock());

        OrderRequestValidation response = service.createOrUpdate(dto);
        assertEquals(ID, response.getId());
        assertEquals(RANGE, response.getRange());
        assertEquals(REQUESTED_DELIVERY_LEAD_TIME, response.getRequestedDeliveryLeadTime());
        assertEquals(BUILDABILITY_CHECK_LEAD_TIME, response.getBuildabilityCheckLeadTime());
    }

    @Test
    void whenDeleteOne_thenOnlyOneInteractionWithRepo() {
        List<Long> ids = List.of(ID);
        when(repository.findAllById(ids))
                .thenReturn(List.of(orderRequestValidationMock()));

        service.deleteByIds(ids);
        verify(repository, times(1)).findAllById(ids);
        verify(repository, times(1)).saveAll(any());
        verify(repository, never()).deleteAllById(any());
    }

    @Test
    void getTimeSpan_thenValidationRuleFound() {
        when(repository.findByRangeAndBrandIdAndActive(RANGE, BRAND_ID, ACTIVE))
                .thenReturn(Optional.of(orderRequestValidationMock()));

        Long response = service.getTimeSpan(BRAND_ID, RANGE);
        assertEquals(REQUESTED_DELIVERY_LEAD_TIME, response);
    }

    @Test
    void getTimeSpan_thenValidationRuleNotFound() {
        when(repository.findByRangeAndBrandIdAndActive(RANGE, BRAND_ID, ACTIVE))
                .thenReturn(Optional.empty());

        Long response = service.getTimeSpan(BRAND_ID, RANGE);
        assertEquals(0L, response);
    }

    private OrderRequestValidation orderRequestValidationMock() {
        return OrderRequestValidation.builder()
                .id(ID)
                .range(RANGE)
                .requestedDeliveryLeadTime(REQUESTED_DELIVERY_LEAD_TIME)
                .buildabilityCheckLeadTime(BUILDABILITY_CHECK_LEAD_TIME)
                .active(true)
                .brand(Brand.builder().id(BRAND_ID).build())
                .build();
    }
}
