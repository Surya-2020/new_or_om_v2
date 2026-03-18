package com.mercedesbenz.om.common.entity;

import org.hibernate.annotations.Type;

import com.mercedesbenz.om.common.dto.ordertransmission.OrderMatching;
import com.mercedesbenz.om.common.dto.ordertransmission.OrderTransmission;
import com.mercedesbenz.om.common.entity.base.Auditable;
import io.hypersistence.utils.hibernate.type.json.JsonType;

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
@Table(name = "brand_additional_order_info")
public class BrandAdditionalOrderInfo extends Auditable {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Type(JsonType.class)
	@Column(name = "order_transmission", columnDefinition = "json", nullable = false)
	private OrderTransmission orderTransmission;
	
	@OneToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "brand_id", nullable = false, foreignKey = @ForeignKey(name = "brand_additional_info_brand_fk"))
	private Brand brand;
	
	@Type(JsonType.class)
	@Column(name = "order_matching", columnDefinition = "json")
	private OrderMatching orderMatching;

}
