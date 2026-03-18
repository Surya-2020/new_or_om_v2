package com.mercedesbenz.om.common.entity;

import jakarta.persistence.*;
import lombok.*;

@Data
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "user_notification_view")
public class UserNotificationView {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;


  @Column(name = "brand_id")
  private Long brandId;

  @Column(name = "notification_type_id")
  private Long notificationTypeId;

  @Column(name = "notification_category")
  private Integer notificationCategory;

  @Column(name = "user_id")
  private String userId;

  @Column(name = "count")
  private Integer count;

  @Column(name = "is_read")
  private Boolean isRead;

  @Column(name = "module")
  private String module;
}
