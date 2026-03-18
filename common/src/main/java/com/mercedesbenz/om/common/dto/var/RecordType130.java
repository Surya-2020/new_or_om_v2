package com.mercedesbenz.om.common.dto.var;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class RecordType130 extends BaseRecord {
	@JsonProperty("s5_Currency_Key")
	private String s5_Currency_Key;
	@JsonProperty("s6_Sum_package_discounts")
	private Double s6_Sum_package_discounts;
	@JsonProperty("s7_Sum_factory_discounts")
	private Double s7_Sum_factory_discounts;
	@JsonProperty("s8_Sum_customer_discounts")
	private Double s8_Sum_customer_discounts;
	@JsonProperty("s9_Factory_selling_price")
	private Double s9_Factory_selling_price;
	@JsonProperty("s10_Vehicle_price")
	private Double s10_Vehicle_price;
	@JsonProperty("s11_Sum_additional_costs")
	private Double s11_Sum_additional_costs;
	@JsonProperty("s12_Destination_charge")
	private Double s12_Destination_charge;
	@JsonProperty("s13_Order_price")
	private Double s13_Order_price;
	@JsonProperty("s14_Amount_of_tax_or_depot")
	private Double s14_Amount_of_tax_or_depot;
	@JsonProperty("s15_Final_amount_of_invoicing")
	private Double s15_Final_amount_of_invoicing;
	@JsonProperty("s16_Controlled_absolute_direct_value")
	private Double s16_Controlled_absolute_direct_value;
	@JsonProperty("s17_Calculated_relative_direct_value")
	private Double s17_Calculated_relative_direct_value;

}
