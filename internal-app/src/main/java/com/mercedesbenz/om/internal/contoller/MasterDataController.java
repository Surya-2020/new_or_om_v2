package com.mercedesbenz.om.internal.contoller;

import static com.mercedesbenz.om.common.enumeration.FileType.CSV;
import static com.mercedesbenz.om.common.enumeration.FileType.XLSX;
import static com.mercedesbenz.om.common.enumeration.MasterDataType.SALES_TYPES;
import static com.mercedesbenz.om.common.export.util.FileNameUtils.Header.ATTACHMENT_MASTER_DATA_PORTFOLIO_FILENAME;
import static com.mercedesbenz.om.common.util.OmConstants.BERLIN_TIMEZONE;
import static com.mercedesbenz.om.common.util.OmConstants.CSV_FILE_NAME_TIMESTAMP;
import static com.mercedesbenz.om.common.util.OmConstants.DEFAULT_LANGUAGE;
import static com.mercedesbenz.om.common.util.OmConstants.PROCESS_NIGHTLY_JOB;
import static java.lang.String.format;
import static org.springframework.http.HttpHeaders.ACCESS_CONTROL_EXPOSE_HEADERS;
import static org.springframework.http.HttpHeaders.CONTENT_DISPOSITION;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Set;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.github.fge.jsonpatch.JsonPatch;
import com.mercedesbenz.om.common.dto.MasterDataDto;
import com.mercedesbenz.om.common.dto.MasterDataOverviewDto;
import com.mercedesbenz.om.common.dto.PortfolioOptionalCodesDto;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigDto;
import com.mercedesbenz.om.common.dto.page.PageableRequest;
import com.mercedesbenz.om.common.dto.request.ExportIdSetRequest;
import com.mercedesbenz.om.common.dto.request.IdSetRequest;
import com.mercedesbenz.om.common.dto.response.ResultPage;
import com.mercedesbenz.om.common.dto.session.PortfolioCreateOrEditRequest;
import com.mercedesbenz.om.common.mapper.MasterDataMapper;
import com.mercedesbenz.om.common.security.helper.AuthorityHelper;
import com.mercedesbenz.om.common.service.MasterDataService;
import com.mercedesbenz.om.common.util.LogUtil;
import com.mercedesbenz.om.internal.NotificationWebSocketHandler;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping(path = "/api/master-data/v1")
public class MasterDataController {

  private final AuthorityHelper authorityHelper;
  private final MasterDataService masterDataService;
  private final NotificationWebSocketHandler notificationWebSocketHandler;

  @GetMapping("/years")
  @PreAuthorize("@authorityHelper.hasSameBrandId(#brandId, 'OR_DP_READ_DELIVERYPLAN')")
  public ResponseEntity<Set<Integer>> years(@RequestParam long brandId) {
    log.info("Entering years");
    return ResponseEntity.ok(masterDataService.years(brandId));
  }

  @PostMapping("/search")
  @PreAuthorize("@authorityHelper.hasSameBrandId(#brandId, 'OR_MD_READ_MASTERDATA_PORTFOLIO')")
  public ResponseEntity<ResultPage<MasterDataOverviewDto>> search(@RequestParam long brandId,
      @RequestParam(defaultValue = "true") boolean current,
      @RequestParam(defaultValue = DEFAULT_LANGUAGE) String language,
      @RequestBody(required = false) PageableRequest pageableRequest) {
    log.info("Entering search with brandId: {}, current: {}, language: {}, query: {}", brandId,
        current, language, pageableRequest);
    return ResponseEntity.ok(
        new ResultPage<>(
            masterDataService.search(brandId, SALES_TYPES, language, current,
                                 pageableRequest)
                             .map(MasterDataOverviewDto::toOverview)
        )
    );
  }

