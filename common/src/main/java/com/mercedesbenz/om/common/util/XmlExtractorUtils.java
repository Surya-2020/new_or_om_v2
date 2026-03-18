package com.mercedesbenz.om.common.util;

import static com.mercedesbenz.om.common.util.OmConstants.BELEGNUMMER;
import static com.mercedesbenz.om.common.util.OmConstants.BLANK;
import static com.mercedesbenz.om.common.util.OmConstants.BUILDING;
import static com.mercedesbenz.om.common.util.OmConstants.FAKTOR;
import static com.mercedesbenz.om.common.util.OmConstants.LAUFLEIST;
import static com.mercedesbenz.om.common.util.OmConstants.LAUFZEIT;
import static com.mercedesbenz.om.common.util.OmConstants.LEASFAKTOR;
import static com.mercedesbenz.om.common.util.OmConstants.LOCATION;
import static com.mercedesbenz.om.common.util.OmConstants.RATE;
import static com.mercedesbenz.om.common.util.OmConstants.STREET;
import static com.mercedesbenz.om.common.util.OmConstants.VPREI;
import static com.mercedesbenz.om.common.util.OmConstants.ZIPCODE;
import static javax.xml.stream.XMLStreamConstants.START_DOCUMENT;
import static javax.xml.stream.XMLStreamConstants.START_ELEMENT;
import static org.apache.commons.lang3.StringUtils.isBlank;

import com.google.common.collect.ImmutableMap;
import java.io.StringReader;
import java.util.Map;
import java.util.Objects;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.stream.XMLInputFactory;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathFactory;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

@Slf4j
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class XmlExtractorUtils {

  private static final Map<String, String> XPATH_EXPRESSIONS =
      ImmutableMap.<String, String>builder()
                  .put(BELEGNUMMER, "//E1EDK01/BELNR")
                  .put(BUILDING, "//E1EDKA1/NAME1")
                  .put(STREET, "//E1EDKA1/STRAS")
                  .put(ZIPCODE, "//E1EDKA1/PSTLZ")
                  .put(LOCATION, "//E1EDKA1/ORT01")

                  .put(LAUFLEIST, "//E1EDP01/ZDBM_CONTRACTS_IDOC/LAUFLEIST")
                  .put(LAUFZEIT, "//E1EDP01/ZDBM_CONTRACTS_IDOC/LAUFZEIT")
                  .put(RATE, "//E1EDP01/ZDBM_CONTRACTS_IDOC/RATE")
                  .put(VPREI, "//E1EDP01/VPREI")
                  .put(LEASFAKTOR, "//E1EDP01/ZDBM_VEHICLE_IDOC/LEASFAKTOR")
                  .put(FAKTOR, "//E1EDP01/ZDBM_VEHICLE_IDOC/FAKTOR")

                  .build();

  private static Document parseXml(String xmlData) throws Exception {
    var factory = DocumentBuilderFactory.newInstance();
    var builder = factory.newDocumentBuilder();
    return builder.parse(new InputSource(new StringReader(xmlData)));
  }

  private static String evaluateXPath(Document document, String expression) throws Exception {
    var xpathFactory = XPathFactory.newInstance();
    var xpath = xpathFactory.newXPath();
    var xPathExpression = xpath.compile(expression);
    var nodeList = (NodeList) xPathExpression.evaluate(document, XPathConstants.NODESET);
    return nodeList.getLength() > 0 ? nodeList.item(0)
                                              .getTextContent() : BLANK;
  }

  public static String extractValueFromXml(String xmlData, String root) {
    log.info(
        "Entering XmlExtractorUtils :: extractValueFromXml() for " + root);
    try {
      if (!isXml(xmlData)) {
        log.error("Wrong data format: {}, XML format supported only.", xmlData);
        return BLANK;
      }

      var document = parseXml(xmlData);
      var expression = XPATH_EXPRESSIONS.get(root);

      if (Objects.nonNull(expression)) {
        return evaluateXPath(document, expression);
      } else {
        log.error(root + " element not found");
        return BLANK;
      }
    } catch (Exception e) {
      log.error("Error extracting data from XML for " + root + ": " + e.getMessage(), e);
      return BLANK;
    }
  }

  private static boolean isXml(String input) {
    if (isBlank(input)) {
      return false;
    }

    try {
      var factory = XMLInputFactory.newInstance();
      var reader = factory.createXMLStreamReader(new StringReader(input));

      var event = reader.next();
      if (START_DOCUMENT == event) {
        event = reader.next();
      }

      return START_ELEMENT == event;
    } catch (Exception e) {
      return false;
    }
  }
}
