package com.mercedesbenz.om.common.service;

import org.springframework.http.HttpStatus;
import org.springframework.web.multipart.MultipartFile;

public interface StockVehicleCommissionNumberService {
    HttpStatus uploadExcel(MultipartFile file, long brandId);

    void disableAllByBrandId(long brandId);
}
