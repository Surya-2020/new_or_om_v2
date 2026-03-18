package com.mercedesbenz.om.common.service;

import static com.mercedesbenz.om.common.util.OmConstants.SR0;
import static com.mercedesbenz.om.common.util.OmConstants.SR1;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.mercedesbenz.om.common.dto.ccsconfiguration.ModelCodes;
import com.mercedesbenz.om.common.dto.ccsconfiguration.PriceInformationDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.ProductStructureDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.SalesRefConfigurationDto;
import com.mercedesbenz.om.common.dto.page.FilterDto;
import com.mercedesbenz.om.common.dto.page.PageableRequest;
import com.mercedesbenz.om.common.dto.page.SortDto;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.Organization;
import com.mercedesbenz.om.common.entity.enumerated.OrganizationLevel;
import com.mercedesbenz.om.common.service.impl.ModelServiceImpl;

@ExtendWith(MockitoExtension.class)
class ModelServiceTest {
    private static final long BRAND_ID = 2222_1111L;
    private static final String TARGET_MARKET = "DE";
    private static final String LANGUAGE = "EN";
    private static final LocalDate CONFIG_DATE = LocalDate.now();
    @Mock
    private CcsService ccsService;
    @Mock
    private BrandService brandService;
    @InjectMocks
    private ModelServiceImpl modelService;

    @Test
    void modelsTestWhenPageableIsNull() {
        when(brandService.findById(BRAND_ID)).thenReturn(brandMock());
        when(ccsService.getModels("en_DE-DE", CONFIG_DATE.toString(), CONFIG_DATE.toString()))
                .thenReturn(salesRefConfigurationDtoMock());
        var result = modelService.loadModels(BRAND_ID, LANGUAGE, CONFIG_DATE, null);
        assertEquals(3, result.size());
        assertEquals("VS11", result.get(0).range());
        assertEquals("VS30", result.get(1).range());
        assertEquals("VS20", result.get(2).range());
    }

//    @Test
    void modelsTest_Sorting() {
        when(brandService.findById(BRAND_ID)).thenReturn(brandMock());
        when(ccsService.getModels("en_DE-DE", CONFIG_DATE.toString(), CONFIG_DATE.toString()))
                .thenReturn(salesRefConfigurationDtoMock());
        var result1 = modelService.loadModels(BRAND_ID, LANGUAGE, CONFIG_DATE, PageableRequest.builder()
                                                                                              .sorting(SortDto.builder()
                        .field("range")
                        .order(true)
                        .build())
                                                                                              .build());
        assertEquals(3, result1.size());
        assertEquals("VS11", result1.get(0).range());
        assertEquals("VS20", result1.get(1).range());
        assertEquals("VS30", result1.get(2).range());

        var result2 = modelService.loadModels(BRAND_ID, LANGUAGE, CONFIG_DATE, PageableRequest.builder()
                                                                                              .sorting(SortDto.builder()
                        .field("range")
                        .order(false)
                        .build())
                                                                                              .build());
        assertEquals(3, result2.size());
        assertEquals("VS30", result2.get(0).range());
        assertEquals("VS20", result2.get(1).range());
        assertEquals("VS11", result2.get(2).range());

        var result3 = modelService.loadModels(BRAND_ID, LANGUAGE, CONFIG_DATE, PageableRequest.builder()
                                                                                              .sorting(SortDto.builder()
                        .field("basePrice")
                        .order(true)
                        .build())
                                                                                              .build());
        assertEquals(3, result3.size());
    }

    @Test
    void modelsTest_Search() {
        when(brandService.findById(BRAND_ID)).thenReturn(brandMock());
        when(ccsService.getModels("en_DE-DE", CONFIG_DATE.toString(), CONFIG_DATE.toString()))
                .thenReturn(salesRefConfigurationDtoMock());
        var result1 = modelService.loadModels(BRAND_ID, LANGUAGE, CONFIG_DATE, PageableRequest.builder()
                                                                                              .searchValue("987426744")
                                                                                              .build());
        assertEquals(1, result1.size());
        assertEquals("987426744", result1.get(0).baumuster());

        var result2 = modelService.loadModels(BRAND_ID, LANGUAGE, CONFIG_DATE, PageableRequest.builder()
                                                                                              .searchValue("9874267")
                                                                                              .sorting(SortDto.builder()
                        .field("baumuster")
                        .order(true)
                        .build())
                                                                                              .build());
        assertEquals(2, result2.size());
        assertEquals("987426744", result2.get(0).baumuster());
        assertEquals("987426754", result2.get(1).baumuster());
    }

