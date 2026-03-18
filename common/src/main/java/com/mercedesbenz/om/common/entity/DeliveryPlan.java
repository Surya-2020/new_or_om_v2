package com.mercedesbenz.om.common.entity;

import static jakarta.persistence.CascadeType.DETACH;
import static jakarta.persistence.CascadeType.MERGE;
import static jakarta.persistence.CascadeType.REFRESH;
import static jakarta.persistence.CascadeType.REMOVE;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.mercedesbenz.om.common.entity.base.Auditable;
import com.mercedesbenz.om.common.entity.enumerated.DeliveryPlanStatus;
import com.mercedesbenz.om.common.entity.enumerated.DeliveryPlanType;
import com.mercedesbenz.om.common.entity.json.MonthlyPlannedVolume;
import com.mercedesbenz.om.common.entity.json.VehicleRequest;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Month;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Type;

@Data
@Entity
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "delivery_plan")
public class DeliveryPlan extends Auditable {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Enumerated(EnumType.STRING)
  @Column(name = "status")
  private DeliveryPlanStatus status;

  @Column(name = "year", nullable = false)
  private int year;

  @Column(name = "saved_date")
  private ZonedDateTime savedDate;

  @Column(name = "submitted_date")
  private ZonedDateTime submittedDate;

  @Column(name = "approval_date")
  private ZonedDateTime approvalDate;

  @Column(name = "changed_date")
  private ZonedDateTime changedDate;

  @Enumerated(EnumType.STRING)
  @Column(name = "type")
  private DeliveryPlanType type;

  @Type(JsonType.class)
  @Column(name = "vehicle_request", columnDefinition = "json", nullable = false)
  private List<VehicleRequest> vehicleRequest = new ArrayList<>();

  @Column(name = "comment")
  private String comment;

  @Builder.Default
  @Column(name = "new_sales_types_available", nullable = false)
  private boolean newSalesTypesAvailable = false;

  @Builder.Default
  @Column(name = "reviewed", nullable = false)
  private boolean reviewed = true;

  @ManyToOne(fetch = FetchType.EAGER,
      cascade = {
          MERGE,
          REMOVE,
          REFRESH,
          DETACH
      },
      optional = false)
  @JoinColumn(name = "brand_id",
      nullable = false,
      foreignKey = @ForeignKey(name = "delivery_plan_brand_fk"))
  private Brand brand;

  @JsonIgnore
  public void reset() {
    this.id = null;
  }

  @JsonIgnore
  public List<VehicleRequest> getVehicleRequest() {
    return Optional.ofNullable(vehicleRequest)
                   .orElse(Collections.emptyList());
  }

  @JsonIgnore
  public DeliveryPlan update(DeliveryPlanStatus status, List<VehicleRequest> request) {
    var now = ZonedDateTime.now();
    var month = now.getMonth();

    this.reset();

    if (this.vehicleRequest.size() != request.size()) {
      throw new IllegalArgumentException("Vehicle requests must not be different!");
    }

    request.forEach(vehicleRequestIncome -> this.vehicleRequest.forEach(vehicleRequest -> {
      if (vehicleRequest.getMasterDataId() == vehicleRequestIncome.getMasterDataId()) {
        if (status == DeliveryPlanStatus.APPROVED) {
          this.handleApproval(now, month, vehicleRequest, vehicleRequestIncome);
        } else {
          this.handleOtherStatuses(status, now, vehicleRequest, vehicleRequestIncome);
        }
      }
    }));

    return this;
  }

  @JsonIgnore
  private void handleApproval(ZonedDateTime now, Month month, VehicleRequest vehicleRequest,
      VehicleRequest vehicleRequestIncome) {
    if (!this.areMonthlyPlannedVolumesEqual(vehicleRequest, vehicleRequestIncome)) {
      throw new IllegalArgumentException("Monthly Planned Volumes must not be different!");
    }

    IntStream.range(0, vehicleRequestIncome.getMonthlyPlannedVolumes()
                                           .size())
             .forEach(j -> {
               var mpv = vehicleRequest.getMonthlyPlannedVolumes()
                                       .get(j);
               var mpvIncome = vehicleRequestIncome.getMonthlyPlannedVolumes()
                                                   .get(j);
               this.setMpvProperties(mpv, mpvIncome, now.getYear(), month, j);
             });

    this.approvalDate = now;
    this.status = DeliveryPlanStatus.APPROVED;
    this.reviewed = false;
  }

  @JsonIgnore
  private void handleOtherStatuses(DeliveryPlanStatus status, ZonedDateTime now,
      VehicleRequest vehicleRequest, VehicleRequest vehicleRequestIncome) {
    if (status == DeliveryPlanStatus.SAVED) {
      this.savedDate = now;
    } else if (status == DeliveryPlanStatus.SENT) {
      this.submittedDate = now;
      this.reviewed = false;
    } else if (status == DeliveryPlanStatus.CHANGED) {
      this.changedDate = now;
    }

    this.status = status;

    vehicleRequest.setMonthlyPlannedVolumes(vehicleRequestIncome.getMonthlyPlannedVolumes());
    vehicleRequest.setAnnualPlannedVolumes(vehicleRequestIncome.getAnnualPlannedVolumes());
    vehicleRequest.setHoldingPeriod(vehicleRequestIncome.getHoldingPeriod());
  }

  @JsonIgnore
  private boolean areMonthlyPlannedVolumesEqual(VehicleRequest vehicleRequest,
      VehicleRequest vehicleRequestIncome) {
    return vehicleRequest.getMonthlyPlannedVolumes()
                         .size() == vehicleRequestIncome.getMonthlyPlannedVolumes()
                                                        .size();
  }

  @JsonIgnore
  private void setMpvProperties(MonthlyPlannedVolume mpv, MonthlyPlannedVolume mpvIncome,
      int currentYear, Month currentMonth, int monthIndex) {
    mpv.setPdi(mpvIncome.getPdi());
    mpv.setVolume(mpvIncome.getVolume());
    mpv.setApproved(
        this.year < currentYear || (year == currentYear && monthIndex < currentMonth.getValue()));
  }

  @JsonIgnore
  public boolean isApproved() {
    return this.status == DeliveryPlanStatus.APPROVED || this.approvalDate != null;
  }
}
