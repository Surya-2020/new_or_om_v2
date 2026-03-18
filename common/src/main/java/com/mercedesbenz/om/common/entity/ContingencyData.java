package com.mercedesbenz.om.common.entity;

import com.mercedesbenz.om.common.dto.contingency.AllocationsDto;
import com.mercedesbenz.om.common.dto.contingency.BasePriceDto;
import com.mercedesbenz.om.common.dto.contingency.ContextDto;
import com.mercedesbenz.om.common.dto.contingency.CustomerInfoDto;
import com.mercedesbenz.om.common.dto.contingency.DealerFittedOptionsDto;
import com.mercedesbenz.om.common.dto.contingency.GCApprovalNumberDto;
import com.mercedesbenz.om.common.dto.contingency.LocalPriceDto;
import com.mercedesbenz.om.common.dto.contingency.OptionsDto;
import com.mercedesbenz.om.common.entity.base.Auditable;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Type;

@Data
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "contingency_data")
@EqualsAndHashCode(callSuper = true)
public class ContingencyData extends Auditable {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "master_data_id")
  private Long masterDataId;

  @Column(name = "deal_number")
  private String dealNumber;

  @Column(name = "fleet_account_no")
  private String fleetAccountNo;

  @Column(name = "model")
  private String model;

  @Column(name = "baumuster")
  private String baumuster;

  @Column(name = "nst")
  private String nst;

  @Column(name = "valid_from")
  private String validFrom;

  @Column(name = "valid_to")
  private String validTo;

  @Column(name = "expected_no_vehicles")
  private Double expectedNoVehicles;

  @Type(JsonType.class)
  @Column(name = "context", columnDefinition = "json")
  private ContextDto context;

  @Type(JsonType.class)
  @Column(name = "base_price", columnDefinition = "json")
  private BasePriceDto basePrice;

  @Type(JsonType.class)
  @Column(name = "local_price", columnDefinition = "json")
  private LocalPriceDto localPrice;

  @Type(JsonType.class)
  @Column(name = "options", columnDefinition = "json")
  private List<OptionsDto> options;

  @Type(JsonType.class)
  @Column(name = "dealer_fitted_options", columnDefinition = "json")
  private List<DealerFittedOptionsDto> dealerFittedOptions;

  @Type(JsonType.class)
  @Column(name = "gc_approval_numbers", columnDefinition = "json")
  private List<GCApprovalNumberDto> gcApprovalNumbers;

  @Type(JsonType.class)
  @Column(name = "customer_info", columnDefinition = "json")
  private CustomerInfoDto customerInfo;

  @Type(JsonType.class)
  @Column(name = "allocations", columnDefinition = "json")
  private List<AllocationsDto> allocations;
}
