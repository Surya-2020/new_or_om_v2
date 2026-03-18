package com.mercedesbenz.om.external.config;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.mercedesbenz.om.common.dto.BrandDto;
import com.mercedesbenz.om.common.dto.FrameContractDto;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfiguration;
import com.mercedesbenz.om.common.dto.ccsconfiguration.SelectableOptionCodeDto;
import com.mercedesbenz.om.common.dto.request.ExportIdSetRequest;
import com.mercedesbenz.om.common.dto.response.ApiV1OrderResponse;
import com.mercedesbenz.om.common.dto.session.SessionAlternative;
import com.mercedesbenz.om.common.dto.session.SessionAlternatives;
import com.mercedesbenz.om.common.dto.session.SessionView;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.Country;
import com.mercedesbenz.om.common.entity.FrameContract;
import com.mercedesbenz.om.common.entity.MasterData;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.entity.Organization;
import com.mercedesbenz.om.common.entity.enumerated.OrganizationLevel;
import com.mercedesbenz.om.common.util.OmConstants;

public class MockData {

  private static final long ORDER_ID = 1L;
  private static final double BASE_PRICE = 2000d;
  private static final String ORDER_MARKET = "080";
  private static final String CONSUMING_MARKET = "569";
  private static final String CONFIG_ID = "test1";
  private static final String MODEL_NAME = "test-model";
  private static final LocalDate VALID_FROM = LocalDate.of(2020, 1, 13);
  private static final String FRAME_CONTRACT_NAME = "test-frame";
  private static final LocalDate VALID_TO = LocalDate.now();
  private static final long ID = 1L;
  private static final String BRAND_NAME = "Hymer";
  public static final String NST_PREFIX = "E";
  public static final String CUSTOMER_NUMBER = "111_EU-om";
  private static final long BRAND_ID = 1111_1111L;
  private static final String NAME = "Eura Mobil";
  private static final String COUNTRY_NAME = "DE";
  private static final String COUNTRY_CODE = "DE";
  private static final long COUNTRY_ID = 1L;
  private static final Double DISCOUNT_BASE_VEHICLE = 100.0d;
  private static final Double DISCOUNT_EQUIPMENT = 101.0d;
  private static final Boolean AVAILABLE_TO_ORDER = Boolean.TRUE;
  private static final String BAUMUSTER = "42061313";
  private static final String CONFIG_DATE = "2024-01-23";
  private static final String CURRENCY = "EUR";
  private static final String CODE_1 = "test-code1";
  private static final String CODE_2 = "test-code2";
  private static final String CODE_NAME_1 = "test-codeName1";
  private static final String CODE_TYPE_1 = "test-codeType1";
  private static final String CODE_NAME_2 = "test-codeName2";
  private static final String CODE_TYPE_2 = "test-codeType2";
  private static final List<Long> ids = List.of(1L, 2L);
  private static final LocalDate now = LocalDate.now();

  public List<ApiV1OrderResponse> getApiV1OrderDto() {
    return List.of(ApiV1OrderResponse.builder()
                                     .orderingMarket(ORDER_MARKET)
                                     .baseVehiclePrice(2000d)
                                     .consumingMarket(CONSUMING_MARKET)
                                     .vehicleConfiguration(
                                         ApiV1OrderResponse.VehicleConfiguration
                                             .builder()
                                             .modelName(MODEL_NAME)
                                             .configurationId(CONFIG_ID)
                                             .build())
                                     .build());
  }

  public List<Order> getOrder() {
    return List.of(Order.builder()
                        .id(ORDER_ID)
                        .orderingMarket(ORDER_MARKET)
                        .consumingMarket(CONSUMING_MARKET)
                        .baseVehiclePrice(BigDecimal.valueOf(BASE_PRICE))
                        .vehicleConfiguration(
                            VehicleConfiguration.builder()
                                                .configurationId(CONFIG_ID)
                                                .modelName(MODEL_NAME)
                                                .build())
                        .build());
  }

