package com.mercedesbenz.om.common.dto;

import com.mercedesbenz.om.common.enumeration.FileType;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContactCreateRequest {

  private Long id;
  private String title;
  private String name;
  private String phoneNumber;
  private String email;
  private List<FileType> emailRecipientFor;
  private Long brandId;
}
