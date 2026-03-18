package com.mercedesbenz.om.external.contoller;

import com.mercedesbenz.om.common.dto.CountryDto;
import com.mercedesbenz.om.common.dto.response.ResultPage;
import com.mercedesbenz.om.common.mapper.CountryMapper;
import com.mercedesbenz.om.common.service.CountryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/api/country/v1", produces = MediaType.APPLICATION_JSON_VALUE)
public class CountryController {

    private final CountryService countryService;

    @GetMapping
    public ResponseEntity<ResultPage<CountryDto>> all(@RequestParam(defaultValue = "0") int page,
                                                      @RequestParam(defaultValue = "25") int pageSize) {
        log.info("Entering all with page: {}, pageSize: {}", page, pageSize);
        return ResponseEntity.ok(new ResultPage<>(countryService.all(page, pageSize)
                .map(CountryMapper.INSTANCE::toDto)));
    }
}