  public List<FrameContractDto> getFrameContractDto() {
    return List.of(FrameContractDto.builder()
                                   .id(ID)
                                   .validFrom(VALID_FROM.toString())
                                   .validTo(VALID_TO.toString())
                                   .frameContractName(FRAME_CONTRACT_NAME)
                                   .brand(BrandDto.builder()
                                                  .name(BRAND_NAME)
                                                  .id(2L)
                                                  .organization(Organization.builder().organizationLevel(OrganizationLevel.DE).build())
                                                  .build())
                                   .build());

  }

  public List<FrameContract> getFrameContract() {
    return List.of(FrameContract.builder()
                                .id(ID)
                                .validFrom(VALID_FROM)
                                .validTo(VALID_TO)
                                .frameContractName(FRAME_CONTRACT_NAME)
                                .brand(Brand.builder()
                                            .id(2L)
                                            .name(BRAND_NAME)
                                            .organization(Organization.builder().organizationLevel(OrganizationLevel.DE).build())
                                            .build())
                                .build());

  }

  public Brand getBrand() {
    return Brand.builder()
                .id(BRAND_ID)
                .name(NAME)
                .nstPrefixes(List.of(NST_PREFIX))
                .customerNumber(CUSTOMER_NUMBER)
                .active(OmConstants.ACTIVE)
                .organization(Organization.builder()
                        .organizationLevel(OrganizationLevel.DE)
                        .country(Country.builder()
                                .countryCode("080")
                                .countryName("DE")
                                .build())
                        .build())
                .build();
  }

  public BrandDto getBrandDto() {
    return BrandDto.builder()
                   .id(BRAND_ID)
                   .name(NAME)
                   .nstPrefixes(List.of(NST_PREFIX))
                   .customerNumber(CUSTOMER_NUMBER)
                   .active(OmConstants.ACTIVE)
                   .organization(Organization.builder().organizationLevel(OrganizationLevel.DE).build())
                   .build();
  }

  public Country getCountry() {
    return Country.builder()
                  .id(COUNTRY_ID)
                  .countryName(COUNTRY_NAME)
                  .countryCode(COUNTRY_CODE)
                  .active(OmConstants.ACTIVE)
                  .build();
  }

  public MasterData getMasterData() {
    return MasterData.builder()
                     .id(ID)
                     .discountEquipment(DISCOUNT_EQUIPMENT)
                     .discountBaseVehicle(DISCOUNT_BASE_VEHICLE)
                     .availableToOrder(AVAILABLE_TO_ORDER)
                     .active(OmConstants.ACTIVE)
                     .brand(Brand.builder()
                                 .id(BRAND_ID)
                                 .active(OmConstants.ACTIVE)
                                 .build())
                     .build();
  }

  public SessionView getSessionView() {
    return SessionView.builder()
                      .baumuster(BAUMUSTER)
                      .configurationDate(CONFIG_DATE)
                      .currency(CURRENCY)
                      .discountBaseVehicle(DISCOUNT_BASE_VEHICLE)
                      .build();
  }

  public SessionAlternatives getSessionAlternatives() {
    SessionAlternatives als = new SessionAlternatives();
    SessionAlternative al = new SessionAlternative();
    al.setAddedComponents(List
        .of(SelectableOptionCodeDto.builder()
                                   .code(CODE_2)
                                   .name(CODE_NAME_2)
                                   .codeType(CODE_TYPE_2)
                                   .build()));
    al.setRemovedComponents(List
        .of(SelectableOptionCodeDto.builder()
                                   .code(CODE_1)
                                   .name(CODE_NAME_1)
                                   .codeType(CODE_TYPE_1)
                                   .build()));
    als.setAlternatives(List.of(al));
    return als;
  }
  
  public ExportIdSetRequest<Long> getExportIdSetRequest() {
	    return new ExportIdSetRequest<>(ids, now);
	  }

}
