package com.mercedesbenz.om.common.entity;

import com.mercedesbenz.om.common.entity.base.Auditable;
import jakarta.persistence.*;
import lombok.*;

@Data
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "user_notification")
@EqualsAndHashCode(callSuper = true)
public class UserNotification extends Auditable {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.EAGER,
          optional = false)
  @JoinColumn(name = "brand_id",
          nullable = false,
          foreignKey = @ForeignKey(name = "user_notification_brand_fk"))
  private Brand brand;

  @ManyToOne(fetch = FetchType.EAGER, optional = false)
  @JoinColumn(name = "notification_type_id", nullable = false)
  private NotificationType notificationType;

  @Column(name = "user_id")
  private String userId;

  @Column(name = "count")
  private Integer count;

  @Column(name = "is_read")
  private Boolean isRead;

  @Column(name = "module")
  private String module;
  
  @Column(name="unique_id")
  private Long uniqueId;
}
