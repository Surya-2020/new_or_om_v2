package com.mercedesbenz.om.common.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.common.entity.OrderOriginator;
import com.mercedesbenz.om.common.exception.EntityNotFoundException;
import com.mercedesbenz.om.common.repository.OrderOriginatorRepository;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

@ExtendWith(MockitoExtension.class)
class OrderOriginatorServiceImplTest {

  private static final Long ID = 1L;
  private static final String CODE = "ORG001";
  private static final String NAME = "Original Originator";
  private static final String UPDATED_NAME = "Updated Originator";

  @Mock
  private OrderOriginatorRepository orderOriginatorRepository;

  @Captor
  private ArgumentCaptor<List<OrderOriginator>> orderOriginatorListCaptor;

  private OrderOriginatorServiceImpl orderOriginatorService;

  @Test
  void should_getAllOrderOriginators() {
    // given
    orderOriginatorService = new OrderOriginatorServiceImpl(orderOriginatorRepository);
    List<OrderOriginator> originators = Arrays.asList(
        createOrderOriginator(1L, "ORG001", "Originator 1"),
        createOrderOriginator(2L, "ORG002", "Originator 2")
    );
    Page<OrderOriginator> page = new PageImpl<>(originators);
    when(orderOriginatorRepository.findAll(Pageable.unpaged())).thenReturn(page);

    // when
    Page<OrderOriginator> result = orderOriginatorService.all();

    // then
    assertNotNull(result);
    assertEquals(2, result.getContent().size());
    verify(orderOriginatorRepository, times(1)).findAll(Pageable.unpaged());
  }

  @Test
  void should_findById_successfully() {
    // given
    orderOriginatorService = new OrderOriginatorServiceImpl(orderOriginatorRepository);
    OrderOriginator originator = createOrderOriginator(ID, CODE, NAME);
    when(orderOriginatorRepository.findById(ID)).thenReturn(Optional.of(originator));

    // when
    OrderOriginator result = orderOriginatorService.findById(ID);

    // then
    assertNotNull(result);
    assertEquals(ID, result.getId());
    assertEquals(CODE, result.getCode());
    assertEquals(NAME, result.getDescription());
    verify(orderOriginatorRepository, times(1)).findById(ID);
  }

  @Test
  void should_throwException_whenOrderOriginatorNotFound() {
    // given
    orderOriginatorService = new OrderOriginatorServiceImpl(orderOriginatorRepository);
    when(orderOriginatorRepository.findById(anyLong())).thenReturn(Optional.empty());

    // when & then
    assertThrows(EntityNotFoundException.class, () -> {
      orderOriginatorService.findById(ID);
    });
    verify(orderOriginatorRepository, times(1)).findById(ID);
  }

  @Test
  void should_deleteByIds() {
    // given
    orderOriginatorService = new OrderOriginatorServiceImpl(orderOriginatorRepository);
    List<Long> ids = Arrays.asList(1L, 2L, 3L);
    List<OrderOriginator> originators = Arrays.asList(
        createOrderOriginator(1L, "ORG001", "Originator 1"),
        createOrderOriginator(2L, "ORG002", "Originator 2"),
        createOrderOriginator(3L, "ORG003", "Originator 3")
    );
    when(orderOriginatorRepository.findAllById(ids)).thenReturn(originators);
    when(orderOriginatorRepository.saveAll(anyList())).thenReturn(originators);

    // when
    orderOriginatorService.deleteOrUndoByIds(ids, false);

    // then
    verify(orderOriginatorRepository, times(1)).findAllById(ids);
    verify(orderOriginatorRepository, times(1)).saveAll(orderOriginatorListCaptor.capture());
    List<OrderOriginator> savedOriginators = orderOriginatorListCaptor.getValue();
    savedOriginators.forEach(originator -> assertFalse(originator.isActive()));
  }

  @Test
  void should_undoDeleteByIds() {
    // given
    orderOriginatorService = new OrderOriginatorServiceImpl(orderOriginatorRepository);
    List<Long> ids = Arrays.asList(1L, 2L);
    List<OrderOriginator> originators = Arrays.asList(
        createOrderOriginator(1L, "ORG001", "Originator 1"),
        createOrderOriginator(2L, "ORG002", "Originator 2")
    );
    originators.forEach(originator -> originator.setActive(false));
    
    when(orderOriginatorRepository.findAllById(ids)).thenReturn(originators);
    when(orderOriginatorRepository.saveAll(anyList())).thenReturn(originators);

    // when
    orderOriginatorService.deleteOrUndoByIds(ids, true);

    // then
    verify(orderOriginatorRepository, times(1)).findAllById(ids);
    verify(orderOriginatorRepository, times(1)).saveAll(orderOriginatorListCaptor.capture());
    List<OrderOriginator> savedOriginators = orderOriginatorListCaptor.getValue();
    savedOriginators.forEach(originator -> assertTrue(originator.isActive()));
  }

