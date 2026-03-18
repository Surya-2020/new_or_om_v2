package com.mercedesbenz.om.common.entity;

import com.mercedesbenz.om.common.entity.base.Auditable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "country")
public class Country extends Auditable {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "country_code")
  private String countryCode;

  @Column(name = "iso_country_code", length = 2)
  private String isoCountryCode;

  @Column(name = "country_name")
  private String countryName;

  @Column(name = "en_country_name")
  private String enCountryName;

  @Builder.Default
  @Column(name = "active", nullable = false)
  private boolean active = true;
}
