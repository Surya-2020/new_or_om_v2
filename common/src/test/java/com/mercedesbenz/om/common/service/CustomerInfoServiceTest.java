package com.mercedesbenz.om.common.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.anyLong;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.CustomerInfo;
import com.mercedesbenz.om.common.exception.CustomerInfoNotFoundException;
import com.mercedesbenz.om.common.exception.DataValidationException;
import com.mercedesbenz.om.common.exception.DuplicateValueException;
import com.mercedesbenz.om.common.repository.CustomerInfoRepository;
import com.mercedesbenz.om.common.service.impl.CustomerInfoServiceImpl;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CustomerInfoServiceTest {

  private static final long BRAND_ID = 3;
  private static final long ID = 123;
  private static final String DEALER = "Dealer";
  private static final String VEHICLE_USAGE = "20";
  private static final String BILLING_ACCOUNT = "AC1231";
  private static final String FINAL_DESTINATION = "DEST";

  @Mock
  private CustomerInfoRepository repository;
  @InjectMocks
  private CustomerInfoServiceImpl service;
  @Mock
  private BrandService brandService;

  @Test
  void getCustomerInfoByBrandIdTestSuccess() {
    when(repository.findByBrandId(BRAND_ID)).thenReturn(mock());

    var actual = service.getCustomerInfoByBrandId(BRAND_ID);
    assertEquals(ID, actual.getId());
    assertEquals(DEALER, actual.getDealer());
    assertEquals(VEHICLE_USAGE, actual.getVehicleUsage());
    assertEquals(BILLING_ACCOUNT, actual.getBillingAccount());
    assertEquals(FINAL_DESTINATION, actual.getFinalDestination());
  }

  @Test
  void getCustomerInfoByBrandIdTestFailure() {
    when(repository.findByBrandId(BRAND_ID)).thenReturn(null);

    Exception exception = assertThrows(CustomerInfoNotFoundException.class, () -> {
      service.getCustomerInfoByBrandId(BRAND_ID);
    });
    assertEquals("Customer Info not found", exception.getMessage());
  }

  @Test
  void createCustomerInfoTestFailure1() {
    CustomerInfo mock = null;
    Exception exception = assertThrows(DataValidationException.class, () -> {
      service.createCustomerInfo(mock);
    });
    assertEquals("Stopping processing - missing mandatory field(s) `Brand Id`",
        exception.getMessage());
  }

  @Test
  void createCustomerInfoTestFailure2() {
    CustomerInfo mock = CustomerInfo.builder()
                                    .id(123L)
                                    .build();
    Exception exception = assertThrows(DataValidationException.class, () -> {
      service.createCustomerInfo(mock);
    });
    assertEquals("Stopping processing - missing mandatory field(s) `Brand Id`",
        exception.getMessage());
  }

  @Test
  void createCustomerInfoTestFailure3() {
    CustomerInfo mock = CustomerInfo.builder()
                                    .brand(Brand.builder()
                                                .customerNumber("99120")
                                                .build())
                                    .build();
    Exception exception = assertThrows(DataValidationException.class, () -> {
      service.createCustomerInfo(mock);
    });
    assertEquals("Stopping processing - missing mandatory field(s) `Brand Id`",
        exception.getMessage());
  }

  @Test
  void createCustomerInfoTestFailure4() {
    CustomerInfo request = mock();
    when(repository.findByBrandId(BRAND_ID)).thenReturn(mock());
    Exception exception = assertThrows(DuplicateValueException.class, () -> {
      service.createCustomerInfo(request);
    });
    assertEquals("Customer info already exists for brand id 3", exception.getMessage());
  }

  @Test
  void createCustomerInfoTestSuccess() {
    CustomerInfo request = mock();
    CustomerInfo customerInfoFromDb = mock();
    when(repository.findByBrandId(request.getBrand()
                                         .getId())).thenReturn(null);
    when(repository.save(request)).thenReturn(customerInfoFromDb);

    var actual = service.createCustomerInfo(request);
    assertEquals(request.getId(), actual.getId());
    assertEquals(request.getDealer(), actual.getDealer());
    assertEquals(request.getVehicleUsage(), actual.getVehicleUsage());
    assertEquals(request.getBillingAccount(), actual.getBillingAccount());
    assertEquals(request.getFinalDestination(), actual.getFinalDestination());
  }

  @Test
  void updateCustomerInfoTestFailure1() {
    Exception exception = assertThrows(DataValidationException.class, () -> {
      service.updateCustomerInfo(null);
    });
    assertEquals("Stopping processing - missing mandatory field(s) `Customer info Id`",
        exception.getMessage());
  }

  @Test
  void updateCustomerInfoTestFailure2() {
    CustomerInfo customerInfo = CustomerInfo.builder()
                                            .dealer(DEALER)
                                            .build();
    Exception exception = assertThrows(DataValidationException.class, () -> {
      service.updateCustomerInfo(customerInfo);
    });
    assertEquals("Stopping processing - missing mandatory field(s) `Customer info Id`",
        exception.getMessage());
  }

  @Test
  void updateCustomerInfoTestFailure3() {
    CustomerInfo request = mock();
    when(repository.findById(request.getId())).thenReturn(Optional.empty());
    Exception exception = assertThrows(CustomerInfoNotFoundException.class, () -> {
      service.updateCustomerInfo(request);
    });
    assertEquals("Customer Info not found for ID " + request.getId(), exception.getMessage());
  }

  @Test
  void updateCustomerInfoTestSuccess() {
    CustomerInfo customerInfoFromDb = mock();
    when(repository.findById(anyLong())).thenReturn(Optional.of(customerInfoFromDb));
    customerInfoFromDb.setVehicleUsage("20");
    when(repository.save(customerInfoFromDb)).thenReturn(customerInfoFromDb);

    var actual = service.updateCustomerInfo(mock());
    assertEquals(customerInfoFromDb.getId(), actual.getId());
    assertEquals(customerInfoFromDb.getDealer(), actual.getDealer());
    assertEquals(customerInfoFromDb.getVehicleUsage(), actual.getVehicleUsage());
    assertEquals(customerInfoFromDb.getBillingAccount(), actual.getBillingAccount());
    assertEquals(customerInfoFromDb.getFinalDestination(), actual.getFinalDestination());
  }

  private CustomerInfo mock() {
    return CustomerInfo.builder()
                       .id(ID)
                       .dealer(DEALER)
                       .vehicleUsage(VEHICLE_USAGE)
                       .billingAccount(BILLING_ACCOUNT)
                       .finalDestination(FINAL_DESTINATION)
                       .brand(Brand.builder()
                                   .id(BRAND_ID)
                                   .build())
                       .build();
  }
}
