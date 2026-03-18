package com.mercedesbenz.om.common.service;

import com.mercedesbenz.om.common.dto.ccsconfiguration.*;
import com.mercedesbenz.om.common.dto.ccsconfiguration.technicalconfiguration.EngineDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.technicalconfiguration.TransmissionDto;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.Configuration;
import com.mercedesbenz.om.common.mapper.ConfigurationMapper;
import com.mercedesbenz.om.common.property.CcsProperty;
import com.mercedesbenz.om.common.repository.ConfigurationRepository;
import com.mercedesbenz.om.common.service.impl.CcsServiceImpl;
import com.mercedesbenz.om.common.service.impl.ConfigurationServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@Slf4j
@ExtendWith(MockitoExtension.class)
class ConfigurationServiceTest {

    @Mock
    private ConfigurationRepository configurationRepository;
    private static final String BAUMUSTER = "90763313";
    @InjectMocks
    private CcsServiceImpl ccsService;
    @Mock
    private BrandService brandService;
    @InjectMocks
    private ConfigurationServiceImpl configurationService;
    private static final long BRAND_ID = 4L;
    private static final long MODEL_ID = 5L;

    private static final long ID = 111_111L;
    @Mock
    private CcsProperty ccsProperty;
    private static final boolean ACTIVE = true;
    private static final String NST = "B07";
    private static final String NST_DE = "072";
    private static final String CUSTOMER_MODEL_NAME = "model name";
    private static final String SALES_REFERENCE_NAME = "Sprinter Kastenwagen 315 CDI standard";
    private static final String VEHICLE_MODEL_NAME = "veh model name";
    private static final Double BASE_PRICE = 101.2;
    @Mock
    private RestTemplate restTemplate = new RestTemplate();
    //    MockRestServiceServer mockServer = MockRestServiceServer.createServer(restTemplate);
    private static final String MARKET_MODEL = "B08_90763313";
    private static final String DE_MODEL = "072_90763313";
    private static final String TARGET_MARKET_ID = "de_OR";
    private static final String DATE = "2023-03-22";

    @Test
    void verifyMapping() {
        var config = mock();
        var dto = ConfigurationMapper.INSTANCE.toDto(config);
        assertEquals(config.getVehicleModelName(), dto.getVehicleModelName());
    }

    @Test
    @Disabled
    void fetchConfiguration() {
        var config = "0-A50-B20";
        var configuration = mock();
        when(brandService.findById(BRAND_ID))
                .thenReturn(Brand.builder()
                        .name("Company")
                        .customerNumber("123")
                        .targetMarket(TARGET_MARKET_ID)
                        .active(true)
                        .build());
        when(configurationRepository.save(configuration))
                .thenReturn(mock());

        var urlBaseConfig = "markets/{marketId}/dataversion/{dataversion}/models/{models}/configurations/initial";
        var urlSelectables = "markets/{marketId}/dataversion/{dataversion}/models/{models}/configurations/{configs}/selectables";
        var urlSalesRefName = "markets/{marketId}/dataversion/{dataversion}/models/{models}";
        var urlConstraints = "markets/{marketId}/models/{modelId}/constraints";

        when(ccsProperty.masterDataConfig())
                .thenReturn(new CcsProperty.MasterDataConfig(
                        urlBaseConfig,
                        urlSelectables,
                        urlSalesRefName,
                        urlConstraints
                ));

//        mockServer.expect(MockRestRequestMatchers.requestTo("/hotels/42"))
//                .andExpect(MockRestRequestMatchers.method(HttpMethod.GET))
//                .andRespond(MockRestResponseCreators.withSuccess(
//                        "{ \"id\" : \"42\", \"name\" : \"Holiday Inn\"}",
//                        MediaType.APPLICATION_JSON));

        when(ccsService.getTechnicalConfig(MARKET_MODEL, DATE, DATE, TARGET_MARKET_ID))
                .thenReturn(firstCallMock());
        when(ccsService.getTechnicalConfig(DE_MODEL, DATE, DATE, TARGET_MARKET_ID))
                .thenReturn(fifthCallMock());
        when(ccsService.getSelectablesConfig(MARKET_MODEL, config, DATE, DATE, TARGET_MARKET_ID))
                .thenReturn(getBaseOptionsMock());
        when(ccsService.getSelectablesConfig(DE_MODEL, config, DATE, DATE, TARGET_MARKET_ID))
                .thenReturn(getPricingMock());
        when(ccsService.getSalesRefConfiguration(DATE, DATE, DE_MODEL, TARGET_MARKET_ID))
                .thenReturn(getSalesRefNameMock());
        var options = List.of(SelectableOptionCodeDto.builder()
                        .code("A50")
                        .codeType("0")
                        .legacyCodeType("8")
                        .componentSortId(8)
                        .priceInformation(PriceInformationDto.builder()
                                .price(100.0)
                                .netPrice(90.0)
                                .currency("EUR")
                                .build())
                        .hidden(false)
                        .rebatable(true)
                        .build(),
                SelectableOptionCodeDto.builder()
                        .code("B20")
                        .codeType("0")
                        .legacyCodeType("8")
                        .componentSortId(8)
                        .priceInformation(PriceInformationDto.builder()
                                .price(200.0)
                                .netPrice(190.0)
                                .currency("EUR")
                                .build())
                        .hidden(false)
                        .rebatable(true)
                        .build());
        assertEquals(VEHICLE_MODEL_NAME,
                configuration.getVehicleModelName());
        assertEquals(BASE_PRICE,
                configuration.getBasePrice());
        assertEquals(options,
                configuration.getOptions());


        verify(configurationRepository, times(1)).save(configuration);
        verify(configurationRepository, never()).deleteAllById(any());
    }

