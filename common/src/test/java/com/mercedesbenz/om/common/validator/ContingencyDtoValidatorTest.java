package com.mercedesbenz.om.common.validator;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.mercedesbenz.om.common.dto.ccsconfiguration.PriceInformationDto;
import com.mercedesbenz.om.common.dto.contingency.BasePriceDto;
import com.mercedesbenz.om.common.dto.contingency.ContextDto;
import com.mercedesbenz.om.common.dto.contingency.ContingencyDto;
import com.mercedesbenz.om.common.dto.contingency.CustomerInfoDto;
import com.mercedesbenz.om.common.dto.contingency.LocalPriceDto;
import com.mercedesbenz.om.common.dto.contingency.OptionsDto;
import java.time.LocalDate;
import java.util.Collections;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.Errors;

@ExtendWith(MockitoExtension.class)
class ContingencyDtoValidatorTest {

  private static final String DEAL_NUMBER = "123";
  private ContingencyDtoValidator validator;

  @BeforeEach
  void setUp() {
    validator = new ContingencyDtoValidator();
  }

  @Test
  void validate_missingDealNumber_shouldReturnError() {
    var contingencyDto = ContingencyDto.builder()
                                       .build();
    var errors = new BeanPropertyBindingResult(contingencyDto, "contingencyDto");

    validator.validate(contingencyDto, errors);

    assertEquals("Mandatory field 'deal_number' is missing.",
        errors.getFieldError("dealNumber")
              .getDefaultMessage());
  }

  @Test
  void validate_missingOptions_shouldReturnError() {
    var contingencyDto = ContingencyDto.builder()
                                       .dealNumber(DEAL_NUMBER)
                                       .build();
    var errors = new BeanPropertyBindingResult(contingencyDto, "contingencyDto");

    validator.validate(contingencyDto, errors);

    assertEquals("Mandatory field 'options' is missing.",
        errors.getFieldError("options")
              .getDefaultMessage());
  }

  @Test
  void validate_missingTotalVehicleCostWithoutDiscount_shouldReturnError() {
    var localPrice = LocalPriceDto.builder()
                                  .build();
    var contingencyDto = ContingencyDto.builder()
                                       .dealNumber(DEAL_NUMBER)
                                       .options(
                                           Collections.singletonList(OptionsDto.builder()
                                                                               .build()))
                                       .localPrice(localPrice)
                                       .build();
    Errors errors = new BeanPropertyBindingResult(contingencyDto, "contingencyDto");

    validator.validate(contingencyDto, errors);

    assertEquals("Mandatory field 'total_vehicle_cost_without_discount' is missing.",
        errors.getFieldError("localPrice.totalVehicleCostWithoutDiscount")
              .getDefaultMessage());
  }

  @Test
  void validate_invalidNetPrice_shouldReturnError() {
    var contingencyDto = ContingencyDto.builder()
                                       .dealNumber(DEAL_NUMBER)
                                       .options(
                                           Collections.singletonList(OptionsDto.builder()
                                                                               .build()))
                                       .localPrice(LocalPriceDto.builder()
                                                                .build())
                                       .basePrice(BasePriceDto.builder()
                                                              .build())
                                       .build();
    contingencyDto.getBasePrice()
                  .setNetPrice(-1.0D);
    var errors = new BeanPropertyBindingResult(contingencyDto, "contingencyDto");

    validator.validate(contingencyDto, errors);

    assertEquals("Invalid value for 'basePrice - netPrice'.",
        errors.getFieldError("basePrice.netPrice")
              .getDefaultMessage());
  }

  @Test
  void validate_validDates_shouldNotReturnError() {
    var contingencyDto = ContingencyDto.builder()
                                       .dealNumber(DEAL_NUMBER)
                                       .context(ContextDto.builder()
                                                          .configurationDate(LocalDate.now()
                                                                                      .plusDays(1)
                                                                                      .toString())
                                                          .pricingDate(LocalDate.now()
                                                                                .plusDays(1)
                                                                                .toString())
                                                          .build())
                                       .options(
                                           Collections.singletonList(OptionsDto.builder()
                                                                               .code("XX")
                                                                               .codeType("2")
                                                                               .priceInformation(
                                                                                   PriceInformationDto.builder()
                                                                                                      .price(
                                                                                                          0D)
                                                                                                      .netPrice(
                                                                                                          0D)
                                                                                                      .build())

                                                                               .discount(0D)
                                                                               .build()))
                                       .localPrice(LocalPriceDto.builder()
                                                                .totalVehicleCostWithoutDiscount(1D)
                                                                .totalOptionsCost(1D)
                                                                .totalDealerFittedOptionsCost(1D)
                                                                .totalGcApprovalNumbersCost(1D)
                                                                .totalVehicleCostWithDiscount(1D)
                                                                .totalVehicleCostWithDiscountWithFittedOptions(
                                                                    1D)
                                                                .discount(1D)
                                                                .currency("GBP")
                                                                .build())
                                       .customerInfo(CustomerInfoDto.builder()
                                                                    .fleetAccountNo("1234")
                                                                    .build())
                                       .basePrice(BasePriceDto.builder()
                                                              .price(1D)
                                                              .netPrice(1D)
                                                              .currency("GBP")
                                                              .build())
                                       .validFrom(LocalDate.now()
                                                           .plusDays(1)
                                                           .toString())
                                       .validTo(LocalDate.now()
                                                         .plusDays(2)
                                                         .toString())
                                       .build();
    var errors = new BeanPropertyBindingResult(contingencyDto, "contingencyDto");

    validator.validate(contingencyDto, errors);

    assertEquals(0, errors.getErrorCount());
  }

  @Test
  void validate_invalidDates_shouldReturnError() {
    var contingencyDto = ContingencyDto.builder()
                                       .dealNumber(DEAL_NUMBER)
                                       .options(
                                           Collections.singletonList(OptionsDto.builder()
                                                                               .build()))
                                       .localPrice(LocalPriceDto.builder()
                                                                .build())
                                       .validFrom(LocalDate.now()
                                                           .plusDays(2)
                                                           .toString())
                                       .validTo(LocalDate.now()
                                                         .plusDays(1)
                                                         .toString())
                                       .build();
    var errors = new BeanPropertyBindingResult(contingencyDto, "contingencyDto");

    validator.validate(contingencyDto, errors);

    assertEquals("Invalid value for 'validFrom'. It must be before 'validTo'.",
        errors.getFieldError("validFrom")
              .getDefaultMessage());
  }

  @Test
  void validate_pastValidToDate_shouldReturnError() {
    var contingencyDto = ContingencyDto.builder()
                                       .dealNumber(DEAL_NUMBER)
                                       .options(
                                           Collections.singletonList(OptionsDto.builder()
                                                                               .build()))
                                       .localPrice(LocalPriceDto.builder()
                                                                .build())
                                       .validFrom(LocalDate.now()
                                                           .minusDays(2)
                                                           .toString())
                                       .validTo(LocalDate.now()
                                                         .minusDays(1)
                                                         .toString())
                                       .build();
    var errors = new BeanPropertyBindingResult(contingencyDto, "contingencyDto");

    validator.validate(contingencyDto, errors);

    assertEquals("Invalid value for 'validTo'. It must be a future date.",
        errors.getFieldError("validTo")
              .getDefaultMessage());
  }
}