  @GetMapping("/filter-options")
  @PreAuthorize("@authorityHelper.hasSameBrandId(#brandId, 'OR_MD_READ_MASTERDATA_PORTFOLIO')")
  public ResponseEntity<List<String>> getFilterOptions(@RequestParam long brandId,
      @RequestParam(defaultValue = "true") boolean current,
      @RequestParam String columnName) {
    log.info("Entering ids with brandId: {}, current: {}, columnName: {}", brandId, current,
        columnName);
    return ResponseEntity.ok(
        masterDataService.getFilterOptions(brandId, SALES_TYPES, current,
            columnName));
  }

  @DeleteMapping
  @PreAuthorize("hasAnyRole('OR_MD_CREATE_UPDATE_DELETE_MASTERDATA')")
  public void delete(@RequestParam boolean active, @RequestParam long brandId,
      @RequestBody IdSetRequest<Long> request) {
    log.info("Entering delete with request: {}, active: {}, brandId: {}", request, active,
        brandId);
    masterDataService.delete(request.getIds(), active, brandId, SALES_TYPES);
  }

  @DeleteMapping("/hide")
  @PreAuthorize("@authorityHelper.hasSameBrandId(#brandId,'OR_MD_CREATE_UPDATE_DELETE_MASTERDATA')")
  public void hide(@RequestParam long brandId, @RequestBody IdSetRequest<Long> request) {
    log.info("Entering hide with request: {}", request);
    masterDataService.toggleHidden(brandId, request.getIds());
    notificationWebSocketHandler.broadcastOnEvent();
  }

  @GetMapping("/{id}/validate")
  public void validateById(@PathVariable long id) {
    log.info("Entering validate by id: {}", id);
    masterDataService.validateById(id);
  }

  @GetMapping("/validate")
  public void validatePortfolios() {
    LogUtil.logStart(PROCESS_NIGHTLY_JOB);
    log.info("Nightly buildability job started");
    masterDataService.validate();
    log.info("Nightly optional code job started");
    masterDataService.optionalCodeJob();
    log.info("Notifications push started");
    masterDataService.mddNotificationJob();
    LogUtil.logEndNested(PROCESS_NIGHTLY_JOB);
  }

  @GetMapping("/run/nightly-buildability-job")
  public ResponseEntity<String> runNightlyBuildabilityJob() {
    log.info("Nightly buildability job started");
    masterDataService.validate();
    return ResponseEntity.status(HttpStatus.OK).body("Success");
  }

