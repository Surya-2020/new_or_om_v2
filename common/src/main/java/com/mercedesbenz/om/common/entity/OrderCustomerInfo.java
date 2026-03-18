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
@Table(name = "order_customer_info")
public class OrderCustomerInfo extends Auditable {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "language_code", nullable = false, unique = true)
	private String languageCode;

	@Column(name = "bb_use", nullable = false, unique = true)
	private String bbUse;

	@Column(nullable = false, unique = true)
	private String name;

}
