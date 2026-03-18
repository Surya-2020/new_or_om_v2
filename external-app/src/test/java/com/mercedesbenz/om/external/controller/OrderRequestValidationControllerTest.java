package com.mercedesbenz.om.external.controller;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import com.mercedesbenz.om.common.service.OrderRequestValidationService;
import com.mercedesbenz.om.external.common.AbstractControllerTest;
import com.mercedesbenz.om.external.config.MockedDataSource;
import com.mercedesbenz.om.external.contoller.OrderRequestValidationController;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;

@SpringBootTest
@ContextConfiguration(classes = MockedDataSource.class)
class OrderRequestValidationControllerTest extends AbstractControllerTest {

    private static final String API_ORDER_REQUEST_VALIDATION_V1 = "/api/order-request-validation/v1/time-span";
    private static final long VALUE = 180L;

    @Mock
    private OrderRequestValidationService orderRequestValidationService;

    @Override
    public Object getController() {
        return new OrderRequestValidationController(orderRequestValidationService);
    }

    @Test
    void testAll() throws Exception {
        when(orderRequestValidationService.getTimeSpan(anyLong(), anyString()))
                .thenReturn(mock());
        mockMvc.perform(get(API_ORDER_REQUEST_VALIDATION_V1)
                        .param("brandId", "3")
                        .param("range", "VS11")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value(mock()));
    }

    private Long mock() {
        return VALUE;
    }
}
