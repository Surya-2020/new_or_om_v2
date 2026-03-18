package com.mercedesbenz.om.common.service;

import com.mercedesbenz.om.common.dto.ContactCreateRequest;
import com.mercedesbenz.om.common.entity.Contact;

import java.util.List;
import java.util.Set;

public interface ContactService {

    List<Contact> all(long brandId);

    Contact findById(long id);

    void deleteOrUndoByIds(List<Long> ids, boolean active);

    Contact create(Contact source);

    Contact update(long id, Contact source);

    long createOrUpdate(ContactCreateRequest request);

    List<Contact> search(long brandId, String query);
    
    List<Contact> findAllByBrandId(Set<Long> brandIds);
    
    List<Contact> findAllContactsByBrandId(Set<Long> brandIds);
}
