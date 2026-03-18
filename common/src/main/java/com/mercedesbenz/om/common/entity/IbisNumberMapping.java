package com.mercedesbenz.om.common.entity;

import com.mercedesbenz.om.common.entity.base.Auditable;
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

import java.time.LocalDate;

@Data
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "ibis_number_mapping")
public class IbisNumberMapping extends Auditable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "portfolio_model_name")
    private String portfolioModelName;

    @Column(name = "ibis_number")
    private String ibisNumber;

    @Column(name = "valid_from")
    private LocalDate validFrom;

    @Column(name = "valid_to")
    private LocalDate validTo;

    @Column(name = "maximum_vehicle_limit")
    private Integer maximumVehicleLimit;

    @Column(name = "vehicles_left")
    private Integer vehiclesLeft;

    @Column(name = "active")
    private Boolean active;


    @ManyToOne(fetch = FetchType.EAGER,
            cascade = CascadeType.ALL,
            optional = false)
    @JoinColumn(name = "brand_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "ibis_number_mapping_brand_fk"))
    private Brand brand;

    public void deactivate() {
        this.active = Boolean.FALSE;
    }

    public void decrementVehiclesLeft() {
        if (vehiclesLeft != null) {
            vehiclesLeft = vehiclesLeft - 1;
        }
    }
}
