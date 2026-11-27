package com.klinikpro.model;

import jakarta.persistence.*;

/** MODEL: hasil pemeriksaan dokter untuk satu janji temu, dipetakan ke tabel "rekam_medis". */
@Entity
@Table(name = "rekam_medis")
public class RekamMedis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @OneToOne
    @JoinColumn(name = "janji_id")
    private Janji janji;

    private String keluhan;
    private String diagnosis;
    private String tindakan;
    private String catatan;

    protected RekamMedis() {
    }

    public RekamMedis(Janji janji, String keluhan, String diagnosis, String tindakan, String catatan) {
        this.janji = janji;
        this.keluhan = keluhan;
        this.diagnosis = diagnosis;
        this.tindakan = tindakan;
        this.catatan = catatan;
    }

    public Integer getId() { return id; }
    public Janji getJanji() { return janji; }
    public String getKeluhan() { return keluhan == null ? "" : keluhan; }
    public String getDiagnosis() { return diagnosis == null ? "" : diagnosis; }
    public String getTindakan() { return tindakan == null ? "" : tindakan; }
    public String getCatatan() { return catatan == null ? "" : catatan; }
}
