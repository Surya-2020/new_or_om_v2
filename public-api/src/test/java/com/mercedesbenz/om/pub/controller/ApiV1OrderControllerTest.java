package com.mercedesbenz.om.pub.controller;

import com.google.gson.Gson;
import com.mercedesbenz.om.common.config.GsonConfig;
import com.mercedesbenz.om.common.dto.OrderDeliveryLocation;
import com.mercedesbenz.om.common.dto.bbc.ContractPartyDto;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfiguration;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.PriceInformationDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.TaxDto;
import com.mercedesbenz.om.common.dto.request.ApiV1OrderRequest;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.entity.json.VehicleContracts;
import com.mercedesbenz.om.common.service.OrderService;
import com.mercedesbenz.om.common.service.SystemStatusService;
import com.mercedesbenz.om.common.util.OmConstants;
import com.mercedesbenz.om.pub.common.AbstractControllerTest;
import com.mercedesbenz.om.pub.config.MockedDataSource;
import com.mercedesbenz.om.pub.contoller.ApiV1OrderController;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ContextConfiguration;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static com.mercedesbenz.om.common.util.OmConstants.UTF8;
import static java.lang.Boolean.TRUE;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ContextConfiguration(classes = {MockedDataSource.class, GsonConfig.class})
class ApiV1OrderControllerTest extends AbstractControllerTest {

    public static final String API_V_1_ORDER = "/api/v1/order";

    private static final long ID = 1111_1111L;
    private static final String COMMENT = "comment";
    private static final Double DISCOUNT_BASE_VEHICLE = 100.0d;
    private static final Double DISCOUNT_EQUIPMENT = 101.0d;
    private static final double BASE_VEHICLE_PRICE = 150.33;
    private static final String CONSUMING_MARKET = "Europe";
    private static final Boolean IS_VALID = Boolean.FALSE;
    private static final String EXTERNAL_REFERENCE_NUMBER = "EU_01";
    private static final String ORDER_NUMBER = "112_EU-de";

    private static final String CUSTOMER_NUMBER = "11_22_EURA_MOBIL_de";
    private static final int PAGE = 1;
    private static final int PAGE_SIZE = 100;
    private static final String SORT = "number";
    private static final String DIRECTION = "asc";
    private static final String COMMISSION_NUMBER = "comm123";

    @Autowired
    private final Gson gson = new Gson();

    @Mock
    private OrderService orderService;
    @Mock
    private SystemStatusService systemStatusService;

    @Override
    public Object getController() {
        return new ApiV1OrderController(orderService, systemStatusService);
    }

