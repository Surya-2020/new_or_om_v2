package com.mercedesbenz.om.common.service.impl;

import static com.mercedesbenz.om.common.util.OmConstants.ACTIVE;
import static org.apache.commons.lang3.StringUtils.isEmpty;
import static org.apache.commons.lang3.StringUtils.isNotBlank;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.fge.jsonpatch.JsonPatch;
import com.mercedesbenz.om.common.brand.BrandProperty;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.entity.enumerated.TransferPath;
import com.mercedesbenz.om.common.exception.CommissionNumberSequenceException;
import com.mercedesbenz.om.common.exception.EntityNotFoundException;
import com.mercedesbenz.om.common.exception.RegularBadRequestException;
import com.mercedesbenz.om.common.repository.BrandRepository;
import com.mercedesbenz.om.common.service.BrandService;
import jakarta.annotation.PostConstruct;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public record BrandServiceImpl(BrandRepository brandRepository,
                               ObjectMapper mapper,
                               BrandProperty brandProperty) implements BrandService {

  private static final String NOT_FOUND_LOG_MESSAGE = "not found";

  @Override
  public List<Brand> all(boolean active) {
    return brandRepository.findAllByActive(active);
  }

  @Override
  public Brand findByName(String name) {
    return brandRepository.findByName(name)
                          .orElseThrow(EntityNotFoundException::new);
  }

  @Override
  public Brand findById(long id) {
    return brandRepository.findById(id)
                          .orElseThrow(() -> new EntityNotFoundException(id));
  }

  @Override
  public void deleteOrUndoByIds(List<Long> ids, boolean active) {
    var brands = brandRepository.findAllById(ids);
    brands.forEach(e -> e.setActive(active));
    brandRepository.saveAll(brands);
  }

  @Override
  public Brand create(Brand source) {
    return brandRepository.save(source);
  }

  @Override
  public Brand update(long id, Brand source) {
    source.setId(findById(id).getId());
    return brandRepository.save(source);
  }

  @Override
  public Brand updatePricingDate(Brand brand) {
    return brandRepository.save(brand);
  }

  @Override
  public List<Brand> createOrUpdate(List<Brand> source) {
    return brandRepository.saveAll(source);
  }

  @Override
  public Brand findByCustomerNumber(String customerNumber) {
    return brandRepository.findByCustomerNumber(customerNumber)
                          .orElseThrow(() -> new EntityNotFoundException("Brand"));
  }

  @SneakyThrows
  @Override
  public Brand patch(long id, String jsonNode) {
    JsonPatch patch = null;
    try{
      patch = JsonPatch.fromJson(new ObjectMapper().readTree(jsonNode));
    }catch(Exception e){
      log.error("Error while applying patch to session with id: {}, error: {}", id, e.getMessage());
      throw new RegularBadRequestException("Error parsing request");
    }
    var brand = findById(id);
    var patched = patch.apply(mapper.convertValue(brand, JsonNode.class));
    return brandRepository.save(mapper.treeToValue(patched, Brand.class));
  }

  @Override
  public List<Brand> findAllByOrgCodes(Set<String> orgCode) {
    return brandRepository.findAllByOrganizationCodeIn(orgCode);
  }

  @Override
  public String generateCommissionNumber(String baumuster, Brand brand, int year) {
    log.info(
        "Generating commission number from database sequence for brand={}, baumaster={}, year={}",
        brand.getName(), baumuster, year);
    if (isEmpty(baumuster) || baumuster.length() < 3) {
      throw new IllegalArgumentException(
          "Cannot extract baumuster prefix because its length is less than 3 chars");
    }
    var baumusterPrefix = baumuster.substring(0, 3);
    var firstDigit = switch (baumusterPrefix) {
      case "447" -> '5';
      case "907", "910" -> '7';
      case "420" -> '8';
      default -> throw new IllegalArgumentException("Unknown baumuster prefix: " + baumusterPrefix);
    };
    var nextSequence = getNextSequence(brand);

    return String.valueOf(firstDigit) +
        year % 10 +
        brand.getAfabAreaCode() +
        String.format("%05d", nextSequence);
  }

  private int getNextSequence(Brand brand) {
    var nextSequence = Optional.ofNullable(brand.getCommissionNumberSequence())
                               .filter(StringUtils::isNotBlank)
                               .map(sequenceName -> {
                                 try {
                                   return brandRepository.getNextSequenceValue(sequenceName);
                                 } catch (RuntimeException e) {
                                   throw new CommissionNumberSequenceException(
                                       "No sequence found for commission number sequence name: "
                                           + sequenceName);
                                 }
                               })
                               .orElseThrow(() -> new CommissionNumberSequenceException(
                                   "Brand " + brand.getName()
                                       + " has an absent or invalid commission_number_sequence"));

    if (nextSequence.compareTo(99_999) > 0) {
      log.warn("The commission number sequence exceeded its limit");
      throw new CommissionNumberSequenceException(
          String.format("The commission number sequence for brand %s exceeded its limit this year",
              brand.getName()));
    }
    return nextSequence;
  }

  @Override
  public void resetAllSequences() {
    log.info("Sequence reset started");
    brandRepository.findAllByActive(ACTIVE)
                   .stream()
                   .filter(brand -> isNotBlank(brand.getCommissionNumberRange()) && isNotBlank(
                       brand.getCommissionNumberSequence()))
                   .forEach(
                       brand -> brandRepository.resetSequence(brand.getCommissionNumberSequence(),
                           Integer.parseInt(brand.getCommissionNumberRange())));
    log.info("Sequence reset finished");
  }

  @Override
  public TransferPath getTransferPathFor(Order order) {
    return brandProperty.getTransferPathFor(order.getBrand());
  }

  @Override
  public boolean isVanBdiTransferBrand(Order order) {
    Brand brand = order.getBrand();
    return brandProperty.isVanBdiTransferBrand(brand);
  }
  
  @Override
  public boolean isCesarTransferBrand(Order order) {
    Brand brand = order.getBrand();
	return brandProperty.isCesarTransferBrand(brand);
  }

  @Override
  public List<String> getRpaTransferredBrandsNames() {
    return brandProperty.getRpaTransferredBrandsNames();
  }

  @Override
  public boolean isCustomerNumberInRpaTransferPath(String customerNumber) {
    Optional<TransferPath> maybeTransferPath = getTransferPathForCustomerNumber(customerNumber);
    logTransferPathInfoFor(customerNumber, maybeTransferPath);
    return isRpaTransferPath(maybeTransferPath);
  }

  @Override
  public boolean isCustomerNumberInVanBdiTransferPath(String customerNumber) {
    Optional<TransferPath> maybeTransferPath = getTransferPathForCustomerNumber(customerNumber);
    logTransferPathInfoFor(customerNumber, maybeTransferPath);
    return isVanBdiTransferPath(maybeTransferPath);
  }

  private Optional<TransferPath> getTransferPathForCustomerNumber(String customerNumber) {
    Optional<Brand> maybeCustomerNumber = brandRepository.findByCustomerNumber(customerNumber);
    maybeCustomerNumber.ifPresent(
        brand -> log.info("Brand={} found for customer number={}", brand, customerNumber));
    return maybeCustomerNumber
        .map(Brand::getName)
        .flatMap(brandProperty::getTransferPathFor);
  }

  private static void logTransferPathInfoFor(String customerNumber,
      Optional<TransferPath> maybeTransferPath) {
    log.info("For customerNumber={} transfer path is {}", customerNumber, maybeTransferPath
        .map(Enum::name)
        .orElse(NOT_FOUND_LOG_MESSAGE));
  }

  private static boolean isRpaTransferPath(Optional<TransferPath> maybeTransferPath) {
    return maybeTransferPath
        .filter(TransferPath.RPA::equals)
        .isPresent()
        || maybeTransferPath.isEmpty();
  }

  private static boolean isVanBdiTransferPath(Optional<TransferPath> maybeTransferPath) {
    return maybeTransferPath
        .filter(TransferPath.VAN_BDI::equals)
        .isPresent();
  }

  @PostConstruct
  public void init() {
    log.info("Brands SETUP");
    brandProperty.logProperties();
  }


}

