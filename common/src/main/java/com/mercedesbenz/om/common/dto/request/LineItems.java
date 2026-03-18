package com.mercedesbenz.om.common.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LineItems {
    private String lineItem1;
    private String lineItem1NonDiscPrice;
    private String lineItem2;
    private String lineItem2NonDiscPrice;
}
