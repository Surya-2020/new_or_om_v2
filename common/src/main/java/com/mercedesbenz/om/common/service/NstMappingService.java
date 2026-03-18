package com.mercedesbenz.om.common.service;

import java.util.List;

import com.mercedesbenz.om.common.dto.response.AssignResponse;
import com.mercedesbenz.om.common.entity.NstMapping;

public interface NstMappingService {
	
	List<NstMapping> all(long brandId);
	
	void createOrUpdate(NstMapping dto);
	
	AssignResponse deleteByIds(List<Long> ids);

	List<String> findAllByRealNstAndBaumuster(String nst, String baumster, long brandId);

}
