package com.mercedesbenz.om.common.dto.rpa;

import static java.util.Collections.emptyList;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mercedesbenz.om.common.dto.ZwangsVerbindungDto;
import com.mercedesbenz.om.common.enumeration.AbhType;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class ZwangsVerbindungListDtoTest {

  private static ZwangsVerbindungDto getZwangsVerbindungFor(
      String offerNumber, AbhType abhType, String purchaseNumber) {
    return getZwangsVerbindungFor(offerNumber, abhType, purchaseNumber, "123");
  }

  @Test
  void should_extractZwangsVerbindungCreationDto() {
    // given
    ZwangsVerbindungDto zv0 = getZwangsVerbindungFor("231005/02/02", AbhType.GU, "puNu");
    ZwangsVerbindungDto zv1 = getZwangsVerbindungFor("231005/03/02", AbhType.N3, "puNu");
    ZwangsVerbindungDto zv2 = getZwangsVerbindungFor("231005/04/02", AbhType.N3, "puNu");
    ZwangsVerbindungDto zv3 = getZwangsVerbindungFor("231006", AbhType.N3, "puNu");
    ZwangsVerbindungDto zv4 = getZwangsVerbindungFor("231006", AbhType.N3, "puNu");
    ZwangsVerbindungDto zv5 = getZwangsVerbindungFor("231006", AbhType.GU, "puNu");
    ZwangsVerbindungDto zv6 = getZwangsVerbindungFor("231005/05/02", AbhType.GU, "puNu");
    ZwangsVerbindungListDto zwangsVerbindungListDto =
        new ZwangsVerbindungListDto(List.of(zv0, zv1, zv2, zv3, zv4, zv5, zv6));
    // when
    ZwangsVerbindungCreationDto result = zwangsVerbindungListDto.extract();
    // then
    assertEquals("A 231006 02.02.24,A 231005/02/02/05/02 02.02.24", result.getOfferDetails());
    assertEquals("6,0", result.getPreisAufbauten());
    assertEquals("9,0", result.getRegieKosten());
    assertEquals("Einkaufsabschluss puNu", result.getPurchaseNumber());
  }

  @Test
  void should_extractZwangsVerbindungCreationDto_whenInputIsEmpty() {
    // given
    ZwangsVerbindungListDto zwangsVerbindungListDto = new ZwangsVerbindungListDto(emptyList());
    // when
    ZwangsVerbindungCreationDto result = zwangsVerbindungListDto.extract();
    // then
    assertEquals("", result.getOfferDetails());
    assertEquals("0,0", result.getPreisAufbauten());
    assertEquals("0,0", result.getRegieKosten());
    assertEquals("", result.getPurchaseNumber());
  }

  @Test
  void should_checkThatHasGuTypeMatchFor() {
    // given
    ZwangsVerbindungDto zv0 = getZwangsVerbindungFor("231005/02/02", AbhType.GU, "puNu");
    ZwangsVerbindungDto zv1 = getZwangsVerbindungFor("231005/03/02", AbhType.N3, "puNu");
    ZwangsVerbindungListDto zwangsVerbindungListDto =
        new ZwangsVerbindungListDto(List.of(zv0, zv1));
    // when
    boolean result = zwangsVerbindungListDto.hasGuTypeMatchFor("123");
    // then
    assertTrue(result);
  }

  @Test
  void should_throwException_whenMoreThanOnePurchaseNumbers() {
    // given
    ZwangsVerbindungDto zv0 = getZwangsVerbindungFor("231005/02/02", AbhType.GU, "puNu1");
    ZwangsVerbindungDto zv1 = getZwangsVerbindungFor("231005/03/02", AbhType.N3, "puNu2");
    ZwangsVerbindungListDto zwangsVerbindungListDto =
        new ZwangsVerbindungListDto(List.of(zv0, zv1));
    // when
    IllegalStateException result = assertThrows(IllegalStateException.class,
        zwangsVerbindungListDto::extract);
    // then
    assertNotNull(result);
    assertEquals("There must be one purchase number", result.getMessage());

  }

  private static ZwangsVerbindungDto getZwangsVerbindungFor(
      String offerNumber, AbhType abhType, String purchaseNumber, String abhId) {
    return ZwangsVerbindungDto.builder()
                              .offerNumber(offerNumber)
                              .abhType(abhType)
                              .purchaseNumber(purchaseNumber)
                              .offerDate(LocalDate.parse("2024-02-02"))
                              .abhPriceExc(2.0)
                              .regieprice(3.0)
                              .abhId(abhId)
                              .build();
  }

  @Test
  void should_extract() {
    // given
    ZwangsVerbindungDto zv0 = getZwangsVerbindungFor("231005/02/02", AbhType.GU, "puNu", "655");
    ZwangsVerbindungDto zv1 = getZwangsVerbindungFor("231005/03/02", AbhType.GU, "puNu");
    ZwangsVerbindungDto zv2 = getZwangsVerbindungFor("231005/04/02", AbhType.N3, "puNu");
    ZwangsVerbindungListDto zwangsVerbindungListDto =
        new ZwangsVerbindungListDto(List.of(zv0, zv1, zv2));
    // when
    ZwangsVerbindungCreationDto result = zwangsVerbindungListDto.extract("123");
    // then
    assertEquals("A 231005/03/02 02.02.24", result.getOfferDetails());
    assertEquals("2,0", result.getPreisAufbauten());
    assertEquals("3,0", result.getRegieKosten());
    assertEquals("Einkaufsabschluss puNu", result.getPurchaseNumber());
  }
}
