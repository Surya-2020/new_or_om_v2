package com.mercedesbenz.om.common.service.impl;

import static com.mercedesbenz.om.common.util.OmConstants.ACTIVE;
import static java.util.Objects.isNull;

import com.mercedesbenz.om.common.dto.ContactCreateRequest;
import com.mercedesbenz.om.common.entity.Contact;
import com.mercedesbenz.om.common.enumeration.FileType;
import com.mercedesbenz.om.common.exception.EntityNotFoundException;
import com.mercedesbenz.om.common.repository.ContactRepository;
import com.mercedesbenz.om.common.service.BrandService;
import com.mercedesbenz.om.common.service.ContactService;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public record ContactServiceImpl(BrandService brandService,
                                 ContactRepository repository) implements ContactService {

  @Override
  public List<Contact> all(long brandId) {
    return repository.findAllByActiveAndBrandIdOrderByCreatedDate(ACTIVE, brandId);
  }

  @Override
  public Contact findById(long id) {
    return repository.findById(id)
                     .orElseThrow(() -> new EntityNotFoundException(id));
  }

  @Override
  public void deleteOrUndoByIds(List<Long> ids, boolean active) {
    var models = repository.findAllById(ids);
    models.forEach(e -> e.setActive(active));
    repository.saveAll(models);
  }

  @Override
  public Contact create(Contact source) {
    source.setBrand(brandService.findById(source.getBrand()
                                                .getId()));
    return repository.save(source);
  }

  @Override
  public Contact update(long id, Contact source) {
    source.setId(findById(id).getId());
    source.setBrand(brandService.findById(source.getBrand()
                                                .getId()));
    return repository.save(source);
  }

  @Override
  public long createOrUpdate(ContactCreateRequest request) {
    var masterData = Optional.ofNullable(request.getId())
                             .flatMap(repository::findById)
                             .map(existing -> update(request, existing))
                             .orElseGet(() -> create(request));
    return masterData.getId();
  }

  @Override
  public List<Contact> search(long brandId, String query) {
    return repository.findAllByActiveAndBrandIdOrderByCreatedDate(ACTIVE, brandId)
                     .stream()
                     .filter(contact -> queryMatch(contact, query))
                     .toList();
  }

  @Override
	public List<Contact> findAllByBrandId(Set<Long> brandIds) {		
		return repository.findAllByBrandIdAndActive(brandIds);
	}
  
  @Override
	public List<Contact> findAllContactsByBrandId(Set<Long> brandIds) {	
		return repository.findAllContactsByBrandIdAndActiveTrue(brandIds);
	}
  
  private boolean queryMatch(Contact contact, String query) {
    if (isNull(query)) {
      return true;
    }

    query = query.toLowerCase();
    return queryValueMatch(contact.getTitle(), query) ||
           queryValueMatch(contact.getName(), query) ||
           queryValueMatch(contact.getPhoneNumber(), query) ||
           queryValueMatch(contact.getEmail(), query) ||
           queryListMatch(contact.getEmailRecipientFor(), query);
  }

  private boolean queryValueMatch(String required, String query) {
    return required != null && required.toLowerCase()
                                       .contains(query);
  }

  private boolean queryListMatch(List<FileType> fileTypes, String query) {
    return fileTypes.stream()
                    .anyMatch(fileType -> fileType.name()
                                                  .toLowerCase()
                                                  .contains(query));
  }

  private Contact create(ContactCreateRequest request) {
    var brand = brandService.findById(request.getBrandId());
    return repository.save(Contact.builder()
                                  .title(request.getTitle())
                                  .name(request.getName())
                                  .phoneNumber(request.getPhoneNumber())
                                  .email(request.getEmail())
                                  .emailRecipientFor(request.getEmailRecipientFor() != null
                                      ? request.getEmailRecipientFor() : new ArrayList<>())
                                  .active(ACTIVE)
                                  .brand(brand)
                                  .build());
  }

  private Contact update(ContactCreateRequest request, Contact existing) {
    return repository.save(existing.toBuilder()
                                   .title(request.getTitle())
                                   .name(request.getName())
                                   .phoneNumber(request.getPhoneNumber())
                                   .email(request.getEmail())
                                   .emailRecipientFor(request.getEmailRecipientFor())
                                   .build());
  }
}

