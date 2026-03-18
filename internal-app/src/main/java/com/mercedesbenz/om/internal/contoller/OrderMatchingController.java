package com.mercedesbenz.om.internal.contoller;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mercedesbenz.om.common.dto.MatchingCriteriaDto;
import com.mercedesbenz.om.common.dto.OrderMatchingDto;
import com.mercedesbenz.om.common.dto.ordertransmission.OrderMatching;
import com.mercedesbenz.om.common.service.BrandOrderInfoService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/api/order-matching/v1",
        produces = MediaType.APPLICATION_JSON_VALUE)
public class OrderMatchingController {

    private final BrandOrderInfoService service;
    
    @GetMapping
    @PreAuthorize("@authorityHelper.hasSameBrandId(#brandId, 'OR_GS_CRUD_GENERAL_SETTINGS_ORDER_MATCHING')")
    public ResponseEntity<OrderMatching> getOrderMatchingSettings(@RequestParam Long brandId) {
        log.info("Entering GET OrderMatchingSettings with brandId: {}", brandId);
        var data = service.getOrderMatchingSettings(brandId);
        return data == null ? ResponseEntity.noContent().build() : ResponseEntity.ok(data);
    }
    
    @PutMapping
    @PreAuthorize("hasAnyRole('OR_GS_CRUD_GENERAL_SETTINGS_ORDER_MATCHING')")
    public ResponseEntity<Void> saveOrUpdateOrderMatching(@RequestBody OrderMatchingDto updatedOrderMatching) {
    	log.info("Entering save/update OrderMatchingSettings");
    	service.saveOrUpdateOrderMatching(updatedOrderMatching);
		return ResponseEntity.status(HttpStatus.CREATED).build();
    }
    
    @PostMapping("/matching-criteria")
    @PreAuthorize("hasAnyRole('OR_GS_CRUD_GENERAL_SETTINGS_ORDER_MATCHING')")
    public ResponseEntity<Void> addMatchingCriteria(@RequestBody MatchingCriteriaDto newCriteria) {
    	log.info("Entering adding new matching criteria in  OrderMatchingSettings");
    	service.addMatchingCriteria(newCriteria);
    	return ResponseEntity.status(HttpStatus.CREATED).build();
    }
        
    
    @PutMapping("/matching-criteria")
    @PreAuthorize("hasAnyRole('OR_GS_CRUD_GENERAL_SETTINGS_ORDER_MATCHING')")
    public ResponseEntity<Void> editMatchingCriteria(@RequestBody MatchingCriteriaDto updatedCriteria) {
    	log.info("Entering edit matching criteria in  OrderMatchingSettings");
        service.editMatchingCriteria(updatedCriteria);
        return ResponseEntity.status(HttpStatus.OK).build();
    }
    
    @DeleteMapping("/matching-criteria")
    @PreAuthorize("hasAnyRole('OR_GS_CRUD_GENERAL_SETTINGS_ORDER_MATCHING')")
    public ResponseEntity<Void> deleteMatchingCriteria(@RequestBody MatchingCriteriaDto updatedCriteria) {
    	log.info("Entering delete matching criteria in  OrderMatchingSettings");
        service.deleteMatchingCriteria(updatedCriteria);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
    
}
