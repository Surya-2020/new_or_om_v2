package com.mercedesbenz.om.common.dto;

import com.mercedesbenz.om.common.dto.abh.AbhInquiry;
import com.mercedesbenz.om.common.enumeration.AbhType;
import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

@Data
@SuperBuilder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class SystemStatusDto {

    private boolean systemDown;
    private String downtimeMessage;
    private boolean systemDownNotice;
    private String downtimePriorMessage;
}
