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
@Table(name = "reseau_lieu")
public class ReseauLieuEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reseau_id", nullable = false)
    private ReseauLieuxEntity reseau;

    @Column(name = "lieu_code", nullable = false, length = 32)
    private String lieuCode;

    @Column(name = "nom", nullable = false, length = 128)
    private String nom;

    protected ReseauLieuEntity() {
    }

    public String getLieuCode() {
        return lieuCode;
    }

    public String getNom() {
        return nom;
    }
}
