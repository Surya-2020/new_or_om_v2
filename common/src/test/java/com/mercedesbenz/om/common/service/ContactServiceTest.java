package com.mercedesbenz.om.common.service;

import static com.mercedesbenz.om.common.enumeration.FileType.CSV;
import static com.mercedesbenz.om.common.enumeration.FileType.PDF;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.anyBoolean;
import static org.mockito.Mockito.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.common.dto.ContactCreateRequest;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.Contact;
import com.mercedesbenz.om.common.enumeration.FileType;
import com.mercedesbenz.om.common.mapper.ContactMapper;
import com.mercedesbenz.om.common.repository.ContactRepository;
import com.mercedesbenz.om.common.service.impl.ContactServiceImpl;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ContactServiceTest {

  private static final long ID = 111_111L;
  private static final long BRAND_ID = 222_222L;
  private static final String TITLE = "Mr.";
  private static final String NAME = "user";
  private static final String PHONE_NUMBER = "1112223334";
  private static final String NON_EXISTING_PHONE_NUMBER = "1112223344";
  private static final String EMAIL = "user@test.com";
  private static final List<FileType> EMAIL_RECIPIENT_FOR = List.of(PDF, CSV);
  @Mock
  private ContactRepository repository;
  @InjectMocks
  private ContactServiceImpl service;
  @Mock
  private BrandService brandService;

  @Test
  void verifyContactMapping() {
    var model = contactMock();

    var dto = ContactMapper.INSTANCE.toDto(model);
    assertEquals(model.getTitle(), dto.getTitle());
    assertEquals(model.getName(), dto.getName());
    assertEquals(model.getPhoneNumber(), dto.getPhoneNumber());
    assertEquals(model.getEmail(), dto.getEmail());
    assertEquals(model.getEmailRecipientFor(), dto.getEmailRecipientFor());
  }

  @Test
  void whenFindAll_thenReturnList() {
    List<Contact> contactList = List.of(contactMock());
    when(repository.findAllByActiveAndBrandIdOrderByCreatedDate(anyBoolean(), anyLong()))
        .thenReturn(contactList);

    var actual = service.all(BRAND_ID);
    assertEquals(1, actual.size());
    assertEquals(NAME, actual.get(0)
                             .getName());
    assertEquals(EMAIL_RECIPIENT_FOR, actual.get(0)
                                            .getEmailRecipientFor());
  }

  @Test
  void whenSearch_thenReturnList() {
    List<Contact> contactList = List.of(contactMock());
    when(repository.findAllByActiveAndBrandIdOrderByCreatedDate(anyBoolean(), anyLong()))
        .thenReturn(contactList);

    var result1 = service.search(BRAND_ID, PHONE_NUMBER);
    assertEquals(1, result1.size());
    assertEquals(NAME, result1.get(0)
                              .getName());
    assertEquals(EMAIL_RECIPIENT_FOR, result1.get(0)
                                             .getEmailRecipientFor());

    var result2 = service.search(BRAND_ID, NON_EXISTING_PHONE_NUMBER);
    assertEquals(0, result2.size());
  }

  @Test
  void whenFindOneById_thenReturnOne() {
    when(repository.findById(ID))
        .thenReturn(Optional.of(contactMock()));

    var dto = service.findById(ID);
    assertEquals(ID, dto.getId());
    assertEquals(NAME, dto.getName());
    assertEquals(EMAIL_RECIPIENT_FOR, dto.getEmailRecipientFor());
  }

  @Test
  void whenCreateOne_thenReturnCreated() {
    var mock = contactMock();

    when(brandService.findById(BRAND_ID))
        .thenReturn(Brand.builder()
                         .id(BRAND_ID)
                         .build());
    when(repository.save(mock)).thenReturn(mock);

    var created = service.create(mock);
    assertEquals(ID, created.getId());
    assertEquals(BRAND_ID, created.getBrand()
                                  .getId());
    assertEquals(NAME, created.getName());
    assertEquals(EMAIL_RECIPIENT_FOR, created.getEmailRecipientFor());
  }

  @Test
  void whenUpdateOne_thenReturnUpdated() {
    var mock = contactMock();
    when(repository.findById(ID))
        .thenReturn(Optional.of(mock));
    when(brandService.findById(BRAND_ID))
        .thenReturn(Brand.builder()
                         .id(BRAND_ID)
                         .build());
    when(repository.save(any(Contact.class)))
        .thenReturn(mock);

    var updated = service.update(ID, mock);
    assertEquals(ID, updated.getId());
    assertEquals(BRAND_ID, updated.getBrand()
                                  .getId());
    assertEquals(NAME, updated.getName());
    assertEquals(EMAIL_RECIPIENT_FOR, updated.getEmailRecipientFor());
  }

  @Test
  void whenCreateOrUpdate_thenUpdateExisting() {
    ContactCreateRequest contactCreateRequest = ContactCreateRequest.builder()
                                                                    .id(ID)
                                                                    .name(NAME)
                                                                    .emailRecipientFor(
                                                                        EMAIL_RECIPIENT_FOR)
                                                                    .build();
    when(repository.findById(ID)).thenReturn(Optional.ofNullable(contactMock()));
    when(repository.save(any()))
        .thenReturn(contactMock());

    long id = service.createOrUpdate(contactCreateRequest);
    assertEquals(ID, id);
  }

  @Test
  void whenCreateOrUpdate_thenCreateNew() {
    ContactCreateRequest contactCreateRequest = ContactCreateRequest.builder()
                                                                    .id(ID)
                                                                    .name(NAME)
                                                                    .emailRecipientFor(
                                                                        EMAIL_RECIPIENT_FOR)
                                                                    .brandId(BRAND_ID)
                                                                    .build();
    when(repository.findById(ID)).thenReturn(Optional.empty());
    when(brandService.findById(BRAND_ID))
        .thenReturn(Brand.builder()
                         .id(BRAND_ID)
                         .build());
    when(repository.save(any()))
        .thenReturn(contactMock());

    long id = service.createOrUpdate(contactCreateRequest);
    assertEquals(ID, id);
  }

  @Test
  void whenDeleteOne_thenOnlyOneInteractionWithRepo() {
    List<Long> ids = List.of(ID);
    when(repository.findAllById(ids))
        .thenReturn(List.of(contactMock()));

    service.deleteOrUndoByIds(ids, false);
    verify(repository, times(1)).findAllById(ids);
    verify(repository, times(1)).saveAll(any());
    verify(repository, never()).deleteAllById(any());
  }

  private Contact contactMock() {
    return Contact.builder()
                  .id(ID)
                  .title(TITLE)
                  .name(NAME)
                  .phoneNumber(PHONE_NUMBER)
                  .email(EMAIL)
                  .emailRecipientFor(EMAIL_RECIPIENT_FOR)
                  .brand(Brand.builder()
                              .id(BRAND_ID)
                              .build())
                  .build();
  }
}
