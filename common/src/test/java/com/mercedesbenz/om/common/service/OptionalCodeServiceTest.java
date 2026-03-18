package com.mercedesbenz.om.common.service;

import com.mercedesbenz.om.common.dto.BrandDto;
import com.mercedesbenz.om.common.dto.BrandIdDto;
import com.mercedesbenz.om.common.dto.CodesDto;
import com.mercedesbenz.om.common.dto.OptionalCodeDto;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.OptionalCode;
import com.mercedesbenz.om.common.mapper.OptionalCodeMapper;
import com.mercedesbenz.om.common.repository.OptionalCodeRepository;
import com.mercedesbenz.om.common.service.impl.OptionalCodeServiceImpl;
import com.mercedesbenz.om.common.util.BaumusterUtils;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OptionalCodeServiceTest {

    private static final long ID = 111_111L;
    private static final long BRAND_ID = 222_222L;
    private static final String BWFPS_CODE = "A50";
    private static final String MB_OPTIONAL_CODE = "BH123";
    @Mock
    private OptionalCodeRepository repository;
    @InjectMocks
    private OptionalCodeServiceImpl service;
    @Mock
    private BrandService brandService;

    @Test
    void verifyOptionalCodeMapping() {
        var model = optionalCodeMock();

        var dto = OptionalCodeMapper.INSTANCE.toDto(model);
        assertEquals(model.getMbOptionalCode(), dto.getMbOptionalCode());
        assertEquals(model.getBwfpsCode(), dto.getBwfpsCode());
    }

    @Test
    void whenFindAll_thenReturnList() {
        List<OptionalCode> optionalCodeList = List.of(OptionalCode.builder()
                .id(ID)
                .mbOptionalCode(MB_OPTIONAL_CODE)
                .active(ACTIVE)
                .relatedCodes(CodesDto.builder().codes(new ArrayList<>()).build())
                .omittedCodes(CodesDto.builder().codes(new ArrayList<>()).build())
                .build()
        );
        when(repository.findAllByActiveEqualsAndBrandIdAndQuery(anyBoolean(), anyLong(), anyString()))
                .thenReturn(optionalCodeList);
        when(repository.findAllByActiveAndBrandId(ACTIVE, BRAND_ID))
                .thenReturn(List.of(optionalCodeMock()));
        when(repository.findAllByActiveAndBrandId(ACTIVE, 0L))
                .thenReturn(optionalCodeList);

        var dto1 = service.all(BRAND_ID, "Invalid"); // single match found
        assertEquals(1, dto1.size());

        var dto2 = service.all(BRAND_ID, "Valid"); // two matches found
        assertEquals(2, dto2.size());
        assertTrue(dto2.get(0).getActive());
        assertEquals(MB_OPTIONAL_CODE, dto2.get(0).getMbOptionalCode());

        var dto3 = service.all(0L, "Valid"); // duplicate matches found
        assertEquals(1, dto3.size());
    }

    @Test
    void whenFindOneById_thenReturnOne() {
        when(repository.findById(ID))
                .thenReturn(Optional.of(optionalCodeMock()));

        var dto = service.findById(ID);
        assertEquals(ID, dto.getId());
        assertEquals(MB_OPTIONAL_CODE, dto.getMbOptionalCode());
        assertEquals(BWFPS_CODE, dto.getBwfpsCode());
    }

    @Test
    void whenCreateOne_thenReturnCreated() {
        var dto = optionalCodeDtoMock();

        when(brandService.findById(ID))
                .thenReturn(Brand.builder().id(ID).build());
        when(repository.save(OptionalCodeMapper.INSTANCE.toModel(dto)))
                .thenReturn(optionalCodeMock());

        var created = service.create(dto);
        assertEquals(ID, created.getId());
        assertEquals(MB_OPTIONAL_CODE, created.getMbOptionalCode());
        assertEquals(BWFPS_CODE, created.getBwfpsCode());
    }

    @Test
    void whenUpdateOne_thenReturnUpdated() {
        var dto = optionalCodeDtoMock();

        when(repository.findById(ID))
                .thenReturn(Optional.of(optionalCodeMock()));
        when(brandService.findById(ID))
                .thenReturn(Brand.builder().build());
        when(repository.save(any(OptionalCode.class)))
                .thenReturn(optionalCodeMock());

        var updated = service.update(ID, dto);
        assertEquals(ID, updated.getId());
        assertEquals(MB_OPTIONAL_CODE, updated.getMbOptionalCode());
        assertEquals(BWFPS_CODE, updated.getBwfpsCode());
    }

    @Test
    void whenCreateOrUpdate_thenSaveAll() {
        var dto = optionalCodeDtoMock();

        List<OptionalCodeDto> optionalCodeDtoList = List.of(dto);
        when(brandService.findById(ID))
                .thenReturn(Brand.builder().id(ID).build());
        when(repository.saveAll(any()))
                .thenReturn(List.of(optionalCodeMock()));

        List<OptionalCodeDto> list = service.createOrUpdate(optionalCodeDtoList);
        var updated = list.get(0);
        assertEquals(ID, updated.getId());
        assertEquals(MB_OPTIONAL_CODE, updated.getMbOptionalCode());
        assertEquals(BWFPS_CODE, updated.getBwfpsCode());
    }

    @Test
    void whenDeleteOne_thenOnlyOneInteractionWithRepo() {
        List<Long> ids = List.of(ID);
        when(repository.findAllById(ids))
                .thenReturn(List.of(optionalCodeMock()));

        service.deleteByIds(ids);
        verify(repository, times(1)).findAllById(ids);
        verify(repository, times(1)).saveAll(any());
        verify(repository, never()).deleteAllById(any());
    }

    private OptionalCode optionalCodeMock() {
        return OptionalCode.builder()
                .id(ID)
                .mbOptionalCode(MB_OPTIONAL_CODE)
                .bwfpsCode(BWFPS_CODE)
                .active(true)
                .brand(Brand.builder().id(ID).build())
                .relatedCodes(CodesDto.builder().codes(List.of("Valid")).build())
                .omittedCodes(CodesDto.builder().codes(new ArrayList<>()).build())
                .build();
    }

    private OptionalCodeDto optionalCodeDtoMock() {
        return OptionalCodeDto.builder()
                .id(ID)
                .mbOptionalCode(MB_OPTIONAL_CODE)
                .bwfpsCode(BWFPS_CODE)
                .active(true)
                .brand(BrandIdDto.builder().id(ID).build())
                .build();
    }

    @Test
    void findAllThatMatchBaumusterTest() {
        String baumuster = "87654321";
        List<OptionalCode> oc = List.of(OptionalCode.builder()
                        .baumuster("*")
                        .mbOptionalCode("abc")
                        .build(),
                OptionalCode.builder()
                        .baumuster("876")
                        .mbOptionalCode("zxc")
                        .build(),
                OptionalCode.builder()
                        .baumuster("87654321")
                        .mbOptionalCode("asd")
                        .build());
        List<String> prefixes = BaumusterUtils.getAllPrefixes(baumuster);
        when(repository.findAllByBaumusterInAndActive(prefixes, ACTIVE)).thenReturn(oc);

        var zwsDto = oc.stream()
                .map(OptionalCodeMapper.INSTANCE::toDto)
                .toList();
        var result = service.findAllThatMatchBaumuster(baumuster);
        assertEquals(zwsDto.get(0).getMbOptionalCode(), result.get(0).getMbOptionalCode());
        assertEquals(zwsDto.size(), result.size());
        verify(repository, times(1)).findAllByBaumusterInAndActive(prefixes, ACTIVE);

        List<OptionalCode> ocWithDuplicates = List.of(OptionalCode.builder()
                        .baumuster("*")
                        .mbOptionalCode("abc")
                        .build(),
                OptionalCode.builder()
                        .baumuster("876")
                        .mbOptionalCode("zxc")
                        .build(),
                OptionalCode.builder()
                        .baumuster("8765")
                        .mbOptionalCode("abc")
                        .build());
        when(repository.findAllByBaumusterInAndActive(prefixes, ACTIVE)).thenReturn(ocWithDuplicates);
        result = service.findAllThatMatchBaumuster(baumuster);
        assertTrue(result.isEmpty());
    }
}