    @Test
    @WithMockUser(authorities = {CUSTOMER_NUMBER})
    void findAllByExternalReferenceNumberTest() throws Exception {
        var mock = List.of(mock());
        var order = mock.get(0);
        var addedOption = order.getAddedOptions().get(0);
        var priceInformation = addedOption.getPriceInformation();
        var tax = priceInformation.getTaxes().get(0);
        when(orderService.findAllByExternalReferenceNumberAndVisible(EXTERNAL_REFERENCE_NUMBER, TRUE, CUSTOMER_NUMBER, PAGE, PAGE_SIZE, SORT, DIRECTION))
                .thenReturn(new PageImpl<>(mock));
        mockMvc.perform(get(API_V_1_ORDER)
                        .queryParam("externalReferenceNumber", EXTERNAL_REFERENCE_NUMBER)
                        .queryParam("page", String.valueOf(PAGE))
                        .queryParam("pageSize", String.valueOf(PAGE_SIZE))
                        .queryParam("sort", SORT)
                        .queryParam("direction", DIRECTION)
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(mock.size()))
                .andExpect(jsonPath("$.content[0].discountEquipment").value(order.getDiscountEquipment()))
                .andExpect(jsonPath("$.content[0].discountBaseVehicle").value(order.getDiscountBaseVehicle()))
                .andExpect(jsonPath("$.content[0].baseVehiclePrice").value(order.getBaseVehiclePrice()))
                .andExpect(jsonPath("$.content[0].consumingMarket").value(order.getConsumingMarket()))
                .andExpect(jsonPath("$.content[0].externalReferenceNumber").value(order.getExternalReferenceNumber()))
                .andExpect(jsonPath("$.content[0].isValid").value(order.getIsValid().toString()))
                .andExpect(jsonPath("$.content[0].configurationChange.addedOptions.length()").value(order.getAddedOptions().size()))
                .andExpect(jsonPath("$.content[0].configurationChange.addedOptions[0].name").value(addedOption.getName()))
                .andExpect(jsonPath("$.content[0].configurationChange.addedOptions[0].code").value(addedOption.getCode()))
                .andExpect(jsonPath("$.content[0].configurationChange.addedOptions[0].codeType").value(addedOption.getCodeType()))
                .andExpect(jsonPath("$.content[0].configurationChange.addedOptions[0].priceInformation.price").value(priceInformation.getPrice()))
                .andExpect(jsonPath("$.content[0].configurationChange.addedOptions[0].priceInformation.netPrice").value(priceInformation.getNetPrice()))
                .andExpect(jsonPath("$.content[0].configurationChange.addedOptions[0].priceInformation.currency").value(priceInformation.getCurrency()))
                .andExpect(jsonPath("$.content[0].configurationChange.addedOptions[0].priceInformation.taxes.length()").value(priceInformation.getTaxes().size()))
                .andExpect(jsonPath("$.content[0].configurationChange.addedOptions[0].priceInformation.taxes[0].charge").value(tax.getCharge()));
    }

