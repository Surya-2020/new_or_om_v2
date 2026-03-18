package com.mercedesbenz.om.common.export.model;

import static com.mercedesbenz.om.common.util.OmConstants.BLANK;

import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.export.model.base.BaseContentHolder;
import com.mercedesbenz.om.common.util.OmConstants;
import java.io.StringReader;
import java.util.Optional;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpression;
import javax.xml.xpath.XPathFactory;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

@Data
@Slf4j
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class InternalOrderCarListCsvContentHolder extends BaseContentHolder {

  private String commissionNumber;
  private String createdDate;
  private String externalReferenceNumber;
  private String salesReferenceName;
  private String colorCode;
  private String codeB04R;
  private String codeB34R;
  private String codeB57R;
  private String codeB04RorB57R;
  private String codeB27R;
  private String pstlz;

  public static InternalOrderCarListCsvContentHolder
  fromOrder(Order order) {
    var colorOption = order.getColorOption();
    String pstlz = extractPstlzFromXml(order.getRequest());
    return InternalOrderCarListCsvContentHolder.builder()
                                               .commissionNumber(
                                                   Optional.ofNullable(order.getNumber())
                                                           .orElse(OmConstants.BLANK))
                                               .createdDate(
                                                   Optional.ofNullable(order.getCreatedDate())
                                                           .map(OmConstants.DD_MM_YYYY_DTF::format)
                                                           .orElse(OmConstants.BLANK))
                                               .externalReferenceNumber(
                                                   Optional.ofNullable(
                                                               order.getExternalReferenceNumber())
                                                           .orElse(OmConstants.BLANK))
                                               .salesReferenceName(Optional.ofNullable(
                                                                               order.getSalesReferenceName())
                                                                           .orElse(
                                                                               OmConstants.BLANK))
                                               .colorCode(colorOption.map(
                                                                         dto -> Optional.ofNullable(dto.getCode())
                                                                                        .map(c -> c.replaceAll("\\D", ""))
                                                                                        .orElse(""))
                                                                     .orElse(BLANK))
                                               .codeB04R(order.getOptions()
                                                              .stream()
                                                              .map(
                                                                  VehicleConfigurationEquipmentDto::getCode)
                                                              .anyMatch(OmConstants.B04R::equals)
                                                   ? OmConstants.X : OmConstants.BLANK)
                                               .codeB34R(order.getOptions()
                                                              .stream()
                                                              .map(
                                                                  VehicleConfigurationEquipmentDto::getCode)
                                                              .anyMatch(OmConstants.B34R::equals)
                                                   ? OmConstants.X : OmConstants.BLANK)
                                               .codeB57R(order.getOptions()
                                                              .stream()
                                                              .map(
                                                                  VehicleConfigurationEquipmentDto::getCode)
                                                              .anyMatch(OmConstants.B57R::equals)
                                                   ? OmConstants.X : OmConstants.BLANK)
                                               .codeB04RorB57R(order.getOptions()
                                                                    .stream()
                                                                    .map(
                                                                        VehicleConfigurationEquipmentDto::getCode)
                                                                    .noneMatch(
                                                                        code ->
                                                                            OmConstants.B04R.equals(
                                                                                code)
                                                                            || OmConstants.B57R.equals(
                                                                                code))
                                                   ? OmConstants.X
                                                   : OmConstants.BLANK)
                                               .codeB27R(order.getOptions()
                                                              .stream()
                                                              .map(
                                                                  VehicleConfigurationEquipmentDto::getCode)
                                                              .anyMatch(OmConstants.B27R::equals)
                                                   ? OmConstants.X : OmConstants.BLANK)
                                               .pstlz(pstlz)
                                               .build();
  }

  public static String extractPstlzFromXml(String xmlData) {
    try {
      log.info(
          "Entering InternalOrderCarListCsvContentHolder :: extractPstlzFromXml(): To find PSTLZ element not found in E1EDKA1 with PARVW=WE");
      DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
      DocumentBuilder builder = factory.newDocumentBuilder();
      Document document = builder.parse(new InputSource(new StringReader(xmlData)));
      XPathFactory xpathFactory = XPathFactory.newInstance();
      XPath xpath = xpathFactory.newXPath();
      XPathExpression expr = xpath.compile("//E1EDKA1[PARVW='WE']/PSTLZ");
      NodeList pstlzNodeList = (NodeList) expr.evaluate(document, XPathConstants.NODESET);
      if (pstlzNodeList.getLength() > 0) {
        return pstlzNodeList.item(0)
                            .getTextContent();
      } else {
        log.error("PSTLZ element not found in E1EDKA1 with PARVW=WE");
        return OmConstants.BLANK;
      }
    } catch (Exception e) {
      log.error("Error extracting pstl from XML: " + e.getMessage());
      return OmConstants.BLANK;
    }
  }

  @Override
  public Object[] getContent() {
    return new Object[]{
        commissionNumber,
        createdDate,
        externalReferenceNumber,
        salesReferenceName,
        colorCode,
        codeB04R,
        codeB34R,
        codeB57R,
        codeB04RorB57R,
        codeB27R,
        pstlz
    };
  }
}