    private Configuration mock() {
        return Configuration.builder()
                .id(ID)
                .vehicleModelName(VEHICLE_MODEL_NAME)
                .options(List.of(
                                SelectableOptionCodeDto.builder()
                                        .codeType("O")
                                        .code("A50")
                                        .legacyCodeType("5")
                                        .priceInformation(PriceInformationDto.builder()
                                                .price(100.0)
                                                .netPrice(90.0)
                                                .currency("EUR")
                                                .build())
                                        .hidden(false)
                                        .rebatable(true)
                                        .build(),
                                SelectableOptionCodeDto.builder()
                                        .codeType("O")
                                        .code("B20")
                                        .legacyCodeType("5")
                                        .priceInformation(PriceInformationDto.builder()
                                                .price(200.0)
                                                .netPrice(90.0)
                                                .currency("EUR")
                                                .build())
                                        .hidden(false)
                                        .rebatable(true)
                                        .build()
                        )
                )
                .basePrice(BASE_PRICE)
                .active(ACTIVE)
                .build();
    }

    private TechnicalConfigurationDto firstCallMock() {
        return TechnicalConfigurationDto.builder()
                .vehicleSortId(0)
                .configurationId("0-A50-B20_D-D555")
                .vehicleId("de_OR__90763313_B08__0-A50_2-9147_D-BND1")
                .internalModelSeries("9076-XZ0")
                .basePrice(PriceInformationDto.builder()
                        .netPrice(123.0)
                        .build())
                .context(ContextDto.builder()
                        .market(MarketDto.builder()
                                .marketId("de_OR")
                                .language("de")
                                .country("OR").build())
                        .salesLevel("RETAIL")
                        .build())
                .technicalInformation(TechnicalInformationDto.builder()
                        .engine(EngineDto.builder()
                                .fuelType("DIESEL")
                                .alternativeFuelType("UNDEFINED")
                                .engineConcept("MONO_DIESEL")
                                .driveConcept("COMBUSTOR")
                                .build())
                        .transmission(TransmissionDto.builder()
                                .name("Allrad permanent")
                                .code("ZG2")
                                .codeType("0")
                                .transmissionType("Automatikgetriebe")
                                .transmissionCategory("AUTOMATIC")
                                .build())
                        .build())
                .vehicleComponents(List.of(SelectableOptionCodeDto.builder()
                                .code("A50")
                                .codeType("0")
                                .legacyCodeType("8")
                                .componentSortId(8)
                                .hidden(false)
                                .rebatable(true)
                                .build(),
                        SelectableOptionCodeDto.builder()
                                .code("B20")
                                .codeType("0")
                                .legacyCodeType("8")
                                .componentSortId(8)
                                .hidden(false)
                                .rebatable(true)
                                .build(),
                        SelectableOptionCodeDto.builder()
                                .code("D55")
                                .codeType("D")
                                .legacyCodeType("8")
                                .componentSortId(8)
                                .hidden(false)
                                .rebatable(true)
                                .build(),
                        SelectableOptionCodeDto.builder()
                                .code("D50")
                                .codeType("0")
                                .legacyCodeType("5")
                                .componentSortId(8)
                                .hidden(false)
                                .rebatable(true)
                                .build()))
                .build();
    }

