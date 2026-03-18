package com.mercedesbenz.om.internal.config;

import static com.mercedesbenz.om.common.util.OmConstants.ACTIVE;
import static java.lang.Boolean.TRUE;

import com.mercedesbenz.om.common.dto.ContactCreateRequest;
import com.mercedesbenz.om.common.dto.CountryDto;
import com.mercedesbenz.om.common.dto.DeliveryLocationCreateRequest;
import com.mercedesbenz.om.common.dto.FrameContractCreateRequest;
import com.mercedesbenz.om.common.dto.Model;
import com.mercedesbenz.om.common.dto.ccsconfiguration.OnlineCode;
import com.mercedesbenz.om.common.dto.ccsconfiguration.SelectableOptionCodeDto;
import com.mercedesbenz.om.common.dto.request.AbhDetailsRequest;
import com.mercedesbenz.om.common.dto.request.ExportIdSetRequest;
import com.mercedesbenz.om.common.dto.session.PortfolioCreateOrEditRequest;
import com.mercedesbenz.om.common.dto.session.SessionAlternative;
import com.mercedesbenz.om.common.dto.session.SessionAlternatives;
import com.mercedesbenz.om.common.dto.session.SessionChangeOption;
import com.mercedesbenz.om.common.dto.session.SessionChangeOptions;
import com.mercedesbenz.om.common.dto.session.SessionComponent;
import com.mercedesbenz.om.common.dto.session.SessionRequest;
import com.mercedesbenz.om.common.dto.session.SessionView;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.Contact;
import com.mercedesbenz.om.common.entity.Country;
import com.mercedesbenz.om.common.entity.DeliveryLocation;
import com.mercedesbenz.om.common.entity.DeliveryPlan;
import com.mercedesbenz.om.common.entity.FrameContract;
import com.mercedesbenz.om.common.entity.IbisNumberMapping;
import com.mercedesbenz.om.common.entity.MasterData;
import com.mercedesbenz.om.common.enumeration.FileType;
import com.mercedesbenz.om.common.util.OmConstants;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class MockData {

  private static final long BRAND_ID = 1L;
  private static final String BRAND_NAME = "test-Brand";
  private static final long ORDER_ID = 1L;
  private static final String GC_APPROVAL_NUMBER = "test-GCApprovalNo";
  private static final long CONTACT_ID = 1L;
  private static final String TITLE = "test-Title";
  private static final String NAME = "test-Name";
  private static final String STREET_NUMBER = "test-StreetNo";
  private static final String POSTAL_CODE = "test-PostalCode";
  private static final String CITY = "test-City";
  private static final String COUNTRY = "test-Country";
  private static final String EMAIL = "test-Email";
  private static final List<Long> ids = List.of(1L, 2L);
  private static final long COUNTRY_ID = 1L;
  private static final String COUNTRY_NAME = "test-CountryName";
  private static final String EN_COUNTRY_NAME = "test-EnCountryName";
  private static final String COUNTRY_CODE = "test-CountryCode";
  private static final String ISO_COUNTRY_CODE = "test-isoCountryCode";
  private static final long DELIVERY_LOCATION_ID = 1L;
  private static final String BAUMUSTER = "8756";
  private static final String TOS_KEY = "test-TosKey";
  private static final String DELIVERY_LOCATION = "test-DeliveryLocation";
  private static final long FRAME_CONTRACT_ID = 1L;
  private static final String FRAME_CONTRACT_NAME = "test-FrameContractName";
  private static final LocalDate now = LocalDate.now();
  private static final long DELIVERY_PLAN_ID = 1L;
  private static final ZonedDateTime zonedDateTime = ZonedDateTime.now();
  private static final long IBIS_NUMBER_ID = 1L;
  private static final String IBIS_NUMBER = "test-IbisNumber";
  private static final String PORTFOLIO_MODEL_NAME = "test-PortfolioModelName";
  private static final int VEHICLES_LEFT = 10;
  private static final long MASTER_DATA_ID = 1L;
  private static final String SR_NST = "test-Nst";
  private static final String SR_RANGE = "test-Range";
  private static final String SR_LANGUAGE = "test-Lang";
  private static final long SV_PORTFOLIO_ID = 1L;
  private static final String SV_PORTFOLIO_NAME = "test-PortfolioName";
  private static final String SC_CODE = "test-Code";
  private static final String SO_CODE = "test-Code";
  private static final String PR_PORTFOLIO_MODEL_NAME = "test-PortfolioModelName";
  private static final long MD_ID = 1L;
  private static final String MD_CUSTOMER_MODEL_NAME = "test-CustomerModelName";

  public Brand getBrand() {
    return Brand.builder()
                .id(BRAND_ID)
                .name(BRAND_NAME)
                .build();
  }

  public AbhDetailsRequest getAbhDetailsRequest() {
    return AbhDetailsRequest.builder()
                            .orderId(ORDER_ID)
                            .gcApprovalNumber(GC_APPROVAL_NUMBER)
                            .build();
  }

  public Contact getContact() {
    return Contact.builder()
                  .id(CONTACT_ID)
                  .title(TITLE)
                  .name(NAME)
                  .streetNumber(STREET_NUMBER)
                  .postalCode(POSTAL_CODE)
                  .city(CITY)
                  .country(COUNTRY)
                  .email(EMAIL)
                  .active(ACTIVE)
                  .build();
  }

  public ContactCreateRequest getContactCreateRequest() {
    return ContactCreateRequest.builder()
                               .id(CONTACT_ID)
                               .title(TITLE)
                               .name(NAME)
                               .email(EMAIL)
                               .build();
  }

  public ExportIdSetRequest<Long> getExportIdSetRequest() {
    return new ExportIdSetRequest<>(ids, now);
  }

  public ExportIdSetRequest<Long> getExportIdSetRequest(FileType fileType) {
    return ExportIdSetRequest.<Long>builder()
                             .ids(ids)
                             .fileType(fileType)
                             .build();
  }

  public Country getCountry() {
    return Country.builder()
                  .id(COUNTRY_ID)
                  .countryName(COUNTRY_NAME)
                  .enCountryName(EN_COUNTRY_NAME)
                  .countryCode(COUNTRY_CODE)
                  .isoCountryCode(ISO_COUNTRY_CODE)
                  .active(ACTIVE)
                  .build();
  }

  public CountryDto getCountryDto() {
    return CountryDto.builder()
                     .id(COUNTRY_ID)
                     .countryName(COUNTRY_NAME)
                     .enCountryName(EN_COUNTRY_NAME)
                     .countryCode(COUNTRY_CODE)
                     .isoCountryCode(ISO_COUNTRY_CODE)
                     .active(ACTIVE)
                     .build();
  }

  public DeliveryLocation getDeliveryLocation() {
    return DeliveryLocation.builder()
                           .id(DELIVERY_LOCATION_ID)
                           .baumuster(BAUMUSTER)
                           .tosKey(TOS_KEY)
                           .active(OmConstants.ACTIVE)
                           .build();
  }

  public DeliveryLocationCreateRequest getDeliveryLocationCreateRequest() {
    return DeliveryLocationCreateRequest.builder()
                                        .id(DELIVERY_LOCATION_ID)
                                        .baumuster(BAUMUSTER)
                                        .tosKey(TOS_KEY)
                                        .deliveryLocation(DELIVERY_LOCATION)
                                        .build();
  }

  public DeliveryPlan getDeliveryPlan() {
    return DeliveryPlan.builder()
                       .id(DELIVERY_PLAN_ID)
                       .approvalDate(zonedDateTime)
                       .newSalesTypesAvailable(TRUE)
                       .reviewed(TRUE)
                       .brand(getBrand())
                       .year(now.getYear())
                       .vehicleRequest(new ArrayList<>())
                       .build();
  }

  public FrameContract getFrameContract() {
    return FrameContract.builder()
                        .id(FRAME_CONTRACT_ID)
                        .frameContractName(FRAME_CONTRACT_NAME)
                        .validTo(now)
                        .validFrom(now)
                        .active(OmConstants.ACTIVE)
                        .build();
  }

  public FrameContractCreateRequest getFrameContractCreateRequest() {
    return FrameContractCreateRequest.builder()
                                     .id(FRAME_CONTRACT_ID)
                                     .contractNumber(FRAME_CONTRACT_NAME)
                                     .validTo(now)
                                     .validFrom(now)
                                     .build();
  }

  public IbisNumberMapping getIbisNumberMapping() {
    return IbisNumberMapping.builder()
                            .id(IBIS_NUMBER_ID)
                            .ibisNumber(IBIS_NUMBER)
                            .portfolioModelName(PORTFOLIO_MODEL_NAME)
                            .vehiclesLeft(VEHICLES_LEFT)
                            .maximumVehicleLimit(VEHICLES_LEFT)
                            .active(ACTIVE)
                            .validFrom(now)
                            .validTo(now)
                            .build();
  }

  public Model getModel() {
    return new Model(
        "VS01",
        "9857467523",
        "",
        "",
        new ArrayList<>(),
        "",
        ""
    );
  }

  public SessionRequest getSessionRequest() {
    return SessionRequest.builder()
                         .masterDataId(MASTER_DATA_ID)
                         .language(SR_LANGUAGE)
                         .nst(SR_NST)
                         .typeRestrictions(new ArrayList<>())
                         .range(SR_RANGE)
                         .build();
  }

  public SessionView getSessionView() {
    return SessionView.builder()
                      .portfolioId(SV_PORTFOLIO_ID)
                      .portfolioName(SV_PORTFOLIO_NAME)
                      .options(new ArrayList<>())
                      .build();
  }

  public SessionAlternatives getSessionAlternatives() {
    return SessionAlternatives.builder()
                              .alternatives(List.of(getSessionAlternative()))
                              .build();
  }

  public SessionAlternative getSessionAlternative() {
    return SessionAlternative.builder()
                             .addedComponents(List.of(getSelectableOptionCodeDto()))
                             .build();
  }

  public SelectableOptionCodeDto getSelectableOptionCodeDto() {
    return SelectableOptionCodeDto.builder()
                                  .code(SO_CODE)
                                  .build();
  }

  public SessionChangeOptions getSessionChangeOptions() {
    return SessionChangeOptions.builder()
                               .options(List.of(SessionChangeOption.builder()
                                                                   .changedComponent(
                                                                       getSessionComponent())
                                                                   .build()))
                               .build();
  }

  public SessionComponent getSessionComponent() {
    return SessionComponent.builder()
                           .code(SC_CODE)
                           .build();
  }

  public PortfolioCreateOrEditRequest getPortfolioCreateOrEditRequest() {
    return PortfolioCreateOrEditRequest.builder()
                                       .portfolioModelName(PR_PORTFOLIO_MODEL_NAME)
                                       .validFrom(now)
                                       .validTo(now)
                                       .build();
  }

  public MasterData getMasterDataDto() {
    return MasterData.builder()
                     .id(MD_ID)
                     .customerModelName(MD_CUSTOMER_MODEL_NAME)
                     .active(ACTIVE)
                     .build();
  }

  public OnlineCode getOnlineCode() {
    var code = new OnlineCode();
    code.setValue(SC_CODE);
    return code;
  }
}