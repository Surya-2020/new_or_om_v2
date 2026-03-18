package com.mercedesbenz.om.common.entity;

import java.time.ZonedDateTime;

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
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "bulk_order_master")
public class BulkOrderMaster extends Auditable{
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, optional = false)
	@JoinColumn(name = "brand_id", nullable = false, unique = true, foreignKey = @ForeignKey(name = "bulk_order_master_brand_fk"))
	private Brand brand;

	@Column(name = "language")
	private String language;
	
	@Column(name = "last_buildabilitycheck_date")
	private ZonedDateTime lastBuildabilityCheckDate;	
	
	@Column(name="is_active")
	private Boolean isActive;
	
	@Column(name="is_buildability_log")
	private Boolean isbuildabilityLog;
	
	@Column(name="is_orderplacement_log")
	private Boolean isOrderPlacementLog;
	
	@Column(name="is_buildability_notification_sent")
	private Boolean buildabilityNotification;
	
	@Column(name="is_order_notification_sent")
	private Boolean orderNotification;
	
}
