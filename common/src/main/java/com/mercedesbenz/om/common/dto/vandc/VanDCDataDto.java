package com.mercedesbenz.om.common.dto.vandc;

import static com.mercedesbenz.om.common.util.OmConstants.BLANK;
import static com.mercedesbenz.om.common.util.OmConstants.COLOUR_CODE_TYPE;
import com.fasterxml.jackson.annotation.JsonIgnore;
import static java.util.Objects.nonNull;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class VanDCDataDto {

  private OrderConfigurations orderConfigurations;
  private Afab afab;
  private String confirmedProductionDate;
  private String source;

  @JsonIgnore
  public String getCommissionNumber() {
    return afab.getCommissionNumber();
  }

  @JsonIgnore
  public String getTosKey() {
    return afab.getTosKey();
  }

  @JsonIgnore
  public String getDcbLeasingState() {
    return afab.getDcbLeasingState();
  }

  public String getPaint() {
    return afab.getPaint();
  }

  @JsonIgnore
  public String getVin() {
    return afab.getVin();
  }

  @JsonIgnore
  public String getProductionCompleteDate() {
    return afab.getProductionCompleteDate();
  }

  @JsonIgnore
  public String getNotAmendable() {
    return afab.getNotAmendable();
  }

  @JsonIgnore
  public String getFactoryDeliveryStartDate() {
    return afab.getFactoryDeliveryStartDate();
  }

  @JsonIgnore
  public String getTotalDeliveredInProvisioningWorkingDay() {
    return afab.getTotalDeliveredInProvisioningWorkingDay();
  }

  @JsonIgnore
  public String getLatestCreationInvoiceDate() {
    return afab.getLatestCreationInvoiceDate();
  }
  
  @JsonIgnore
  public String getActualInvoiceDate() {
	  return afab.getActualInvoiceDate();
  }

  @JsonIgnore
  public List<OrderConfigEquipment> getOrderConfigEquipments() {
    return orderConfigurations.getOrderConfigEquipments();
  }

  @JsonIgnore
  public CharSequence getProductionNumber() {
    return afab.getProductionNumber();
  }

  @JsonIgnore
  public String getInvoiceNo() {
    InvoiceDto invoice = afab.getInvoice();
    return Objects.nonNull(invoice)
        ? invoice.getInvoiceNo()
        : null;
  }

  @JsonIgnore
  public String getPlantID() {
    return afab.getPlantID();
  }

  @JsonIgnore
  public String getTotalBodymountingWeight() {
    return afab.getTotalBodymountingWeight();
  }

  @JsonIgnore
  public String getAssignmentCountry() {
    return afab.getAssignmentCountry();
  }

  @JsonIgnore
  public String getOrderValueExTax() {
    return afab.getOrderValueExTax();
  }

  @JsonIgnore
  public List<TransportCostData> getTransportCostData() {
    return afab.getTranspCostData551();
  }

  @JsonIgnore
  public String getDeliveryPeriod() {
    return afab.getDeliveryPeriod();
  }

  @JsonIgnore
  public String getVehicleRegDocumentNo() {
    return afab.getVehicleRegDocumentNo();
  }

  @JsonIgnore
  public String getVehicleRegDocumentSentDate() {
    return afab.getVehicleRegDocumentSentDate();
  }

  @JsonIgnore
  public String getTakeoverDate() {
    return afab.getTakeoverDate();
  }

  @JsonIgnore
  public String getRequestedDeliveryDateFrom() {
    return afab.getRequestedDeliveryDateFrom();
  }

  @JsonIgnore
  public String getRequestedDeliveryDateTo() {
    return afab.getRequestedDeliveryDateTo();
  }

  @JsonIgnore
  public String getCustomerLocationName() {
    return afab.getCustomerLocationName();
  }

  @JsonIgnore
  public String getDeliveryLocationName() {
    return Optional.ofNullable(getCustomerLocationName())
                   .orElse(BLANK);
  }

  @JsonIgnore
  public String getCustomerNumber() {
    return afab.getCustomerNumber();
  }

  @JsonIgnore
  public String getVersionNumber() {
    return afab.getVersionNumber();
  }

  @JsonIgnore
  public String getReturnCode() {
    return afab.getReturnCode();
  }

  @JsonIgnore
  public boolean isDispositiveEqualsProductive() {
    return afab.isDispositiveEqualsProductive();
  }

  @JsonIgnore
  public String getConsumingMarket() {
    return afab.getConsumingMarket();
  }

  @JsonIgnore
  public String getWorkbox() {
    return afab.getWorkbox();
  }
  
  @JsonIgnore
  public String getPaintForVanbdi() {
		if (nonNull(orderConfigurations) && nonNull(orderConfigurations.getOrderConfigEquipments()) && !orderConfigurations.getOrderConfigEquipments().isEmpty()) {
			Optional<OrderConfigEquipment> paintCode = orderConfigurations.getOrderConfigEquipments().stream()
					.filter(code -> nonNull(code.getCode()) && nonNull(code.getCodeType())
							&& COLOUR_CODE_TYPE.equals(code.getCodeType()))
					.findFirst();
			if (paintCode.isPresent()) {
				return paintCode.get().getCode();
			}
		}
		return null;
	}
}
