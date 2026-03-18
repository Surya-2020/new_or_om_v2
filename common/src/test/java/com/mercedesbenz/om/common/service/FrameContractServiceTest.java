package com.mercedesbenz.om.common.service;

import com.mercedesbenz.om.common.dto.FrameContractCreateRequest;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.FrameContract;
import com.mercedesbenz.om.common.exception.DuplicateValueException;
import com.mercedesbenz.om.common.exception.EntityNotFoundException;
import com.mercedesbenz.om.common.repository.FrameContractRepository;
import com.mercedesbenz.om.common.service.impl.FrameContractServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.time.LocalDate;
import java.util.Collections;
import java.util.Optional;

import static com.mercedesbenz.om.common.util.OmConstants.ACTIVE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FrameContractServiceTest {
    @Mock
    private BrandService brandService;
    @Mock
    private FrameContractRepository frameContractRepository;
    @InjectMocks
    private FrameContractServiceImpl frameContractService;

    private static final long BRAND_ID = 1L;
    private static final long FRAME_CONTRACT_ID = 1L;
    private static final String BRAND_NAME = "ADRIA";

    private Brand brand;
    private FrameContract frameContract;

    @BeforeEach
    void setUp() {
        brand = Brand.builder()
                .id(BRAND_ID)
                .name(BRAND_NAME)
                .active(true)
                .build();

        frameContract = FrameContract.builder()
                .id(FRAME_CONTRACT_ID)
                .brand(brand)
                .active(ACTIVE)
                .build();
    }

    @Test
    void testAll() {
        int page = 0;
        int pageSize = 10;
        var frameContractList = Collections.singletonList(frameContract);
        var expectedPage = new PageImpl<>(frameContractList, PageRequest.of(page, pageSize), 1);
        when(frameContractRepository.findAllByActiveAndBrandId(ACTIVE, BRAND_ID,
                PageRequest.of(page, pageSize, Sort.by(Sort.Direction.ASC, "createdDate"))))
                .thenReturn(expectedPage);
        var result = frameContractService.all(BRAND_ID, page, pageSize);
        assertEquals(expectedPage, result);
        verify(frameContractRepository).findAllByActiveAndBrandId(ACTIVE, BRAND_ID,
                PageRequest.of(page, pageSize, Sort.by(Sort.Direction.ASC, "createdDate")));
    }

    @Test
    void testFindById() {
        when(frameContractRepository.findById(FRAME_CONTRACT_ID)).thenReturn(Optional.of(frameContract));
        var result = frameContractService.findById(FRAME_CONTRACT_ID);
        assertEquals(frameContract, result);
        verify(frameContractRepository).findById(FRAME_CONTRACT_ID);
    }

    @Test
    void testFindById_EntityNotFoundException() {
        when(frameContractRepository.findById(FRAME_CONTRACT_ID)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> frameContractService.findById(FRAME_CONTRACT_ID));
        verify(frameContractRepository).findById(FRAME_CONTRACT_ID);
    }

    @Test
    void testDeleteOrUndoByIds() {
        var ids = Collections.singletonList(FRAME_CONTRACT_ID);
        var frameContractList = Collections.singletonList(frameContract);
        when(frameContractRepository.findAllById(ids)).thenReturn(frameContractList);
        frameContractService.deleteOrUndoByIds(ids, false);
        verify(frameContractRepository).findAllById(ids);
        verify(frameContractRepository).saveAll(frameContractList);
        assertNotEquals(ACTIVE, frameContract.isActive());
    }

    @Test
    void testCreate() {
        when(brandService.findByName(BRAND_NAME)).thenReturn(brand);
        when(frameContractRepository.save(frameContract)).thenReturn(frameContract);
        var result = frameContractService.create(frameContract);
        assertEquals(frameContract, result);
        verify(brandService).findByName(BRAND_NAME);
        verify(frameContractRepository).save(frameContract);
    }

    @Test
    void testCreateOrUpdate_whenIdPresent() {
        when(frameContractRepository.getCountByIdNotEqualsAndContractNumberAndValidityPeriodAndActive(anyLong(), anyString(),
                any(), any(), anyBoolean())).thenReturn(0L);
        when(frameContractRepository.getCountByIdNotEqualsAndContractNumberAndValidityPeriodOverlappingAndActive(anyLong(), anyString(),
                any(), any(), anyBoolean())).thenReturn(0L);
        when(frameContractRepository.findById(anyLong())).thenReturn(Optional.ofNullable(FrameContract.builder().id(1L).build()));
        when(frameContractRepository.save(any())).thenReturn(FrameContract.builder().id(1L).build());
        var result = frameContractService.createOrUpdate(FrameContractCreateRequest.builder()
                .id(1L)
                .brandId(1L)
                .contractNumber("123")
                .validFrom(LocalDate.of(2025,1,1))
                .validTo(LocalDate.now())
                .build());
        assertEquals(1, result);
    }

    @Test
    void testCreateOrUpdate_whenIdMissing() {
        when(frameContractRepository.getCountByIdNotEqualsAndContractNumberAndValidityPeriodAndActive(anyLong(), anyString(),
                any(), any(), anyBoolean())).thenReturn(0L);
        when(frameContractRepository.getCountByIdNotEqualsAndContractNumberAndValidityPeriodOverlappingAndActive(anyLong(), anyString(),
                any(), any(), anyBoolean())).thenReturn(0L);
        when(frameContractRepository.findById(anyLong())).thenReturn(Optional.empty());
        when(frameContractRepository.save(any())).thenReturn(FrameContract.builder().id(1L).build());
        var result = frameContractService.createOrUpdate(FrameContractCreateRequest.builder()
                .id(1L)
                .brandId(1L)
                .contractNumber("123")
                .validFrom(LocalDate.of(2025,1,1))
                .validTo(LocalDate.now())
                .build());
        assertEquals(1, result);
    }

    @Test
    void testCreateOrUpdate_whenDuplicateFound() {
        when(frameContractRepository.getCountByIdNotEqualsAndContractNumberAndValidityPeriodAndActive(anyLong(), anyString(),
                any(), any(), anyBoolean())).thenReturn(1L);
        var result = assertThrows(DuplicateValueException.class,()->frameContractService.createOrUpdate(FrameContractCreateRequest.builder()
                .id(1L)
                .brandId(1L)
                .contractNumber("123")
                .validFrom(LocalDate.of(2025,1,1))
                .validTo(LocalDate.now())
                .build()));
        assertEquals("Duplicate values found. Please provide unique values.", result.getMessage());
    }

    @Test
    void testCreateOrUpdate_whenValidityOverlapping() {
        when(frameContractRepository.getCountByIdNotEqualsAndContractNumberAndValidityPeriodOverlappingAndActive(anyLong(), anyString(),
                any(), any(), anyBoolean())).thenReturn(1L);
        var result = assertThrows(DuplicateValueException.class,()->frameContractService.createOrUpdate(FrameContractCreateRequest.builder()
                .id(1L)
                .brandId(1L)
                .contractNumber("123")
                .validFrom(LocalDate.of(2025,1,1))
                .validTo(LocalDate.now())
                .build()));
        assertEquals("Validity period is overlapping. Please provide new values.", result.getMessage());
    }

    @Test
    void testUpdate() {
        long id = 2L;
        var updatedFrameContract = FrameContract.builder()
                .id(id)
                .brand(brand)
                .active(ACTIVE)
                .build();
        when(frameContractRepository.findById(id)).thenReturn(Optional.of(frameContract));
        when(brandService.findByName(BRAND_NAME)).thenReturn(brand);
        when(frameContractRepository.save(updatedFrameContract)).thenReturn(updatedFrameContract);
        var result = frameContractService.update(id, updatedFrameContract);
        assertEquals(updatedFrameContract, result);
        verify(frameContractRepository).findById(id);
        verify(brandService).findByName(BRAND_NAME);
        verify(frameContractRepository).save(updatedFrameContract);
    }

    @Test
    void testUpdate_EntityNotFoundException() {
        long id = 2L;
        var updatedFrameContract = FrameContract.builder()
                .id(id)
                .brand(brand)
                .active(ACTIVE)
                .build();
        when(frameContractRepository.findById(id)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> frameContractService.update(id, updatedFrameContract));
        verify(frameContractRepository).findById(id);
    }
}
