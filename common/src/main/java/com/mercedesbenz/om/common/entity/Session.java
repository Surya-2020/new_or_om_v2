package com.mercedesbenz.om.common.entity;

import static com.mercedesbenz.om.common.util.OmConstants.DEALER_FITTED_OPTIONS;
import static java.util.Optional.ofNullable;
import static java.util.function.Function.identity;
import static java.util.stream.Collectors.toMap;
import static org.apache.commons.collections4.CollectionUtils.isNotEmpty;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.mercedesbenz.om.common.dto.ccsconfiguration.PriceInformationDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.SalesRefConfigurationDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.SelectableOptionCodeDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.WeightDto;
import com.mercedesbenz.om.common.dto.request.LineItems;
import com.mercedesbenz.om.common.entity.base.Auditable;
import com.mercedesbenz.om.common.entity.json.TargetCountry;
import com.mercedesbenz.om.common.util.ConfigurationUtils;
import com.mercedesbenz.om.common.util.MarketUtils;
import com.mercedesbenz.om.common.util.ModelUtils;
import io.hypersistence.utils.hibernate.type.json.JsonBinaryType;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.hibernate.annotations.Type;

@Data
@Entity
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "session")
@ToString(exclude = "masterData")
public class Session extends Auditable {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "baumuster", nullable = false)
  private String baumuster;

  @Column(name = "nst", nullable = false)
  private String nst;

  @Column(name = "data_language", nullable = false)
  private String dataLanguage;

  @Type(JsonBinaryType.class)
  @Column(name = "type_restrictions", columnDefinition = "jsonb", nullable = false)
  private List<String> typeRestrictions = new ArrayList<>();

  @Column(name = "configuration_date", nullable = false)
  private LocalDate configurationDate;
  
  @Column(name = "pricing_date")
  private LocalDate pricingDate;

  @Column(name = "range")
  private String range;

  @Column(name = "sales_reference_name", nullable = false)
  private String salesReferenceName;

  @Type(JsonType.class)
  @Column(name = "target_country", columnDefinition = "json")
  private List<TargetCountry> targetCountry = new ArrayList<>();

  @Builder.Default
  @Column(name = "active", nullable = false)
  private boolean active = true;

  @Column(name = "request_delivery_date", nullable = false)
  private LocalDate requestDeliveryDate;

  @Column(name = "base_vehicle_price")
  private Double baseVehiclePrice;

  @Column(name = "net_vehicle_price")
  private Double netVehiclePrice;

  @Column(name = "additional_options_price")
  private Double additionalOptionsPrice;

  @Column(name = "total_vehicle_price")
  private Double totalVehiclePrice;
  
  @Column(name = "transportation_cost")
  private Double transportationCost;

  @Type(JsonType.class)
  @Column(name = "options", columnDefinition = "json")
  private List<SelectableOptionCodeDto> options = new ArrayList<>();
  
  @Type(JsonType.class)
  @Column(name = "delta_options", columnDefinition = "json")
  private List<SelectableOptionCodeDto> deltaOptions;
  
  @Type(JsonType.class)
  @Column(name = "base_vehicle_info", columnDefinition = "json")
  private SalesRefConfigurationDto baseVehicleInfo;

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "amount", column = @Column(name = "delta_weight_amount")),
      @AttributeOverride(name = "unit", column = @Column(name = "delta_weight_unit"))
  })
  private WeightDto deltaWeight;

  @Column(name = "origin", nullable = false)
  private int origin;

  @ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, optional = false)
  @JoinColumn(name = "brand_id", nullable = false, foreignKey = @ForeignKey(name = "session_brand_fk"))
  private Brand brand;

  @ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
  @JoinColumn(name = "user_id", foreignKey = @ForeignKey(name = "session_usr_fk"))
  private Usr user;

  @JsonBackReference
  @ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
  @JoinColumn(name = "master_data_id", foreignKey = @ForeignKey(name = "session_master_data_fk"))
  private MasterData masterData;

  @OneToOne(fetch = FetchType.EAGER)
  @JoinColumn(name = "country_id",
      foreignKey = @ForeignKey(name = "session_country_fk"),
      nullable = false)
  private Country country;

  @Column(name = "vehicle_id")
  private String vehicleId;

  @Column(name = "online_code")
  private String onlineCode;
  
  @Column(name = "currency")
  private String currency;
  
  @Builder.Default
  @Column(name = "is_loaded_by_onlinecode", nullable = false)
  private boolean isLoadedByOnlinecode = false;


  @Type(JsonType.class)
  @Column(name = "base_price", columnDefinition = "json")
  private PriceInformationDto basePrice;

  @Type(JsonType.class)
  @Column(name = "line_items", columnDefinition = "json")
  private LineItems lineItems;

  @JsonIgnore
  public void deactivate() {
    this.active = Boolean.FALSE;
  }

  @JsonIgnore
  public List<TargetCountry> getTargetCountry() {
    return ofNullable(targetCountry)
        .orElse(Collections.emptyList());
  }

  @JsonIgnore
  public String getMarket() {
    return !brand.isOrganizationLevelDE() ? brand.getTargetMarket()
    	: MarketUtils.getMarket(dataLanguage,
        country.getIsoCountryCode(),
        brand.getParsedTargetMarket());
  }

  @JsonIgnore
  public String getModel() {
    return ModelUtils.getModels(baumuster, nst);
  }

  @JsonIgnore
  public String getConfigurationId() {
    return ConfigurationUtils.buildConfigurationIdForConfigurator(
        options.stream()
               .filter(
                   e -> Optional.of(
                                    e.getSelected() &&
                                    !DEALER_FITTED_OPTIONS.equals(
                                        e.getComponentType()))
                                .orElse(
                                    false))
               .toList());
  }
  
  @JsonIgnore
  public String getVehicleId(String model, String marketId) {
    return ConfigurationUtils.buildVehicleId(model, marketId, 
        options.stream()
               .filter(
                   e -> Optional.of(
                                    e.getSelected() &&
                                    !DEALER_FITTED_OPTIONS.equals(
                                        e.getComponentType()))
                                .orElse(
                                    false))
               .toList());
  }


  @JsonIgnore
  public void setOptionsSelected(boolean selected, List<SelectableOptionCodeDto> optionsToChange,
      List<SelectableOptionCodeDto> selectablesConfig, boolean externalApp) {
    optionsToChange.forEach(optionToChange ->
        options.stream()
               .filter(secondOption -> optionToChange.getCode()
                                                     .equals(secondOption.getCode()))
               .findFirst()
               .ifPresentOrElse(matchingOption -> {
                       matchingOption.setSelected(selected);
                       if(!selected && !externalApp)
                         matchingOption.setLocked(false);
                       },
                   () -> {
                     selectablesConfig.stream()
                                      .filter(selectable -> optionToChange.getCode()
                                                                          .equals(
                                                                              selectable.getCode()))
                                      .findFirst()
                                      .ifPresent(matchingOption -> {
                                        matchingOption.setSelected(selected);
                                        if(!selected && !externalApp)
                                          matchingOption.setLocked(false);
                                        options.add(matchingOption);
                                      });
                   })
    );
  }

  @JsonIgnore
  public void enrichOptions(List<SelectableOptionCodeDto> enrichedOptions) {
    if (isNotEmpty(enrichedOptions)) {
      var sessionOptionMap = this.options.stream()
                                         .collect(toMap(
                                             SelectableOptionCodeDto::getCode,
                                             identity())
                                         );

      enrichedOptions.forEach(option -> {
        var sessionOption = sessionOptionMap.get(option.getCode());
        ofNullable(sessionOption)
            .ifPresentOrElse(o -> {
              o.setSecondLevelCategoryName(option.getSecondLevelCategoryName());
              o.setPriceInformation(option.getPriceInformation());
              o.setDescription(option.getDescription());
              o.setLocked(option.getLocked());
              o.setValid(option.getValid());
              o.setHidden(option.getHidden());
            }, () -> this.options.add(option));
      });
    }
  }

  @JsonIgnore
  public void updateOptionByCode(SelectableOptionCodeDto option) {
    this.options.stream()
                .filter(o -> option.getCode()
                                   .equals(o.getCode()))
                .findFirst()
                .ifPresent(o -> {
                  o.setValid(option.getValid());
                  o.setLocked(option.getLocked());
                });
  }

  @JsonIgnore
  public Set<String> getCodes() {
    return this.options.stream()
                       .map(SelectableOptionCodeDto::getCode)
                       .collect(Collectors.toSet());
  }

  @JsonIgnore
  public Set<String> getMandatoryCodes() {
    return this.options.stream()
                       .filter(e -> e.getLocked() && e.getValid())
                       .map(SelectableOptionCodeDto::getCode)
                       .collect(Collectors.toSet());
  }

  @JsonIgnore
  public Set<String> getInvalidCodes() {
    return this.options.stream()
                       .filter(e -> !e.getValid())
                       .map(SelectableOptionCodeDto::getCode)
                       .collect(Collectors.toSet());
  }

  @JsonIgnore
  public Set<String> getHiddenCodes() {
    return this.options.stream()
                       .filter(SelectableOptionCodeDto::getHidden)
                       .map(SelectableOptionCodeDto::getCode)
                       .collect(Collectors.toSet());
  }
}
