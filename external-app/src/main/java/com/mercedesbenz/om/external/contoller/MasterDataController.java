package com.mercedesbenz.om.external.contoller;

import static com.mercedesbenz.om.common.enumeration.FileType.CSV;
import static com.mercedesbenz.om.common.enumeration.FileType.XLSX;
import static com.mercedesbenz.om.common.export.util.FileNameUtils.Header.ATTACHMENT_MASTER_DATA_PORTFOLIO_FILENAME;
import static com.mercedesbenz.om.common.util.OmConstants.BERLIN_TIMEZONE;
import static com.mercedesbenz.om.common.util.OmConstants.CSV_FILE_NAME_TIMESTAMP;
import static com.mercedesbenz.om.common.util.OmConstants.DEFAULT_LANGUAGE;
import static java.lang.String.format;
import static java.time.format.DateTimeFormatter.ofPattern;
import static org.springframework.http.HttpHeaders.ACCESS_CONTROL_EXPOSE_HEADERS;
import static org.springframework.http.HttpHeaders.CONTENT_DISPOSITION;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.fge.jsonpatch.JsonPatch;
import com.mercedesbenz.om.common.dto.MasterDataOverviewDto;
import com.mercedesbenz.om.common.dto.page.PageableRequest;
import com.mercedesbenz.om.common.dto.request.ExportIdSetRequest;
import com.mercedesbenz.om.common.dto.request.IdSetRequest;
import com.mercedesbenz.om.common.dto.response.ResultPage;
import com.mercedesbenz.om.common.enumeration.MasterDataType;
import com.mercedesbenz.om.common.security.helper.AuthorityHelper;
import com.mercedesbenz.om.common.service.MasterDataService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping(path = "/api/master-data/v1")
public class MasterDataController {

  private final AuthorityHelper authorityHelper;
  private final MasterDataService masterDataService;

  @GetMapping("/years")
  @PreAuthorize("@authorityHelper.hasSameBrandId(#brandId, 'OR_EXT_DP_READ_DELIVERYPLAN')")
  public ResponseEntity<Set<Integer>> years(@RequestParam long brandId) {
    log.info("Entering years");
    return ResponseEntity.ok(masterDataService.years(brandId));
  }

  @PostMapping("/search")
  @PreAuthorize("@authorityHelper.hasSameBrandId(#brandId, 'OR_EXT_MD_READ_PORTFOLIO', 'OR_EXT_MD_READ_TEMPLATES', 'OR_EXT_MD_READ_MASTERDATA_ID', 'OR_EXT_MD_READ_MASTERDATA_DEAL_ID')")
  public ResponseEntity<ResultPage<MasterDataOverviewDto>> search(@RequestParam long brandId,
      @RequestParam MasterDataType type,
      @RequestParam(defaultValue = DEFAULT_LANGUAGE) String language,
      @RequestBody(required = false) PageableRequest pageableRequest) {
    log.info("Entering search with brandId: {}, type: {}, language: {}, query: {}", brandId, type,
        language, pageableRequest);
    return ResponseEntity.ok(
        new ResultPage<>(masterDataService.search(brandId, type, language, true, pageableRequest)
                                          .map(MasterDataOverviewDto::toOverview)
        )
    );
  }

  @GetMapping("/filter-options")
  @PreAuthorize("@authorityHelper.hasSameBrandId(#brandId, 'OR_EXT_MD_READ_PORTFOLIO', 'OR_EXT_MD_READ_TEMPLATES')")
  public ResponseEntity<List<String>> getFilterOptions(@RequestParam long brandId,
      @RequestParam MasterDataType type,
      @RequestParam(defaultValue = "true") boolean current,
      @RequestParam String columnName) {
    log.info("Entering ids with brandId: {}, type: {}, current: {}, columnName: {}", brandId, type,
        current, columnName);
    return ResponseEntity.ok(masterDataService.getFilterOptions(brandId, type, true, columnName));
  }

