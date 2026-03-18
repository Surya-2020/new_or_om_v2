package com.mercedesbenz.om.common.service;

import static com.mercedesbenz.om.common.util.OmConstants.ACTIVE;
import static com.mercedesbenz.om.common.util.OmConstants.BWFPS;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.PriceProtection;
import com.mercedesbenz.om.common.entity.enumerated.PricingDate;
import com.mercedesbenz.om.common.exception.PriceProtectionDuplicateValidationException;
import com.mercedesbenz.om.common.exception.PriceProtectionOverlappingValidationException;
import com.mercedesbenz.om.common.mapper.PriceProtectionMapper;
import com.mercedesbenz.om.common.repository.PriceProtectionRepository;
import com.mercedesbenz.om.common.service.impl.PriceProtectionServiceImpl;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PriceProtectionServiceTest {

    private static final long ID = 111_111L;
    private static final long BRAND_ID = 222_222L;
    private static final LocalDate PRICE_PROTECTION_START = LocalDate.of(2023, 1, 1);
    private static final Integer PRICE_PROTECTION_PERIOD = 80;
    private static final String REFERENCE_DATE = "Requested Delivery Date";
    @Mock
    private PriceProtectionRepository repository;
    @InjectMocks
    private PriceProtectionServiceImpl service;
    @Mock
    private BrandService brandService;

    @Test
    void verifyPriceProtectionMapping() {
        var priceProtectionEntity = priceProtectionMock();

        var dto = PriceProtectionMapper.INSTANCE.toDto(priceProtectionEntity);
        assertEquals(priceProtectionEntity.getPriceProtectionStart().toString(), dto.getPriceProtectionStart());
        assertEquals(priceProtectionEntity.getPriceProtectionEnd().toString(), dto.getPriceProtectionEnd());
        assertEquals(priceProtectionEntity.getReferenceDate(), dto.getReferenceDate());
        assertEquals(priceProtectionEntity.getPriceProtectionPeriod(), dto.getPriceProtectionPeriod());
    }

    @Test
    void whenFindAllWithQuery_thenReturnList_Case1() {
        var pricingDate = PricingDate.ORDER_DATE;
        when(repository.findAllByActiveEqualsAndBrandIdAndQuery(ACTIVE, BRAND_ID, ""))
                .thenReturn(List.of(priceProtectionMock()));
        when(brandService.findById(BRAND_ID))
                .thenReturn(Brand.builder().pricingDate(pricingDate).build());
        var response = service.all(BRAND_ID, "");
        assertEquals(pricingDate.getDate(), response.getPricingDate());
        assertFalse(response.getPriceProtectionList().isEmpty());
        assertEquals(ID, response.getPriceProtectionList().get(0).getId());
        assertEquals(PRICE_PROTECTION_START.toString(), response.getPriceProtectionList().get(0).getPriceProtectionStart());
    }

    @Test
    void whenFindAllWithQuery_thenReturnList_Case2(){
        var pricingDate = PricingDate.ORDER_DATE;
        when(brandService.findById(BRAND_ID))
                .thenReturn(Brand.builder().pricingDate(pricingDate).build());
        when(repository.findAllByActiveEqualsAndBrandIdAndQuery(ACTIVE, BRAND_ID, "Query"))
                .thenReturn(new ArrayList<>());
        var response = service.all(BRAND_ID, "Query");
        assertEquals(pricingDate.getDate(), response.getPricingDate());
        assertTrue(response.getPriceProtectionList().isEmpty());
    }

    @Test
    void updatePricingDateDefaultSettingsTest(){
        var brand = Brand.builder()
                .pricingDate(PricingDate.ORDER_DATE)
                .build();
        when(brandService.findById(BRAND_ID))
                .thenReturn(brand);
        when(brandService.updatePricingDate(any()))
                .thenReturn(brand);

        service.updatePricingDateDefaultSettings(BRAND_ID, PricingDate.REQUESTED_DELIVERY_DATE.getDate());
        var brandCaptor = ArgumentCaptor.forClass(Brand.class);
        verify(brandService, times(1))
                .updatePricingDate(brandCaptor.capture());
        assertEquals(PricingDate.REQUESTED_DELIVERY_DATE,
                brandCaptor.getValue().getPricingDate());
    }

    @Test
    void whenFindOneById_thenReturnOne() {
        when(repository.findById(ID))
                .thenReturn(Optional.of(
                        priceProtectionMock()));

        var dto = service.findById(ID);
        assertEquals(ID, dto.getId());
        assertEquals(PRICE_PROTECTION_START, dto.getPriceProtectionStart());
    }

    @Test
    void whenCreateOne_thenReturnCreated() {
        when(brandService.findById(BRAND_ID))
                .thenReturn(Brand.builder().id(BRAND_ID).build());
        when(repository.save(any()))
                .thenReturn(priceProtectionMock());

        var created = service.create(priceProtectionMock());
        assertEquals(ID, created.getId());
        assertEquals(PRICE_PROTECTION_START, created.getPriceProtectionStart());
    }

    @Test
    void whenUpdateOne_thenReturnUpdated() {
        when(repository.findById(ID))
                .thenReturn(Optional.of(priceProtectionMock()));
        when(brandService.findById(BRAND_ID))
                .thenReturn(Brand.builder().id(BRAND_ID).build());
        when(repository.save(any()))
                .thenReturn(priceProtectionMock());

        var updated = service.update(ID, priceProtectionMock());
        assertEquals(ID, updated.getId());
        assertEquals(PRICE_PROTECTION_START, updated.getPriceProtectionStart());
    }

    @Test
    void whenCreateOrUpdate_Success() {
        var brand = Brand.builder()
                .id(BRAND_ID)
                .build();
        var today = LocalDate.now();
        var newPriceProtection = PriceProtection.builder()
                .priceProtectionStart(today)
                .priceProtectionEnd(today.plusDays(PRICE_PROTECTION_PERIOD))
                .priceProtectionPeriod(PRICE_PROTECTION_PERIOD)
                .referenceDate(REFERENCE_DATE)
                .brand(brand)
                .build();

        when(repository.findAllByActiveEqualsAndBrandId(ACTIVE, BRAND_ID))
                .thenReturn(new ArrayList<>());
        when(brandService.findById(BRAND_ID))
                .thenReturn(brand);
        when(repository.saveAll(any()))
                .thenReturn(List.of(newPriceProtection));

        var newPriceProtections = List.of(newPriceProtection);
        var response = service.createOrUpdate(newPriceProtections);
        assertEquals(PRICE_PROTECTION_PERIOD, response.get(0).getPriceProtectionPeriod());
    }

    @Test
    void whenCreateOrUpdate_DuplicateFound() {
        var existingPriceProtection = priceProtectionMock();
        var newPriceProtection = priceProtectionMock();
        newPriceProtection.setId(null);
        when(repository.findAllByActiveEqualsAndBrandId(ACTIVE, BRAND_ID))
                .thenReturn(List.of(existingPriceProtection));

        var newPriceProtections = List.of(newPriceProtection);
        var exception = assertThrows(PriceProtectionDuplicateValidationException.class, () ->
                service.createOrUpdate(newPriceProtections)
        );
        assertEquals("Duplicate values found. Please provide unique values.", exception.getMessage());
    }

    @Test
    void whenCreateOrUpdate_OverlappingFound() {
        var existingPriceProtection = priceProtectionMock();
        var newPriceProtection = PriceProtection.builder()
                .id(null)
                .priceProtectionStart(PRICE_PROTECTION_START.minusDays(1L))
                .priceProtectionEnd(PRICE_PROTECTION_START.plusDays(PRICE_PROTECTION_PERIOD))
                .priceProtectionPeriod(PRICE_PROTECTION_PERIOD)
                .referenceDate(REFERENCE_DATE)
                .brand(Brand.builder()
                        .id(BRAND_ID)
                        .build())
                .build();
        newPriceProtection.setId(null);
        when(repository.findAllByActiveEqualsAndBrandId(ACTIVE, BRAND_ID))
                .thenReturn(List.of(existingPriceProtection));

        var newPriceProtections = List.of(newPriceProtection);
        var exception = assertThrows(PriceProtectionOverlappingValidationException.class, () ->
                service.createOrUpdate(newPriceProtections)
        );
        assertEquals("Price Protection period is overlapping with existing entry", exception.getMessage());
    }

    @Test
    void whenDeleteOne_thenOnlyOneInteractionWithRepo() {
        List<Long> ids = List.of(ID);
        when(repository.findAllById(ids))
                .thenReturn(List.of(priceProtectionMock()));

        service.deleteByIds(ids);
        verify(repository, times(1)).findAllById(ids);
        verify(repository, times(1)).saveAll(any());
        verify(repository, never()).deleteAllById(any());
    }

    @Test
    void findByBrandIdTest() {
        var priceProtection = priceProtectionMock();
        when(repository.findAllByActiveEqualsAndBrandId(ACTIVE, BRAND_ID))
                .thenReturn(List.of(priceProtection));
        var response = service.findByBrandId(BRAND_ID);
        assertEquals(priceProtection.getPriceProtectionStart(), response.getPriceProtectionStart());
        assertEquals(priceProtection.getPriceProtectionEnd(), response.getPriceProtectionEnd());
        assertEquals(priceProtection.getPriceProtectionPeriod(), response.getPriceProtectionPeriod());
        assertEquals(priceProtection.getReferenceDate(), response.getReferenceDate());
        assertEquals(priceProtection.getBrand(), response.getBrand());
    }

    @Test
    void getPricingDate_NoPriceProtection_isBwfps() {
        var brand = mock(Brand.class);
        var requestedDeliveryDate = LocalDate.now();
        var orderDate = LocalDate.now().plusDays(10L);

        when(brand.getName())
                .thenReturn("Test-Brand");
        when(brand.getPricingDate())
                .thenReturn(PricingDate.ORDER_DATE);
        when(repository.findLatestByActiveEqualsAndBrandName(ACTIVE, "Test-Brand"))
                .thenReturn(Optional.empty());
        var response = service.getPricingDate(brand, requestedDeliveryDate, orderDate);
        assertEquals(orderDate, response);
    }

    @Test
    void getPricingDate_NoPriceProtection_isNotBwfps() {
        var brand = mock(Brand.class);
        var requestedDeliveryDate = LocalDate.now().plusDays(10L);
        var orderDate = LocalDate.now();

        when(brand.getName())
                .thenReturn("Test-Brand");
        when(brand.getPricingDate())
                .thenReturn(PricingDate.REQUESTED_DELIVERY_DATE);
        when(repository.findLatestByActiveEqualsAndBrandName(ACTIVE, "Test-Brand"))
                .thenReturn(Optional.empty());
        var response = service.getPricingDate(brand, requestedDeliveryDate, orderDate);
        assertEquals(requestedDeliveryDate, response);
    }

    @Test
    void getPricingDate_WithPriceProtectionMissingMandatoryFieldsException() {
        var brand = mock(Brand.class);
        var date = LocalDate.now();
        var priceProtection = priceProtectionMock();
        priceProtection.setReferenceDate(null);

        when(brand.getName())
                .thenReturn("Test-Brand");
        when(brand.getPricingDate())
                .thenReturn(PricingDate.REQUESTED_DELIVERY_DATE);
        when(repository.findLatestByActiveEqualsAndBrandName(ACTIVE, "Test-Brand"))
                .thenReturn(Optional.of(priceProtection));
        var exception = assertThrows(IllegalArgumentException.class, () ->
                service.getPricingDate(brand, date, date)
        );
        assertEquals("Price Protection is missing mandatory fields", exception.getMessage());
    }


    @Test
    void getPricingDate_WithPriceProtection_NotFallingInPriceProtectionPeriod() {
        var brand = mock(Brand.class);
        var requestedDeliveryDate = LocalDate.now();
        var orderDate = LocalDate.now().plusDays(10L);
        var priceProtection = priceProtectionMock();
        priceProtection.setReferenceDate("Order Date");

        when(brand.getName())
                .thenReturn("Test-Brand");
        when(brand.getPricingDate())
                .thenReturn(PricingDate.ORDER_DATE);
        when(repository.findLatestByActiveEqualsAndBrandName(ACTIVE, "Test-Brand"))
                .thenReturn(Optional.of(priceProtection));
        var response = service.getPricingDate(brand, requestedDeliveryDate, orderDate);
        assertEquals(orderDate, response);
    }

    @Test
    void getPricingDate_WithPriceProtection_FallingInPriceProtectionPeriod() {
        var brand = mock(Brand.class);
        var requestedDeliveryDate = LocalDate.now();
        var orderDate = PRICE_PROTECTION_START.plusDays(1L);

        var priceProtection = priceProtectionMock();
        priceProtection.setReferenceDate("Order Date");

        when(brand.getName())
                .thenReturn("Test-Brand");
        when(brand.getPricingDate())
                .thenReturn(PricingDate.REQUESTED_DELIVERY_DATE);
        when(repository.findLatestByActiveEqualsAndBrandName(ACTIVE, "Test-Brand"))
                .thenReturn(Optional.of(priceProtection));
        var response = service.getPricingDate(brand, requestedDeliveryDate, orderDate);
        assertEquals(PRICE_PROTECTION_START.minusDays(1L), response);
    }


    @Test
    void getPriceProtectionDetails_PriceProtection_NotMaintained() {
        var brand = mock(Brand.class);
        var requestedDeliveryDate = LocalDate.now();
        var orderDate = LocalDate.now().plusDays(1L);

        when(brand.getName())
                .thenReturn(BWFPS);
        when(brand.getPricingDate())
                .thenReturn(PricingDate.ORDER_DATE);
        when(repository.findLatestByActiveEqualsAndBrandName(ACTIVE, BWFPS))
                .thenReturn(Optional.empty());
        var response = service.getPriceProtectionDetails(brand, requestedDeliveryDate, orderDate);
        assertEquals(orderDate.toString(), response.getPricingDate());
        assertNull(response.getPriceProtectionStart());
        assertNull(response.getPriceProtectionEnd());
    }

    @Test
    void getPriceProtectionDetails_PriceProtection_Maintained() {
        var brand = mock(Brand.class);
        var requestedDeliveryDate = PRICE_PROTECTION_START.plusDays(1L);
        var orderDate = LocalDate.now();
        var priceProtection = priceProtectionMock();

        when(brand.getName())
                .thenReturn(BWFPS);
        when(brand.getPricingDate())
                .thenReturn(PricingDate.ORDER_DATE);
        when(repository.findLatestByActiveEqualsAndBrandName(ACTIVE, BWFPS))
                .thenReturn(Optional.of(priceProtection));
        var response = service.getPriceProtectionDetails(brand, requestedDeliveryDate, orderDate);
        assertEquals(PRICE_PROTECTION_START.minusDays(1L).toString(), response.getPricingDate());
        assertEquals(priceProtection.getPriceProtectionStart().toString(), response.getPriceProtectionStart());
        assertEquals(priceProtection.getPriceProtectionEnd().toString(), response.getPriceProtectionEnd());
    }

    private PriceProtection priceProtectionMock() {
        return PriceProtection.builder()
                .id(ID)
                .priceProtectionStart(PRICE_PROTECTION_START)
                .priceProtectionEnd(PRICE_PROTECTION_START.plusDays(PRICE_PROTECTION_PERIOD))
                .priceProtectionPeriod(PRICE_PROTECTION_PERIOD)
                .referenceDate(REFERENCE_DATE)
                .active(ACTIVE)
                .brand(Brand.builder()
                        .id(BRAND_ID)
                        .build())
                .build();
    }
}
