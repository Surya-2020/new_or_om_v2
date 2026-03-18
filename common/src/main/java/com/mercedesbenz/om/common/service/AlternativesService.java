package com.mercedesbenz.om.common.service;

import com.mercedesbenz.om.common.dto.request.ApiV1AlternativesRequest;
import com.mercedesbenz.om.common.dto.response.ApiV1AlternativesResponseElem;
import java.util.List;

public interface AlternativesService {

  List<ApiV1AlternativesResponseElem> alternatives(String customerNumber, ApiV1AlternativesRequest request);

}
