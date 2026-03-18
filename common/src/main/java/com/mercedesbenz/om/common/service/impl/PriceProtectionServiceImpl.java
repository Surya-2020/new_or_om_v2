package com.mercedesbenz.om.common.service.impl;

import static com.mercedesbenz.om.common.entity.enumerated.PricingDate.ORDER_DATE;
import static com.mercedesbenz.om.common.entity.enumerated.PricingDate.REQUESTED_DELIVERY_DATE;
import static com.mercedesbenz.om.common.entity.enumerated.PricingDate.*;
import static com.mercedesbenz.om.common.util.OmConstants.ACTIVE;
import static com.mercedesbenz.om.common.util.OmConstants.DISABLED;

import com.mercedesbenz.om.common.dto.PriceProtectionDetailsDto;
import com.mercedesbenz.om.common.dto.SessionPriceProtectionDto;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.PriceProtection;
import com.mercedesbenz.om.common.exception.EntityNotFoundException;
import com.mercedesbenz.om.common.exception.PriceProtectionDuplicateValidationException;
import com.mercedesbenz.om.common.exception.PriceProtectionOverlappingValidationException;
import com.mercedesbenz.om.common.mapper.PriceProtectionMapper;
import com.mercedesbenz.om.common.repository.PriceProtectionRepository;
import com.mercedesbenz.om.common.service.BrandService;
import com.mercedesbenz.om.common.service.PriceProtectionService;
import com.mercedesbenz.om.common.util.DateUtils;
import java.time.LocalDate;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public record PriceProtectionServiceImpl(BrandService brandService,
                                         PriceProtectionRepository repository) implements PriceProtectionService {


    @Override
    public PriceProtectionDetailsDto all(long brandId, String query) {
        var pricingDate = brandService.findById(brandId).getPricingDate();
        var priceProtectionList = repository.findAllByActiveEqualsAndBrandIdAndQuery(
                ACTIVE, brandId, query
        ).stream().map(
                PriceProtectionMapper.INSTANCE::toDto
        ).toList();
        return PriceProtectionDetailsDto.builder()
                .pricingDate(pricingDate.getDate())
                .priceProtectionList(priceProtectionList)
                .build();
    }

    @Override
    public void updatePricingDateDefaultSettings(long brandId, String pricingDate) {
        var date = pricingDate.equals(ORDER_DATE.getDate()) ?
                ORDER_DATE : REQUESTED_DELIVERY_DATE;
        var brand = brandService.findById(brandId);
        brand.setPricingDate(date);
        brandService.updatePricingDate(brand);
    }

    @Override
    public PriceProtection findById(long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(id));
    }

    @Override
    public void deleteByIds(List<Long> ids) {
        List<PriceProtection> priceProtectionList = repository.findAllById(ids);
        priceProtectionList.forEach(item -> item.setActive(DISABLED));
        repository.saveAll(priceProtectionList);
    }

    @Override
    public PriceProtection create(PriceProtection priceProtection) {
        priceProtection.setBrand(brandService.findById(priceProtection.getBrand().getId()));
        return repository.save(priceProtection);
    }

    @Override
    public PriceProtection update(long id, PriceProtection priceProtection) {
        priceProtection.setId(findById(id).getId());
        priceProtection.setBrand(brandService.findById(priceProtection.getBrand().getId()));
        return repository.save(priceProtection);
    }

    @Override
    public List<PriceProtection> createOrUpdate(List<PriceProtection> priceProtectionList) {
        priceProtectionList.forEach(priceProtection -> {
            var brandId = priceProtection.getBrand().getId();
            validateUniqueness(priceProtection, repository.findAllByActiveEqualsAndBrandId(ACTIVE, brandId));
            priceProtection.setBrand(brandService.findById(brandId));
        });
        return repository.saveAll(priceProtectionList).stream().toList();
    }

    private void validateUniqueness(PriceProtection priceProtection, List<PriceProtection> existing) {
        var isDuplicateFound = existing.stream().anyMatch(
                existingPriceProtection -> existingPriceProtection.
                        getPriceProtectionStart()
                        .isEqual(priceProtection.getPriceProtectionStart())
                        && existingPriceProtection.getPriceProtectionPeriod()
                        .equals(priceProtection.getPriceProtectionPeriod())
                        && !existingPriceProtection.getId()
                        .equals(priceProtection.getId())
        );
        var isOverlapping = existing.stream().anyMatch(
                existingPriceProtection -> isDateCovered(priceProtection, existingPriceProtection)
                        && !existingPriceProtection.getId()
                        .equals(priceProtection.getId())
        );

        if(isDuplicateFound) {
            throw new PriceProtectionDuplicateValidationException();
        } else if(isOverlapping) {
            throw new PriceProtectionOverlappingValidationException();
        }
    }

    private boolean isDateCovered(PriceProtection priceProtection, PriceProtection existing) {
        return DateUtils.isBetween(
                priceProtection.getPriceProtectionStart(),
                existing.getPriceProtectionStart(),
                existing.getPriceProtectionStart().plusDays(existing.getPriceProtectionPeriod())
        ) || DateUtils.isBetween(
                priceProtection.getPriceProtectionEnd(),
                existing.getPriceProtectionStart(),
                existing.getPriceProtectionStart().plusDays(existing.getPriceProtectionPeriod())
        );
    }

    @Override
    public PriceProtection findByBrandId(Long brandId) {
        return repository.findAllByActiveEqualsAndBrandId(ACTIVE, brandId).stream()
                .findFirst()
                .orElseThrow(EntityNotFoundException::new);
    }

    @Override
    public LocalDate getPricingDate(Brand brand,
                                    LocalDate requestedDeliveryDate,
                                    LocalDate orderDate) {
        var optionalPriceProtection = repository.findLatestByActiveEqualsAndBrandName(ACTIVE, brand.getName());
        var defaultPricingDate = brand.getPricingDate().equals(ORDER_DATE) ?
                orderDate : requestedDeliveryDate;
        if (optionalPriceProtection.isEmpty()) {
            return  defaultPricingDate; // default value
        } else {
            var priceProtection = optionalPriceProtection.get();
            if(priceProtection.getReferenceDate() == null
                    || priceProtection.getPriceProtectionStart() == null
                    || priceProtection.getPriceProtectionEnd() == null) {
                log.info("Price Protection is missing mandatory fields");
                throw new IllegalArgumentException("Price Protection is missing mandatory fields");
            }
            var referenceDate = priceProtection.getReferenceDate()
                    .equals("Order Date") ? orderDate : requestedDeliveryDate;
            return fallsIntoPeriod(referenceDate, priceProtection) ?
                    priceProtection.getPriceProtectionStart()
                            .minusDays(1L) :
                    defaultPricingDate;
        }
    }

    @Override
    public SessionPriceProtectionDto getPriceProtectionDetails(Brand brand,
                                                               LocalDate requestedDeliveryDate,
                                                               LocalDate orderDate) {
        var optionalPriceProtection = repository.findLatestByActiveEqualsAndBrandName(ACTIVE, brand.getName());
        SessionPriceProtectionDto sessionPriceProtectionDto = new SessionPriceProtectionDto();
        var defaultPricingDate = brand.getPricingDate().equals(ORDER_DATE) ?
                orderDate : requestedDeliveryDate;
        if (optionalPriceProtection.isEmpty()) {
            sessionPriceProtectionDto.setPricingDate(
                    String.valueOf(defaultPricingDate)
            ); // default value
        } else {
            var priceProtection = optionalPriceProtection.get();
            sessionPriceProtectionDto.setPriceProtectionStart(priceProtection.getPriceProtectionStart().toString());
            sessionPriceProtectionDto.setPriceProtectionEnd(priceProtection.getPriceProtectionEnd().toString());
            var referenceDate = priceProtection.getReferenceDate()
                    .equals("Order Date") ? orderDate : requestedDeliveryDate;
            sessionPriceProtectionDto.setPricingDate(
                    String.valueOf(fallsIntoPeriod(referenceDate, priceProtection) ?
                            priceProtection.getPriceProtectionStart()
                                    .minusDays(1L) :
                            defaultPricingDate
                    )
            );
        }
        return sessionPriceProtectionDto;
    }

    private boolean fallsIntoPeriod(LocalDate referenceDate, PriceProtection priceProtection) {
        var dateFrom = priceProtection.getPriceProtectionStart();
        var dateTo = priceProtection.getPriceProtectionEnd();
        return DateUtils.isBetween(referenceDate, dateFrom, dateTo);
    }

}

