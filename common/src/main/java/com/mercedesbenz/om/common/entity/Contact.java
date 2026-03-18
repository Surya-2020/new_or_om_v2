package com.mercedesbenz.om.common.entity;

import com.mercedesbenz.om.common.entity.base.Auditable;
import com.mercedesbenz.om.common.enumeration.FileType;
import io.hypersistence.utils.hibernate.type.json.JsonBinaryType;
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
import jakarta.validation.constraints.Email;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Type;

@Data
@Entity
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "contact")
public class Contact extends Auditable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "contact_type")
    private String contactType;

    @Column(name = "title")
    private String title;

    @Column(name = "name")
    private String name;

    @Column(name = "street_number")
    private String streetNumber;

    @Column(name = "postal_code")
    private String postalCode;

    @Column(name = "city")
    private String city;

    @Column(name = "country")
    private String country;

    @Email
    @Column(name = "email")
    private String email;

    @Type(JsonBinaryType.class)
    @Column(name = "email_recipient_for", columnDefinition = "jsonb")
    private List<FileType> emailRecipientFor = new ArrayList<>();

    @Column(name = "phone_number")
    private String phoneNumber;

    @Builder.Default
    @Column(name = "active", nullable = false)
    private boolean active = true;

    @ManyToOne(fetch = FetchType.EAGER,
            cascade = CascadeType.ALL,
            optional = false)
    @JoinColumn(name = "brand_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "contact_brand_fk"))
    private Brand brand;

    public void deactivate() {
        this.active = Boolean.FALSE;
    }
}
