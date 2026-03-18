package com.mercedesbenz.om.pub.controller;

import com.mercedesbenz.om.common.dto.ApiV1ConstraintsResponse;
import com.mercedesbenz.om.common.entity.MasterData;
import com.mercedesbenz.om.common.entity.json.TargetCountry;
import com.mercedesbenz.om.common.service.MasterDataService;
import com.mercedesbenz.om.common.service.SystemStatusService;
import com.mercedesbenz.om.common.util.OmConstants;
import com.mercedesbenz.om.pub.common.AbstractControllerTest;
import com.mercedesbenz.om.pub.config.MockedDataSource;
import com.mercedesbenz.om.pub.contoller.ApiV1MasterDataController;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ContextConfiguration;

import java.time.LocalDate;
import java.util.List;

import static com.mercedesbenz.om.common.util.OmConstants.ACTIVE;
import static com.mercedesbenz.om.common.util.OmConstants.GERMANY_ISO_CODE;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ContextConfiguration(classes = MockedDataSource.class)
class ApiV1MasterDataControllerTest extends AbstractControllerTest {

    public static final String API_V_1_MASTER_DATA = "/api/v1/master-data";

    private static final long ID = 1111_1111L;
    private static final String COMMENT = "comment";
    private static final Double DISCOUNT_BASE_VEHICLE = 100.0d;
    private static final Double DISCOUNT_EQUIPMENT = 101.0d;
    private static final Boolean AVAILABLE_TO_ORDER = Boolean.TRUE;
    public static final List<TargetCountry> TARGET_COUNTRY = List.of(TargetCountry
            .builder()
            .countryName("Germany")
            .countryCode("DE")
            .build());
    private static final String BAUMUSTER = "91014323";
    private static final String NST = "K08";
    private static final LocalDate CONFIGURATION_DATE = LocalDate.of(2023, 11, 1);
    private static final LocalDate PRICING_DATE = LocalDate.of(2023, 11, 30);
    private static final String CUSTOMER_NUMBER = "1";
    private static final String CONSTRAINTS = "constraints";
    public static final String AUTHORITY = "EURA MOBIL";
    public static final String SALES_LEVEL = "RETAIL";
    public static final int PAGE = 2;
    public static final int PAGE_SIZE = 100;
    public static final String SORT = "configuration.productStructure";
    public static final String DIRECTION = "asc";
    private static final LocalDate VALID_FROM = LocalDate.of(2023, 11, 1);
    private static final LocalDate VALID_TO = LocalDate.of(2023, 11, 30);

    @Mock
    private MasterDataService masterDataService;
    @Mock
    private SystemStatusService systemStatusService;

    @Override
    public Object getController() {
        return new ApiV1MasterDataController(masterDataService, systemStatusService);
    }

    @Test
    @WithMockUser(authorities = {AUTHORITY})
    void findByIdTest() throws Exception {
        var mock = mock();
        when(masterDataService.retrieveByPortfolioId(ID, AUTHORITY, "en")).thenReturn(mock);
        mockMvc.perform(get(API_V_1_MASTER_DATA +"/"+ ID)
                        .param("language", "en")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(mock.getId()))
                .andExpect(jsonPath("$.discountEquipment").value(mock.getDiscountEquipment()))
                .andExpect(jsonPath("$.discountBaseVehicle").value(mock.getDiscountBaseVehicle()))
                .andExpect(jsonPath("$.consumingMarket[0].countryName").value(mock.getTargetCountry().get(0).getCountryName()));
    }

    @Test
    @WithMockUser(authorities = {AUTHORITY})
    void findAllTest() throws Exception {
        var mock = mock();
        var pageableMock = new PageImpl<>(List.of(mock()));
        when(masterDataService.findAllByActiveAndCustomerNumber(ACTIVE, AUTHORITY, PAGE, PAGE_SIZE, SORT, DIRECTION))
                .thenReturn(pageableMock);
        mockMvc.perform(get(API_V_1_MASTER_DATA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("page", String.valueOf(PAGE))
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.[0].id").value(mock.getId()))
                .andExpect(jsonPath("$.content.[0].discountEquipment").value(mock.getDiscountEquipment()))
                .andExpect(jsonPath("$.content.[0].discountBaseVehicle").value(mock.getDiscountBaseVehicle()))
                .andExpect(jsonPath("$.content.[0].consumingMarket[0].countryName").value(mock.getTargetCountry().get(0).getCountryName()));
    }

    @Test
    @WithMockUser(authorities = {AUTHORITY})
    void constraintsTest() throws Exception {
        var mock = ApiV1ConstraintsResponse.builder().build();
        when(masterDataService.getConstraints(BAUMUSTER, NST, CONFIGURATION_DATE, PRICING_DATE, SALES_LEVEL, CUSTOMER_NUMBER,
            GERMANY_ISO_CODE,VALID_FROM,VALID_TO))
                .thenReturn(mock);
        mockMvc.perform(get(API_V_1_MASTER_DATA +"/"+ CONSTRAINTS)
                        .param("baumuster", BAUMUSTER)
                        .param("nst", NST)
                        .param("configurationDate", CONFIGURATION_DATE.toString())
                        .param("pricingDate", PRICING_DATE.toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk());
    }

    private MasterData mock() {
        return MasterData.builder()
                .id(ID)
                .discountEquipment(DISCOUNT_EQUIPMENT)
                .discountBaseVehicle(DISCOUNT_BASE_VEHICLE)
                .availableToOrder(AVAILABLE_TO_ORDER)
                .targetCountry(TARGET_COUNTRY)
                .active(OmConstants.ACTIVE)
                .comment(COMMENT)
                .build();
    }
}