    @Test
    void modelsTest_Filter() {
        when(brandService.findById(BRAND_ID)).thenReturn(brandMock());
        when(ccsService.getModels("en_DE-DE", CONFIG_DATE.toString(), CONFIG_DATE.toString()))
                .thenReturn(salesRefConfigurationDtoMock());
        var result1 = modelService.loadModels(BRAND_ID, LANGUAGE, CONFIG_DATE, PageableRequest.builder()
                                                                                              .filtering(List.of(
                        FilterDto.builder()
                                .column("baumuster")
                                .values(List.of("987426744", "987426754"))
                                .build()
                ))
                                                                                              .sorting(SortDto.builder()
                        .field("baumuster")
                        .order(true)
                        .build())
                                                                                              .build());
        assertEquals(2, result1.size());
        assertEquals("987426744", result1.get(0).baumuster());
        assertEquals("987426754", result1.get(1).baumuster());

        var result2 = modelService.loadModels(BRAND_ID, LANGUAGE, CONFIG_DATE, PageableRequest.builder()
                                                                                              .filtering(List.of(
                        FilterDto.builder()
                                .column("typeRestrictions")
                                .values(List.of("MU2", "XU1"))
                                .build()
                ))
                                                                                              .sorting(SortDto.builder()
                        .field("range")
                        .order(true)
                        .build())
                                                                                              .build());
        assertEquals(2, result2.size());
        assertEquals("VS20", result2.get(0).range());
        assertEquals("VS30", result2.get(1).range());

        var result3 = modelService.loadModels(BRAND_ID, LANGUAGE, CONFIG_DATE, PageableRequest.builder()
                                                                                              .filtering(List.of(
                        FilterDto.builder()
                                .column("basePrice")
                                .values(List.of("4000.5", "40.8"))
                                .build()
                ))
                                                                                              .sorting(SortDto.builder()
                        .field("basePrice")
                        .order(true)
                        .build())
                                                                                              .build());
        assertEquals(2, result3.size());
        assertEquals("VS11", result3.get(0).range());
        assertEquals("VS20", result3.get(1).range());
    }

    List<SalesRefConfigurationDto> salesRefConfigurationDtoMock() {
        return List.of(
                SalesRefConfigurationDto.builder()
                        .productStructure(ProductStructureDto.builder().name("VS20").build())
                        .baumuster("987426754")
                        .nationalSalesType("08")
                        .name("Test01")
                        .modelCodes(List.of(
                                ModelCodes.builder().modelCode("MU1").salesReference(SR1).build(),
                                ModelCodes.builder().modelCode("MU2").salesReference(SR1).build()
                        ))
                        .priceInformation(PriceInformationDto.builder()
                                .netPrice(4000.5d)
                                .currency("EUR")
                                .build())
                        .build(),
                SalesRefConfigurationDto.builder()
                        .productStructure(ProductStructureDto.builder().name("VS30").build())
                        .baumuster("987426744")
                        .nationalSalesType("08")
                        .name("Test01")
                        .modelCodes(List.of(
                                ModelCodes.builder().modelCode("XU1").salesReference(SR1).build()
                        ))
                        .priceInformation(PriceInformationDto.builder()
                                .netPrice(330d)
                                .currency("EUR")
                                .build())
                        .build(),
                SalesRefConfigurationDto.builder()
                        .productStructure(ProductStructureDto.builder().name("VS11").build())
                        .baumuster("987326754")
                        .nationalSalesType("08")
                        .name("Test01")
                        .modelCodes(List.of(
                                ModelCodes.builder().modelCode("MU1").salesReference(SR0).build()
                        ))
                        .priceInformation(PriceInformationDto.builder()
                                .netPrice(40.8d)
                                .currency("EUR")
                                .build())
                        .build()
        );
    }

    Brand brandMock() {
        return Brand.builder()
                .id(BRAND_ID)
                .name("Test_Brand")
                .targetMarket(TARGET_MARKET)
                .nstPrefixes(List.of("08"))
                .organization(orgMock())
                .build();
    }
    
   Organization orgMock()
   {
	  return Organization.builder().organizationLevel(OrganizationLevel.DE).id(1L).build(); 
   }
}