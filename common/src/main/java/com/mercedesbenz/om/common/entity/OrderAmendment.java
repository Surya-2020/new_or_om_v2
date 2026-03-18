package com.mercedesbenz.om.common.entity;


import java.math.BigDecimal;

import org.hibernate.annotations.Type;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfiguration;
import com.mercedesbenz.om.common.entity.base.Auditable;
import io.hypersistence.utils.hibernate.type.json.JsonType;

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
import lombok.NoArgsConstructor;

@Data
@Entity
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "order_amendment")
public class OrderAmendment extends Auditable {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "baumuster", nullable = false)
	private String baumuster;

	@Column(name = "nst", nullable = false)
	private String nst;

	@Column(name = "nst_changed")
	private String nstChanged;

	@Column(name = "baumuster_changed")
	private String baumusterChanged;

	@Column(name = "external_order_id", nullable = false)
	private String externalOrderId;

	@Column(name = "external_order_id_changed")
	private String externalOrderIdChanged;

	@Column(name = "delta_weight", nullable = false)
	private Double deltaWeight;

	@Column(name = "deltaweight_changed")
	private Double deltaWeightChanged;
	
	@Column(name="customer_model_name")
	private String customerModelName;
	
	@Column(name="customer_model_name_changed")
	private String customerModelNameChanged;
	
	@Column(name="portfolio_id")
	private Long portfolioId;
	
	@Column(name="portfolio_id_changed")
	private Long portfolioIdChanged;
	
	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
	@JoinColumn(name = "order_id", foreignKey = @ForeignKey(name = "order_amendment_order_fk"))
	private Order order;

	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
	@JoinColumn(name = "amendment_session_id", foreignKey = @ForeignKey(name = "order_amendment_session_fk"))
	private OrderAmendmentSession session;

	@Type(JsonType.class)
	@Column(name = "vehicle_configuration", columnDefinition = "json", nullable = false)
	private VehicleConfiguration vehicleConfiguration;

	@Type(JsonType.class)
	@Column(name = "initial_configuration", columnDefinition = "json")
	private VehicleConfiguration initConfig;

	@Type(JsonType.class)
	@Column(name = "amended_configuration", columnDefinition = "json")
	private VehicleConfiguration amendedConfiguration;

	@Column(name = "amendment_type")
	private Long amendmentType;

	@Column(name = "send_to_afab")
	@Builder.Default
	private Boolean sendToAfab = false;

	@Column(name = "amendment_active")
	private Boolean amendmentActive;

	@Column(name = "version")
	private Long version;
	
	@Column(name = "is_amended")
	private Boolean isAmended;
	
	@Column(name = "base_vehicle_price")
	private BigDecimal baseVehiclePrice;
	
	@Column(name = "base_vehicle_price_changed")
	private BigDecimal baseVehiclePriceChanged;

	@Column(name = "net_vehicle_price")
	private BigDecimal netVehiclePrice;

	@Column(name = "net_vehicle_price_changed")
	private BigDecimal netVehiclePriceChanged;

	@Column(name = "discount_base_vehicle")
	private Double discountBaseVehicle;

	@Column(name = "discount_base_vehicle_changed")
	private Double discountBaseVehicleChanged;
	
	@Column(name = "discount_equipment")
	private Double discountEquipment;

	@Column(name = "discount_equipment_changed")
	private Double discountEquipmentChanged;

	@Column(name = "consuming_market")
	private String consumingMarket;

	@Column(name = "consuming_market_changed")
	private String consumingMarketChanged;
	
	@Column(name="order_confirmation_status")
	private String orderConfirmationStatus;

}
