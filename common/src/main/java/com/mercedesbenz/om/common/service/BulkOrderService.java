package com.mercedesbenz.om.common.service;


import java.util.List;
import java.util.Optional;

import org.springframework.web.multipart.MultipartFile;

import com.mercedesbenz.om.common.dto.bulkorder.BulkOrderDto;
import com.mercedesbenz.om.common.dto.session.SessionAlternative;
import com.mercedesbenz.om.common.dto.session.SessionAlternatives;
import com.mercedesbenz.om.common.entity.BulkOrderDetails;
import com.mercedesbenz.om.common.entity.BulkOrderMaster;


public interface BulkOrderService {

	Long processExcel(MultipartFile file, long brandId, String language, String userId);

	List<BulkOrderDetails> getBulkOrderDetailsByMasterId(Long brandId);

	BulkOrderMaster getBulkOrderMasterFromBrandId(Long brandId);

    BulkOrderDto getUploadStatus(Long brandId);

    BulkOrderMaster deleteDetail(Long detailId);

	void processBuildabilityCheck(BulkOrderDetails detail,BulkOrderMaster bulkMaster);

    Long placeBulkOrders(Long brandId);

    Long disableBulkOrderMasterFromBrandId(Long brandId);

    void refreshBuildabilityCheck(List<BulkOrderDetails> bulkDetails);

    Long updateConfigurationId(BulkOrderDetails details, SessionAlternative alternative);

    SessionAlternatives buildabilityCheck(Long detailId);

    Long retrieve(Long detailId);
    
    Optional<BulkOrderMaster>  getBulkOrderMaster(Long brandId);
   
    List<BulkOrderDetails> getBulkOrderDetails(Long masterId);
    
    Boolean isBuildable(BulkOrderMaster bulkOrderMaster) ;
    
    void saveLastBuildabilityCheckDate(BulkOrderMaster bulkOrderMaster);
    
    void populateNotificationAfterBulkOrderPlacement(Long brandId, int bulkMasterId);
    
    Optional<BulkOrderDetails> getBulkDetail(Long detailId);
    
    List<BulkOrderDetails> getBulkOrderDetailsForBuildabilityCheck();
    
    List<BulkOrderDetails> getBulkOrderDetailsForOrderPlacement();

	void processBulkOrderPlacement(BulkOrderDetails detail, BulkOrderMaster bulkMaster);

	BulkOrderDto getOrderStatus(Long brandId, Long masterId);
	
	void saveErrorMessageForOrderPlacement(BulkOrderDetails details, String errorMsg);

	void saveErrorMessageForBuildabilityCheck(BulkOrderDetails details, String msg);

	Optional<BulkOrderMaster> getBulkOrderMasterFromMasterId(Long masterId);
	
	List<Long> getAllUniqueBulkMasterFromDetails();
	
	void setBuildabilityNotificationFlag(BulkOrderMaster bulkMaster);
	
	void setOrderNotificationFlag(BulkOrderMaster bulkMaster);
	
	boolean areAllBulkOrderDetailsInGreen(Long masterId);
	
	long getCountForBulkOrderDetailsProcessed(Long masterId);
	
	long getBulkOrderDetailsCountAndActive(Long masterId);
	
	
}
