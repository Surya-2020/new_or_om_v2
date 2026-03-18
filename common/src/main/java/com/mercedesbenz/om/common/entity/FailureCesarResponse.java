package com.mercedesbenz.om.common.entity;

import org.hibernate.annotations.Type;

import com.mercedesbenz.om.common.dto.cesar.OrderResponse;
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
@Table(name = "cesar_response_failure")
public class FailureCesarResponse extends Auditable{

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "commission_number")
	private String commissionNumber;

	@Column(name = "customer_order_number")
	private String customerOrderNumber;

	@Type(JsonType.class)
	@Column(name = "cesar_response_data", columnDefinition = "json")
	private OrderResponse cesarResponseDto;

	@Column(name = "description", nullable = false)
	private String description;
}
