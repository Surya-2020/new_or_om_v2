package com.mercedesbenz.om.common.entity;

import com.mercedesbenz.om.common.dto.OrderInfo;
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
@Table(name = "cesar_response_data")
public class CesarReplyData extends Auditable {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "system_id")
  private String systemID;

  @Column(name = "country_plant")
  private String countryPlant;

  @Column(name = "customer_order_number")
  private String customerOrderNumber;

  @Column(name = "commission_number")
  private String commissionNumber;

  @Type(JsonType.class)
  @Column(name = "order_info", columnDefinition = "json")
  private OrderInfo orderInfo;

}
