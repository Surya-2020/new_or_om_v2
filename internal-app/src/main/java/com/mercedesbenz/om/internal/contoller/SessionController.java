package com.mercedesbenz.om.internal.contoller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.github.fge.jsonpatch.JsonPatch;
import com.mercedesbenz.om.common.dto.MasterDataDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.OnlineCode;
import com.mercedesbenz.om.common.dto.ccsconfiguration.SelectableOptionCodeDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.WeightDto;
import com.mercedesbenz.om.common.dto.request.LineItems;
import com.mercedesbenz.om.common.dto.session.OnlineCodeRequest;
import com.mercedesbenz.om.common.dto.session.PortfolioCreateOrEditRequest;
import com.mercedesbenz.om.common.dto.session.SessionAlternative;
import com.mercedesbenz.om.common.dto.session.SessionAlternatives;
import com.mercedesbenz.om.common.dto.session.SessionChangeOptions;
import com.mercedesbenz.om.common.dto.session.SessionRequest;
import com.mercedesbenz.om.common.dto.session.SessionView;
import com.mercedesbenz.om.common.mapper.MasterDataMapper;
import com.mercedesbenz.om.common.security.helper.AuthorityHelper;
import com.mercedesbenz.om.common.service.SessionService;
import com.mercedesbenz.om.common.util.OmConstants;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.web.JsonPath;
import org.springframework.format.annotation.DateTimeFormat;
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
@RequestMapping(path = "/api/configurator/v1")
public class SessionController {

  private final SessionService sessionService;
  private final AuthorityHelper authorityHelper;

  @PostMapping("/init")
  @PreAuthorize("@authorityHelper.hasSameBrandId(#brandId, 'OR_MD_READ_MASTERDATA_PORTFOLIO', 'OR_MD_CREATE_UPDATE_DELETE_MASTERDATA')")
  public ResponseEntity<Long> init(@RequestParam long brandId,
      @RequestBody SessionRequest request) {
    log.info("Entering init with request: {}", request);
    return ResponseEntity.ok(sessionService.init(brandId, request));
  }

  @GetMapping("/{id}")
  @PreAuthorize("hasAnyRole('OR_MD_READ_MASTERDATA_PORTFOLIO', 'OR_MD_CREATE_UPDATE_DELETE_MASTERDATA')")
  public ResponseEntity<SessionView> retrieve(@PathVariable long id,
      @RequestParam(required = false) Long masterDataId,
      @RequestParam(defaultValue = OmConstants.DEFAULT_LANGUAGE) String language,
      @RequestParam(defaultValue = "true") boolean buildability) {
    log.info("Entering retrieve with id: {}, master data id: {}, language: {}", id, masterDataId,
        language);
    var session = sessionService.retrieve(id, masterDataId, language, buildability);
    return ResponseEntity.ok(session);
  }

  @PostMapping("/onlineCode")
  @PreAuthorize("hasAnyRole('OR_MD_READ_MASTERDATA_PORTFOLIO', 'OR_MD_CREATE_UPDATE_DELETE_MASTERDATA')")
  public ResponseEntity<OnlineCode> retrieve(@RequestBody OnlineCodeRequest request) {
    Long requestSessionId = request.getSessionId();
    log.info("Entering online code with requestSessionId: {}", requestSessionId);
    return ResponseEntity.ok(sessionService.retrieveOnlineCode(requestSessionId));
  }

  @GetMapping("/{id}/buildability-check")
  @PreAuthorize("hasAnyRole('OR_MD_CREATE_UPDATE_DELETE_MASTERDATA')")
  public ResponseEntity<SessionAlternatives> buildabilityCheck(@PathVariable long id,
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDate buildabilityDate) {
    log.info("Entering buildabilityCheck with id: {}, buildabilityDate: {}", id, buildabilityDate);
    return ResponseEntity.ok(sessionService.buildabilityCheck(id, buildabilityDate));
  }

  @PutMapping("/{id}")
  @PreAuthorize("hasAnyRole('OR_MD_CREATE_UPDATE_DELETE_MASTERDATA')")
  public ResponseEntity<SessionAlternatives> alternatives(@PathVariable long id,
      @RequestBody SessionChangeOptions options) {
    log.info("Entering alternatives with id: {}, options: {}", id, options);
    return ResponseEntity.ok(sessionService.alternatives(id, options));
  }

  @PutMapping("/{id}/configuration")
  @PreAuthorize("hasAnyRole('OR_MD_CREATE_UPDATE_DELETE_MASTERDATA')")
  public ResponseEntity<Long> updateConfigurationId(@PathVariable long id,
      @RequestBody SessionAlternative alternative) {
    log.info("Entering applyAlternatives with id: {}, alternative: {}", id, alternative);
    return ResponseEntity.ok(sessionService.updateConfigurationId(id, alternative));
  }

