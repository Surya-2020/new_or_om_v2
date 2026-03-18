package com.mercedesbenz.om.common.entity;

import static com.mercedesbenz.om.common.util.OmConstants.COLOUR_CODE_TYPE;
import static com.mercedesbenz.om.common.util.OmConstants.DEALER_FITTED_OPTIONS;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.mercedesbenz.om.common.dto.ccsconfiguration.SelectableOptionCodeDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.WeightDto;
import com.mercedesbenz.om.common.entity.base.Auditable;
import com.mercedesbenz.om.common.util.ConfigurationUtils;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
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
import org.hibernate.annotations.Type;

@Data
@Entity
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "configuration")
public class Configuration extends Auditable {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "vehicle_model_name")
  private String vehicleModelName;

  @Column(name = "product_structure")
  private String productStructure;

  @Column(name = "vehicle_class")
  private String vehicleClass;

  @Column(name = "vehicle_body")
  private String vehicleBody;

  @Type(JsonType.class)
  @Column(name = "option_list", columnDefinition = "json")
  private List<SelectableOptionCodeDto> options = new ArrayList<>();

  @Column(name = "base_price")
  private Double basePrice;

  @Builder.Default
  @Column(name = "active", nullable = false)
  private boolean active = true;

  @Column(name = "contract_price", nullable = false)
  private Double contractPrice;

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "amount", column = @Column(name = "delta_weight_amount")),
      @AttributeOverride(name = "unit", column = @Column(name = "delta_weight_unit"))
  })
  private WeightDto deltaWeight;

  @JsonIgnore
  public List<SelectableOptionCodeDto> getOptions() {
    return Optional.ofNullable(options)
                   .orElse(Collections.emptyList());
  }

  @JsonIgnore
  public Set<SelectableOptionCodeDto> getColorOptions() {
    return this.getOptions()
               .stream()
               .filter(
                   option -> COLOUR_CODE_TYPE.equals(option.getCodeType()) && option.getSelected())
               .collect(Collectors.toSet());
  }

  @JsonIgnore
  public String getConfigurationId() {
    return ConfigurationUtils.buildConfigurationIdForConfigurator(options.stream()
                                                                         .filter(
                                                                             e -> Optional.ofNullable(
                                                                                              e.getSelected())
                                                                                          .orElse(
                                                                                              false))
                                                                         .filter(
                                                                             e -> !DEALER_FITTED_OPTIONS.equals(
                                                                                 e.getComponentType()))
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
  public void setOptionsSelected(boolean selected, List<SelectableOptionCodeDto> optionsToChange) {
    optionsToChange.forEach(optionToChange -> options.stream()
                                                     .filter(
                                                         secondOption -> optionToChange.getCode()
                                                                                       .equals(
                                                                                           secondOption.getCode()))
                                                     .findFirst()
                                                     .ifPresentOrElse(
                                                         matchingOption -> matchingOption.setSelected(
                                                             selected),
                                                         () -> {
                                                           throw new IllegalArgumentException(
                                                               "option from alternative is not found in session options {}");
                                                         }));
  }

  @JsonIgnore
  public void updateOptionByCode(SelectableOptionCodeDto option) {
    options.stream()
           .filter(o -> option.getCode()
                              .equals(o.getCode()))
           .findFirst()
           .ifPresent(o -> {
             o.setValid(option.getValid());
             o.setLocked(option.getLocked());
           });
  }

  @JsonIgnore
  public Set<String> getMandatoryCodes() {
    return this.getOptions()
               .stream()
               .filter(e -> e.getLocked() && e.getValid())
               .map(SelectableOptionCodeDto::getCode)
               .collect(Collectors.toSet());
  }

  @JsonIgnore
  public Set<String> getInvalidCodes() {
    return this.getOptions()
               .stream()
               .filter(e -> !e.getValid())
               .map(SelectableOptionCodeDto::getCode)
               .collect(Collectors.toSet());
  }
}
