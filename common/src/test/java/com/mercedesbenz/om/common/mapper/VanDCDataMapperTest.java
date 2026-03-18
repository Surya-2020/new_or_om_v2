package com.mercedesbenz.om.common.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.mercedesbenz.om.common.dto.vandc.Afab;
import com.mercedesbenz.om.common.dto.vandc.InvoiceDto;
import com.mercedesbenz.om.common.dto.vandc.OrderConfigurations;
import com.mercedesbenz.om.common.dto.vandc.OrderDto;
import com.mercedesbenz.om.common.dto.vandc.VanDCDataDto;
import com.mercedesbenz.om.common.entity.VanDCData;
import org.assertj.core.api.Assertions;
import org.jeasy.random.EasyRandom;
import org.junit.jupiter.api.Test;

class VanDCDataMapperTest {

  @Test
  void should_mapToModel() {
    // given
    EasyRandom generator = new EasyRandom();
    VanDCDataDto vanDCDataDto = generator.nextObject(VanDCDataDto.class);
    // when
    VanDCData result = VanDCDataMapper.INSTANCE.toModel(vanDCDataDto);
    // then
    asser(vanDCDataDto, result);
  }

  @Test
  void should_mapToDto() {
    // given
    EasyRandom generator = new EasyRandom();
    VanDCData vanDCDataDto = generator.nextObject(VanDCData.class);
    // when
    VanDCDataDto result = VanDCDataMapper.INSTANCE.toDto(vanDCDataDto);
    // then
    asser(result, vanDCDataDto);
  }

