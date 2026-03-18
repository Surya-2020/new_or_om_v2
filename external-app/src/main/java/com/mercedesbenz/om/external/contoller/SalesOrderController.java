package com.mercedesbenz.om.external.contoller;

import static com.mercedesbenz.om.common.enumeration.FileType.CSV;
import static com.mercedesbenz.om.common.enumeration.FileType.XLSX;
import static com.mercedesbenz.om.common.export.util.FileNameUtils.Header.*;
import static com.mercedesbenz.om.common.util.OmConstants.BERLIN_TIMEZONE;
import static com.mercedesbenz.om.common.util.OmConstants.CSV_FILE_NAME_TIMESTAMP;
import static java.lang.String.format;
import static org.springframework.http.HttpHeaders.ACCESS_CONTROL_EXPOSE_HEADERS;
import static org.springframework.http.HttpHeaders.CONTENT_DISPOSITION;

import com.mercedesbenz.om.common.dto.IdSetResponseDto;
import com.mercedesbenz.om.common.dto.SalesOrderDetailsDto;
import com.mercedesbenz.om.common.dto.SalesOrderOverviewDto;
import com.mercedesbenz.om.common.dto.page.PageableRequest;
import com.mercedesbenz.om.common.dto.request.ExportIdSetRequest;
import com.mercedesbenz.om.common.dto.request.IdSetRequest;
import com.mercedesbenz.om.common.dto.response.ResultPage;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.enumeration.FileType;
import com.mercedesbenz.om.common.enumeration.OrderAmendStatus;
import com.mercedesbenz.om.common.enumeration.TimeRange;
import com.mercedesbenz.om.common.mapper.IdSetRequestMapper;
import com.mercedesbenz.om.common.security.helper.AuthorityHelper;
import com.mercedesbenz.om.common.service.OrderAmendmentSettingsService;
import com.mercedesbenz.om.common.service.SalesOrderService;
import com.mercedesbenz.om.common.util.ApplicationContextUtil;
import jakarta.validation.Valid;

import java.io.IOException;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping(path = "/api/sales-order/v1")
public class SalesOrderController {

  private final AuthorityHelper authorityHelper;
  private final ApplicationContextUtil applicationContextUtil;
  private final SalesOrderService salesOrderService;
  private final OrderAmendmentSettingsService orderAmendmentSettingsService;

  @PostMapping("/search")
  @PreAuthorize("@authorityHelper.hasSameBrandId(#brandId, 'OR_EXT_OM_READ_ORDERS')")
  public ResponseEntity<ResultPage<SalesOrderOverviewDto>> search(@RequestParam long brandId,
      @RequestBody PageableRequest pageableRequest,
      @RequestParam(defaultValue = "true") boolean current,
      @RequestParam(defaultValue = "ALL")  OrderAmendStatus amendStatus) {
    log.info("Entering search with brandId: {}, query: {}, current: {}", brandId, pageableRequest,
        current);
    return ResponseEntity.ok(
        new ResultPage<>(salesOrderService.search(brandId, pageableRequest, current, amendStatus)
                                          .map(source ->
                                              SalesOrderOverviewDto.fromOrder(source,
                                                  applicationContextUtil.isExternalApp(),orderAmendmentSettingsService))
        ));
  }

  @GetMapping("/filter-options")
  @PreAuthorize("@authorityHelper.hasSameBrandId(#brandId, 'OR_EXT_OM_READ_ORDERS')")
  public ResponseEntity<List<String>> getFilterOptions(@RequestParam long brandId,
      @RequestParam String columnName,
      @RequestParam(defaultValue = "true") boolean current) {
    log.info("Entering ids with brandId: {}, columnName: {}", brandId, columnName);
    return ResponseEntity.ok(salesOrderService.getFilterOptions(brandId, columnName, current));
  }

  @GetMapping("/ids")
  @PreAuthorize("@authorityHelper.hasSameBrandId(#brandId, 'OR_EXT_OM_READ_ORDERS')")
  public ResponseEntity<List<Long>> search(@RequestParam long brandId,
      @RequestParam(required = false) String query) {
    log.info("Entering ids with brandId: {}, query: {}", brandId, query);
    return ResponseEntity.ok(salesOrderService.ids(brandId, query));
  }

