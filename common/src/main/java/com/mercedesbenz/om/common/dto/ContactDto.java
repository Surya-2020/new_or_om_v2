package com.mercedesbenz.om.common.dto;

import com.mercedesbenz.om.common.dto.base.AuditableDto;
import com.mercedesbenz.om.common.enumeration.FileType;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class ContactDto extends AuditableDto {

  private Long id;
  private String contactType;
  private String title;
  private String name;
  private String streetNumber;
  private String postalCode;
  private String city;
  private String country;
  private String email;
  private List<FileType> emailRecipientFor;
  private String phoneNumber;
  private Boolean active;
  private BrandDto brand;
}
