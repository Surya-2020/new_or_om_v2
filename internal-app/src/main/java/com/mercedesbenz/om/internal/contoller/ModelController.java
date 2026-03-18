package com.mercedesbenz.om.internal.contoller;

import com.mercedesbenz.om.common.dto.Model;
import com.mercedesbenz.om.common.dto.page.PageableRequest;
import com.mercedesbenz.om.common.dto.response.ResultPage;
import com.mercedesbenz.om.common.security.helper.AuthorityHelper;
import com.mercedesbenz.om.common.service.ModelService;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping(path = "/api/model/v1")
public class ModelController {

    private final ModelService modelService;
    private final AuthorityHelper authorityHelper;

    @PostMapping
    public ResponseEntity<ResultPage<Model>> models(@RequestParam long brandId,
                                              @RequestParam String language,
                                              @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDate configurationDate,
                                              @RequestBody(required = false) PageableRequest pageableRequest) {
        log.info("Entering models with brandId: {}, language: {}, configurationDate: {}, query: {}", brandId, language, configurationDate, pageableRequest);
        return ResponseEntity.ok(
                new ResultPage<>(modelService.loadModels(brandId, language, configurationDate, pageableRequest), pageableRequest)
        );
    }

    @GetMapping("/filter-options")
    @PreAuthorize("@authorityHelper.hasSameBrandId(#brandId, 'OR_MD_READ_MASTERDATA_SALESTYPES')")
    public ResponseEntity<List<String>> getFilterOptions(@RequestParam long brandId,
                                                         @RequestParam String language,
                                                         @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDate configurationDate,
                                                         @RequestParam String columnName) {
        log.info("Entering ids with brandId: {}, language: {}, configurationDate: {}, columnName: {}", brandId, language, configurationDate, columnName);
        return ResponseEntity.ok(modelService.getFilterOptions(brandId, language, configurationDate, columnName));
    }
}
