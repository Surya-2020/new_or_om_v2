package com.mercedesbenz.om.common.service.impl;

import static com.mercedesbenz.om.common.util.OmConstants.ACTIVE;
import static com.mercedesbenz.om.common.util.OmConstants.COMMA;
import static com.mercedesbenz.om.common.util.OmConstants.DELIVERY_LOCATION_TOS_KEY_INFO_MSG;
import static com.mercedesbenz.om.common.util.OmConstants.DELIVERY_PLAN_DELETE_MSG;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.mercedesbenz.om.common.dto.DeliveryLocationCreateRequest;
import com.mercedesbenz.om.common.dto.response.AssignResponse;
import com.mercedesbenz.om.common.entity.DeliveryLocation;
import com.mercedesbenz.om.common.exception.DuplicateValueException;
import com.mercedesbenz.om.common.exception.EntityNotFoundException;
import com.mercedesbenz.om.common.repository.DeliveryLocationRepository;
import com.mercedesbenz.om.common.service.BrandService;
import com.mercedesbenz.om.common.service.DeliveryLocationService;
import com.mercedesbenz.om.common.service.MasterDataService;
import com.mercedesbenz.om.common.util.BaumusterUtils;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public record DeliveryLocationServiceImpl(BrandService brandService,
                                          DeliveryLocationRepository repository,
                                          MasterDataService masterDataService) implements
    DeliveryLocationService {
	
	@Override
	public DeliveryLocation save(DeliveryLocation deliveryLocation) {
		return repository.save(deliveryLocation);
	}
	
	@Override
		public DeliveryLocation findByBrandId(long brandId) {		
			return repository.findFirstByBrandIdAndActiveTrue(brandId);
		}

  @Override
  public Page<DeliveryLocation> all(long brandId, int page, int pageSize) {
    return repository.findAllByActiveAndBrandId(ACTIVE,
        brandId,
        PageRequest.of(page, pageSize, Sort.by(Sort.Direction.ASC, "createdDate")));
  }

  @Override
  public DeliveryLocation findById(long id) {
    return repository.findById(id)
                     .orElseThrow(() -> new EntityNotFoundException(id));
  }

  @Override
  public AssignResponse deleteOrUndoByIds(List<Long> ids, boolean active, long brandId) {
    var models = repository.findAllById(ids);
    var baumuster = new ArrayList<String>();
    models.forEach(e -> {
      e.setActive(active);
      baumuster.add(e.getBaumuster());
    });
    repository.saveAll(models);
    return masterDataService.getExistingBaumusterCount(baumuster, brandId) > 0 ?
        new AssignResponse(DELIVERY_LOCATION_TOS_KEY_INFO_MSG)
        : new AssignResponse(DELIVERY_PLAN_DELETE_MSG);
  }

  @Override
  public DeliveryLocation create(DeliveryLocation source) {
    source.setBrand(brandService.findByName(source.getBrand()
                                                  .getName()));
    return repository.save(source);
  }

  @Override
  public DeliveryLocation update(long id, DeliveryLocation source) {
    source.setId(findById(id).getId());
    source.setBrand(brandService.findByName(source.getBrand()
                                                  .getName()));
    return repository.save(source);
  }

  @Override
  public long createOrUpdate(DeliveryLocationCreateRequest request) {
    return Optional.ofNullable(request.getId())
                   .flatMap(repository::findById)
                   .map(existing -> update(request, existing))
                   .orElseGet(() -> create(request))
                   .getId();
  }

  @Override
	public DeliveryLocation findByBaumusterAndBrandId(String portfolioBaumuster, long brandId) {
		var deliveryLocations = repository.findAllByBrandIdAndActiveTrueAndBaumusterStartingWithAndNameIsNotNull(brandId,BaumusterUtils.first4Digits(portfolioBaumuster));
		deliveryLocations.sort((a, b) -> Integer.compare(b.getBaumuster().length(), a.getBaumuster().length()));

		var matchedDeliveryLocation = deliveryLocations.stream()
				.filter(deliveryLocation -> portfolioBaumuster.startsWith(deliveryLocation.getBaumuster()))
				.findFirst()
				.orElseThrow(() -> new EntityNotFoundException(
						"Saving not possible. Please provide the delivery location for the respective baumuster ",
						portfolioBaumuster));
		return matchedDeliveryLocation;
	}

  @Override
  public List<DeliveryLocation> search(long brandId, String query, boolean active) {
    return repository.findAllByBrandIdAndQuery(brandId, query, active);
  }

  private DeliveryLocation create(DeliveryLocationCreateRequest request) {
    var existingCount = repository.countByBaumusterAndBrandIdAndActive(request.getBaumuster(), request.getBrandId(), ACTIVE);
    if (existingCount > 0) {
      log.error("Multiple value for a Baumuster is not allowed. Please provide unique values.");
      throw new DuplicateValueException("Multiple value for a Baumuster is not allowed. Please provide unique values.");
    }
    var brand = brandService.findById(request.getBrandId());
    DeliveryLocation deliveryLocation = repository.save(DeliveryLocation.builder()
                                           .tosKey(request.getTosKey())
                                           .name(request.getDeliveryLocation())
                                           .baumuster(request.getBaumuster())
                                           .active(ACTIVE)
                                           .brand(brand)
                                           .build());
    updatePortfoliosWithLatestDeliveryLocation(request,deliveryLocation); 
    return deliveryLocation;
  }

  private void updatePortfoliosWithLatestDeliveryLocation(DeliveryLocationCreateRequest request,DeliveryLocation deliveryLocation) {
		var deliveryLocations = repository.findAllByBrandIdAndActiveTrueAndBaumusterStartingWithAndNameIsNotNull(
				request.getBrandId(), BaumusterUtils.first4Digits(request.getBaumuster()));
		deliveryLocations.sort((a, b) -> Integer.compare(b.getBaumuster().length(), a.getBaumuster().length()));
		masterDataService.updatePortfoliosWithLatestDeliveryLocation(deliveryLocation, deliveryLocations);
	}

 private DeliveryLocation update(DeliveryLocationCreateRequest request,DeliveryLocation existing) {
	var existingCount = repository.countByIdNotEqualsAndTosKeyAndBaumusterAndBrandIdAndActive(request.getId(),
			request.getTosKey(), request.getBaumuster(), request.getBrandId(), ACTIVE);
	if (existingCount > 0) {
		log.error("TOS Key and Baumuster combination already exists. Count: {}", existingCount);
		throw new DuplicateValueException("Duplicate values found. Please provide unique values.");
	}
	
	existing= updatePortfolios(existing,request);
	return existing;
}

private DeliveryLocation updatePortfolios(DeliveryLocation existing, DeliveryLocationCreateRequest request) {
	String baumusterFromDb = existing.getBaumuster();
	if (!baumusterFromDb.equals(request.getBaumuster())) {
		existing = saveDeliveryLocation(existing, request);
		var changedBaumuster = BaumusterUtils.first4Digits(request.getBaumuster());
		var existingBaumuster = BaumusterUtils.first4Digits(baumusterFromDb);
		if (changedBaumuster.equals(existingBaumuster)) {
			var delv = repository.findAllByBrandIdAndActiveTrueAndBaumusterStartingWithAndNameIsNotNull(
					request.getBrandId(), changedBaumuster);
			delv.sort((a, b) -> Integer.compare(b.getBaumuster().length(), a.getBaumuster().length()));
			masterDataService.updatePortfolios(changedBaumuster, delv, request.getBrandId());
		} else {
			var delv = repository.findAllByBrandIdAndActiveTrueAndBaumusterStartingWith2Prefixes(request.getBrandId(),
					existingBaumuster, changedBaumuster);
			delv.sort((a, b) -> Integer.compare(b.getBaumuster().length(), a.getBaumuster().length()));
			masterDataService.updatePortfolios(existingBaumuster + COMMA + changedBaumuster, delv,
					request.getBrandId());
		}
	} else {
		existing = repository.save(existing.toBuilder().tosKey(request.getTosKey()).name(request.getDeliveryLocation())
				.baumuster(request.getBaumuster()).build());
	}
	return existing;
}

private DeliveryLocation saveDeliveryLocation(DeliveryLocation existing, DeliveryLocationCreateRequest request) {
	 return repository.save(existing.toBuilder().tosKey(request.getTosKey()).name(request.getDeliveryLocation())
				.baumuster(request.getBaumuster()).build());
}

@Override
  public Optional<DeliveryLocation> findLatestByTosKeyAndBrandAndBaumusterPrefix(String tosKey,
      String baumuster, long brandId) {
    return repository.findTopByTosKeyAndBrandIdAndBaumusterAndActiveOrderByCreatedDateDesc(tosKey,
        brandId, baumuster, ACTIVE);
  }
}

