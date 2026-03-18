package com.mercedesbenz.om.common.entity;

import com.mercedesbenz.om.common.dto.abh.AbhInquiry;
import com.mercedesbenz.om.common.entity.base.Auditable;
import com.mercedesbenz.om.common.enumeration.AbhType;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Type;

@Data
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "abh_scope")
public class AbhScope extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_id", nullable = false)
    private Long orderId;

    @Column(name = "gc_approval_number", nullable = false)
    private String gcApprovalNumber;

    @Type(JsonType.class)
    @Column(name = "inquiry", columnDefinition = "json", nullable = false)
    private AbhInquiry inquiry;

    @Column(name = "abh_id", nullable = false)
    private String abhId;

    @Column(name = "abh_name")
    private String abhName;
    
    @Enumerated(EnumType.STRING)
    private AbhType abhType;
}
