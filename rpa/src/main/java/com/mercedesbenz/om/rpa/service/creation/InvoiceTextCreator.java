package com.mercedesbenz.om.rpa.service.creation;

import com.mercedesbenz.om.common.dto.ZwangsVerbindungDto;
import com.mercedesbenz.om.common.dto.rpa.AbhOrderCreationDto;
import com.mercedesbenz.om.common.dto.rpa.ZwangsVerbindungCreationDto;
import com.mercedesbenz.om.common.dto.rpa.ZwangsVerbindungListDto;
import com.mercedesbenz.om.rpa.factory.AfabInputValidationFactory;
import com.mercedesbenz.om.rpa.factory.ConverterFactory;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiFunction;
import java.util.function.Function;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

@Slf4j
public class InvoiceTextCreator {

  private static final String THIRD_INVOICE_LINE_VALUE_NAME_PREFIX = "rechnung_line3_";
  private static final String FOURTH_INVOICE_LINE_VALUE_NAME_PREFIX = "rechnung_line4_";
  private static final String FIFTH_INVOICE_LINE_VALUE_NAME_PREFIX = "rechnung_line5_";
  private static final String SIXTH_INVOICE_LINE_VALUE_NAME_PREFIX = "rechnung_line6_";
  private static final String SEVENTH_INVOICE_LINE_VALUE_NAME_PREFIX = "rechnung_line7_";
  private static final int LINE_LIMIT = 50;
  private static final String SPLIT_REGEX = "(?<=\\G.{" + LINE_LIMIT + "})";
  private final String subject;
  private final ZwangsVerbindungCreationDto zwangsVerbindungCreationDto;

  private InvoiceTextCreator(String subject,
      ZwangsVerbindungCreationDto zwangsVerbindungCreationDto) {
    this.subject = subject;
    this.zwangsVerbindungCreationDto = zwangsVerbindungCreationDto;
  }

  public static InvoiceTextCreator create(
      String subject,
      ZwangsVerbindungCreationDto zwangsVerbindungCreationDto) {
    return new InvoiceTextCreator(subject, zwangsVerbindungCreationDto);
  }

  private static List<String> getKeysFor(Integer index) {
    List<String> keys = new LinkedList<>();
    keys.add(THIRD_INVOICE_LINE_VALUE_NAME_PREFIX + index);
    keys.add(FOURTH_INVOICE_LINE_VALUE_NAME_PREFIX + index);
    keys.add(FIFTH_INVOICE_LINE_VALUE_NAME_PREFIX + index);
    keys.add(SIXTH_INVOICE_LINE_VALUE_NAME_PREFIX + index);
    keys.add(SEVENTH_INVOICE_LINE_VALUE_NAME_PREFIX + index);
    return keys;
  }

  private static String[] split(String input) {
    return input.split(SPLIT_REGEX);
  }


  public static List<Map<String, Object>> create(List<AbhOrderCreationDto> abhScopes,
      List<ZwangsVerbindungDto> zwangsVerbindungList) {
    log.info("Creating invoice texts for {} ABH scopes and {} ZwangsVerbindungen",
        abhScopes.size(), zwangsVerbindungList.size());
    ZwangsVerbindungListDto zwangsVerbindungListDto =
        new ZwangsVerbindungListDto(zwangsVerbindungList);
    List<Map<String, Object>> result = abhScopes
        .stream()
        .filter(scope -> zwangsVerbindungListDto.hasGuTypeMatchFor(scope.getAbhId()))
        .map(withCounter((i, scope) -> getInvoiceTexts(zwangsVerbindungListDto, i, scope)))
        .toList();
    log.info("Created {} invoice texts", result.size());
    return result;
  }

  private static Map<String, Object> getInvoiceTexts(
      ZwangsVerbindungListDto zwangsVerbindungList, Integer i, AbhOrderCreationDto scope) {
    ZwangsVerbindungCreationDto extract = zwangsVerbindungList.extract(scope.getAbhId());
    extract.validate(AfabInputValidationFactory.createZwangsVerbindungCreationValidator());
    InvoiceTextCreator invoiceTextCreator = InvoiceTextCreator
        .create(scope.getSubject(), extract);
    Map<String, Object> invoiceText = invoiceTextCreator.createFor(i);
    invoiceText.putAll(scope.convert(ConverterFactory.getAbhOrderCreationConverter(i)));
    invoiceText.putAll(extract.convert(ConverterFactory.getZwangsVerbindungCreationConverter(i)));
    return invoiceText;
  }

  private static <T> Function<T, Map<String, Object>> withCounter(
      BiFunction<Integer, T, Map<String, Object>> consumer) {
    AtomicInteger counter = new AtomicInteger(0);
    return item -> consumer.apply(counter.getAndIncrement(), item);
  }

  Map<String, Object> createFor(Integer index) {
    Map<String, Object> inputData = new HashMap<>();
    List<String> keys = getKeysFor(index);
    List<String> values = getValues();
    for (int i = 0; i < keys.size(); i++) {
      String key = keys.get(i);
      if (i < values.size()) {
        inputData.put(key, values.get(i));
      } else {
        inputData.put(key, StringUtils.EMPTY);
      }
    }
    return inputData;
  }

  private List<String> getValues() {
    List<String> values = new LinkedList<>();
    values.addAll(Arrays.asList(split(subject)));
    values.addAll(Arrays.asList(split(zwangsVerbindungCreationDto.getOfferDetails())));
    values.add(zwangsVerbindungCreationDto.getPurchaseNumber());
    return values;
  }
}
