package com.mercedesbenz.om.common.entity;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.mercedesbenz.om.common.entity.base.Auditable;
import com.mercedesbenz.om.common.entity.enumerated.BulkOrderStatus;
import com.mercedesbenz.om.common.entity.enumerated.ConfigValidationStatus;
import io.hypersistence.utils.hibernate.type.json.JsonBinaryType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Type;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "bulk_order_details")
public class BulkOrderDetails extends Auditable{

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
	@JoinColumn(name = "bulk_order_master_id", nullable = false, foreignKey = @ForeignKey(name = "bulk_order_details_master_fk"))
	private BulkOrderMaster bulkOrderMaster;

	@OneToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "session_id", foreignKey = @ForeignKey(name = "bulk_order_details_session_fk"))
	private Session session;

	@OneToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "portfolio_id", foreignKey = @ForeignKey(name = "bulk_order_details_master_data_fk"))
	private MasterData masterData;

	@Column(name = "requested_delivery_date")
	private LocalDate requestedDeliveryDate;

	@Column(name = "paint")
	private String paint;

	@Type(JsonBinaryType.class)
	@Column(name = "codes", columnDefinition = "jsonb", nullable = false)
	private List<String> codes = new ArrayList<>();

	@OneToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "country_id", foreignKey = @ForeignKey(name = "bulk_order_details_country_fk"))
	private Country country;

	@Column(name = "comment")
	private String comment;

	@Column(name = "external_order_id")
	private String externalOrderId;
	
	@Column(name = "ordering_volume")
	private Integer orderingVolume;

	@Enumerated(EnumType.STRING)
	@Column(name = "status")
	private ConfigValidationStatus validationStatus;

	@Type(JsonBinaryType.class)
	@Column(name = "external_order_ids", columnDefinition = "jsonb")
	private List<String> externalOrderIds = new ArrayList<>();

	@Column(name = "error_msg")
	private String errorMsg;
	
	@Column(name="is_active")
	private Boolean isActive;
	
	@Enumerated(EnumType.STRING)
	@Column(name = "order_status")
	private BulkOrderStatus orderStatus;
	
	@Type(JsonBinaryType.class)
	@Column(name = "order_ids", columnDefinition = "jsonb")
	private List<Long> orderIds = new ArrayList<>();
	
	@Column(name = "pricing_date")
	private LocalDate pricingDate;
	
	@Column(name="delta_weight")
	private Long deltaWeight;
}
