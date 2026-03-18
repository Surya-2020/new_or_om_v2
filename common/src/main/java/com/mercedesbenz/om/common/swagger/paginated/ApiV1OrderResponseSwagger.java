package com.mercedesbenz.om.common.swagger.paginated;

import com.mercedesbenz.om.common.dto.page.PageableResponse;
import com.mercedesbenz.om.common.dto.response.ApiV1OrderResponse;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Paginated response of order")
public class ApiV1OrderResponseSwagger extends PageableResponse<ApiV1OrderResponse> {
}
