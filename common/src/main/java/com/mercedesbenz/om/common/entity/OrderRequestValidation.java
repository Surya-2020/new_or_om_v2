package com.mercedesbenz.om.common.entity;

import com.mercedesbenz.om.common.entity.base.Auditable;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "order_request_validation")
public class OrderRequestValidation extends Auditable {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "range")
  private String range;

  @Column(name = "requested_delivery_lead_time")
  private Long requestedDeliveryLeadTime;

  @Column(name = "buildability_check_lead_time")
  private Long buildabilityCheckLeadTime;

  @Builder.Default
  @Column(name = "active", nullable = false)
  private boolean active = true;

  @ManyToOne(fetch = FetchType.EAGER,
      cascade = CascadeType.ALL,
      optional = false)
  @JoinColumn(name = "brand_id",
      nullable = false,
      foreignKey = @ForeignKey(name = "order_request_validation_brand_fk"))
  private Brand brand;
}
