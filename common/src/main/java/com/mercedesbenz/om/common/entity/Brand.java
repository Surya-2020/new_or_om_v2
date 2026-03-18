package com.mercedesbenz.om.common.entity;

import static com.mercedesbenz.om.common.entity.enumerated.OrganizationLevel.*;
import static com.mercedesbenz.om.common.enumeration.BrandName.BWFPS;
import static com.mercedesbenz.om.common.enumeration.BrandName.EURA_MOBIL;
import static com.mercedesbenz.om.common.enumeration.BrandName.SIXT;
import static com.mercedesbenz.om.common.util.OmConstants.DASH;
import static com.mercedesbenz.om.common.util.OmConstants.SELLING_ORGANIZATION_MOC;
import static com.mercedesbenz.om.common.util.OmConstants.UNDERSCORE;
import static java.util.Objects.nonNull;
import static org.apache.commons.lang3.StringUtils.equalsIgnoreCase;
import static org.apache.commons.lang3.StringUtils.isBlank;
import static org.apache.commons.lang3.StringUtils.isNotEmpty;
import static org.apache.commons.lang3.StringUtils.substring;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.mercedesbenz.om.common.entity.base.Auditable;
import com.mercedesbenz.om.common.entity.enumerated.PricingDate;
import com.mercedesbenz.om.common.entity.enumerated.TransferPath;
import com.mercedesbenz.om.common.exception.MissingRequiredArgumentException;
import io.hypersistence.utils.hibernate.type.json.JsonBinaryType;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Type;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

