package com.mercedesbenz.om.common.entity;

import com.mercedesbenz.om.common.entity.base.Auditable;
import com.mercedesbenz.om.common.entity.enumerated.OrganizationLevel;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "organization")
public class Organization extends Auditable {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Enumerated(EnumType.STRING)
  @Column(name = "organization_level")
  private OrganizationLevel organizationLevel;

  @Column(name = "selling_organization_level")
  private String sellingOrganizationLevel;
  
  @Column(name = "policy_url")
  private String policyUrl;

  @OneToOne(fetch = FetchType.EAGER)
  @JoinColumn(name = "country_id",
          foreignKey = @ForeignKey(name = "organization_country_fk"),
          nullable = false)
  private Country country;

}
