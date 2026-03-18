package com.mercedesbenz.om.common.swagger.paginated;

import com.mercedesbenz.om.common.dto.page.PageableResponse;
import com.mercedesbenz.om.common.dto.response.ApiV1MasterDataResponse;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Paginated response of master data")
public class ApiV1MasterDataResponseSwagger extends PageableResponse<ApiV1MasterDataResponse> {
}