  @GetMapping("/{id}/details")
  @PreAuthorize("hasAnyRole('OR_EXT_OM_READ_ORDERS')")
  public ResponseEntity<SalesOrderDetailsDto> details(@PathVariable("id") long id) {
    log.info("Entering sales order details with id: {}", id);
    return ResponseEntity.ok(salesOrderService.details(id));
  }

  @PutMapping("/{id}")
  @PreAuthorize("hasAnyRole('OR_EXT_OM_UPDATE_ORDERS')")
  public ResponseEntity<SalesOrderDetailsDto> edit(@PathVariable("id") long id,
      @RequestBody SalesOrderDetailsDto dto,
      @RequestParam(defaultValue = "true") boolean sendToAFAB) {
    log.info("Entering edit with id: {}, dto: {}", id, dto);
    return ResponseEntity.ok(salesOrderService.edit(id, dto, sendToAFAB));
  }

  @GetMapping("/filter")
  @PreAuthorize("@authorityHelper.hasSameBrandId(#brandId, 'OR_EXT_OM_READ_ORDERS')")
  public ResponseEntity<Order> filter(@RequestParam long brandId,
      @RequestParam(required = false) String query) {
    log.info("Entering filter with brandId: {}, query: {}", brandId, query);
    return ResponseEntity.ok(salesOrderService.filter(brandId, query));
  }

  @GetMapping("/export")
  public ResponseEntity<ByteArrayResource> exportCsv(@RequestParam FileType fileType,
                                                     @RequestParam TimeRange timeRange) {
    var range = timeRange.getTimeRange();
    log.info("Entering exportKpi with fileType: {}, range: {}", fileType, range);
    var isComplete = range.equals(TimeRange.COMPLETE.getTimeRange());
    return ResponseEntity.ok()
            .contentType(MediaType.asMediaType(fileType.getMediaType()))
            .header(CONTENT_DISPOSITION, format(isComplete ?
                            ATTACHMENT_SALES_KPI_FILENAME_COMPLETE :
                            ATTACHMENT_SALES_KPI_FILENAME_MONTHLY,
                    DateTimeFormatter.ofPattern(CSV_FILE_NAME_TIMESTAMP)
                            .format(Instant.now().atZone(ZoneId.of(BERLIN_TIMEZONE))))
                    + fileType.getExtension())
            .header(ACCESS_CONTROL_EXPOSE_HEADERS, CONTENT_DISPOSITION)
            .body(new ByteArrayResource(salesOrderService.exportKpi(fileType, range)));
  }

  @PatchMapping("/archive-or-restore")
  @PreAuthorize("hasAnyRole('OR_EXT_OM_UPDATE_ORDERS')")
  public ResponseEntity<IdSetResponseDto> archiveOrRestore(@RequestParam boolean active,
      @RequestBody IdSetRequest<Long> request,
      @RequestParam long brandId) {
    log.info("Entering archiveOrRestore with request: {}, active: {}", request, active);
    return ResponseEntity.ok(IdSetRequestMapper.INSTANCE.mapIdsToResponse(
        salesOrderService.archiveOrRestore(request.getIds(), active, brandId)));
  }

  @PutMapping("/status")
  public void updateStatus(@RequestParam long brandId,
      @RequestBody @Valid IdSetRequest<Long> request) {
    log.info("Entering update with brandId: {}, request: {}", brandId, request);
    salesOrderService.updateStatus(brandId, request);
  }

  @PostMapping("/export/general")
  @PreAuthorize("@authorityHelper.hasSameBrandId(#brandId, 'OR_EXT_OM_READ_ORDERS','OR_EXT_OM_UPDATE_ORDERS')")
  public ResponseEntity<ByteArrayResource> exportGeneral(@RequestParam long brandId,
      @RequestBody @Valid ExportIdSetRequest<Long> request) throws IOException {
    log.info("Entering exportCsvGeneral() with brandId: {}, request: {}", brandId, request);
    request.validateFileType(CSV, XLSX);
    var fileName = salesOrderService.generateGeneralFileName(brandId, request.getIds(),
        request.getFileType());
    return ResponseEntity.ok()
                         .contentType(MediaType.asMediaType(request.getFileType()
                                                                   .getMediaType()))
                         .header(CONTENT_DISPOSITION,
                             fileName.get(1))
                         .header(ACCESS_CONTROL_EXPOSE_HEADERS,
                             CONTENT_DISPOSITION)
                         .body(new ByteArrayResource(
                             salesOrderService.exportGeneral(brandId, request.getIds(),
                                 request.getFileType(), fileName.get(0))));
  }
}