  public void asser(VanDCDataDto first, VanDCData second) {

    OrderConfigurations orderConfigurations = first.getOrderConfigurations();
    Afab afab = first.getAfab();
    afab.setActualInvoiceDate("test-date");
    assertEquals(second.getBaumuster(), orderConfigurations.getBaumuster());
    Assertions.assertThat(orderConfigurations.getOrderConfigEquipments())
              .containsAll(second.getOrderConfigEquipments());
    assertEquals(second.getConfirmedProductionDate(), first.getConfirmedProductionDate());
    assertEquals(second.getGoodWillFlag(), afab.getGoodwillFlag());
    assertEquals(second.getTotalQuantity(), afab.getTotalQuantity());
    assertEquals(second.getForecastModelTypeQuantity(), afab.getForecastModelTypeQuantity());
    assertEquals(second.getPlantID(), afab.getPlantID());
    assertEquals(second.getOrderStatus(), afab.getOrderStatus());
    OrderDto firstOrder = afab.getOrder();
    OrderDto secondOrder = second.getOrderdto();
    assertEquals(secondOrder.getCustomerCountryCode(), firstOrder.getCustomerCountryCode());
    assertEquals(secondOrder.getCustomerName1(), firstOrder.getCustomerName1());
    assertEquals(secondOrder.getCustomerLocation(), firstOrder.getCustomerLocation());
    assertEquals(secondOrder.getCustomerPostalCode(), firstOrder.getCustomerPostalCode());
    assertEquals(secondOrder.getCustomerStreet(), firstOrder.getCustomerStreet());
    InvoiceDto secondInvoice = second.getInvoice();
    InvoiceDto firstInvoice = afab.getInvoice();
    assertEquals(secondInvoice.getCustomerSalutation(), firstInvoice.getCustomerSalutation());
    assertEquals(secondInvoice.getCustomerCountryCode(), firstInvoice.getCustomerCountryCode());
    assertEquals(secondInvoice.getCustomerLocation(), firstInvoice.getCustomerLocation());
    assertEquals(secondInvoice.getCustomerPostalCode(), firstInvoice.getCustomerPostalCode());
    assertEquals(secondInvoice.getCustomerStreet(), firstInvoice.getCustomerStreet());
    assertEquals(secondInvoice.getInvoiceNo(), secondInvoice.getInvoiceNo());
    assertEquals(secondInvoice.getInvoiceStatus(), firstInvoice.getInvoiceStatus());
    assertEquals(second.getModificationPeriod(), afab.getModificationPeriod());
    assertEquals(second.getModelkeysVehicleType(), afab.getModelKeys()
                                                       .getVehicleType());
    assertEquals(second.getDebtorsBankAccount(), afab.getDebtorsBankAccount());
    assertEquals(second.getDeliveryDateFlag(), afab.getDeliveryDateFlag());
    assertEquals(second.getVolumeDiscountNumber(), afab.getVolumeDiscountNumber());
    assertEquals(second.getSalesArea(), afab.getSalesArea());
    assertEquals(second.getDeliveryMethod(), afab.getDeliveryMethod());
    assertEquals(second.getPreOwnerType(), afab.getPreOwnerType());
    assertEquals(second.getCurrencyId(), afab.getCurrencyId());
    assertEquals(second.getActionCosts1(), afab.getActionCosts1());
    assertEquals(second.getActionItem1(), afab.getActionItem1());
    assertEquals(second.getFundingType(), afab.getFundingType());
    assertEquals(second.getCustomerType(), afab.getCustomerType());
    assertEquals(second.getLkzDeliveryId(), afab.getLkz()
                                                .getDeliveryId());
    assertEquals(second.getTransportationId(), afab.getTransportationId());
    assertEquals(second.getTosKey(), afab.getTosKey());
    assertEquals(second.getOrderConfirmationLock(), afab.getOrderConfirmationLock());
    assertEquals(second.getSellerAssignmentContractCompany(),
        afab.getSellerAssignmentContractCompany());
    assertEquals(second.getBusinessdataVehicleType(), afab.getBusinessData()
                                                          .getVehicleType());
    assertEquals(second.getProductionDemandDate(), afab.getProductionDemandDate());
    assertEquals(second.getDeliveryPeriod(), afab.getDeliveryPeriod());
    assertEquals(second.getOverallDeliveryDate(), afab.getOverallDeliveryDate());
    assertEquals(second.getPaymentTerms(), afab.getPaymentTerms());
    assertEquals(second.getVehicleGroup(), afab.getVehicleGroup());
    assertEquals(second.getListPriceGross(), afab.getListPriceGross());
    assertEquals(second.getVat(), afab.getVat());
    assertEquals(second.getTotalDeliveredInProvisioningWorkingDay(),
        afab.getTotalDeliveredInProvisioningWorkingDay());
    assertEquals(second.getTotalDeliveryDateCalculated(), afab.getTotalDeliveryDateCalculated());
    assertEquals(second.getShippingTime(), afab.getShippingTime());
    assertEquals(second.getOrderIntakeDateProductive(), afab.getOrderIntakeDateProductive());
    assertEquals(second.getFlagForPRIO(), afab.getFlagForPRIO());
    assertEquals(second.getTotalBodymountingWeightType(), afab.getTotalBodymountingWeightType());
    assertEquals(second.getNotAmendable(), afab.getNotAmendable());
    assertEquals(second.getCommissionNumber(), afab.getCommissionNumber());
    assertEquals(second.getActionArray(), afab.getActionArray());
    assertEquals(second.getObjectIdent(), afab.getObjectIdent());
    assertEquals(second.getNationalSalesType(), afab.getNationalSalesType());
    assertEquals(second.getTranspsecData193(), afab.getTranspSecData193());
    assertEquals(second.getNationalSalesTypeFlag(), afab.getNationalSalesTypeFlag());
    assertEquals(second.getOrderingMarket(), afab.getOrderingMarket());
    assertEquals(second.getOrderValueExTax(), afab.getOrderValueExTax());
    assertEquals(second.getRequestedDeliveryDateFrom(), afab.getRequestedDeliveryDateFrom());
    assertEquals(second.getRequestedDeliveryDateTo(), afab.getRequestedDeliveryDateTo());
    assertEquals(second.getOfferClassification(), afab.getOfferClassification());
    assertEquals(second.getAssignmentCountry(), afab.getAssignmentCountry());
    assertEquals(second.getChangeDispositiveProdDate(), afab.getChangeDispositiveProdDate());
    assertEquals("test-date", afab.getActualInvoiceDate());
    assertEquals(second.getAssemblyStatusDate(), afab.getAssemblyStatusDate());
    assertEquals(second.getProductionCompleteDate(), afab.getProductionCompleteDate());
    assertEquals(second.getFactoryDeliveryStartDate(), afab.getFactoryDeliveryStartDate());
    assertEquals(second.getTotalBodymountingWeight(), afab.getTotalBodymountingWeight());
    assertEquals(second.getProductionNumber(), afab.getProductionNumber());
    assertEquals(second.getTakeoverDate(), afab.getTakeoverDate());
    assertEquals(second.getVehicleRegDocumentNo(), afab.getVehicleRegDocumentNo());
    assertEquals(second.getVehicleRegDocumentSentDate(), afab.getVehicleRegDocumentSentDate());
    assertEquals(second.getDcbLeasingState(), afab.getDcbLeasingState());
    assertEquals(second.getVin(), afab.getVin());
    Assertions.assertThat(afab.getTranspCostData551())
              .containsAll(second.getTransportCostData());
  }
}
