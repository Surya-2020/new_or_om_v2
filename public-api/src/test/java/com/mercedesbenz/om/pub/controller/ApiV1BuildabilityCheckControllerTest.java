package com.mercedesbenz.om.pub.controller;

import com.google.gson.Gson;
import com.mercedesbenz.om.common.config.GsonConfig;
import com.mercedesbenz.om.common.dto.bbc.BuildabilityRequestDto;
import com.mercedesbenz.om.common.dto.bbc.ContractPartyDto;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfiguration;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.PriceInformationDto;
import com.mercedesbenz.om.common.entity.json.VehicleContracts;
import com.mercedesbenz.om.common.service.BuildabilityService;
import com.mercedesbenz.om.common.service.CountryService;
import com.mercedesbenz.om.common.service.SystemStatusService;
import com.mercedesbenz.om.pub.common.AbstractControllerTest;
import com.mercedesbenz.om.pub.config.MockedDataSource;
import com.mercedesbenz.om.pub.contoller.ApiV1BuildabilityCheckController;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ContextConfiguration;

import java.time.LocalDate;
import java.util.List;

import static com.mercedesbenz.om.common.util.OmConstants.UTF8;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ContextConfiguration(classes = {MockedDataSource.class, GsonConfig.class})
class ApiV1BuildabilityCheckControllerTest extends AbstractControllerTest {

    public static final String API_V_1_BBKP = "/api/v1/buildability-check";

    private static final long PORTFOLIO_ID = 1111_1111L;
    private static final String AUTHORITY = "EURA MOBIL";

    @Mock
    private BuildabilityService buildabilityService;
    @Mock
    private CountryService countryService;
    @Mock
    private SystemStatusService systemStatusService;
    @Autowired
    private final Gson gson = new Gson();

    @Override
    public Object getController() {
        return new ApiV1BuildabilityCheckController(buildabilityService, countryService, systemStatusService);
    }

    @Test
    @WithMockUser(authorities = {AUTHORITY})
    void buildabilityCheckTest() throws Exception {
        var requestMock = requestMock();
        doNothing().when(buildabilityService)
                .checkWithCustomerValidation(AUTHORITY, requestMock);
        mockMvc.perform(post(API_V_1_BBKP)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(gson.toJson(requestMock))
                        .accept(MediaType.APPLICATION_JSON_VALUE)
                        .characterEncoding(UTF8))
                .andExpect(status().isOk());
        verify(buildabilityService, times(1)).checkWithCustomerValidation(AUTHORITY, requestMock);
    }

    private BuildabilityRequestDto requestMock() {
        var today = LocalDate.now();
        return BuildabilityRequestDto.builder()
                .portfolioId(PORTFOLIO_ID)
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
                .baseVehiclePrice(0d)
                .totalVehiclePrice(0d)
                .build();
    }
}
