package fr.miage.mindcrime.infrastructure.persistence.chronologies;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "verification_deplacement")
public class VerificationDeplacementEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "partie_id", nullable = false, length = 64)
    private String partieId;

    @Column(name = "reseau_id", nullable = false, length = 64)
    private String reseauId;

    @Column(name = "suspect", length = 128)
    private String suspect;

    @Column(name = "lieu_depart", nullable = false, length = 32)
    private String lieuDepart;

    @Column(name = "heure_depart", nullable = false)
    private LocalTime heureDepart;

    @Column(name = "lieu_arrivee", nullable = false, length = 32)
    private String lieuArrivee;

    @Column(name = "heure_arrivee", nullable = false)
    private LocalTime heureArrivee;

    @Column(name = "statut", nullable = false, length = 32)
    private String statut;

    @Column(name = "temps_disponible_minutes", nullable = false)
    private int tempsDisponibleMinutes;

    @Column(name = "trajet_connu", length = 512)
    private String trajetConnu;

    @Column(name = "duree_trajet_connu")
    private Integer dureeTrajetConnu;

    @Column(name = "borne_inferieure_minutes")
    private Integer borneInferieureMinutes;

    @Column(name = "motif", nullable = false, length = 512)
    private String motif;

    @Column(name = "cree_le", nullable = false)
    private LocalDateTime creeLe;

    protected VerificationDeplacementEntity() {
    }

    @SuppressWarnings("java:S107") // une colonne par paramètre : constructeur de persistance
    public VerificationDeplacementEntity(
            String partieId, String reseauId, String suspect,
            String lieuDepart, LocalTime heureDepart, String lieuArrivee, LocalTime heureArrivee,
            String statut, int tempsDisponibleMinutes, String trajetConnu, Integer dureeTrajetConnu,
            Integer borneInferieureMinutes, String motif, LocalDateTime creeLe
    ) {
        this.partieId = partieId;
        this.reseauId = reseauId;
        this.suspect = suspect;
        this.lieuDepart = lieuDepart;
        this.heureDepart = heureDepart;
        this.lieuArrivee = lieuArrivee;
        this.heureArrivee = heureArrivee;
        this.statut = statut;
        this.tempsDisponibleMinutes = tempsDisponibleMinutes;
        this.trajetConnu = trajetConnu;
        this.dureeTrajetConnu = dureeTrajetConnu;
        this.borneInferieureMinutes = borneInferieureMinutes;
        this.motif = motif;
        this.creeLe = creeLe;
    }

    public Long getId() {
        return id;
    }

    public String getPartieId() {
        return partieId;
    }

    public String getReseauId() {
        return reseauId;
    }

    public String getSuspect() {
        return suspect;
    }

    public String getLieuDepart() {
        return lieuDepart;
    }

    public LocalTime getHeureDepart() {
        return heureDepart;
    }

    public String getLieuArrivee() {
        return lieuArrivee;
    }

    public LocalTime getHeureArrivee() {
        return heureArrivee;
    }

    public String getStatut() {
        return statut;
    }

    public int getTempsDisponibleMinutes() {
        return tempsDisponibleMinutes;
    }

    public String getTrajetConnu() {
        return trajetConnu;
    }

    public Integer getDureeTrajetConnu() {
        return dureeTrajetConnu;
    }

    public Integer getBorneInferieureMinutes() {
        return borneInferieureMinutes;
    }

    public String getMotif() {
        return motif;
    }

    public LocalDateTime getCreeLe() {
        return creeLe;
    }
}