@Data
@Entity
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Table(
    name = "brand",
    uniqueConstraints = {
        @UniqueConstraint(name = "brand_name_unique", columnNames = {"name"}),
        @UniqueConstraint(name = "brand_customer_number_unique", columnNames = {"customer_number"}),
        @UniqueConstraint(name = "brand_matrix_fleet_code_unique", columnNames = {
            "matrix_fleet_code"})
    }
)
public class Brand extends Auditable implements UserDetails{

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "name", nullable = false)
  private String name;

  @Column(name = "customer_number", nullable = false)
  private String customerNumber;

  @Column(name = "organization_code", nullable = false)
  private String organizationCode;

  @Column(name = "target_market", nullable = false)
  private String targetMarket;

  @Builder.Default
  @Column(name = "prebooking", nullable = false)
  private boolean prebooking = true;

  @Type(JsonBinaryType.class)
  @Column(name = "nst_prefixes", columnDefinition = "jsonb", nullable = false)
  private List<String> nstPrefixes = new ArrayList<>();

  @Builder.Default
  @Column(name = "active", nullable = false)
  private boolean active = true;

  @Column(name = "afab_area_code", nullable = false)
  private Integer afabAreaCode;

  @Column(name = "legal_name", nullable = false)
  private String legalName;

  @Column(name = "commission_number_range")
  private String commissionNumberRange;

  @Column(name = "commission_number_sequence")
  private String commissionNumberSequence;

  @Builder.Default
  @Column(name = "enhanced_prebooking", nullable = false)
  private boolean enhancedPrebooking = false;

  @Column(name = "quantity_discount_number")
  private String quantityDiscountNumber;

  @Column(name = "sub")
  private String sub;

  @Builder.Default
  @Column(name = "plausibility_rules", nullable = false)
  private boolean plausibilityRules = false;

  @Column(name = "plan_delivery_lead_time_week", nullable = false)
  private Integer planDeliveryLeadTimeWeek;

  @Column(name = "matrix_fleet_code")
  private String matrixFleetCode;

  @ManyToOne(fetch = FetchType.EAGER,
      optional = false)
  @JoinColumn(name = "organization_id",
      nullable = false,
      foreignKey = @ForeignKey(name = "brand_organization_fk"))
  private Organization organization;

  @Enumerated(EnumType.STRING)
  @Column(name = "pricing_date")
  private PricingDate pricingDate;

  @Enumerated(EnumType.STRING)
  @Column(name = "transfer_path")
  private TransferPath transferPath;

  public void deactivate() {
    this.active = Boolean.FALSE;
  }

  @Override
  @JsonIgnore
  public Collection<? extends GrantedAuthority> getAuthorities() {
    return List.of(() -> this.customerNumber);
  }

  @Override
  @JsonIgnore
  public String getPassword() {
    return null;
  }

  @Override
  @JsonIgnore
  public String getUsername() {
    return this.sub;
  }

  @Override
  @JsonIgnore
  public boolean isAccountNonExpired() {
    return this.active;
  }

  @Override
  @JsonIgnore
  public boolean isAccountNonLocked() {
    return this.active;
  }

  @Override
  @JsonIgnore
  public boolean isCredentialsNonExpired() {
    return this.active;
  }

  @Override
  @JsonIgnore
  public boolean isEnabled() {
    return this.active;
  }

  @JsonIgnore
  public boolean isUK() {
    return this.isOrganizationLevelUk();
  }

  @JsonIgnore
  public boolean isOrganizationLevelUk() {
    if (nonNull(this.organization)) {
      return GB == this.organization.getOrganizationLevel();
    }

    return false;
  }

  @JsonIgnore
  public boolean isOrganizationLevelEs() {
    if (nonNull(this.organization)) {
      return ES == this.organization.getOrganizationLevel();
    }
    return false;
  }
  
	@JsonIgnore
	public boolean isOrganizationLevelDE() {
		if (nonNull(this.organization)) {
			return DE == this.organization.getOrganizationLevel();
		}

		return false;
	}

  @JsonIgnore
  public boolean isSellingOrganizationMOC() {
    if (isNotEmpty(this.organization.getSellingOrganizationLevel())) {
      return equalsIgnoreCase(SELLING_ORGANIZATION_MOC,
          this.organization.getSellingOrganizationLevel()
                           .trim());
    }

    return false;
  }

  @JsonIgnore
  public boolean isBwfps() {
    return equalsIgnoreCase(BWFPS.getName(), this.name);
  }

  @JsonIgnore
  public boolean isEuraMobil() {
    return equalsIgnoreCase(EURA_MOBIL.getName(), this.name);
  }

  @JsonIgnore
  public boolean isSixt() {
    return equalsIgnoreCase(SIXT.getName(), this.name);
  }

  @JsonIgnore
  public String getParsedTargetMarket() {
    return isTargetMarketConcatenated() && containsCountryTargetMarket(
        this.targetMarket.split(UNDERSCORE)[1]) ?
        this.targetMarket.split(UNDERSCORE)[1]
            .split(DASH)[1] :
        this.targetMarket;
  }

  @JsonIgnore
  public String getParsedCountryIsoCode() {
    return isTargetMarketConcatenated() && containsCountryTargetMarket(
        this.targetMarket.split(UNDERSCORE)[1]) ?
        this.targetMarket.split(UNDERSCORE)[1]
            .split(DASH)[0] :
        this.targetMarket;
  }

  @JsonIgnore
  public String getParsedLanguage() {
    return isTargetMarketConcatenated() ?
        this.targetMarket.split(UNDERSCORE)[0] :
        this.targetMarket;
  }

  @JsonIgnore
  private boolean isTargetMarketConcatenated() {
    return isNotEmpty(this.targetMarket) &&
        this.targetMarket.contains(UNDERSCORE) &&
        this.targetMarket.split(UNDERSCORE).length > 1;
  }

  @JsonIgnore
  private boolean containsCountryTargetMarket(String targetMarket) {
    return isNotEmpty(targetMarket) &&
        this.targetMarket.contains(DASH) &&
        this.targetMarket.split(DASH).length > 1;
  }

  @JsonIgnore
  public String getNameFirstTypeChar() {
    if (isBlank(this.name)) {
      throw new MissingRequiredArgumentException("Brand name must not be null");
    }
    return substring(this.name, 0, 1);
  }
}
