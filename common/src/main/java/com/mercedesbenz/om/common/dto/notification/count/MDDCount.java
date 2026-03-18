package com.mercedesbenz.om.common.dto.notification.count;

import com.mercedesbenz.om.common.dto.notification.masterdata.MasterDataDto;
import com.mercedesbenz.om.common.entity.MasterData;
import lombok.Data;

import java.time.LocalDate;

import static java.util.Objects.nonNull;

@Data
public class MDDCount {
    private Integer notExecuted;
    private Integer notSuccessful;
    private Integer validityEnds;
    private Boolean optionalCodeUpdate;
    private Integer typeChange;
    private Integer configurationChange;
    public MDDCount() {
        this.notExecuted = 0;
        this.notSuccessful = 0;
        this.validityEnds = 0;
        this.optionalCodeUpdate = false;
        this.typeChange = 0;
        this.configurationChange = 0;
    }

    public void process(MasterDataDto masterData) {
        Boolean isValid = masterData.getIsValid();
        Boolean codeUpdate = masterData.getOptionalCodeUpdate();
        if(isValid == null) {
            // Case 1
            notExecuted++;
        } else {
            if(!isValid) {
                // Case 2
                notSuccessful++;
            } else {
                // Case 3
                if(codeUpdate != null && codeUpdate) {
                    optionalCodeUpdate = true;
                }
            }
        }

        // Case 4
        var today = LocalDate.now();
        var validTo = masterData.getValidTo();
        if(!validTo.isBefore(today) && !validTo.isAfter(today.plusDays(30))) {
            validityEnds++;
        }
    }
    
    public void addConfigChangeCount(Integer count) {
		this.configurationChange = count;

	}

	public void addTypeChangeCount(Integer count) {
		this.typeChange = count;
		
	}
}
