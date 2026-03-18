package com.mercedesbenz.om.common.entity;

import static com.mercedesbenz.om.common.util.OmConstants.DISABLED;
import static com.mercedesbenz.om.common.util.OmConstants.PORTFOLIO_DEACTIVATED;
import static com.mercedesbenz.om.common.util.OmConstants.PORTFOLIO_ARCHIVED;
import static com.mercedesbenz.om.common.util.OmConstants.PORTFOLIO_NOT_BUILDABLE;
import static com.mercedesbenz.om.common.util.OmConstants.PLUS;
import static jakarta.persistence.CascadeType.ALL;
import static jakarta.persistence.CascadeType.DETACH;
import static jakarta.persistence.CascadeType.PERSIST;
import static jakarta.persistence.CascadeType.REFRESH;
import static jakarta.persistence.CascadeType.REMOVE;
import static java.lang.String.join;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.mercedesbenz.om.common.dto.contingency.LocalPriceDto;
import com.mercedesbenz.om.common.dto.ordertransmission.OrderMatching;
import com.mercedesbenz.om.common.dto.request.LineItems;
import com.mercedesbenz.om.common.entity.base.Auditable;
import com.mercedesbenz.om.common.entity.json.TargetCountry;
import com.mercedesbenz.om.common.exception.PortfolioHiddenValidationException;
import com.mercedesbenz.om.common.exception.PortfolioNotActiveValidationException;
import com.mercedesbenz.om.common.exception.PortfolioNotBuildableValidationException;
import com.mercedesbenz.om.common.util.LogUtil;
import com.mercedesbenz.om.common.util.ModelUtils;
import io.hypersistence.utils.hibernate.type.json.JsonBinaryType;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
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
@Table(name = "master_data")
@ToString(exclude = "sessions")
public class MasterData extends Auditable {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "configuration_date")
  private LocalDate configurationDate;

  @Column(name = "valid_from", nullable = false)
  private LocalDate validFrom;

  @Column(name = "valid_to", nullable = false)
  private LocalDate validTo;

  @Column(name = "discount_base_vehicle")
  private Double discountBaseVehicle;

  @Column(name = "discount_equipment")
  private Double discountEquipment;

  @Column(name = "comment")
  private String comment;

  @Builder.Default
  @Column(name = "available_to_order", nullable = false)
  private boolean availableToOrder = true;

  @Builder.Default
  @Column(name = "optional_code_update", nullable = false)
  private boolean optionalCodeUpdate = false;

  @Type(JsonType.class)
  @Column(name = "target_country", columnDefinition = "json")
  private List<TargetCountry> targetCountry = new ArrayList<>();

  @Builder.Default
  @Column(name = "active", nullable = false)
  private boolean active = true;

  @Column(name = "is_valid")
  private Boolean isValid;

  @Column(name = "last_validated_on")
  private ZonedDateTime lastValidatedOn;

  @Column(name = "type", nullable = false)
  private Integer type;

  @Column(name = "name")
  private String name;

  @Column(name = "fixed_price")
  private BigDecimal fixedPrice;

  @Column(name = "baumuster", nullable = false)
  private String baumuster;

  @Column(name = "nst", nullable = false)
  private String nst;

  @Column(name = "customer_model_name", nullable = false)
  private String customerModelName;

  @Column(name = "sales_reference_name")
  private String salesReferenceName;

  @Column(name = "portfolio_id", unique = true, nullable = false, updatable = false)
  private Long portfolioId;

  @Column(name = "deal_number", unique = true)
  private String dealNumber;

  @Type(JsonBinaryType.class)
  @Column(name = "type_restrictions", columnDefinition = "jsonb", nullable = false)
  private List<String> typeRestrictions = new ArrayList<>();

  @Column(name = "range")
  private String range;

  @Builder.Default
  @Column(name = "hidden", nullable = false)
  private boolean hidden = false;

  @ManyToOne(fetch = FetchType.EAGER,
      optional = false)
  @JoinColumn(name = "brand_id",
      nullable = false,
      foreignKey = @ForeignKey(name = "master_data_brand_fk"))
  private Brand brand;

  @ManyToOne(fetch = FetchType.EAGER,
      cascade = {
          PERSIST,
          REMOVE,
          REFRESH,
          DETACH
      })
  @JoinColumn(name = "delivery_location_id",
      foreignKey = @ForeignKey(name = "master_data_delivery_location_fk"))
  private DeliveryLocation deliveryLocation;

  @OneToOne(fetch = FetchType.EAGER,
      cascade = ALL)
  @JoinColumn(name = "configuration_id",
      foreignKey = @ForeignKey(name = "master_data_configuration_fk"),
      nullable = false)
  private Configuration configuration;

  @OneToOne(fetch = FetchType.EAGER,
      cascade = {
          PERSIST,
          REMOVE,
          REFRESH,
          DETACH
      })
  @JoinColumn(name = "parent_id",
      foreignKey = @ForeignKey(name = "master_data_parent_fk")
  )
  private MasterData parentMasterData;

  @OneToOne(fetch = FetchType.EAGER)
  @JoinColumn(name = "country_id",
      foreignKey = @ForeignKey(name = "master_data_country_fk"),
      nullable = false)
  private Country country;

  @Column(name = "csv_generation_date")
  private LocalDate csvGenerationDate;

  @Column(name = "csv_last_modification_date")
  private LocalDate csvLastModificationDate;

  @Column(name = "buildability_check_date")
  private LocalDate buildabilityCheckDate;

  @JsonManagedReference
  @OneToMany(mappedBy = "masterData", cascade = ALL)
  private List<Session> sessions = new ArrayList<>();

  @Type(JsonType.class)
  @Column(name = "local_price", columnDefinition = "json")
  private LocalPriceDto localPrice;

  @Column(name = "planned_volume")
  private Long plannedVolume;

  @Column(name = "force_hidden")
  private Boolean forceHidden;

  @Builder.Default
  @Column(name = "consumed_volume", nullable = false)
  private Long consumedVolume = 0L;
  
  @Column(name = "pricing_date")
  private LocalDate pricingDate;

  @Column(name = "source_online_code")
  private String sourceOnlineCode;

  @Type(JsonType.class)
  @Column(name = "line_items", columnDefinition = "json")
  private LineItems lineItems;

  @JsonIgnore
  public void deactivate() {
    this.active = DISABLED;
  }

  @JsonIgnore
  public void setActive(boolean isActive) {
    this.active = isActive;
  }

  @JsonIgnore
  public List<TargetCountry> getTargetCountry() {
    return Optional.ofNullable(targetCountry)
                   .orElse(Collections.emptyList());
  }

  @JsonIgnore
  public void toggleAvailableToOrder() {
    this.availableToOrder = !this.availableToOrder;
  }

  @JsonIgnore
  public void toggleHidden() {
    this.hidden = !this.hidden;
  }

  @JsonIgnore
  public String getModel() {
    return ModelUtils.getModels(baumuster, nst);
  }

  @JsonIgnore
  public void checkValidity() { // for informative purposes only
    if (this.getIsValid() != null && !this.getIsValid()) {
      var msg = PORTFOLIO_NOT_BUILDABLE;
      LogUtil.logEnd(msg);
      throw new PortfolioNotBuildableValidationException(msg);
    }

    if (this.isHidden()) {
      var msg = PORTFOLIO_DEACTIVATED;
      LogUtil.logEnd(msg);
      throw new PortfolioHiddenValidationException(msg);
    }

    if (!this.isActive()) {
      var msg = PORTFOLIO_ARCHIVED;
      LogUtil.logEnd(msg);
      throw new PortfolioNotActiveValidationException(msg);
    }
  }

  @JsonIgnore
  public void checkAvailability() {
    if (this.isHidden()) {
      var message = PORTFOLIO_DEACTIVATED;
      LogUtil.logEnd(message);
      throw new PortfolioHiddenValidationException(PORTFOLIO_DEACTIVATED);
    }

    if (!this.isActive()) {
      var message = PORTFOLIO_ARCHIVED;
      LogUtil.logEnd(message);
      throw new PortfolioNotActiveValidationException(message);
    }
  }

  @JsonIgnore
  public void refreshCsvGenerationDate() {
    var now = LocalDate.now();
    Optional.ofNullable(csvGenerationDate)
            .ifPresentOrElse(
                (date) -> this.csvLastModificationDate = now,
                () -> this.csvGenerationDate = now);
  }

  @JsonIgnore
  public void clearBuildabilityCheckDate() {
    this.buildabilityCheckDate = null;
  }

  @JsonIgnore
  public void clearValidationStatus() {
    this.isValid = null;
  }

  @JsonIgnore
  public String getTypeRestrictionsString() {
    return join(PLUS, typeRestrictions);
  }
  
}
