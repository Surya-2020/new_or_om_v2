package com.mercedesbenz.om.common.service;

import com.mercedesbenz.om.common.dto.PortfolioModelDto;
import com.mercedesbenz.om.common.dto.TechDataDetailsDto;
import com.mercedesbenz.om.common.dto.TechDataItem;
import com.mercedesbenz.om.common.entity.TechData;
import com.mercedesbenz.om.common.enumeration.MasterDataType;
import com.mercedesbenz.om.common.enumeration.TechDataAttributes;
import com.mercedesbenz.om.common.repository.MasterDataRepository;
import com.mercedesbenz.om.common.repository.TechDataRepository;
import com.mercedesbenz.om.common.service.impl.TechDataServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static com.mercedesbenz.om.common.util.OmConstants.ACTIVE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TechDataServiceTest {

    @Mock
    private TechDataRepository repository;

    @Mock
    private MasterDataRepository masterDataRepository;

    @InjectMocks
    private TechDataServiceImpl service;

    private static final String MODLINE = "test-modline";
    private static final String MCODECS = "test-mcodecs";
    private static final Long ID = 1L;
    private static final String CUSTOMER_MODEL_NAME1 = "test-customerModelName";
    private static final String CUSTOMER_MODEL_NAME2 = "test-customerModelName2";
    
    @Test
    void testGetTechDataDetailsById() {
        var techData = createTechData();
        when(repository.findById(ID))
                .thenReturn(Optional.of(techData));

        var result = service.getTechDataDetailsById(ID, "");

        assertNotNull(result);
        assertEquals(ID, result.getId());
        assertEquals(MCODECS, result.getTechDataList().get(0).getValue());
        assertEquals(MODLINE, result.getTechDataList().get(1).getValue());
    }

    @Test
    void testEdit() {
        var techDataDetailsDto = createTechDataDetailsDto();
        var techData = createTechData();
        when(repository.findById(ID)).thenReturn(Optional.of(techData));
        when(repository.save(techData)).thenReturn(techData);

        var result = service.edit(ID, techDataDetailsDto);

        assertNotNull(result);
        assertEquals(ID, result.getId());
        verify(repository).findById(ID);
        verify(repository).save(techData);
    }

    @Test
    void getPortfolioModelsTest() {
  	    Set<String> masterDataList = Set.of(CUSTOMER_MODEL_NAME1,CUSTOMER_MODEL_NAME2);
      	when(masterDataRepository.findPortfolioModelNamesByBrandIdAndActiveAndType(ID,ACTIVE,MasterDataType.SALES_TYPES.getTypeId()))
                .thenReturn(masterDataList); 
        when(repository.findAllByActiveAndBrandId(ACTIVE, ID))
                .thenReturn(List.of(createTechData()));

        List<PortfolioModelDto> result = service.getPortfolioModels(ID);

        assertEquals(2, result.size());
        assertEquals(ID, result.get(0).getId());
        assertEquals(CUSTOMER_MODEL_NAME1, result.get(0).getName());
    }

    private TechData createTechData() {
        return TechData.builder()
                .id(ID)
                .customerModelName(CUSTOMER_MODEL_NAME1)
                .active(ACTIVE)
                .modline(MODLINE)
                .mcodecs(MCODECS)
                .build();
    }

    private TechDataDetailsDto createTechDataDetailsDto() {
        return TechDataDetailsDto.builder()
                .id(ID)
                .techDataList(List.of(
                        TechDataItem.builder()
                                .property(TechDataAttributes.MCODECS.name())
                                .value(MCODECS)
                                .description(TechDataAttributes.MCODECS.getDescription())
                                .build(),
                        TechDataItem.builder()
                                .property(TechDataAttributes.MODLINE.name())
                                .value(MODLINE)
                                .description(TechDataAttributes.MODLINE.getDescription())
                                .build()
                        )
                ).build();
    }
}



