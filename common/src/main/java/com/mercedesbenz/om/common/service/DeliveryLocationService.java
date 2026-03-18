package com.mercedesbenz.om.common.service;


import com.mercedesbenz.om.common.dto.DeliveryLocationCreateRequest;
import com.mercedesbenz.om.common.dto.response.AssignResponse;
import com.mercedesbenz.om.common.entity.DeliveryLocation;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;

public interface DeliveryLocationService {

    Page<DeliveryLocation> all(long brandId, int page, int pageSize);
    
    DeliveryLocation findByBrandId(long brandId);
    
    DeliveryLocation save(DeliveryLocation deliveryLocation);

    DeliveryLocation findById(long id);

    AssignResponse deleteOrUndoByIds(List<Long> ids, boolean active, long brandId);

    DeliveryLocation create(DeliveryLocation source);

    DeliveryLocation update(long id, DeliveryLocation source);

    long createOrUpdate(DeliveryLocationCreateRequest request);

    DeliveryLocation findByBaumusterAndBrandId(String baumuster, long brandId);

    List<DeliveryLocation> search(long brandId, String query, boolean active);

    Optional<DeliveryLocation> findLatestByTosKeyAndBrandAndBaumusterPrefix(String tosKey, String baumuster, long brandId);
}
