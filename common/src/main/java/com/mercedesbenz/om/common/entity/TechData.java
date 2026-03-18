package com.mercedesbenz.om.common.entity;

import com.mercedesbenz.om.common.entity.base.Auditable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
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
@Table(name = "tech_data")
public class TechData extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Boolean active;

    @Column(name = "brand_id")
    private Long brandId;

    @Column(name = "customer_model_name")
    private String customerModelName;

    @Column(name = "mcodecs")
    private String mcodecs;

    @Column(name = "modline")
    private String modline;

    @Column(name = "motext1")
    private String motext1;

    @Column(name = "zzliefezeit")
    private String zzliefezeit;

    @Column(name = "purcprice")
    private String purcprice;

    @Column(name = "zznrbbetrag")
    private String zznrbbetrag;

    @Column(name = "zznrbproz")
    private String zznrbproz;

    @Column(name = "zzlf")
    private String zzlf;

    @Column(name = "zzradio")
    private String zzradio;

    @Column(name = "zzrfilter")
    private String zzrfilter;

    @Column(name = "zzmotor")
    private String zzmotor;

    @Column(name = "cubic_capacity")
    private String cubicCapacity;

    @Column(name = "zzzulgewicht")
    private String zzzulgewicht;

    @Column(name = "zzreifen_v")
    private String zzreifenV;

    @Column(name = "zzreifen_h")
    private String zzreifenH;

    @Column(name = "zzstartsto")
    private String zzstartsto;

    @Column(name = "zzkennzzeyltyp")
    private String zzkennzzeyltyp;

    @Column(name = "zzemisswert2")
    private String zzemisswert2;

    @Column(name = "zzpm")
    private String zzpm;

    @Column(name = "zznox")
    private String zznox;

    @Column(name = "zzhc")
    private String zzhc;

    @Column(name = "zznochc")
    private String zznochc;

    @Column(name = "zzco")
    private String zzco;

    @Column(name = "zznmhc")
    private String zznmhc;

    @Column(name = "zzschkl")
    private String zzschkl;

    @Column(name = "zzverbrauch")
    private String zzverbrauch;

    @Column(name = "zztreibstoff_u")
    private String zztreibstoffU;

    @Column(name = "zzverbrauch2")
    private String zzverbrauch2;

    @Column(name = "zztreibstoff2_u")
    private String zztreibstoff2U;

    @Column(name = "zzreichweite2")
    private String zzreichweite2;

    @Column(name = "zzkba_hst")
    private String zzkbaHst;

    @Column(name = "zzkba_mod")
    private String zzkbaMod;

    @Column(name = "zzkba_esn")
    private String zzkbaEsn;

    @Column(name = "zzkba_seg")
    private String zzkbaSeg;

    @Column(name = "zzkba_mreihe")
    private String zzkbaMreihe;

    @Column(name = "zzbaureihe")
    private String zzbaureihe;

    @Column(name = "zzausstatt")
    private String zzausstatt;

    @Column(name = "zzreifenmenge_v")
    private String zzreifenmengeV;

    @Column(name = "zzreifenmenge_h")
    private String zzreifenmengeH;
}
