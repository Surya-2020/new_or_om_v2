package com.mercedesbenz.om.common.entity;

import com.mercedesbenz.om.common.dto.CodesDto;
import com.mercedesbenz.om.common.entity.base.Auditable;
import com.mercedesbenz.om.common.enumeration.AbhType;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.CascadeType;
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
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Type;

import java.time.LocalDate;


@Data
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "abh_mb_zwangsverbindung")
public class ZwangsVerbindung extends Auditable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "abh_code")
    private String abhCode;
    @Column(name = "mb_code")
    private String mbCode;
    private String description;
    @Column(name = "customer_price")
    private String customerPrice;
    @Column(name = "leasing_factor")
    private String leasingFactor;
    @Column(name = "bw_code")
    private String bwCode;
    @Column(name = "bw_description")
    private String bwDescription;
    @Column(name = "abh_price")
    private Double abhPrice;
    @Column(name = "abh_price_exc")
    private Double abhPriceExc;
    @Column(name = "regieprice")
    private Double regieprice;
    @Column(name = "abh_partner")
    private String abhPartner;
    private String address;
    private String offerNumber;
    private LocalDate offerDate;
    private LocalDate offerValidFrom;
    private LocalDate offerValidTo;
    private String bwfpsCodeDescription;
    @Column(name = "abh_code_lf")
    private String abhCodeLF;
    private String purchaseNumber;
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
            foreignKey = @ForeignKey(name = "abh_mb_zwangsverbindung_brand_fk"))
    private Brand brand;

    @Enumerated(EnumType.STRING)
    private AbhType abhType;

    @Column(name = "order_available")
    private Boolean orderAvailable;

    @Column(name = "abh_id", nullable = false)
    private String abhId;

    public void deactivate() {
        this.active = Boolean.FALSE;
    }
}
