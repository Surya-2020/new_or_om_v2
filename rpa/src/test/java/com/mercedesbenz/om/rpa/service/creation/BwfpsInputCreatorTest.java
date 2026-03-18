package com.mercedesbenz.om.rpa.service.creation;

import static com.mercedesbenz.om.rpa.service.creation.CreationTestHelper.getBrandFor;
import static com.mercedesbenz.om.rpa.service.creation.CreationTestHelper.getOrderFor;
import static com.mercedesbenz.om.rpa.service.creation.CreationTestHelper.getVehicleConfiguration;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import com.mercedesbenz.om.common.dto.ZwangsVerbindungDto;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfiguration;
import com.mercedesbenz.om.common.dto.rpa.AbhOrderCreationDto;
import com.mercedesbenz.om.common.dto.rpa.ZwangVerbindungPriceDTO;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.exception.DataValidationException;
import com.mercedesbenz.om.common.service.AbhScopeService;
import com.mercedesbenz.om.common.service.ZwangsVerbindungService;
import com.mercedesbenz.om.rpa.service.AfabInput;
import java.util.Collections;
import java.util.List;

import com.mercedesbenz.om.rpa.service.AfabInputService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BwfpsInputCreatorTest {

  @Mock
  private AbhScopeService abhScopeService;
  @Mock
  private ZwangsVerbindungService zwangsVerbindungService;
  @Mock
  private AfabInputService afabInputService;

  @InjectMocks
  private BwfpsInputCreator inputCreator;

  @Test
  void should_createInput() {
    // given
    Brand brand = getBrandFor("name");
    VehicleConfiguration vehicleConfiguration = getVehicleConfiguration();
    Order order = getOrderFor(brand, vehicleConfiguration);

    // when
    doNothing().when(afabInputService).addBrandData(eq(order), anyMap());
    AfabInput result = inputCreator.createInput(order);

    // then
    assertEquals("4643634", result.getCommissionNumber());
    assertEquals(22, result.getInputData()
                           .size());
    assertTrue(result.isAbhRelevant());
    assertFalse(result.isLeasing());
    assertFalse(result.isN3Relevant());
    assertFalse(result.isLegacyCodeTypeNine());
    verify(abhScopeService).getGuAbhScopesByOrderId(1L);
    verify(zwangsVerbindungService).findAllByAbhCodeInValidForOrder(any(), any(), any());
    verify(zwangsVerbindungService).getN3CodesRelatedPrices(any(), any(), any());
  }

  @Test
  void should_throwValidationException_whenExtendedMaximalN3RelatedPrices() {
    // given
    Brand brand = getBrandFor("name");
    VehicleConfiguration vehicleConfiguration = getVehicleConfiguration();
    Order order = getOrderFor(brand, vehicleConfiguration);
    when(zwangsVerbindungService.getN3CodesRelatedPrices(any(), any(), any()))
        .thenReturn(getZwangVerbindungPriceDtoList(4));
    // when then
    DataValidationException result = assertThrows(DataValidationException.class,
        () -> inputCreator.createInput(order));

    verify(abhScopeService).getGuAbhScopesByOrderId(1L);
    verify(zwangsVerbindungService).findAllByAbhCodeInValidForOrder(any(), any(), any());
    verify(zwangsVerbindungService).getN3CodesRelatedPrices(any(), any(), any());
    assertEquals(
        "Stopping processing - missing mandatory field(s) `Only three N3 data per order are allowed`",
        result.getMessage());
  }

  @Test
  void should_throwValidationException_whenExtendedMaximalNumberOfAbhScopes() {
    // given
    Brand brand = getBrandFor("name");
    VehicleConfiguration vehicleConfiguration = getVehicleConfiguration();
    Order order = getOrderFor(brand, vehicleConfiguration);
    when(abhScopeService.getGuAbhScopesByOrderId(any()))
        .thenReturn(getAbhOrderCreationList(4));
    // when then
    DataValidationException result = assertThrows(DataValidationException.class,
        () -> inputCreator.createInput(order));

    verify(abhScopeService).getGuAbhScopesByOrderId(1L);
    verify(zwangsVerbindungService).findAllByAbhCodeInValidForOrder(any(), any(), any());
    verify(zwangsVerbindungService).getN3CodesRelatedPrices(any(), any(), any());
    assertEquals(
        "Stopping processing - missing mandatory field(s) `Only three abh scopes per order are allowed`",
        result.getMessage());
  }

  @Test
  void should_throwValidationException_whenExtendedMaximalNumberOfAbhScopesAndN3Data() {
    // given
    Brand brand = getBrandFor("name");
    VehicleConfiguration vehicleConfiguration = getVehicleConfiguration();
    Order order = getOrderFor(brand, vehicleConfiguration);
    when(zwangsVerbindungService.getN3CodesRelatedPrices(any(), any(), any()))
        .thenReturn(getZwangVerbindungPriceDtoList(3));
    when(abhScopeService.getGuAbhScopesByOrderId(any()))
        .thenReturn(getAbhOrderCreationList(3));
    // when then
    DataValidationException result = assertThrows(DataValidationException.class,
        () -> inputCreator.createInput(order));

    verify(abhScopeService).getGuAbhScopesByOrderId(1L);
    verify(zwangsVerbindungService).findAllByAbhCodeInValidForOrder(any(), any(), any());
    verify(zwangsVerbindungService).getN3CodesRelatedPrices(any(), any(), any());
    assertEquals(
        "Stopping processing - missing mandatory field(s) `Only 5 in total n3 data and abh scopes per order are allowed`",
        result.getMessage());
  }

  private static List<AbhOrderCreationDto> getAbhOrderCreationList(int size) {
    return Collections.nCopies(size, getAbhOrderCreationDto());
  }

  private static AbhOrderCreationDto getAbhOrderCreationDto() {
    return AbhOrderCreationDto.builder()
                              .build();
  }

  private static List<ZwangVerbindungPriceDTO> getZwangVerbindungPriceDtoList(int size) {
    return Collections.nCopies(size, getZwangVerbindungPriceDto());
  }

  private static ZwangVerbindungPriceDTO getZwangVerbindungPriceDto() {
    return ZwangVerbindungPriceDTO.createOf(
        getZwangsVerbindungDto());
  }

  private static ZwangsVerbindungDto getZwangsVerbindungDto() {
    return ZwangsVerbindungDto.builder()
                              .build();
  }
}