    private TechnicalConfigurationDto fifthCallMock() {
        return TechnicalConfigurationDto.builder()
                .basePrice(PriceInformationDto.builder()
                        .netPrice(BASE_PRICE)
                        .build())
                .build();
    }

    private SelectableConfigurationDto getBaseOptionsMock() {
        return SelectableConfigurationDto.builder()
                .vehicleComponents(Map.of("A50", SelectableOptionCodeDto.builder()
                                .code("A50")
                                .codeType("0")
                                .legacyCodeType("8")
                                .componentSortId(8)
                                .hidden(false)
                                .rebatable(true)
                                .build(),
                        "B20", SelectableOptionCodeDto.builder()
                                .code("B20")
                                .codeType("0")
                                .legacyCodeType("8")
                                .componentSortId(8)
                                .hidden(false)
                                .rebatable(true)
                                .build()))
                .build();
    }

    private SelectableConfigurationDto getPricingMock() {
        return SelectableConfigurationDto.builder()
                .componentCategories(List.of(ComponentCategoryDto.builder()
                                .categoryId("CT:SPECIAL_EQUIPMENT")
                                .categorySortId(0)
                                .categoryName("SPECIAL_EQUIPMENT")
                                .cardinality("ARBITRARY")
                                .subcategories(Collections.emptyList())
                                .componentIds(Collections.emptyList())
                                .build(),
                        ComponentCategoryDto.builder()
                                .categoryId("CT:LINES")
                                .categorySortId(0)
                                .categoryName("LINES")
                                .cardinality("EXACTLY_ONE")
                                .subcategories(Collections.emptyList())
                                .componentIds(Collections.emptyList())
                                .build()))
                .vehicleComponents(Map.of("A50", SelectableOptionCodeDto.builder()
                                .code("A50")
                                .codeType("0")
                                .legacyCodeType("8")
                                .componentSortId(8)
                                .priceInformation(PriceInformationDto.builder()
                                        .price(100.0)
                                        .netPrice(90.0)
                                        .currency("EUR")
                                        .build())
                                .hidden(false)
                                .rebatable(true)
                                .build(),
                        "A40", SelectableOptionCodeDto.builder()
                                .code("A40")
                                .codeType("0")
                                .legacyCodeType("8")
                                .componentSortId(8)
                                .priceInformation(PriceInformationDto.builder()
                                        .price(400.0)
                                        .netPrice(90.0)
                                        .currency("EUR")
                                        .build())
                                .hidden(false)
                                .rebatable(true)
                                .build(),
                        "B20", SelectableOptionCodeDto.builder()
                                .code("B20")
                                .codeType("0")
                                .legacyCodeType("8")
                                .componentSortId(8)
                                .priceInformation(PriceInformationDto.builder()
                                        .price(200.0)
                                        .netPrice(190.0)
                                        .currency("EUR")
                                        .build())
                                .hidden(false)
                                .rebatable(true)
                                .build()))
                .build();
    }

    private SalesRefConfigurationDto getSalesRefNameMock() {
        return SalesRefConfigurationDto.builder()
                .context(ContextDto.builder()
                        .market(MarketDto.builder()
                                .marketId("de_DE")
                                .country("DE")
                                .language("de")
                                .build())
                        .salesLevel("RETAIL")
                        .build())
                .vehicleSortId(123L)
                .modelId("90763313_005")
                .internalModelSeries("9076-XZ0")
                .name(SALES_REFERENCE_NAME)
                .shortName("Sprinter Kastenwagen 315 CDI standard")
                .baureihe("907")
                .nationalSalesType("005")
                .productGroup("VAN")
                .baumuster("90763313")
                .vehicleClass(VehicleClassDto.builder()
                        .classId("SPRINTER")
                        .className("Sprinter").build())
                .vehicleBody(VehicleBodyDto.builder()
                        .bodyId("PANEL-VAN")
                        .bodyName("Kastenwagen").build())
                .sizeClass(SizeClassDto.builder()
                        .sizeClassId("STANDARD")
                        .sizeClassName("Standard").build())
                .build();
    }
}
