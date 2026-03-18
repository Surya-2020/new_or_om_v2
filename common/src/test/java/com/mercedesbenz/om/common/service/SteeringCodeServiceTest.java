package com.mercedesbenz.om.common.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.InputMismatchException;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.mercedesbenz.om.common.entity.SteeringCode;
import com.mercedesbenz.om.common.exception.DuplicateSteeringCodesFoundException;
import com.mercedesbenz.om.common.repository.SteeringCodeRepository;
import com.mercedesbenz.om.common.service.impl.SteeringCodeServiceImpl;

@ExtendWith(MockitoExtension.class)
class SteeringCodeServiceTest {

  @Mock
  private SteeringCodeRepository repository;
  @InjectMocks
  private SteeringCodeServiceImpl service;
  private static final long ID = 1111_1111L;
  private static final String CODE = "AB1";
  private static final String VALID_CODE = "AB1";
  private static final String INVALID_CODE = "XYZ";
  
  
  @Test
  void isSteeringCodeTest_ValidCode() {
      when(repository.existsByCode(VALID_CODE)).thenReturn(true);
      boolean result = service.isSteeringCode(VALID_CODE);
      assertTrue(result);
  }

  @Test
  void isSteeringCodeTest_InvalidCode() {
      when(repository.existsByCode(INVALID_CODE)).thenReturn(false);
      boolean result = service.isSteeringCode(INVALID_CODE);
      assertFalse(result);
  }

  @Test
  void getSteeringCodesTest() {
    when(repository.findAll()).thenReturn(findAll());
    var response = service.getSteeringCodes();
    assertEquals("Z11", response.get(0).getCode());
    assertEquals("Z12", response.get(1).getCode());
    assertEquals("Z13", response.get(2).getCode());
  }

  @Test
  void createSteeringCodesTest_DuplicateExists() {
    var steeringCodes = "Z11,Z12";
    when(repository.existsByCode("Z11")).thenReturn(true);
    var result = assertThrows(
            DuplicateSteeringCodesFoundException.class,
            () -> service.createSteeringCodes(steeringCodes)
    );
    assertEquals("Duplicate code found: Z11", result.getMessage());
  }

  @Test
  void createSteeringCodesTest_MultipleDuplicatesExists() {
    var steeringCodes = "Z11,Z12";
    when(repository.existsByCode("Z11")).thenReturn(true);
    when(repository.existsByCode("Z12")).thenReturn(true);
    var result = assertThrows(
            DuplicateSteeringCodesFoundException.class,
            () -> service.createSteeringCodes(steeringCodes)
    );
    assertEquals("Duplicate codes found: Z11,Z12", result.getMessage());
  }

  @Test
  void createSteeringCodesTest_InputMismatch() {
    var steeringCodes = "Z11,Z12$";
    when(repository.existsByCode("Z11")).thenReturn(false);
    var result = assertThrows(
            InputMismatchException.class,
            () -> service.createSteeringCodes(steeringCodes)
    );
    assertEquals("Please provide values with a correct format", result.getMessage());
    verify(repository, times(0)).save(any());
  }

  @Test
  void createSteeringCodesTest() {
    var steeringCodes = "Z11,Z12,Z13";
    when(repository.existsByCode("Z11")).thenReturn(false);
    when(repository.existsByCode("Z12")).thenReturn(false);
    when(repository.existsByCode("Z13")).thenReturn(false);
    var result = service.createSteeringCodes(steeringCodes);
    assertEquals(result.size(), 3);
    verify(repository, times(3)).save(any());
  }

  @Test
  void deleteSteeringCode() {
    doNothing().when(repository).delete(steeringCodeMock());
    service.deleteSteeringCode(steeringCodeMock());
    verify(repository, times(1)).delete(steeringCodeMock());
  }
  
  @Test
  void findMatchingCodesTest() {
      var inputCodes = Arrays.asList("AB1", "CD2", "EF3");
      var expectedMatchingCodes = Arrays.asList("AB1", "EF3");      
      when(repository.findMatchingCodes(inputCodes)).thenReturn(expectedMatchingCodes);
      List<String> result = service.findMatchingCodes(inputCodes);
      assertEquals(expectedMatchingCodes, result);
  }

  SteeringCode steeringCodeMock() {
    return SteeringCode.builder()
            .id(ID)
            .code(CODE)
            .build();
  }

  List<SteeringCode> findAll() {
    return List.of(
            SteeringCode.builder()
                    .id(1L)
                    .code("Z12")
                    .build(),
            SteeringCode.builder()
                    .id(2L)
                    .code("Z11")
                    .build(),
            SteeringCode.builder()
                    .id(3L)
                    .code("Z13")
                    .build()
    );
  }
}