  @Test
  void should_createOrderOriginator() {
    // given
    orderOriginatorService = new OrderOriginatorServiceImpl(orderOriginatorRepository);
    OrderOriginator newOriginator = createOrderOriginator(null, CODE, NAME);
    OrderOriginator savedOriginator = createOrderOriginator(ID, CODE, NAME);
    when(orderOriginatorRepository.save(newOriginator)).thenReturn(savedOriginator);

    // when
    OrderOriginator result = orderOriginatorService.create(newOriginator);

    // then
    assertNotNull(result);
    assertEquals(ID, result.getId());
    assertEquals(CODE, result.getCode());
    assertEquals(NAME, result.getDescription());
    verify(orderOriginatorRepository, times(1)).save(newOriginator);
  }

  @Test
  void should_updateOrderOriginator() {
    // given
    orderOriginatorService = new OrderOriginatorServiceImpl(orderOriginatorRepository);
    OrderOriginator existing = createOrderOriginator(ID, CODE, NAME);
    OrderOriginator updated = createOrderOriginator(null, CODE, UPDATED_NAME);
    OrderOriginator saved = createOrderOriginator(ID, CODE, UPDATED_NAME);

    when(orderOriginatorRepository.findById(ID)).thenReturn(Optional.of(existing));
    when(orderOriginatorRepository.save(any(OrderOriginator.class))).thenReturn(saved);

    // when
    OrderOriginator result = orderOriginatorService.update(ID, updated);

    // then
    assertNotNull(result);
    assertEquals(ID, result.getId());
    assertEquals(UPDATED_NAME, result.getDescription());
    verify(orderOriginatorRepository, times(1)).findById(ID);
    verify(orderOriginatorRepository, times(1)).save(any(OrderOriginator.class));
  }

  @Test
  void should_createOrUpdateOrderOriginators() {
    // given
    orderOriginatorService = new OrderOriginatorServiceImpl(orderOriginatorRepository);
    List<OrderOriginator> originators = Arrays.asList(
        createOrderOriginator(1L, "ORG001", "Originator 1"),
        createOrderOriginator(null, "ORG002", "Originator 2")
    );
    List<OrderOriginator> savedOriginators = Arrays.asList(
        createOrderOriginator(1L, "ORG001", "Originator 1"),
        createOrderOriginator(2L, "ORG002", "Originator 2")
    );
    when(orderOriginatorRepository.saveAll(originators)).thenReturn(savedOriginators);

    // when
    List<OrderOriginator> result = orderOriginatorService.createOrUpdate(originators);

    // then
    assertNotNull(result);
    assertEquals(2, result.size());
    verify(orderOriginatorRepository, times(1)).saveAll(originators);
  }

  @Test
  void should_findByCode() {
    // given
    orderOriginatorService = new OrderOriginatorServiceImpl(orderOriginatorRepository);
    OrderOriginator originator = createOrderOriginator(ID, CODE, NAME);
    when(orderOriginatorRepository.findByCode(CODE)).thenReturn(originator);

    // when
    OrderOriginator result = orderOriginatorService.findByCode(CODE);

    // then
    assertNotNull(result);
    assertEquals(CODE, result.getCode());
    assertEquals(NAME, result.getDescription());
    verify(orderOriginatorRepository, times(1)).findByCode(CODE);
  }

  @Test
  void should_findByCode_returnNull() {
    // given
    orderOriginatorService = new OrderOriginatorServiceImpl(orderOriginatorRepository);
    when(orderOriginatorRepository.findByCode(CODE)).thenReturn(null);

    // when
    OrderOriginator result = orderOriginatorService.findByCode(CODE);

    // then
    assertEquals(null, result);
    verify(orderOriginatorRepository, times(1)).findByCode(CODE);
  }

  @Test
  void should_getAllOrderOriginators_emptyList() {
    // given
    orderOriginatorService = new OrderOriginatorServiceImpl(orderOriginatorRepository);
    Page<OrderOriginator> emptyPage = new PageImpl<>(Collections.emptyList());
    when(orderOriginatorRepository.findAll(Pageable.unpaged())).thenReturn(emptyPage);

    // when
    Page<OrderOriginator> result = orderOriginatorService.all();

    // then
    assertNotNull(result);
    assertEquals(0, result.getContent().size());
    verify(orderOriginatorRepository, times(1)).findAll(Pageable.unpaged());
  }

  @Test
  void should_createOrUpdate_emptyList() {
    // given
    orderOriginatorService = new OrderOriginatorServiceImpl(orderOriginatorRepository);
    List<OrderOriginator> emptyList = Collections.emptyList();
    when(orderOriginatorRepository.saveAll(emptyList)).thenReturn(emptyList);

    // when
    List<OrderOriginator> result = orderOriginatorService.createOrUpdate(emptyList);

    // then
    assertNotNull(result);
    assertEquals(0, result.size());
    verify(orderOriginatorRepository, times(1)).saveAll(emptyList);
  }

  private OrderOriginator createOrderOriginator(Long id, String code, String name) {
    return OrderOriginator.builder()
        .id(id)
        .code(code)
        .description(name)
        .active(true)
        .build();
  }
}
