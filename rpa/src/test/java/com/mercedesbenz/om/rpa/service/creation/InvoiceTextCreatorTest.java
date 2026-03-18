package com.mercedesbenz.om.rpa.service.creation;

import static java.util.Collections.emptyList;
import static java.util.Collections.singletonList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mercedesbenz.om.common.dto.ZwangsVerbindungDto;
import com.mercedesbenz.om.common.dto.rpa.AbhOrderCreationDto;
import com.mercedesbenz.om.common.dto.rpa.ZwangsVerbindungCreationDto;
import com.mercedesbenz.om.common.exception.DataValidationException;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class InvoiceTextCreatorTest {

  @Test
  void should_createInvoiceText_whenInputIsEmpty() {
    // given
    List<AbhOrderCreationDto> abhScopes = emptyList();
    List<ZwangsVerbindungDto> zwangsVerbindungList = emptyList();
    // when
    List<Map<String, Object>> result = InvoiceTextCreator.create(abhScopes, zwangsVerbindungList);
    // then
    assertTrue(result.isEmpty());
  }

  @Test
  void should_createInvoiceText() {
    // given
    LocalDate now = LocalDate.now();
    AbhOrderCreationDto abhScope = getAbhOrderCreationFor(now);
    ZwangsVerbindungDto zwangsVerbindung = getZwangsVerbindungFor(now);
    List<AbhOrderCreationDto> abhScopes = singletonList(abhScope);
    List<ZwangsVerbindungDto> zwangsVerbindungList = singletonList(zwangsVerbindung);

    // when
    List<Map<String, Object>> result = InvoiceTextCreator.create(abhScopes, zwangsVerbindungList);

    // then
    assertEquals(1, result.size());
    Map<String, Object> resultElement = result.get(0);
    assertEquals("N", resultElement.get("discountable_0"));
    String formatted = now.format(DateTimeFormatter.ofPattern("ddMMyyyy"));
    assertEquals(formatted, resultElement.get("releaseDate_0"));
    assertEquals("", resultElement.get("warranty_0"));
    assertEquals("vehicleBodyTypeKey00", resultElement.get("vehicleBodyTypeKeyWithZeros_0"));
    assertEquals("1", resultElement.get("anzahlFahrzeuge_0"));
    assertEquals("subject", resultElement.get("rechnung_line3_0"));
    assertEquals("A 12/34 " + now.format(DateTimeFormatter.ofPattern("dd.MM.yy")),
        resultElement.get("rechnung_line4_0"));
    assertEquals("Einkaufsabschluss 123", resultElement.get("rechnung_line5_0"));
    assertEquals("", resultElement.get("rechnung_line6_0"));
    assertEquals("", resultElement.get("rechnung_line7_0"));
    assertEquals("0", resultElement.get("deltaWeight_0"));
    assertEquals("3,0", resultElement.get("preisAufbauten_0"));
    assertEquals(formatted, resultElement.get("validityTime_0"));
    assertEquals(formatted, resultElement.get("offerDate_0"));
  }

  @Test
  void should_throwValidationException_when_offerDetailsAreLongerThanOneHundred() {
    // given
    LocalDate now = LocalDate.now();
    AbhOrderCreationDto abhScope = getAbhOrderCreationFor(now);
    ZwangsVerbindungDto zwangsVerbindung = getZwangsVerbindungFor(now);
    List<AbhOrderCreationDto> abhScopes = singletonList(abhScope);
    List<ZwangsVerbindungDto> zwangsVerbindungList = Collections.nCopies(30, zwangsVerbindung);

    // when then
    DataValidationException result = assertThrows(DataValidationException.class,
        () -> InvoiceTextCreator.create(abhScopes, zwangsVerbindungList));
    assertThat(result.getMessage())
        .contains("Stopping processing - missing mandatory field(s) "
                  + "`Offer details must be shorter than 101 characters. OfferDetails: ");
  }


  @Test
  void should_splitSubjectAndOfferDetails_whenSubjectAndOfferDetailsAreShorterThanFiftyOne() {
    // given
    String subject = "1".repeat(50);
    String offerDetails = "9".repeat(50);
    String purchaseNumber = "666";
    ZwangsVerbindungCreationDto zwangsVerbindungCreationDto =
        getZwangsVerbindungCreationFor(purchaseNumber, offerDetails);

    // when
    Map<String, Object> result = InvoiceTextCreator.create(subject, zwangsVerbindungCreationDto)
                                                   .createFor(1);

    // then
    assertEquals(subject, result.get("rechnung_line3_1"));
    assertEquals(offerDetails, result.get("rechnung_line4_1"));
    assertEquals(purchaseNumber, result.get("rechnung_line5_1"));
    assertEquals("", result.get("rechnung_line6_1"));
    assertEquals("", result.get("rechnung_line7_1"));

  }

  @Test
  void should_splitSubjectAndOfferDetails_whenSubjectIsShorterThanFiftyOneAndOfferDetailsNot() {
    // given
    String subject = "1".repeat(50);
    String offerDetails = "9".repeat(51);
    String purchaseNumber = "666";
    ZwangsVerbindungCreationDto zwangsVerbindungCreationDto =
        getZwangsVerbindungCreationFor(purchaseNumber, offerDetails);

    // when
    Map<String, Object> result = InvoiceTextCreator.create(subject, zwangsVerbindungCreationDto)
                                                   .createFor(1);

    // then
    System.out.println(result);
    assertEquals(subject, result.get("rechnung_line3_1"));
    assertEquals("9".repeat(50), result.get("rechnung_line4_1"));
    assertEquals("9", result.get("rechnung_line5_1"));
    assertEquals(purchaseNumber, result.get("rechnung_line6_1"));
    assertEquals("", result.get("rechnung_line7_1"));
  }

  @Test
  void should_splitSubjectAndOfferDetails_whenOfferDetailsIsShorterThanFiftyOneSubjectNot() {
    // given
    String subject = "1".repeat(51);
    String offerDetails = "9".repeat(50);
    String purchaseNumber = "666";
    ZwangsVerbindungCreationDto zwangsVerbindungCreationDto =
        getZwangsVerbindungCreationFor(purchaseNumber, offerDetails);

    // when
    Map<String, Object> result = InvoiceTextCreator.create(subject, zwangsVerbindungCreationDto)
                                                   .createFor(1);

    // then
    System.out.println(result);
    assertEquals("1".repeat(50), result.get("rechnung_line3_1"));
    assertEquals("1", result.get("rechnung_line4_1"));
    assertEquals("9".repeat(50), result.get("rechnung_line5_1"));
    assertEquals(purchaseNumber, result.get("rechnung_line6_1"));
    assertEquals("", result.get("rechnung_line7_1"));
  }

  @Test
  void should_splitSubjectAndOfferDetails_whenOfferDetailsAndSubjectAreNotShorterThanFiftyOne() {
    // given
    String subject = "1".repeat(51);
    String offerDetails = "9".repeat(51);
    String purchaseNumber = "666";
    ZwangsVerbindungCreationDto zwangsVerbindungCreationDto =
        getZwangsVerbindungCreationFor(purchaseNumber, offerDetails);

    // when
    Map<String, Object> result = InvoiceTextCreator.create(subject, zwangsVerbindungCreationDto)
                                                   .createFor(1);

    // then
    System.out.println(result);
    assertEquals("1".repeat(50), result.get("rechnung_line3_1"));
    assertEquals("1", result.get("rechnung_line4_1"));
    assertEquals("9".repeat(50), result.get("rechnung_line5_1"));
    assertEquals("9", result.get("rechnung_line6_1"));
    assertEquals(purchaseNumber, result.get("rechnung_line7_1"));
  }

  private static ZwangsVerbindungCreationDto getZwangsVerbindungCreationFor(String purchaseNumber,
      String offerDetails) {
    return ZwangsVerbindungCreationDto.builder()
                                      .purchaseNumber(purchaseNumber)
                                      .offerDetails(offerDetails)
                                      .build();
  }

  private static ZwangsVerbindungDto getZwangsVerbindungFor(LocalDate now) {
    return ZwangsVerbindungDto.builder()
                              .offerNumber("12/34")
                              .offerDate(now)
                              .abhPriceExc(3.00)
                              .regieprice(6.00)
                              .purchaseNumber("123")
                              .build();
  }

  private static AbhOrderCreationDto getAbhOrderCreationFor(LocalDate now) {
    return AbhOrderCreationDto.builder()
                              .subject("subject")
                              .vehicleBodyTypeKey("vehicleBodyTypeKey")
                              .releaseDate(ZonedDateTime.now())
                              .offerDate(ZonedDateTime.now())
                              .validityTime(now)
                              .build();
  }
}

