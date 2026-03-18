package com.mercedesbenz.om.common.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.mercedesbenz.om.common.dto.base.AuditableDto;
import com.mercedesbenz.om.common.enumeration.AbhType;
import com.mercedesbenz.om.common.util.OmConstants;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class ZwangsVerbindungDto {

  private Long id;
  private String abhCode;
  private String mbCode;
  private String description;
  private String customerPrice;
  private String leasingFactor;
  private String bwCode;
  private String bwDescription;
  private Double abhPrice;
  private Double abhPriceExc;
  private Double regieprice;
  private String abhPartner;
  private String address;
  private String offerNumber;
  private String bwfpsCodeDescription;
  private String abhCodeLF;
  private String purchaseNumber;
  private BrandIdDto brand;
  private Boolean active;
  private CodesDto omittedCodes;
  private String baumuster;
  private CodesDto relatedCodes;
  private AbhType abhType;
  private Boolean orderAvailable;
  private String bodybuilderId;
  private String abhId;

  @JsonFormat(pattern = OmConstants.YYYY_MM_DD)
  private LocalDate offerDate;

  @JsonFormat(pattern = OmConstants.YYYY_MM_DD)
  private LocalDate offerValidFrom;

  @JsonFormat(pattern = OmConstants.YYYY_MM_DD)
  private LocalDate offerValidTo;
}
