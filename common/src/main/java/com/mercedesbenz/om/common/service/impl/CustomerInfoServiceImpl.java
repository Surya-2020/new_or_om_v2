package com.mercedesbenz.om.common.service.impl;

import com.mercedesbenz.om.common.entity.CustomerInfo;
import com.mercedesbenz.om.common.exception.CustomerInfoNotFoundException;
import com.mercedesbenz.om.common.exception.DataValidationException;
import com.mercedesbenz.om.common.exception.DuplicateValueException;
import com.mercedesbenz.om.common.repository.CustomerInfoRepository;
import com.mercedesbenz.om.common.service.BrandService;
import com.mercedesbenz.om.common.service.CustomerInfoService;
import com.mercedesbenz.om.common.service.DeliveryLocationService;

import java.util.Objects;
import static java.util.Objects.nonNull;
import java.util.Optional;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CustomerInfoServiceImpl implements CustomerInfoService {

	@Autowired
	CustomerInfoRepository customerInfoRepository;

	@Autowired
	BrandService brandService;
	
	@Autowired
	DeliveryLocationService deliveryLocationService;
	

	@Override
	public CustomerInfo getCustomerInfoByBrandId(long id) {
    CustomerInfo customerInfo = customerInfoRepository.findByBrandId(id);
    if (customerInfo != null) {
      return customerInfo;
    }
    throw new CustomerInfoNotFoundException();
	}

	@Override
  public CustomerInfo createCustomerInfo(CustomerInfo customerInfo) {
    if (Objects.nonNull(customerInfo) && Objects.nonNull(customerInfo.getBrand())
        && Objects.nonNull(customerInfo.getBrand()
                                       .getId())) {
    	
      CustomerInfo customerInfoFromDb = customerInfoRepository.findByBrandId(customerInfo.getBrand()
                                                                                         .getId());
      if (customerInfoFromDb != null) {
        throw new DuplicateValueException(
            "Customer info already exists for brand id " + customerInfo.getBrand()
                                                                       .getId());
      }
      return customerInfoRepository.save(customerInfo);
    } else {
      throw new DataValidationException("Brand Id");
    }
  }

  @Override
  public CustomerInfo updateCustomerInfo(CustomerInfo customerInfo) {
    if (Objects.nonNull(customerInfo) && Objects.nonNull(customerInfo.getId())) {
      Optional<CustomerInfo> customerInfoFromDb = customerInfoRepository.findById(
          customerInfo.getId());
      if (customerInfoFromDb.isEmpty()) {
        throw new CustomerInfoNotFoundException(customerInfo.getId());
      }
        CustomerInfo customerInfoDb = customerInfoFromDb.get();
        BeanUtils.copyProperties(customerInfo, customerInfoDb);
        if(nonNull(customerInfo.getStockFlc())) {
        	var deliveryLocation=deliveryLocationService.findByBrandId(customerInfo.getBrand().getId());
			if (nonNull(deliveryLocation)) {
				deliveryLocation.setName(customerInfo.getStockFlc());
				deliveryLocationService.save(deliveryLocation);
			}
        }
      return customerInfoRepository.save(customerInfoDb);
    } else {
      throw new DataValidationException("Customer info Id");
    }
	}

    @Override
    public Boolean toggleStockFlag(long brandId) {
        CustomerInfo customerInfo = customerInfoRepository.findByBrandId(brandId);
        if (customerInfo != null) {
            Boolean toggleStockFlag = !customerInfo.getStockFlag();
            customerInfo.setStockFlag(toggleStockFlag);
            return customerInfoRepository.save(customerInfo).getStockFlag();
        }
        throw new CustomerInfoNotFoundException();
    }
}
