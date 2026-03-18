package com.mercedesbenz.om.common.entity;

import com.mercedesbenz.om.common.entity.base.Auditable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "notification_setting")
@EqualsAndHashCode(callSuper = true)
public class NotificationSetting extends Auditable {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.EAGER,
          optional = false)
  @JoinColumn(name = "brand_id",
          nullable = false,
          foreignKey = @ForeignKey(name = "notification_setting_brand_fk"))
  private Brand brand;

  @Column(name = "user_id")
  private String userId;

  @ManyToOne(fetch = FetchType.EAGER, optional = false)
  @JoinColumn(name = "notification_type_id", nullable = false)
  private NotificationType notificationType;

  @Column(name = "module")
  private String module;
}
