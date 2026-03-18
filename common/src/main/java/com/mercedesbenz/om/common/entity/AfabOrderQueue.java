package com.mercedesbenz.om.common.entity;

import com.mercedesbenz.om.common.entity.base.Auditable;
import com.mercedesbenz.om.common.enumeration.QueueType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;

import java.time.Instant;

@Data
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "afab_order_queue")
public class AfabOrderQueue extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // TODO ordinal enum type is dangerous and prone to changes of enum -> should be changed to STRING
    @Column(name = "type")
    @Enumerated(value = EnumType.ORDINAL)
    private QueueType type;

    @Column(name = "priority")
    private Long priority;

    @Column(name = "order_id")
    private Long orderId;

    @Column(name = "execution_delay_in_minutes")
    private Integer executionDelayInMinutes;
}
