package com.mercedesbenz.om.common.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.common.dto.AbhScopeDto;
import com.mercedesbenz.om.common.dto.abh.AbhInquiry;
import com.mercedesbenz.om.common.dto.abh.AbhOffer;
import com.mercedesbenz.om.common.dto.abh.AbhRelease;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.dto.request.AbhDetailsRequest;
import com.mercedesbenz.om.common.dto.rpa.AbhOrderCreationDto;
import com.mercedesbenz.om.common.entity.AbhScope;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.entity.ZwangsVerbindung;
import com.mercedesbenz.om.common.enumeration.AbhType;
import com.mercedesbenz.om.common.exception.ContactYourAdministratorException;
import com.mercedesbenz.om.common.exception.EntityNotFoundException;
import com.mercedesbenz.om.common.repository.AbhScopeRepository;
import com.mercedesbenz.om.common.service.AbhService;
import com.mercedesbenz.om.common.service.ZwangsVerbindungService;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AbhScopeServiceImplTest {

  private static final Long ORDER_ID = 1L;
  private static final String GC_APPROVAL_NUMBER = "GC-001";
  private static final String ABH_ID = "abh-001";

  @Mock
  private AbhService abhService;
  @Mock
  private AbhScopeRepository scopeRepository;
  @Mock
  private ZwangsVerbindungService zwangsVerbindungService;

  @InjectMocks
  private AbhScopeServiceImpl abhScopeService;


  @Test
  void saveABhDetails_whenGcApprovalNumberNotFound_shouldCreateAndSaveNewScope() {
    // given
    AbhDetailsRequest request = AbhDetailsRequest.builder()
        .orderId(ORDER_ID)
        .gcApprovalNumber(GC_APPROVAL_NUMBER)
        .build();
    AbhInquiry inquiry = getAbhInquiry();
    when(scopeRepository.findByGcApprovalNumber(GC_APPROVAL_NUMBER)).thenReturn(Optional.empty());
    when(abhService.fetch(GC_APPROVAL_NUMBER)).thenReturn(inquiry);
    // when
    abhScopeService.saveABhDetails(request);
    // then
    verify(scopeRepository).findByGcApprovalNumber(GC_APPROVAL_NUMBER);
    verify(abhService).fetch(GC_APPROVAL_NUMBER);
    verify(scopeRepository).save(any(AbhScope.class));
  }

  @Test
  void saveABhDetails_whenGcApprovalNumberExists_shouldReuseExistingScopeAndSave() {
    // given
    AbhDetailsRequest request = AbhDetailsRequest.builder()
        .orderId(ORDER_ID)
        .gcApprovalNumber(GC_APPROVAL_NUMBER)
        .build();
    AbhScope existingScope = AbhScope.builder()
        .orderId(ORDER_ID)
        .gcApprovalNumber(GC_APPROVAL_NUMBER)
        .build();
    when(scopeRepository.findByGcApprovalNumber(GC_APPROVAL_NUMBER))
        .thenReturn(Optional.of(existingScope));
    // when
    abhScopeService.saveABhDetails(request);
    // then
    verify(scopeRepository).findByGcApprovalNumber(GC_APPROVAL_NUMBER);
    verify(abhService, never()).fetch(anyString());
    verify(scopeRepository).save(existingScope);
  }

  @Test
  void getScopesByID_shouldReturnListFromRepository() {
    // given
    AbhScope scope = AbhScope.builder().orderId(ORDER_ID).build();
    when(scopeRepository.findByOrderId(ORDER_ID)).thenReturn(List.of(scope));
    // when
    List<AbhScope> result = abhScopeService.getScopesByID(ORDER_ID);
    // then
    assertNotNull(result);
    assertEquals(1, result.size());
    verify(scopeRepository).findByOrderId(ORDER_ID);
  }

  @Test
  void update_whenScopeNotFound_shouldThrowEntityNotFoundException() {
    // given
    AbhScopeDto dto = AbhScopeDto.builder().id(99L).build();
    when(scopeRepository.findById(99L)).thenReturn(Optional.empty());
    // when / then
    assertThrows(EntityNotFoundException.class, () -> abhScopeService.update(dto));
  }

  @Test
  void update_whenAbhTypeIsN3_shouldReturnTrueWithoutFetchingInquiry() {
    // given
    AbhScopeDto dto = AbhScopeDto.builder().id(1L).gcApprovalNumber(GC_APPROVAL_NUMBER).build();
    AbhScope scope = AbhScope.builder().abhType(AbhType.N3).build();
    when(scopeRepository.findById(1L)).thenReturn(Optional.of(scope));
    // when
    boolean result = abhScopeService.update(dto);
    // then
    assertTrue(result);
    verify(abhService, never()).fetch(anyString());
    verify(scopeRepository, never()).save(any());
  }

  @Test
  void update_whenGcApprovalNumberProvided_shouldFetchInquiryAndSaveAndReturnTrue() {
    // given
    AbhScopeDto dto = AbhScopeDto.builder().id(1L).gcApprovalNumber(GC_APPROVAL_NUMBER).build();
    AbhScope scope = AbhScope.builder().abhType(AbhType.GU).build();
    AbhInquiry inquiry = getAbhInquiry();
    when(scopeRepository.findById(1L)).thenReturn(Optional.of(scope));
    when(abhService.fetch(GC_APPROVAL_NUMBER)).thenReturn(inquiry);
    // when
    boolean result = abhScopeService.update(dto);
    // then
    assertTrue(result);
    verify(abhService).fetch(GC_APPROVAL_NUMBER);
    verify(scopeRepository).save(scope);
  }

  @Test
  void update_whenFetchInquiryThrowsException_shouldReturnFalse() {
    // given
    AbhScopeDto dto = AbhScopeDto.builder().id(1L).gcApprovalNumber(GC_APPROVAL_NUMBER).build();
    AbhScope scope = AbhScope.builder().abhType(AbhType.GU).build();
    when(scopeRepository.findById(1L)).thenReturn(Optional.of(scope));
    when(abhService.fetch(GC_APPROVAL_NUMBER)).thenThrow(new RuntimeException("ABH down"));
    // when
    boolean result = abhScopeService.update(dto);
    // then
    assertFalse(result);
    verify(scopeRepository, never()).save(any());
  }

  @Test
  void update_whenGcApprovalNumberIsNull_shouldSaveWithoutFetchingInquiry() {
    // given – dto has no gcApprovalNumber
    AbhScopeDto dto = AbhScopeDto.builder().id(1L).gcApprovalNumber(null).build();
    AbhScope scope = AbhScope.builder().abhType(AbhType.GU).build();
    when(scopeRepository.findById(1L)).thenReturn(Optional.of(scope));
    // when
    boolean result = abhScopeService.update(dto);
    // then
    assertTrue(result);
    verify(abhService, never()).fetch(anyString());
    verify(scopeRepository).save(scope);
  }

  @Test
  void getGuAbhScopesByOrderId_whenResultIsEmpty_shouldReturnEmptyList() {
    // given
    when(scopeRepository.findByOrderId(ORDER_ID)).thenReturn(Collections.emptyList());
    // when
    Collection<AbhOrderCreationDto> result = abhScopeService.getGuAbhScopesByOrderId(ORDER_ID);
    // then
    assertNotNull(result);
    assertTrue(result.isEmpty());
    verify(scopeRepository).findByOrderId(ORDER_ID);
  }

  @Test
  void getGuAbhScopesByOrderId_whenMixedTypes_shouldReturnOnlyGuScopes() {
    // given
    AbhScope guScope = getAbhScope(ORDER_ID, AbhType.GU);
    AbhScope n3Scope = getAbhScope(ORDER_ID, AbhType.N3);
    when(scopeRepository.findByOrderId(ORDER_ID)).thenReturn(List.of(guScope, n3Scope));
    // when
    Collection<AbhOrderCreationDto> result = abhScopeService.getGuAbhScopesByOrderId(ORDER_ID);
    // then
    assertNotNull(result);
    assertEquals(1, result.size());
    AbhOrderCreationDto dto = result.iterator().next();
    assertEquals("111", dto.getAbhNumber());
    verify(scopeRepository).findByOrderId(ORDER_ID);
  }

  @Test
  void getGuAbhScopesByOrderId_whenOnlyN3Scopes_shouldReturnEmptyList() {
    // given
    AbhScope n3Scope = getAbhScope(ORDER_ID, AbhType.N3);
    when(scopeRepository.findByOrderId(ORDER_ID)).thenReturn(List.of(n3Scope));
    // when
    Collection<AbhOrderCreationDto> result = abhScopeService.getGuAbhScopesByOrderId(ORDER_ID);
    // then
    assertNotNull(result);
    assertTrue(result.isEmpty());
  }

  @Test
  void getGuAbhScopesByOrderId_whenAllGuScopes_shouldMapAllToDto() {
    // given
    AbhScope guScope1 = getAbhScope(ORDER_ID, AbhType.GU);
    AbhScope guScope2 = getAbhScope(ORDER_ID, AbhType.GU);
    when(scopeRepository.findByOrderId(ORDER_ID)).thenReturn(List.of(guScope1, guScope2));
    // when
    Collection<AbhOrderCreationDto> result = abhScopeService.getGuAbhScopesByOrderId(ORDER_ID);
    // then
    assertEquals(2, result.size());
  }

  @Test
  void create_whenNoMatchingZwangsVerbindungen_shouldReturnFalse() {
    // given
    Order order = buildOrder(ORDER_ID, "906");
    List<VehicleConfigurationEquipmentDto> equipments = List.of(buildEquipment("A01"));
    when(zwangsVerbindungService.findMatchedEntities(anySet(), anyString()))
        .thenReturn(Collections.emptyList());
    // when
    boolean result = abhScopeService.create(order, equipments);
    // then
    assertFalse(result);
    verify(scopeRepository, never()).saveAll(any());
  }

  @Test
  void create_whenMatchingZwangsVerbindungenExist_shouldSaveScopesAndReturnTrue() {
    // given
    Order order = buildOrder(ORDER_ID, "906");
    List<VehicleConfigurationEquipmentDto> equipments = List.of(buildEquipment("A01"));
    ZwangsVerbindung zw = buildZwangsVerbindung("ABH-CODE", ABH_ID, "Partner GmbH", AbhType.GU);
    when(zwangsVerbindungService.findMatchedEntities(anySet(), anyString()))
        .thenReturn(List.of(zw));
    when(scopeRepository.findByOrderIdAndAbhId(ORDER_ID, ABH_ID))
        .thenReturn(Optional.empty());
    // when
    boolean result = abhScopeService.create(order, equipments);
    // then
    assertTrue(result);
    verify(scopeRepository).deleteByOrderId(ORDER_ID);
    verify(scopeRepository).saveAll(any());
  }

  @Test
  void create_whenDuplicateAbhCodes_shouldThrowContactYourAdministratorException() {
    // given
    Order order = buildOrder(ORDER_ID, "906");
    List<VehicleConfigurationEquipmentDto> equipments = List.of(buildEquipment("A01"));
    // Two ZwangsVerbindung with the same abhCode → duplicate → throws
    ZwangsVerbindung zw1 = buildZwangsVerbindung("SAME-CODE", "abh-1", "Partner A", AbhType.GU);
    ZwangsVerbindung zw2 = buildZwangsVerbindung("SAME-CODE", "abh-2", "Partner B", AbhType.GU);
    when(zwangsVerbindungService.findMatchedEntities(anySet(), anyString()))
        .thenReturn(List.of(zw1, zw2));
    // when / then
    assertThrows(ContactYourAdministratorException.class,
        () -> abhScopeService.create(order, equipments));
  }

  @Test
  void create_whenMoreThanFiveDistinctAbhIds_shouldThrowContactYourAdministratorException() {
    // given – 6 ZwangsVerbindung with unique abhCodes but 6 distinct abhIds
    Order order = buildOrder(ORDER_ID, "906");
    List<VehicleConfigurationEquipmentDto> equipments = List.of(buildEquipment("A01"));
    List<ZwangsVerbindung> zws = List.of(
        buildZwangsVerbindung("CODE1", "id1", "P1", AbhType.GU),
        buildZwangsVerbindung("CODE2", "id2", "P2", AbhType.GU),
        buildZwangsVerbindung("CODE3", "id3", "P3", AbhType.GU),
        buildZwangsVerbindung("CODE4", "id4", "P4", AbhType.GU),
        buildZwangsVerbindung("CODE5", "id5", "P5", AbhType.GU),
        buildZwangsVerbindung("CODE6", "id6", "P6", AbhType.GU)
    );
    when(zwangsVerbindungService.findMatchedEntities(anySet(), anyString())).thenReturn(zws);
    // when / then
    assertThrows(ContactYourAdministratorException.class,
        () -> abhScopeService.create(order, equipments));
  }

  @Test
  void create_whenExistingScopeHasGcApprovalAndInquiry_shouldCopyThemToNewScope() {
    // given
    Order order = buildOrder(ORDER_ID, "906");
    List<VehicleConfigurationEquipmentDto> equipments = List.of(buildEquipment("A01"));
    ZwangsVerbindung zw = buildZwangsVerbindung("ABH-CODE", ABH_ID, "Partner GmbH", AbhType.GU);
    AbhScope existing = AbhScope.builder()
        .orderId(ORDER_ID)
        .abhId(ABH_ID)
        .gcApprovalNumber(GC_APPROVAL_NUMBER)
        .inquiry(getAbhInquiry())
        .build();
    when(zwangsVerbindungService.findMatchedEntities(anySet(), anyString()))
        .thenReturn(List.of(zw));
    when(scopeRepository.findByOrderIdAndAbhId(ORDER_ID, ABH_ID))
        .thenReturn(Optional.of(List.of(existing)));
    // when
    boolean result = abhScopeService.create(order, equipments);
    // then
    assertTrue(result);
    verify(scopeRepository).deleteByOrderId(ORDER_ID);
    verify(scopeRepository).saveAll(any());
  }


  private static AbhScope getAbhScope(Long orderId, AbhType type) {
    return AbhScope.builder()
                   .orderId(orderId)
                   .abhType(type)
                   .inquiry(getAbhInquiry())
                   .build();
  }

  private static AbhInquiry getAbhInquiry() {
    return AbhInquiry.builder()
                     .offer(new AbhOffer())
                     .abhNumber("1-1-1")
                     .release(new AbhRelease())
                     .build();
  }

  private static Order buildOrder(Long id, String baumuster) {
    return Order.builder()
                .id(id)
                .baumuster(baumuster)
                .build();
  }

  private static VehicleConfigurationEquipmentDto buildEquipment(String code) {
    return VehicleConfigurationEquipmentDto.builder()
                                           .code(code)
                                           .build();
  }

  private static ZwangsVerbindung buildZwangsVerbindung(String abhCode, String abhId,
      String abhPartner, AbhType abhType) {
    return ZwangsVerbindung.builder()
                           .abhCode(abhCode)
                           .abhId(abhId)
                           .abhPartner(abhPartner)
                           .abhType(abhType)
                           .build();
  }
}
