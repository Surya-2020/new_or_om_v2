package com.mercedesbenz.om.rpa.controller;


import com.mercedesbenz.om.rpa.service.RpaService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping(path = "/api/v1/rpa")
public record ApiV1RpaController(RpaService rpaService) {

  @GetMapping("/amend-order")
  public void amendOrder(@RequestParam Long orderId) {
    log.info("Entering amendOrder");
    rpaService.amendOrder(orderId);
  }

  @GetMapping("/replicate-order")
  public void replicateOrder(@RequestParam Long orderId) {
    log.info("Entering replicateOrder");
    rpaService.replicateOrder(orderId);
  }


  @GetMapping("/replicate")
  public void replicate(@RequestParam String cAn) {
    log.info("Entering replicate");
    rpaService.replicateOrderApi(cAn);
  }
}
