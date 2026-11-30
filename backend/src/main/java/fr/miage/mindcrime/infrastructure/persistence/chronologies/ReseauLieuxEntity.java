package fr.miage.mindcrime.infrastructure.persistence.chronologies;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "reseau_lieux")
public class ReseauLieuxEntity {

    @Id
    @Column(name = "id", length = 64)
    private String id;

    @Column(name = "nom", nullable = false, length = 128)
    private String nom;

    @Column(name = "complet", nullable = false)
    private boolean complet;

    @OneToMany(mappedBy = "reseau", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("lieuCode ASC")
    private List<ReseauLieuEntity> lieux = new ArrayList<>();

    @OneToMany(mappedBy = "reseau", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<ReseauLiaisonEntity> liaisons = new ArrayList<>();

    protected ReseauLieuxEntity() {
    }

    public String getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public boolean isComplet() {
        return complet;
    }

    public List<ReseauLieuEntity> getLieux() {
        return lieux;
    }

    public List<ReseauLiaisonEntity> getLiaisons() {
        return liaisons;
    }
}
