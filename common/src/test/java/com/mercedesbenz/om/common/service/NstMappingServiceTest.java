package com.mercedesbenz.om.common.service;

import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.NstMapping;
import com.mercedesbenz.om.common.exception.ValidationException;
import com.mercedesbenz.om.common.repository.MasterDataRepository;
import com.mercedesbenz.om.common.repository.NstMappingRepository;
import com.mercedesbenz.om.common.service.impl.NstMappingServiceImpl;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.skyscreamer.jsonassert.JSONAssert.assertEquals;

@ExtendWith(MockitoExtension.class)
class NstMappingServiceTest {

  @Mock
  private NstMappingRepository nstMappingRepository;
  @Mock
  private MasterDataRepository masterDataRepository;
  @Mock
  private BrandService brandService;
  @Mock
  private MasterDataService masterDataService;
  @InjectMocks
  private NstMappingServiceImpl nstMappingService;

  @Test
  void testCreateOrUpdate_WithNoBaumusterPortfolio_ShouldThrowException() {

    when(masterDataService.getActivePortfoliosForBaumuster(anyLong(), anyString())).thenReturn(Collections.emptyList());

    assertThrows(ValidationException.class,
            () -> nstMappingService.createOrUpdate(NstMapping.builder().brand(Brand.builder().id(14L).build())
                    .baumuster("91004013").dummyNst("DNST").realNst("RNST").build()));
  }

  @Test
  void testFindAllByRealNstAndBaumuster_ShouldReturnVirtualNstList() {

    List<String> expectedDummyNsts = Arrays.asList("V123", "V456");
    when(nstMappingRepository.findAllByRealNstAndBaumusterAndBrandId("R123", "1234", 1L)).thenReturn(expectedDummyNsts);
    List<String> result = nstMappingService.findAllByRealNstAndBaumuster("R123", "1234", 1L);
    assertEquals(2, result.size());
  }


}
