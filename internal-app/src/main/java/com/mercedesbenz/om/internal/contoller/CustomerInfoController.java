package com.mercedesbenz.om.internal.contoller;

import com.mercedesbenz.om.common.dto.CustomerInfoDto;
import com.mercedesbenz.om.common.mapper.CustomerInfoMapper;
import com.mercedesbenz.om.common.security.helper.AuthorityHelper;
import com.mercedesbenz.om.common.service.CustomerInfoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/api/customer-info/v1", produces = MediaType.APPLICATION_JSON_VALUE)
public class CustomerInfoController {

  private final CustomerInfoService customerInfoService;
  private final AuthorityHelper authorityHelper;

  @GetMapping
  @PreAuthorize("@authorityHelper.hasSameBrandId(#brandId, 'OR_MD_READ_GENERIC_CONTROLTABLE_CUSTOMERINFO', 'OR_MD_CRUD_GENERIC_CONTROLTABLE_STOCKINFO')")
  public ResponseEntity<CustomerInfoDto> getCustomerInfo(@RequestParam("brandId") long brandId) {
    return ResponseEntity.ok(CustomerInfoMapper.INSTANCE.toDto(
        customerInfoService.getCustomerInfoByBrandId(brandId)));
  }

  @PostMapping
  @PreAuthorize("@authorityHelper.hasSameBrandId(#brandId, 'OR_MD_CRUD_GENERIC_CONTROLTABLE_GENERALINFO', 'OR_MD_CRUD_GENERIC_CONTROLTABLE_STOCKINFO')")
  public ResponseEntity<CustomerInfoDto> createContactInfo(
          @RequestParam long brandId,
      @RequestBody CustomerInfoDto customerInfoDto) {
    return ResponseEntity.ok(CustomerInfoMapper.INSTANCE.toDto(
        customerInfoService.createCustomerInfo(
            CustomerInfoMapper.INSTANCE.toModel(customerInfoDto))));
  }

  @PutMapping
  @PreAuthorize("@authorityHelper.hasSameBrandId(#brandId, 'OR_MD_CRUD_GENERIC_CONTROLTABLE_GENERALINFO', 'OR_MD_CRUD_GENERIC_CONTROLTABLE_STOCKINFO')")
  public ResponseEntity<CustomerInfoDto> updateContactInfo(
          @RequestParam long brandId,
      @RequestBody CustomerInfoDto customerInfoDto) {
    return ResponseEntity.ok(CustomerInfoMapper.INSTANCE.toDto(
        customerInfoService.updateCustomerInfo(
            CustomerInfoMapper.INSTANCE.toModel(customerInfoDto))));
  }

  @PatchMapping("/toggle-stock-flag")
  @PreAuthorize("@authorityHelper.hasSameBrandId(#brandId, 'OR_MD_CRUD_GENERIC_CONTROLTABLE_STOCKINFO')")
  public ResponseEntity<Boolean> toggleStockFlag(@RequestParam long brandId) {
    return ResponseEntity.ok(customerInfoService.toggleStockFlag(brandId));
  }
}
