package com.mercedesbenz.om.common.entity;

import com.mercedesbenz.om.common.entity.base.Auditable;
import jakarta.persistence.*;
import lombok.*;

@Data
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "notification")
@EqualsAndHashCode(callSuper = true)
public class Notification extends Auditable {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.EAGER,
          optional = false)
  @JoinColumn(name = "brand_id",
          nullable = false,
          foreignKey = @ForeignKey(name = "notification_brand_fk"))
  private Brand brand;

  @ManyToOne(fetch = FetchType.EAGER, optional = false)
  @JoinColumn(name = "notification_type_id", nullable = false)
  private NotificationType notificationType;

  @Column(name = "reference_number")
  private String referenceNumber;

  @Column(name = "source")
  private String source;

  @Column(name = "notification_category")
  private Integer notificationCategory;
}
