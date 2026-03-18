package com.mercedesbenz.om.common.dto.notification.masterdata;

import com.mercedesbenz.om.common.dto.notification.BrandDto;
import com.mercedesbenz.om.common.entity.Brand;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MasterDataDto {
    private Long id;
    private BrandDto brand;
    private Boolean isValid;
    private Boolean optionalCodeUpdate;
    private LocalDate validTo;

    public MasterDataDto(Long id, Brand brand, Boolean isValid, Boolean optionalCodeUpdate, LocalDate validTo) {
        this.id = id;
        this.brand = BrandDto.builder()
                .id(brand.getId())
                .build();
        this.isValid = isValid;
        this.optionalCodeUpdate = optionalCodeUpdate;
        this.validTo = validTo;
    }
}
