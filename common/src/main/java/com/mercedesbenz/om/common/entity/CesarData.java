package com.mercedesbenz.om.common.entity;

import com.mercedesbenz.om.common.dto.ConfigurationInfo;
import com.mercedesbenz.om.common.dto.CostsDiscounts;
import com.mercedesbenz.om.common.dto.DistributionInfo;
import com.mercedesbenz.om.common.dto.PricingData;
import com.mercedesbenz.om.common.dto.VehicleTax;
import com.mercedesbenz.om.common.dto.cesar.OrderInfo;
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
@Table(name = "cesar_replication_data")
public class CesarData extends Auditable {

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

  @Type(JsonType.class)
  @Column(name = "configuration_info", columnDefinition = "json")
  private ConfigurationInfo configurationInfo;

  @Type(JsonType.class)
  @Column(name = "pricing_data", columnDefinition = "json")
  private PricingData pricingData;

  @Type(JsonType.class)
  @Column(name = "costs_discounts", columnDefinition = "json")
  private CostsDiscounts costsDiscounts;

  @Type(JsonType.class)
  @Column(name = "vehicle_tax", columnDefinition = "json")
  private VehicleTax vehicleTax;

  @Type(JsonType.class)
  @Column(name = "distribution_info", columnDefinition = "json")
  private DistributionInfo distributionInfo;

  @Column(name = "primary_status")
  private String primaryStatus;

  @Column(name = "idr_indicator")
  private String idrIndicator;

}
