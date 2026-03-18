package com.mercedesbenz.om.common.entity;

import com.mercedesbenz.om.common.dto.vandc.VanDCDataDto;
import com.mercedesbenz.om.common.entity.base.Auditable;
import io.hypersistence.utils.hibernate.type.json.JsonType;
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
import org.hibernate.annotations.Type;

@Data
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "failed_vandc_message")
public class FailedVandcMessage extends Auditable {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "commission_number")
  private String commissionNumber;

  @Column(name = "order_id")
  private Long orderId;

  @Type(JsonType.class)
  @Column(name = "van_dc", columnDefinition = "json")
  private VanDCDataDto vanDCData;

  @Column(name = "description", nullable = false)
  private String description;
}
