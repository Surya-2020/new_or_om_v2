package com.mercedesbenz.om.rpa.service;

public interface RpaService {

  void replicateOrder(Long id);

  void replicateOrderApi(String id);

  void amendOrder(Long id);
}
