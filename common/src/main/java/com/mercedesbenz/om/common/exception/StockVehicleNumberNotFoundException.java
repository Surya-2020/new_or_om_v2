package com.mercedesbenz.om.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.NOT_FOUND)
public class StockVehicleNumberNotFoundException extends RuntimeException {

    public static final String DEFAULT_MSG = "Stock vehicle number not found in mapping table";

    public StockVehicleNumberNotFoundException() {
        super(DEFAULT_MSG);
    }

}
