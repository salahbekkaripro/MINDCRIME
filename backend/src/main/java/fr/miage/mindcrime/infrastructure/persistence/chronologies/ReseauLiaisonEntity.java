package fr.miage.mindcrime.infrastructure.persistence.chronologies;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "reseau_liaison")
public class ReseauLiaisonEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reseau_id", nullable = false)
    private ReseauLieuxEntity reseau;

    @Column(name = "lieu_a", nullable = false, length = 32)
    private String lieuA;

    @Column(name = "lieu_b", nullable = false, length = 32)
    private String lieuB;

    @Column(name = "duree_minutes")
    private Integer dureeMinutes;

    protected ReseauLiaisonEntity() {
    }

    public String getLieuA() {
        return lieuA;
    }

    public String getLieuB() {
        return lieuB;
    }

    public Integer getDureeMinutes() {
        return dureeMinutes;
    }
}
