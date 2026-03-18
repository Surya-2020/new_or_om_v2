package com.mercedesbenz.om.internal.controller;

import static com.mercedesbenz.om.common.util.OmConstants.ACTIVE;
import static com.mercedesbenz.om.common.util.OmConstants.UTF8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.google.gson.Gson;
import com.mercedesbenz.om.common.config.GsonConfig;
import com.mercedesbenz.om.common.dto.PriceProtectionDetailsDto;
import com.mercedesbenz.om.common.dto.PriceProtectionDto;
import com.mercedesbenz.om.common.dto.request.ExportIdSetRequest;
import com.mercedesbenz.om.common.dto.request.IdSetRequest;
import com.mercedesbenz.om.common.entity.PriceProtection;
import com.mercedesbenz.om.common.entity.enumerated.PricingDate;
import com.mercedesbenz.om.common.exception.EntityNotFoundException;
import com.mercedesbenz.om.common.service.PriceProtectionService;
import com.mercedesbenz.om.internal.common.AbstractControllerTest;
import com.mercedesbenz.om.internal.config.MockedDataSource;
import com.mercedesbenz.om.internal.contoller.PriceProtectionController;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;

@SpringBootTest
@ContextConfiguration(classes = {MockedDataSource.class, GsonConfig.class})
class PriceProtectionControllerTest extends AbstractControllerTest {

    public static final String API_PRICE_PROTECTION_V_1 = "/api/price-protection/v1";
    private static final long ID = 1111_1111L;
    private static final long NOT_EXISTING_ID = -999999L;
    private static final int PRICE_PROTECTION_PERIOD = 10;
    private static final String PRICE_PROTECTION_START = "2007-12-03";
    private static final String PRICE_PROTECTION_END = "2007-12-04";
    @Autowired
    private Gson gson;
    @Mock
    private PriceProtectionService priceProtectionService;
    @Override
    public Object getController() {
        return new PriceProtectionController(priceProtectionService);
    }