  @Operation(summary = "Summary of the operation",
      description = "Description of the operation",
      requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(
          mediaType = "application/json-patch+json",
          array = @ArraySchema(schema = @Schema(implementation = JsonPatch.class)),
          examples = @ExampleObject(value = """
              [\040
                  {"op":"replace","path":"/comment","value":"some_new_comment"},
                  {"op":"replace","path":"/name","value":"some_new_name"}\040
               ]
              """)
      ))
  )
  @PatchMapping(path = "/{id}", consumes = "application/json-patch+json")
  @PreAuthorize("hasAnyRole('OR_MD_CREATE_UPDATE_DELETE_MASTERDATA')")
  public ResponseEntity<MasterDataDto> patch(@PathVariable long id, @RequestBody String jsonNode) {
    return ResponseEntity.ok(MasterDataMapper.INSTANCE.toDto(masterDataService.patch(id, jsonNode)));
  }

  @GetMapping("/portfolio-names")
  @PreAuthorize("@authorityHelper.hasSameBrandId(#brandId, 'OR_MD_READ_MASTERDATA_PORTFOLIO')")
  public ResponseEntity<Set<String>> portfolioModelNames(@RequestParam long brandId) {
    log.info("Entering portfolio model names with brandId: {}", brandId);
    return ResponseEntity.ok(masterDataService.getPortfolioModelNames(brandId));
  }

  @PostMapping("/export")
  @PreAuthorize("@authorityHelper.hasSameBrandId(#brandId, 'OR_READ', 'OR_READ_MDS_PORT_INT', 'OR_WRITE_MDS_PORT_INT', 'OR_MD_READ_MASTERDATA_PORTFOLIO')")
  public ResponseEntity<ByteArrayResource> export(@RequestParam long brandId,
      @RequestParam String brandName,
      @RequestParam(defaultValue = "true") boolean current,
      @RequestParam(defaultValue = DEFAULT_LANGUAGE) String language,
      @RequestBody @Valid ExportIdSetRequest<Long> request) {
    log.info(
        "Export Internal MaterProfile csv for brandId: {}, brandName: {},current: {}, language: {} fileType: {}",
        brandId, brandName, current, language, request.getFileType());
    request.validateFileType(CSV, XLSX);
    return ResponseEntity.ok()
                         .contentType(MediaType.asMediaType(request.getFileType()
                                                                   .getMediaType()))
                         .header(CONTENT_DISPOSITION,
                             format(ATTACHMENT_MASTER_DATA_PORTFOLIO_FILENAME,
                                 DateTimeFormatter.ofPattern(CSV_FILE_NAME_TIMESTAMP)
                                                  .format(Instant.now()
                                                                 .atZone(ZoneId.of(
                                                                     BERLIN_TIMEZONE))),
                                 brandName) + request.getFileType()
                                                     .getExtension())
                         .header(ACCESS_CONTROL_EXPOSE_HEADERS,
                             CONTENT_DISPOSITION)
                         .body(new ByteArrayResource(
                             masterDataService.export(brandId, SALES_TYPES, language,
                                 current, request.getIds(), request.getFileType(), brandName)));
  }

  @PutMapping("/{id}/edit")
  @PreAuthorize("hasAnyRole('OR_MD_CREATE_UPDATE_DELETE_MASTERDATA')")
  public ResponseEntity<Long> editPortfolio(@PathVariable long id,
      @RequestBody PortfolioCreateOrEditRequest request) {
    log.info("Entering edit portfolio with masterDataId: {}", id);
    return ResponseEntity.ok(masterDataService.editPortfolio(id, request));
  }

  @GetMapping("/optionalcodes")
  @PreAuthorize("hasAnyRole('OR_MD_CREATE_UPDATE_DELETE_MASTERDATA')")
  public ResponseEntity<List<PortfolioOptionalCodesDto>> getOptionalCodes(
      @RequestParam long brandId) {
    return ResponseEntity.ok(masterDataService.getOptionalCodes(brandId));
  }

  @PutMapping("/optionalcodes")
  @PreAuthorize("hasAnyRole('OR_MD_CREATE_UPDATE_DELETE_MASTERDATA')")
  public ResponseEntity<List<PortfolioOptionalCodesDto>> update(
      @RequestBody List<PortfolioOptionalCodesDto> dto) {
    return ResponseEntity
        .status(HttpStatus.CREATED)
        .body(masterDataService.updateOptionalCodes(dto));
  }

  @GetMapping("/optionalcodes/job")
  @PreAuthorize("hasAnyRole('OR_MD_CREATE_UPDATE_DELETE_MASTERDATA')")
  public ResponseEntity<String> optionalcodesJob() {
    log.info("optionalcodesJob triggered");
    masterDataService.optionalCodeJob();
    return ResponseEntity
        .status(HttpStatus.OK)
        .body("Success");
  }

  @PostMapping("/notify")
  @PreAuthorize("hasAnyRole('OR_SOD_READ_CREATE_LEASING_INFO')")
  public void notify(@RequestBody ExportIdSetRequest<Long> request) {
    log.info("Entering notify with request: {}", request);
    masterDataService.notify(request.getReferenceDate(), request.getIds());
  }
  
  @GetMapping("/loadOnlineCode")
  @PreAuthorize("hasAnyRole('OR_MD_ONLINECODE')")
  public ResponseEntity<Long> getOnlineCodeConfiguration( @RequestParam long brandId, @RequestParam String onlineCode) {
	log.info("Entering LoadOnlineCode :: {}", onlineCode);
	return ResponseEntity.status(HttpStatus.OK).body(masterDataService.getOnlineCodeConfiguration(onlineCode, brandId));
  }
}
