package com.mercedesbenz.om.common.entity;

import com.mercedesbenz.om.common.entity.base.Auditable;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.ZonedDateTime;

@Data
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "system_status")
public class SystemStatus extends Auditable{

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "start_datetime", nullable = false)
  private ZonedDateTime startDatetime;

  @Column(name = "end_datetime", nullable = false)
  private ZonedDateTime endDatetime;

  @Column(name = "downtime_prior_message", nullable = false, length = 500)
  private String downtimePriorMessage;

  @Column(name = "downtime_message", nullable = false, length = 500)
  private String downtimeMessage;

  @Column(name = "prior_notice_hours", nullable = false)
  private Integer priorNoticeHours;
}
