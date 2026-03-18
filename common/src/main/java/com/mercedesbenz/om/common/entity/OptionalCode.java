package com.mercedesbenz.om.common.entity;

import com.mercedesbenz.om.common.dto.CodesDto;
import com.mercedesbenz.om.common.entity.base.Auditable;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.CascadeType;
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
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Type;


@Data
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "optional_code_mapping")
public class OptionalCode extends Auditable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String mbOptionalCode;
    private String bwfpsCode;
    private String bwfpsCodeDescription;
    private Boolean active;
    private String baumuster;

    @Type(JsonType.class)
    @Column(name = "omitted_codes", columnDefinition = "json")
    private CodesDto omittedCodes;

    @Type(JsonType.class)
    @Column(name = "related_codes", columnDefinition = "json")
    private CodesDto relatedCodes;

    @ManyToOne(fetch = FetchType.EAGER,
            cascade = CascadeType.ALL,
            optional = false)
    @JoinColumn(name = "brand_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "optional_code_mapping_brand_fk"))
    private Brand brand;
}
