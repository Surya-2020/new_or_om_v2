package com.mercedesbenz.om.dc.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.google.gson.Gson;
import com.mercedesbenz.om.common.dto.cesar.OrderReplication;
import com.mercedesbenz.om.common.dto.vandc.VanDCDataDto;
import com.mercedesbenz.om.common.entity.VanDCData;
import com.mercedesbenz.om.common.mapper.VanDCDataMapper;
import com.mercedesbenz.om.common.service.OrderService;
import com.mercedesbenz.om.dc.enumeration.VanBdiMessageType;
import com.mercedesbenz.om.dc.orchestrate.KafkaMessageOrchestrator;
import com.mercedesbenz.om.dc.service.CesarService;
import com.mercedesbenz.om.dc.service.OrderReplicationService;
import com.mercedesbenz.om.dc.service.VanBDIService;
import com.mercedesbenz.om.dc.service.VandcReplicationService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.MediaType;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import static com.mercedesbenz.om.common.util.OmConstants.ANGULAR_BRACKET;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/vandc")
@RequiredArgsConstructor
public class VanDCController {

  private final OrderService orderService;
  private final OrderReplicationService orderReplicationService;
  private final CesarService cesarService;
  private final KafkaMessageOrchestrator kafkaMessageOrchestrator;
  private final VandcReplicationService replicationService;
  private final VanBDIService vanBDIService;
  private  final Gson GSON;
  private static final String SUCCESS="Success";
  private static final String LOG_EXCEPTION="Exception : {}";

  @GetMapping("/trigger")
  public ResponseEntity<String> triggerVanDC(@RequestParam long brandId,
      @RequestParam String commissionNumberFrom,
      @RequestParam String commissionNumberTo) {
    log.info("Entering trigger Van DC");
    orderReplicationService
        .triggerVanDCReplication(brandId, commissionNumberFrom, commissionNumberTo);
    log.info("triggered successfully");
    return ResponseEntity.ok("vandc trigger done");
  }

  @GetMapping("/copy-configuration-sixt-orders")
  public ResponseEntity<String> copyConfigurationForSixtOrders(
      @RequestParam String commissionNumberFrom,
      @RequestParam String commissionNumberTo) {
    log.info("Entering copy configuration for Sixt orders");
    orderService.copyConfigurationForSixtOrders(commissionNumberFrom, commissionNumberTo);
    log.info("Orders were updated successfully");
    return ResponseEntity.ok("copy-configuration-sixt-orders done");
  }

  /*
      Update Hidden Flag To False For the Added Codes
   */
  @GetMapping("/added-options")
  public ResponseEntity<String> toggleAddedOptions(@RequestParam long brandId,
      @RequestParam(required = false, defaultValue = "") String commissionNumberFrom,
      @RequestParam(required = false, defaultValue = "") String commissionNumberTo) {
    log.info("Entering toggle added options");
    orderService.toggleAddedOptions(brandId, commissionNumberFrom, commissionNumberTo);
    log.info("Orders were updated successfully");
    return ResponseEntity.ok("added-options done");
  }

  @PostMapping(value = "/cesar/xml")
  public String postCesarData(@RequestBody String cesarReplicationDto) {
    var orderReplication = convertToJson(cesarReplicationDto);
    if (orderReplication != null) {
      cesarService.processReplication(orderReplication);
      return SUCCESS;
    } else {
      return "Failed";
    }
  }
  
  
  @PostMapping(value = "/vanbdi/replication", consumes = { "application/json" })
  public String postVanBdiReplicationData(@RequestBody String replication) {
	  try {
	  VanDCDataDto dto= GSON.fromJson(replication, VanDCDataDto.class);	  
	  kafkaMessageOrchestrator.orchestrateResponseAndReplication(VanBdiMessageType.REPLICATION,dto);
	  }catch(Exception e) {
		  log.error(LOG_EXCEPTION,e);
	  }
	return SUCCESS;
	}
  
  @PostMapping(value = "/vanbdi/response", consumes = { "application/json" })
  public String postVanBdiResponseData(@RequestBody String response) {
	  try {
	  VanDCDataDto dto= GSON.fromJson(response, VanDCDataDto.class);	  
	  kafkaMessageOrchestrator.orchestrateResponseAndReplication(VanBdiMessageType.RESPONSE,dto);
	  }catch(Exception e) {
		  log.error(LOG_EXCEPTION,e);
	  }
	return SUCCESS;
	}
  
  @PostMapping(value = "/vandc/replication", consumes = { "application/json" })
  public String postVandcReplication(@RequestBody String response) {
	  try {
	  VanDCDataDto dto= GSON.fromJson(response, VanDCDataDto.class);	  
	  replicationService.replicate(List.of(dto));
	  }catch(Exception e) {
		  log.error(LOG_EXCEPTION,e); 
	  }
	return SUCCESS;
	}
  
  @PostMapping(value = "/cesar/json", consumes = {MediaType.APPLICATION_JSON_VALUE,MediaType.APPLICATION_XML_VALUE})
  public ResponseEntity<String> postCesarDataXml(@RequestBody OrderReplication cesarReplicationDto) {
    cesarService.processReplication(cesarReplicationDto);
    return ResponseEntity.ok(SUCCESS);
  }
  private OrderReplication convertToJson(String string) {
    OrderReplication obj = null;
    try {
      ObjectMapper mapper = string.startsWith(ANGULAR_BRACKET) ? new XmlMapper() : new ObjectMapper();
      mapper.registerModule(new JavaTimeModule());
      obj = mapper.readValue(string, OrderReplication.class);
    } catch (Exception ex) {
     log.error(LOG_EXCEPTION,ex);
    }
    return obj;
  }

  @PostMapping("/vanbdi/replicate/vandc-table")
  public String replicateFromVandcTable(@RequestParam long vandcDataId) {
      var vanDcDataDto = replicationService.getFromVanDCTable(vandcDataId);
      vanBDIService.processReplication(vanDcDataDto, false);
      return SUCCESS;
  }
}
