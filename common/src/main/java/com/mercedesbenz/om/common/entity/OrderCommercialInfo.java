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
@Table(name = "order_commercial_info")
public class OrderCommercialInfo extends Auditable {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "language_code", nullable = false, unique = true)
	private String languageCode;

	@Column(name = "stock_code", nullable = false, unique = true)
	private String stockCode;

	@Column(nullable = false, unique = true)
	private String name;

}