    @Test
    void allTest() throws Exception {
        var pricingDate = PricingDate.ORDER_DATE.toString();
        var response = PriceProtectionDetailsDto.builder()
                .pricingDate(pricingDate)
                .priceProtectionList(List.of(mock()))
                .build();
        when(priceProtectionService.all(ID, ""))
                .thenReturn(response);
        mockMvc.perform(get(API_PRICE_PROTECTION_V_1)
                        .param("brandId", String.valueOf(ID))
                        .param("query", "")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pricingDate").value(response.getPricingDate()
                ))
                .andExpect(jsonPath("$.priceProtectionList").isArray())
                .andExpect(jsonPath("$.priceProtectionList.length()").value(response.getPriceProtectionList().size()))
                .andExpect(jsonPath("$.priceProtectionList.[0].id").value(ID))
                .andExpect(jsonPath("$.priceProtectionList.[0].priceProtectionStart").value(PRICE_PROTECTION_START))
                .andExpect(jsonPath("$.priceProtectionList.[0].priceProtectionPeriod").value(PRICE_PROTECTION_PERIOD))
                .andExpect(jsonPath("$.priceProtectionList.[0].priceProtectionEnd").value(PRICE_PROTECTION_END))
                .andExpect(jsonPath("$.priceProtectionList.[0].active").value(String.valueOf(ACTIVE)));
    }

    @Test
    void updatePricingDateDefaultSettingsTest() throws Exception {
        doNothing().when(priceProtectionService).updatePricingDateDefaultSettings(
                ID, PricingDate.ORDER_DATE.getDate());
        mockMvc.perform(put(API_PRICE_PROTECTION_V_1 + "/pricing-date")
                        .param("brandId", String.valueOf(ID))
                        .param("pricingDate", PricingDate.ORDER_DATE.getDate())
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk());
        verify(priceProtectionService, times(1))
                .updatePricingDateDefaultSettings(ID, PricingDate.ORDER_DATE.getDate());
    }

    @Test
    void findByIdTest() throws Exception {
        when(priceProtectionService.findById(ID))
                .thenReturn(priceProtectionMock());
        mockMvc.perform(get(API_PRICE_PROTECTION_V_1 + "/"+ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ID))
                .andExpect(jsonPath("$.priceProtectionStart").value(PRICE_PROTECTION_START))
                .andExpect(jsonPath("$.priceProtectionPeriod").value(PRICE_PROTECTION_PERIOD))
                .andExpect(jsonPath("$.priceProtectionEnd").value(PRICE_PROTECTION_END))
                .andExpect(jsonPath("$.active").value(String.valueOf(ACTIVE)));
    }

    @Test
    void deleteByIdTest() throws Exception {
        List<Long> idsList = List.of(1L, 2L);
        IdSetRequest<Long> idSetRequest = ExportIdSetRequest.<Long>builder()
                .ids(idsList)
                .build();
        doNothing().when(priceProtectionService).deleteByIds(idsList);

        mockMvc.perform(delete(API_PRICE_PROTECTION_V_1)
                        .content(gson.toJson(idSetRequest))
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk());
    }

    @Test
    void createTest() throws Exception {
        ArgumentCaptor<PriceProtection> captor = ArgumentCaptor.forClass(PriceProtection.class);

        when(priceProtectionService.create(captor.capture()))
                .thenReturn(priceProtectionMock());

        mockMvc.perform(post(API_PRICE_PROTECTION_V_1)
                        .content(gsonMock())
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON_VALUE)
                        .characterEncoding(UTF8))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(ID))
                .andExpect(jsonPath("$.priceProtectionStart").value(PRICE_PROTECTION_START))
                .andExpect(jsonPath("$.priceProtectionPeriod").value(PRICE_PROTECTION_PERIOD))
                .andExpect(jsonPath("$.priceProtectionEnd").value(PRICE_PROTECTION_END))
                .andExpect(jsonPath("$.active").value(String.valueOf(ACTIVE)));

        assertEquals(ID, captor.getValue().getId());
        assertEquals(LocalDate.parse(PRICE_PROTECTION_START), captor.getValue().getPriceProtectionStart());
        assertEquals(PRICE_PROTECTION_PERIOD, captor.getValue().getPriceProtectionPeriod());
        assertEquals(LocalDate.parse(PRICE_PROTECTION_END), captor.getValue().getPriceProtectionEnd());
        assertEquals(ACTIVE, captor.getValue().isActive());
    }

    @Test
    void createOrUpdateTest() throws Exception {
        List<PriceProtection> response = List.of(priceProtectionMock());
        when(priceProtectionService.createOrUpdate(response))
                .thenReturn(response);

        String content = gson.toJson(List.of(mock()));
        mockMvc.perform(post(API_PRICE_PROTECTION_V_1+"/create-or-update")
                        .content(content)
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON_VALUE)
                        .characterEncoding(UTF8))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(response.size()))
                .andExpect(jsonPath("$.[0].id").value(ID))
                .andExpect(jsonPath("$.[0].priceProtectionStart").value(PRICE_PROTECTION_START))
                .andExpect(jsonPath("$.[0].priceProtectionPeriod").value(PRICE_PROTECTION_PERIOD))
                .andExpect(jsonPath("$.[0].priceProtectionEnd").value(PRICE_PROTECTION_END))
                .andExpect(jsonPath("$.[0].active").value(String.valueOf(ACTIVE)));
    }

    @Test
    void updateTest() throws Exception {
        ArgumentCaptor<PriceProtection> captor = ArgumentCaptor.forClass(PriceProtection.class);
        when(priceProtectionService.update(eq(ID), captor.capture()))
                .thenReturn(priceProtectionMock());

        mockMvc.perform(put(API_PRICE_PROTECTION_V_1 + "/"+ID)
                        .content(gsonMock())
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON_VALUE)
                        .characterEncoding(UTF8))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ID))
                .andExpect(jsonPath("$.priceProtectionStart").value(PRICE_PROTECTION_START))
                .andExpect(jsonPath("$.priceProtectionPeriod").value(PRICE_PROTECTION_PERIOD))
                .andExpect(jsonPath("$.priceProtectionEnd").value(PRICE_PROTECTION_END))
                .andExpect(jsonPath("$.active").value(String.valueOf(ACTIVE)));

        assertEquals(ID, captor.getValue().getId());
        assertEquals(LocalDate.parse(PRICE_PROTECTION_START), captor.getValue().getPriceProtectionStart());
        assertEquals(PRICE_PROTECTION_PERIOD, captor.getValue().getPriceProtectionPeriod());
        assertEquals(LocalDate.parse(PRICE_PROTECTION_END), captor.getValue().getPriceProtectionEnd());
        assertEquals(ACTIVE, captor.getValue().isActive());

        when(priceProtectionService.update(eq(NOT_EXISTING_ID), any()))
                .thenThrow(EntityNotFoundException.class);

        mockMvc.perform(put(API_PRICE_PROTECTION_V_1 + NOT_EXISTING_ID)
                        .content(gsonMock())
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isNotFound());
    }

    PriceProtection priceProtectionMock() {
        return PriceProtection.builder()
                .id(ID)
                .priceProtectionStart(LocalDate.parse(PRICE_PROTECTION_START))
                .priceProtectionPeriod(PRICE_PROTECTION_PERIOD)
                .priceProtectionEnd(LocalDate.parse(PRICE_PROTECTION_END))
                .active(ACTIVE).build();
    }

    PriceProtectionDto mock() {
        return PriceProtectionDto.builder()
                .id(ID).priceProtectionStart(PRICE_PROTECTION_START)
                .priceProtectionPeriod(PRICE_PROTECTION_PERIOD)
                .priceProtectionEnd(PRICE_PROTECTION_END)
                .active(ACTIVE).build();
    }

    String gsonMock() {
        return gson.toJson(mock());
    }
}
