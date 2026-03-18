package com.mercedesbenz.om.common.entity;

import static com.mercedesbenz.om.common.util.OmConstants.AFAB_PROCESS_COUNT_INIT_VALUE;
import static java.util.Optional.ofNullable;

import java.time.Instant;
import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonIgnore;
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
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Data
@Entity
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Slf4j
@Table(name = "order_confirmation_request")
public class OrderConfirmationRequest extends Auditable {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "source_of_trigger")
	private String sourceOfTrigger;

	@Column(name = "commission_number")
	private String commissionNumber;

	@Column(name = "afab_status")
	private Boolean afabStatus;

	@Column(name = "delas_status")
	private Boolean delasStatus;

	@Column(name = "cusmes_status")
	private Boolean cusmesStatus;

	@Column(name = "afab_retry_count")
	private Long afabRetryCount;

	@Column(name = "delas_retry_count")
	private Long delasRetryCount;

	@Column(name = "cusmes_retry_count")
	private Long cusmesRetryCount;

	@Column(name = "is_active")
	private Boolean isActive;

	@Column(name = "error_afab")
	private String errorAfab;

	@Column(name = "error_delas")
	private String errorDelas;

	@Column(name = "error_cusmes")
	private String errorCusmes;

	@Column(name = "delas_response_date")
	private Instant delasResponseDate;

	@Column(name = "cusmes_response_date")
	private Instant cusmesResponseDate;

	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, optional = false)
	@JoinColumn(name = "brand_id", nullable = false, foreignKey = @ForeignKey(name = "order_confirmation_brand_fk"))
	private Brand brand;

	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
	@JoinColumn(name = "order_id", foreignKey = @ForeignKey(name = "order_confirmation_order_fk"))
	private Order order;

	@JsonIgnore
	public void incrementAfabSentCount() {
		long previousCount = ofNullable(this.afabRetryCount).orElse(AFAB_PROCESS_COUNT_INIT_VALUE);
		this.afabRetryCount = ++previousCount;
		log.info("Incremented AFAB retry count to {} for order with number: {}", this.afabRetryCount,
				this.commissionNumber);
	}

	@JsonIgnore
	public void incrementDelasSentCount() {
		long previousCount = ofNullable(this.delasRetryCount).orElse(AFAB_PROCESS_COUNT_INIT_VALUE);
		this.delasRetryCount = ++previousCount;
		log.info("Incremented Delas retry count to {} for order with number: {}", this.delasRetryCount,
				this.commissionNumber);
	}

	@JsonIgnore
	public void incrementCusmesSentCount() {
		long previousCount = ofNullable(this.cusmesRetryCount).orElse(AFAB_PROCESS_COUNT_INIT_VALUE);
		this.cusmesRetryCount = ++previousCount;
		log.info("Incremented Cusmes retry count to {} for order with number: {}", this.cusmesRetryCount,
				this.commissionNumber);
	}

}
