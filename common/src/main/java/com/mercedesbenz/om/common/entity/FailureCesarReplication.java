package com.mercedesbenz.om.common.entity;

import org.hibernate.annotations.Type;

import com.mercedesbenz.om.common.dto.cesar.OrderReplication;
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

@Data
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "cesar_replication_failure")
public class FailureCesarReplication extends Auditable {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "commission_number")
	private String commissionNumber;

	@Column(name = "customer_order_number")
	private String customerOrderNumber;

	@Type(JsonType.class)
	@Column(name = "cesar_replication_data", columnDefinition = "json")
	private OrderReplication cesarReplicationDto;

	@Column(name = "description", nullable = false)
	private String description;

}