    @Test
    @WithMockUser(authorities = {CUSTOMER_NUMBER})
    void findByIdTest() throws Exception {
        Order mock = mock();
        when(orderService.findByNumberAndVisible(ORDER_NUMBER, CUSTOMER_NUMBER, TRUE))
                .thenReturn(mock);
        mockMvc.perform(get(API_V_1_ORDER +"/"+ ORDER_NUMBER)
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.discountEquipment").value(mock.getDiscountEquipment()))
                .andExpect(jsonPath("$.discountBaseVehicle").value(mock.getDiscountBaseVehicle()))
                .andExpect(jsonPath("$.baseVehiclePrice").value(mock.getBaseVehiclePrice()))
                .andExpect(jsonPath("$.consumingMarket").value(mock.getConsumingMarket()))
                .andExpect(jsonPath("$.isValid").value(mock.getIsValid().toString()));
    }

    @Test
    @WithMockUser(authorities = {CUSTOMER_NUMBER})
    void createTest() throws Exception {
        var order = mock();
        var requestMock = requestMock();
        when(orderService.create(CUSTOMER_NUMBER, requestMock))
                .thenReturn(order);
        mockMvc.perform(post(API_V_1_ORDER)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(gson.toJson(requestMock))
                        .accept(MediaType.APPLICATION_JSON_VALUE)
                        .characterEncoding(UTF8))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.discountEquipment").value(order.getDiscountEquipment()));
    }

    @Test
    @WithMockUser(authorities = {CUSTOMER_NUMBER})
    void copyConfigurationForSixtOrdersTest() throws Exception {
        var rangeStart = "1000";
        var rangeEnd = "1005";
        doNothing().when(orderService)
                        .copyConfigurationForSixtOrders(rangeStart, rangeEnd);
        mockMvc.perform(get(API_V_1_ORDER +"/"+ "copy-configuration-sixt-orders")
                        .param("commissionNumberFrom", rangeStart)
                        .param("commissionNumberTo", rangeEnd)
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value("copy-configuration-sixt-orders done"));
    }

    @Test
    @WithMockUser(authorities = {CUSTOMER_NUMBER})
    void updateSixtOrderTest() throws Exception {
        doNothing().when(orderService)
                .updateSixtOrdersWithColorCodes();
        mockMvc.perform(put(API_V_1_ORDER + "/update-sixt-orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(authorities = {CUSTOMER_NUMBER})
    void getAllOrdersWithStatusOrangeTest() throws Exception {
        var mockOrders = List.of(Order.builder().build());
        when(orderService.getAllOrdersWithStatusOrange(CUSTOMER_NUMBER)).thenReturn(mockOrders);

        mockMvc.perform(get(API_V_1_ORDER + "/config-change")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(mockOrders.size()));
    }

    @Test
    @WithMockUser(authorities = {CUSTOMER_NUMBER})
    void updateOrangeOrderStatusByCommissionNumberTest() throws Exception {
        doNothing().when(orderService).updateOrangeOrderStatusByCommissionNumber(COMMISSION_NUMBER, CUSTOMER_NUMBER);

        mockMvc.perform(put(API_V_1_ORDER + "/config-change/" + COMMISSION_NUMBER)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(status().isOk());

        Mockito.verify(orderService).updateOrangeOrderStatusByCommissionNumber(COMMISSION_NUMBER, CUSTOMER_NUMBER);
    }

    @Test
    @WithMockUser(authorities = {CUSTOMER_NUMBER})
    void updateOrangeOrdersStatusTest() throws Exception {
        var commissionNumbers = Set.of(COMMISSION_NUMBER);
        doNothing().when(orderService).updateOrangeOrdersStatus(commissionNumbers, CUSTOMER_NUMBER);

        mockMvc.perform(put(API_V_1_ORDER + "/config-change/bulk")
                .content(gson.toJson(commissionNumbers))
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(status().isOk());

        Mockito.verify(orderService).updateOrangeOrdersStatus(commissionNumbers, CUSTOMER_NUMBER);
    }

    private ApiV1OrderRequest requestMock() {
        var today = LocalDate.now();
        return ApiV1OrderRequest.builder()
                .portfolioId(ID)
                .vehicleContracts(VehicleContracts.builder()
                        .contractParty(ContractPartyDto.builder()
                                .contractPartyId("Test-Id")
                                .contractPartyRole("")
                                .build())
                        .isLeasing(false)
                        .contractPrice(0d)
                        .requestedDeliveryDateFrom(today)
                        .requestedDeliveryDateTo(today)
                        .build())
                .vehicleConfiguration(VehicleConfiguration.builder()
                        .vehicleConfigurationEquipments(List.of(
                                VehicleConfigurationEquipmentDto.builder()
                                        .code("Test-Code")
                                        .codeType("Test-CodeType")
                                        .priceInformation(PriceInformationDto.builder()
                                                .netPrice(0d)
                                                .build())
                                        .build()
                        ))
                        .build())
                .deliveryLocation(OrderDeliveryLocation.builder()
                        .tosKey("Test-tosKey")
                        .locationName("Test-Loc")
                        .build())
                .deltaWeight(0d)
                .baseVehiclePrice(0d)
                .totalVehiclePrice(0d)
                .externalReferenceNumber("")
                .build();
    }

    private Order mock() {
        return Order.builder()
                .id(ID)
                .vehicleConfiguration(VehicleConfiguration.builder().build())
                .discountBaseVehicle(DISCOUNT_BASE_VEHICLE)
                .discountEquipment(DISCOUNT_EQUIPMENT)
                .consumingMarket(CONSUMING_MARKET)
                .baseVehiclePrice(BigDecimal.valueOf(BASE_VEHICLE_PRICE))
                .externalReferenceNumber(EXTERNAL_REFERENCE_NUMBER)
                .isValid(IS_VALID)
                .active(OmConstants.ACTIVE)
                .comment(COMMENT)
                .addedOptions(List.of(VehicleConfigurationEquipmentDto.builder()
                        .name("B06R")
                        .code("B51")
                        .codeType("9")
                        .priceInformation(PriceInformationDto.builder()
                                .price(10d)
                                .netPrice(15d)
                                .currency("EUR")
                                .taxes(List.of(TaxDto.builder()
                                        .charge(5d)
                                        .build()))
                                .build())
                        .build())
                )
                .build();
    }
}