  @PutMapping("/{id}/option")
  @PreAuthorize("hasAnyRole('OR_MD_CREATE_UPDATE_DELETE_MASTERDATA')")
  public ResponseEntity<Long> option(@PathVariable long id,
      @RequestBody SelectableOptionCodeDto option) {
    log.info("Entering option with id: {}, option: {}", id, option);
    return ResponseEntity.ok(sessionService.option(id, option));
  }

  @PutMapping("/{id}/toggle")
  @PreAuthorize("hasAnyRole('OR_MD_CREATE_UPDATE_DELETE_MASTERDATA')")
  public ResponseEntity<Long> updatePossibleConfiguratorOptions(@PathVariable long id,
      @RequestParam String toggle,
      @RequestParam boolean activated,
      @RequestBody List<String> codes) {
    log.info(
        "Entering updatePossibleConfiguratorOptions with id: {}, toggle: {}, activated: {}, codes: {}",
        id, toggle, activated, codes);
    return ResponseEntity.ok(
        sessionService.updatePossibleConfiguratorOptions(id, toggle, activated, codes));
  }

  @Operation(description = "JsonPatch used for updating specific properties instead of replace whole resource in REST based approach",
      requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(
          mediaType = "application/json-patch+json",
          array = @ArraySchema(schema = @Schema(implementation = JsonPatch.class)),
          examples = @ExampleObject(value = """
              [{ "op": "replace", "path": "/deltaWeight/amount", "value": 123321 },
              { "op": "replace", "path": "/deltaWeight/unit", "value": "pounds" },
              { "op": "add",     "path": "/options/-", "value": {"id":"0-DL1","componentSortId":0,"codeType":"D","legacyCodeType":"D","code":"KNA1","name":"KNA Duplikatscode 1","componentType":"SPECIAL_EQUIPMENT","secondLevelCategoryName":"Duplikatscodegruppe Level 1","secondLevelCategorySortId":2,"priceInformation":{"price":0.0,"netPrice":0.0,"currency":"EUR","taxes":[]},"standard":true,"selected":true,"fixed":false,"hidden":false,"pseudoCode":false,"rebatable":false},
              { "op": "remove",  "path": "/options/1" }]
              """)))
  )
  @PatchMapping(path = "/{id}", consumes = "application/json-patch+json")
  @PreAuthorize("hasAnyRole('OR_MD_CREATE_UPDATE_DELETE_MASTERDATA')")
  public ResponseEntity<Long> patch(@PathVariable long id, @RequestBody String jsonNode) {
      log.info("Entering patch with id: {}, alternative: {}", id, jsonNode);
      return ResponseEntity.ok(sessionService.patch(id, jsonNode));
  }

  @PostMapping("/{id}/portfolio")
  @PreAuthorize("hasAnyRole('OR_MD_CREATE_UPDATE_DELETE_MASTERDATA')")
  public ResponseEntity<MasterDataDto> createPortfolio(@PathVariable long id,
      @RequestParam(required = false) Long masterDataId,
      @RequestBody @Valid PortfolioCreateOrEditRequest request) {
    log.info("Entering createPortfolio with id: {}, master data id: {}, request: {}", id,
        masterDataId, request);
    return ResponseEntity.ok(
        MasterDataMapper.INSTANCE.toDto(sessionService.createPortfolio(id, masterDataId, request)));
  }

  @PutMapping("/{id}/save")
  @PreAuthorize("hasAnyRole('OR_MD_CREATE_UPDATE_DELETE_MASTERDATA')")
  public ResponseEntity<MasterDataDto> savePortfolio(@PathVariable long id,
      @RequestParam long masterDataId, @RequestBody(required = false)  LineItems lineItem) {
    log.info("Entering save portfolio with id: {}, master data id: {}", id, masterDataId);
    return ResponseEntity.ok(
        MasterDataMapper.INSTANCE.toDto(sessionService.savePortfolio(id, masterDataId, lineItem)));
  }

  @PutMapping("/{id}/configuration/weight")
  @PreAuthorize("hasAnyRole('OR_MD_CREATE_UPDATE_DELETE_MASTERDATA_DELTA_WEIGHT')")
  public ResponseEntity<Long> updateWeight(@PathVariable long id,
      @RequestBody WeightDto weight) {
    log.info("Entering options with id: {}, weight: {}", id, weight);
    return ResponseEntity.ok(sessionService.updateWeight(id, weight));
  }
}
