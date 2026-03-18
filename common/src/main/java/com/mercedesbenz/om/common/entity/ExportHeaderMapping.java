package com.mercedesbenz.om.common.entity;

import java.util.List;

import com.mercedesbenz.om.common.entity.base.Auditable;
import org.hibernate.annotations.Type;

import io.hypersistence.utils.hibernate.type.json.JsonType;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "export_header_mapping")
public class ExportHeaderMapping extends Auditable {

    @Id
    private Long id;

    @Column(name = "export_type", nullable = false)
    private String exportType;

    @Column(name = "dashboard_name", nullable = false)
    private String dashboardName;

    @Type(JsonType.class)
    @Column(name = "header_list", columnDefinition = "json", nullable = false)
    private List<String> headerList;
}
