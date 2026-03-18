package com.mercedesbenz.om.common.dto;


import com.mercedesbenz.om.common.dto.base.AuditableDto;
import com.mercedesbenz.om.common.dto.request.LineItems;
import com.mercedesbenz.om.common.entity.json.TargetCountry;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.util.List;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class MasterDataDto extends AuditableDto {
    private Long id;
    private String configurationDate;
    private String validFrom;
    private String validTo;
    private Double discountBaseVehicle;
    private Double discountEquipment;
    private String comment;
    private Boolean availableToOrder;
    private Boolean optionalCodeUpdate;
    private List<TargetCountry> targetCountry;
    private Boolean active;
    private Boolean isValid;
    private String lastValidatedOn;
    private Integer type;
    private String name;
    private BigDecimal netPrice;
    private String baumuster;
    private String nst;
    private String customerModelName;
    private String salesReferenceName;
    private Long portfolioId;
    private String dealNumber;
    private List<String> typeRestrictions;
    private String range;
    private Boolean hidden;
    private BrandDto brand;
    private DeliveryLocationDto deliveryLocation;
    private ConfigurationDto configuration;
    private MasterDataDto parentMasterData;
    private List<SessionDto> sessions;
    private LineItems lineItems;
}
