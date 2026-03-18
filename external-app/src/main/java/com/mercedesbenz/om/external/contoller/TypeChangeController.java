package com.mercedesbenz.om.external.contoller;

import com.github.fge.jsonpatch.JsonPatch;
import com.mercedesbenz.om.common.dto.MasterDataOverviewDto;
import com.mercedesbenz.om.common.dto.TypeChangePortfoliosDto;
import com.mercedesbenz.om.common.dto.page.PageableRequest;
import com.mercedesbenz.om.common.dto.request.ExportIdSetRequest;
import com.mercedesbenz.om.common.dto.request.IdSetRequest;
import com.mercedesbenz.om.common.dto.response.ResultPage;
import com.mercedesbenz.om.common.entity.MasterData;
import com.mercedesbenz.om.common.enumeration.MasterDataType;
import com.mercedesbenz.om.common.security.helper.AuthorityHelper;
import com.mercedesbenz.om.common.service.MasterDataService;
import com.mercedesbenz.om.common.service.TypeChangeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.Set;

import static com.mercedesbenz.om.common.enumeration.FileType.CSV;
import static com.mercedesbenz.om.common.enumeration.FileType.XLSX;
import static com.mercedesbenz.om.common.enumeration.MasterDataType.SALES_TYPES;
import static com.mercedesbenz.om.common.export.util.FileNameUtils.Header.ATTACHMENT_MASTER_DATA_PORTFOLIO_FILENAME;
import static com.mercedesbenz.om.common.util.OmConstants.*;
import static java.lang.String.format;
import static java.time.format.DateTimeFormatter.ofPattern;
import static org.springframework.http.HttpHeaders.ACCESS_CONTROL_EXPOSE_HEADERS;
import static org.springframework.http.HttpHeaders.CONTENT_DISPOSITION;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping(path = "/api/type-change/v1")
public class TypeChangeController {

  private final TypeChangeService typeChangeService;
  private final MasterDataService masterDataService;
  private final AuthorityHelper authorityHelper;

  @PostMapping("/search")
  @PreAuthorize("@authorityHelper.hasSameBrandId(#brandId, 'OR_EXT_OM_AMENDMENT_SINGLE_ORDERS')")
  public ResponseEntity<TypeChangePortfoliosDto> search(@RequestParam long portfolioId,
                                                                  @RequestParam long brandId,
                                                                  @RequestParam(defaultValue = "true") boolean current,
                                                                  @RequestBody(required = false) PageableRequest pageableRequest) {
    log.debug("Entering search with brandId: {}, current: {}, query: {}", brandId,
            current, pageableRequest);
    MasterData portfolio = masterDataService.fetchPortfolioByPortfolioIdAndBrandId(portfolioId, brandId);
    ResultPage<MasterDataOverviewDto> typeChangePortfolios = new ResultPage<>(
            typeChangeService.getTypeChangePortfolios(portfolio, brandId, SALES_TYPES, current,
                            pageableRequest)
                    .map(MasterDataOverviewDto::toOverview)
    );
    return ResponseEntity.ok(
            TypeChangePortfoliosDto.builder().currentPortfolio(MasterDataOverviewDto.toOverview(portfolio))
                    .typeChangePortfolios(typeChangePortfolios).build()
    );
  }

  @GetMapping("/filter-options")
  @PreAuthorize("@authorityHelper.hasSameBrandId(#brandId, 'OR_EXT_OM_AMENDMENT_SINGLE_ORDERS')")
  public ResponseEntity<List<String>> getFilterOptions(@RequestParam long portfolioId,
                                                       @RequestParam long brandId,
                                                       @RequestParam(defaultValue = "true") boolean current,
                                                       @RequestParam String columnName) {
    log.debug("Entering ids with brandId: {}, current: {}, columnName: {}", brandId, current,
            columnName);
    return ResponseEntity.ok(
            typeChangeService.getTypeChangeFilters(portfolioId, columnName, SALES_TYPES, current,
                    brandId));
  }
}
