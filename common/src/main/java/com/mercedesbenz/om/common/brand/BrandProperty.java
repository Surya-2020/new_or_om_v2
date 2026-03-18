package com.mercedesbenz.om.common.brand;

import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.enumerated.TransferPath;
import java.util.List;
import java.util.Optional;

import com.mercedesbenz.om.common.repository.BrandRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public record BrandProperty(BrandRepository brandRepository) {

  public TransferPath getTransferPathFor(Brand brand) {
    if (brand.getTransferPath() == null) {
      log.error("Brands configuration is improper: {}", brand.getName());
      throw new IllegalStateException("Brands configuration is improper.");
    }
    return brand.getTransferPath();
  }

  public void logProperties() {
    brandRepository.findAll().forEach(brand -> log.info("BRAND: {} | TRANSFER PATH: {}",
        brand.getName(), brand.getTransferPath()));
  }

  public boolean isVanBdiTransferBrand(Brand brand) {
    return TransferPath.VAN_BDI.equals(brand.getTransferPath());
  }
  
  public boolean isCesarTransferBrand(Brand brand) {
    return TransferPath.CESAR.equals(brand.getTransferPath());
  }

  public List<String> getRpaTransferredBrandsNames() {
    return brandRepository.findByTransferPath(TransferPath.RPA)
            .stream()
            .map(Brand::getName)
            .toList();
  }

  public Optional<TransferPath> getTransferPathFor(String brandName) {
    return brandRepository.findByName(brandName)
            .map(Brand::getTransferPath);
  }
}
