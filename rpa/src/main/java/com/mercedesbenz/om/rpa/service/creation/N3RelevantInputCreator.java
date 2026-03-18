package com.mercedesbenz.om.rpa.service.creation;

import static org.apache.commons.collections4.CollectionUtils.isNotEmpty;

import com.mercedesbenz.om.common.dto.rpa.ZwangVerbindungPriceDTO;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class N3RelevantInputCreator {

  private static final Map<String, Object> N3_CODES_RELATED_PRICE_CONSTANT_PROPERTIES = Map.of(
      "n3", "N3",
      "rabattfahig", "N",
      "kontierungsschlusselAufbauten", "020"
  );

  public static Map<String, Object> create(List<ZwangVerbindungPriceDTO> n3CodeRelatedPrice,
      int abhScopesSize) {
    log.info("Creating N3 relevant input for N3 code relates price: {} and abh scope size: {}",
        n3CodeRelatedPrice, abhScopesSize);
    Map<String, Object> n3RelevantInput = new HashMap<>();
    if (isNotEmpty(n3CodeRelatedPrice)) {
      n3RelevantInput.putAll(N3_CODES_RELATED_PRICE_CONSTANT_PROPERTIES);
      for (int i = 0; i < n3CodeRelatedPrice.size(); i++) {
        ZwangVerbindungPriceDTO zwangVerbindungPriceDTO = n3CodeRelatedPrice.get(i);
        int index = i + abhScopesSize;
        n3RelevantInput.put("preisAufbautenN3_" + index,
            zwangVerbindungPriceDTO.getPriceInAfabFormat());
        n3RelevantInput.put("first_description_part_" + index,
            zwangVerbindungPriceDTO.getFistPartOfAfabDescription());
        n3RelevantInput.put("second_description_part_" + index,
            zwangVerbindungPriceDTO.getSecondPartOfAfabDescription());
      }
      n3RelevantInput.put("n3RelevantStart", abhScopesSize);
      n3RelevantInput.put("n3RelevantCount", n3CodeRelatedPrice.size());
    }
    return n3RelevantInput;
  }

  private N3RelevantInputCreator() {
  }
}
