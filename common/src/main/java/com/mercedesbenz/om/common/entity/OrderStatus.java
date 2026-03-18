package com.mercedesbenz.om.common.entity;

import com.mercedesbenz.om.common.entity.base.Auditable;
import com.mercedesbenz.om.common.entity.enumerated.Color;
import com.mercedesbenz.om.common.entity.enumerated.StatusState;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
@Table(name = "order_status")
public class OrderStatus extends Auditable {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "code", nullable = false)
  private String code;

  @Column(name = "description", nullable = false)
  private String description;

  @Column(name = "external_description", nullable = false)
  private String externalDescription;

  @Enumerated(EnumType.STRING)
  @Column(name = "color", nullable = false)
  private Color color;

  @Enumerated(EnumType.STRING)
  @Column(name = "external_color", nullable = false)
  private Color externalColor;

  @Enumerated(EnumType.STRING)
  @Column(name = "state", nullable = false)
  private StatusState state;

  @Column(name = "level", nullable = false)
  private Integer level;

  @Column(name = "priority", nullable = false)
  private Integer priority;

  @Column(name = "active", nullable = false)
  private Boolean active = true;

}