  @Operation(requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(
      mediaType = "application/json-patch+json",
      array = @ArraySchema(schema = @Schema(implementation = JsonPatch.class)),
      examples = @ExampleObject(value = """
          [\040
              {"op":"replace","path":"/name","value":"better_name"}\040
           ]
          """))))
  @PatchMapping(path = "/{id}", consumes = "application/json-patch+json")
  @PreAuthorize("hasAnyRole('OR_EXT_MD_CREATE_UPDATE_PORTFOLIO', 'OR_EXT_MD_CREATE_UPDATE_DELETE_TEMPLATES')")
  public ResponseEntity<Long> patch(@PathVariable long id, @RequestBody String jsonNode) {
    return ResponseEntity.ok(masterDataService.patch(id, jsonNode)
                                              .getId());
  }

  @PreAuthorize("hasAnyRole('OR_EXT_MD_CREATE_UPDATE_PORTFOLIO', 'OR_EXT_MD_CREATE_UPDATE_DELETE_TEMPLATES')")
  @DeleteMapping
  public void delete(@RequestParam boolean active, @RequestParam long brandId,
      @RequestBody IdSetRequest<Long> request) {
    log.info("Entering delete with request: {}, active: {}, brandId: {}", request, active,
        brandId);
    masterDataService.delete(request.getIds(), active, brandId, MasterDataType.TEMPLATES);
  }

  @GetMapping("/names")
  @PreAuthorize("@authorityHelper.hasSameBrandId(#brandId, 'OR_EXT_MD_READ_PORTFOLIO', 'OR_EXT_MD_READ_TEMPLATES')")
  public ResponseEntity<Set<String>> names(@RequestParam long brandId) {
    log.info("Entering template names with brandId: {}", brandId);
    return ResponseEntity.ok(masterDataService.getTemplateNames(brandId));
  }

  @GetMapping("/portfolio-names")
  @PreAuthorize("@authorityHelper.hasSameBrandId(#brandId, 'OR_EXT_MD_READ_PORTFOLIO', 'OR_EXT_MD_READ_TEMPLATES')")
  public ResponseEntity<Set<String>> portfolioModelNames(@RequestParam long brandId) {
    log.info("Entering portfolio model names with brandId: {}", brandId);
    return ResponseEntity.ok(masterDataService.getPortfolioModelNames(brandId));
  }

  @PostMapping("/export")
  @PreAuthorize("@authorityHelper.hasSameBrandId(#brandId, 'OR_READ_MD_BASIC_EXT', 'OR_READ_MD_FULL_EXT', 'OR_READ_MDS_PORT_EXT', 'OR_WRITE_MDS_PORT_EXT', 'OR_EXT_MD_READ_PORTFOLIO')")
  public ResponseEntity<ByteArrayResource> exportCsv(
      @RequestParam long brandId,
      @RequestParam String brandName,
      @RequestParam MasterDataType type,
      @RequestParam(defaultValue = DEFAULT_LANGUAGE) String language,
      @RequestBody @Valid ExportIdSetRequest<Long> request) {
    log.info(
        "Export External MaterProfile csv for brandId: {},brandName: {}, type: {}, language: {}, fileType: {}",
        brandId, brandName, type, language, request.getFileType());
    request.validateFileType(CSV, XLSX);
    return ResponseEntity.ok()
                         .contentType(MediaType.asMediaType(request.getFileType()
                                                                   .getMediaType()))
                         .header(CONTENT_DISPOSITION,
                             format(ATTACHMENT_MASTER_DATA_PORTFOLIO_FILENAME,
                                 ofPattern(CSV_FILE_NAME_TIMESTAMP)
                                     .format(Instant.now()
                                                    .atZone(ZoneId.of(BERLIN_TIMEZONE))),
                                 brandName) + request.getFileType()
                                                     .getExtension())
                         .header(ACCESS_CONTROL_EXPOSE_HEADERS,
                             CONTENT_DISPOSITION)
                         .body(
                             new ByteArrayResource(
                                 masterDataService.export(brandId, type, language, true,
                                     request.getIds(), request.getFileType(),
                                     brandName)));
  }
}
