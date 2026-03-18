package com.mercedesbenz.om.internal.controller;

import static com.mercedesbenz.om.common.util.OmConstants.ACTIVE;
import static com.mercedesbenz.om.common.util.OmConstants.UTF8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.google.gson.Gson;
import com.mercedesbenz.om.common.config.GsonConfig;
import com.mercedesbenz.om.common.entity.Contact;
import com.mercedesbenz.om.common.exception.EntityNotFoundException;
import com.mercedesbenz.om.common.security.helper.AuthorityHelper;
import com.mercedesbenz.om.common.service.ContactService;
import com.mercedesbenz.om.internal.common.AbstractControllerTest;
import com.mercedesbenz.om.internal.config.MockData;
import com.mercedesbenz.om.internal.config.MockedDataSource;
import com.mercedesbenz.om.internal.contoller.ContactController;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;

@SpringBootTest
@ContextConfiguration(classes = {MockedDataSource.class, GsonConfig.class})
class ContactControllerTest extends AbstractControllerTest {

  public static final String API_CONTACT_V_1 = "/api/contact/v1";
  private static final long ID = 1L;
  private static final long NOT_EXISTING_ID = 2L;
  @Autowired
  private final MockData mockData = new MockData();
  @Autowired
  private final Gson gson = new Gson();
  @Mock
  private ContactService contactService;
  @Mock
  private AuthorityHelper authorityHelper;

  @Override
  public Object getController() {
    return new ContactController(contactService, authorityHelper);
  }

  @Test
  void searchTest() throws Exception {
    var mock = mockData.getContact();
    var response = List.of(mock);
    when(contactService.search(anyLong(), anyString()))
        .thenReturn(response);
    mockMvc.perform(get(API_CONTACT_V_1 + "/search")
               .param("brandId", String.valueOf(ID))
               .param("query", "")
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.length()").value(response.size()))
           .andExpect(jsonPath("$.[0].id").value(mock.getId()))
           .andExpect(jsonPath("$.[0].name").value(mock.getName()))
           .andExpect(jsonPath("$.[0].email").value(mock.getEmail()));
  }

  @Test
  void allTest() throws Exception {
    var mock = mockData.getContact();
    var response = List.of(mock);
    when(contactService.all(anyLong()))
        .thenReturn(response);
    mockMvc.perform(get(API_CONTACT_V_1)
               .param("brandId", String.valueOf(ID))
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.length()").value(response.size()))
           .andExpect(jsonPath("$.[0].id").value(mock.getId()))
           .andExpect(jsonPath("$.[0].name").value(mock.getName()))
           .andExpect(jsonPath("$.[0].country").value(mock.getCountry()));
  }

  @Test
  void findByIdTest() throws Exception {
    var mock = mockData.getContact();
    when(contactService.findById(ID))
        .thenReturn(mock);
    mockMvc.perform(get(API_CONTACT_V_1 + "/"+ID)
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.id").value(mock.getId()))
           .andExpect(jsonPath("$.name").value(mock.getName()))
           .andExpect(jsonPath("$.country").value(mock.getCountry()));
  }

  @Test
  void createTest() throws Exception {
    var mock = mockData.getContact();
    var captor = ArgumentCaptor.forClass(Contact.class);

    when(contactService.create(captor.capture()))
        .thenReturn(mock);

    mockMvc.perform(post(API_CONTACT_V_1)
               .content(gson.toJson(mock))
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE)
               .characterEncoding(UTF8))
           .andExpect(status().isCreated())
           .andExpect(jsonPath("$.id").value(mock.getId()))
           .andExpect(jsonPath("$.name").value(mock.getName()))
           .andExpect(jsonPath("$.country").value(mock.getCountry()))
           .andExpect(jsonPath("$.active").value(String.valueOf(ACTIVE)));

    assertEquals(mock.getId(), captor.getValue()
                                     .getId());
    assertEquals(mock.getName(), captor.getValue()
                                       .getName());
    assertEquals(mock.getCountry(), captor.getValue()
                                          .getCountry());
    assertEquals(mock.isActive(), captor.getValue()
                                        .isActive());
  }

  @Test
  void createOrUpdateTest() throws Exception {
    var mock = mockData.getContact();
    var contactCreateRequestMock = mockData.getContactCreateRequest();
    when(contactService.createOrUpdate(contactCreateRequestMock))
        .thenReturn(mock.getId());

    mockMvc.perform(post(API_CONTACT_V_1 + "/create-or-update")
               .content(gson.toJson(contactCreateRequestMock))
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE)
               .characterEncoding(UTF8))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$").value(mock.getId()));
  }

  @Test
  void updateTest() throws Exception {
    var mock = mockData.getContact();
    var captor = ArgumentCaptor.forClass(Contact.class);

    when(contactService.update(eq(ID), captor.capture()))
        .thenReturn(mock);

    mockMvc.perform(put(API_CONTACT_V_1 + "/"+ID)
               .content(gson.toJson(mock))
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE)
               .characterEncoding(UTF8))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.id").value(mock.getId()))
           .andExpect(jsonPath("$.name").value(mock.getName()))
           .andExpect(jsonPath("$.country").value(mock.getCountry()))
           .andExpect(jsonPath("$.active").value(String.valueOf(ACTIVE)));

    assertEquals(mock.getId(), captor.getValue()
                                     .getId());
    assertEquals(mock.getName(), captor.getValue()
                                       .getName());
    assertEquals(mock.getCountry(), captor.getValue()
                                          .getCountry());
    assertEquals(mock.isActive(), captor.getValue()
                                        .isActive());
  }

  @Test
  void updateTest_NotFound() throws Exception {
    var mock = mockData.getContact();
    when(contactService.update(eq(NOT_EXISTING_ID), any()))
        .thenThrow(EntityNotFoundException.class);

    mockMvc.perform(put(API_CONTACT_V_1 + "/"+NOT_EXISTING_ID)
               .content(gson.toJson(mock))
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isNotFound());
  }

  @Test
  void deleteTest() throws Exception {
    var idSetRequest = mockData.getExportIdSetRequest();
    doNothing().when(contactService)
               .deleteOrUndoByIds(idSetRequest.getIds(), ACTIVE);

    mockMvc.perform(delete(API_CONTACT_V_1)
               .param("active", String.valueOf(ACTIVE))
               .content(gson.toJson(idSetRequest))
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk());

    verify(contactService, times(1)).

        deleteOrUndoByIds(idSetRequest.getIds(), ACTIVE);

  }
}
