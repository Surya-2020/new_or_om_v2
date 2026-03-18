package com.mercedesbenz.om.common.entity;
import com.mercedesbenz.om.common.entity.base.Auditable;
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
@Table(name = "order_amendment_settings")
public class OrderAmendmentSettings extends Auditable {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@OneToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "brand_id", nullable = false, foreignKey = @ForeignKey(name = "order_amendment_settings_brand_fk"))
	private Brand brand;

	@Column(name = "delta_weight_change", nullable = false)
	private Boolean deltaWeightChange;

	@Column(name = "color_code_change", nullable = false)
	private Boolean colorCodeChange;

	@Column(name = "options_code_change", nullable = false)
	private Boolean optionsCodeChange;

	@Column(name = "configuration_freeze_point", nullable = false)
	private Integer configurationFreezePoint;

	@Column(name = "external_order_id_change", nullable = false)
	private Boolean externalOrderIdChange;

	@Column(name = "customer_info_freeze_point", nullable = false)
	private Integer customerInfoFreezePoint;

	@Column(name = "nst_change", nullable = false)
	private Boolean nstChange;

	@Column(name = "steering_change", nullable = false)
	private Boolean steeringChange;

	@Column(name = "wheelbase_change", nullable = false)
	private Boolean wheelbaseChange;

	@Column(name = "gross_vehicle_weight_change", nullable = false)
	private Boolean grossVehicleWeightChange;

	@Column(name = "type_freeze_point", nullable = false)
	private Integer typeFreezePoint;
}
