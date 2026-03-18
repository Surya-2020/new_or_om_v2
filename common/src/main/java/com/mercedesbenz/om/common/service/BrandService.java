package com.mercedesbenz.om.common.service;

import com.github.fge.jsonpatch.JsonPatch;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.order.status.TransferPathProvider;
import java.util.List;
import java.util.Set;

public interface BrandService extends TransferPathProvider {

  List<Brand> all(boolean active);

  Brand findByName(String name);

  Brand findById(long id);

  void deleteOrUndoByIds(List<Long> ids, boolean active);

  Brand create(Brand source);

  Brand update(long id, Brand source);

  Brand updatePricingDate(Brand brand);

  List<Brand> createOrUpdate(List<Brand> source);

  Brand findByCustomerNumber(String customerNumber);

  Brand patch(long id, String patch);

  List<Brand> findAllByOrgCodes(Set<String> orgCodes);

  String generateCommissionNumber(String baumuster, Brand brand, int year);

  void resetAllSequences();
}
