package com.mercedesbenz.om.common.dto.amend;

import com.mercedesbenz.om.common.enumeration.AmendmentSessionOrigin;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AmendOrderRequest {
	
	 @NotEmpty
	 private Long id;
	 
	 @NotEmpty
	 private String externalOrderId;
	 
	 @NotNull
	 private AmendmentSessionOrigin origin;
	 
	 
	 
	 

}
