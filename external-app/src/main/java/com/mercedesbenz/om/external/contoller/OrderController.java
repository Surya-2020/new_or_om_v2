package com.mercedesbenz.om.external.contoller;

import static com.mercedesbenz.om.common.util.OmConstants.PROCESS_ORDER;
import static com.mercedesbenz.om.common.util.OmConstants.SUBPROCESS_CREATE;
import static com.mercedesbenz.om.common.util.OmConstants.TYPE_MASTERDATA;
import static com.mercedesbenz.om.common.util.OmConstants.TYPE_SESSION;

import com.mercedesbenz.om.common.dto.MasterDataOrderRequest;
import com.mercedesbenz.om.common.dto.SessionOrderRequest;
import com.mercedesbenz.om.common.dto.request.IdSetRequest;
import com.mercedesbenz.om.common.dto.response.ApiV1OrderResponse;
import com.mercedesbenz.om.common.mapper.OrderMapper;
import com.mercedesbenz.om.common.service.OrderService;
import com.mercedesbenz.om.common.util.LogUtil;
import jakarta.validation.Valid;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping(path = "/api/order/v1")
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<List<ApiV1OrderResponse>> createByMasterData(@RequestBody @Valid MasterDataOrderRequest request) {
        LogUtil.initializeTags(
            String.valueOf(request.getMasterDataId()),
            StringUtils.EMPTY,
            0L,
            PROCESS_ORDER,
            SUBPROCESS_CREATE,
            TYPE_MASTERDATA
        );
        log.info("Entering create with request: {}", request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(OrderMapper.INSTANCE.toResponse(orderService.createFromMasterData(request)));
    }

    @PostMapping("/configuration")
    @PreAuthorize("hasAnyRole('OR_EXT_MD_CREATE_PORTFOLIO_ORDER', 'OR_EXT_MD_CREATE_TEMPLATE_ORDER')")
    public ResponseEntity<List<ApiV1OrderResponse>> createBySession(@RequestBody @Valid SessionOrderRequest request) {
        LogUtil.initializeTags(
            request.getId().toString(),
            StringUtils.EMPTY,
            0L,
            PROCESS_ORDER,
            SUBPROCESS_CREATE,
            TYPE_SESSION
        );
        log.info("Entering create with request: {}", request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(OrderMapper.INSTANCE.toResponse(orderService.create(request)));
    }

    @PostMapping("/reconcile-order-config")
    public String discrepancy(@RequestBody IdSetRequest<String> request) {
        orderService.reconcileOrderConfigs(request.getIds());
        return "Success";
    }
}
