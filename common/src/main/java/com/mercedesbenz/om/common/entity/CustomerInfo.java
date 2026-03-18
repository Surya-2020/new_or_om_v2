package com.mercedesbenz.om.common.entity;

import com.mercedesbenz.om.common.entity.base.Auditable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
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
@Table(name = "customer_info")
public class CustomerInfo extends Auditable {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "dealer")
	private String dealer;

	@Column(name = "vehicle_usage")
  	private String vehicleUsage;

	@Column(name = "billing_account")
	private String billingAccount;

	@Column(name = "final_destination")
	private String finalDestination;

	@Column(name = "stock_flag")
	private Boolean stockFlag;

	@Column(name = "stock_flc")
	private String stockFlc;

	@Column(name = "stock_vehicle_usage")
	private String stockVehicleUsage;

	@OneToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "brand_id", nullable = false, foreignKey = @ForeignKey(name = "customer_info_brand_fk"))
	private Brand brand;

}
