package fr.miage.mindcrime.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "interrogatoire_declaration")
public class DeclarationEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "partie_id", nullable = false, length = 64)
    private String partieId;

    @Column(name = "suspect_id", nullable = false, length = 32)
    private String suspectId;

    @Column(name = "instant_minutes", nullable = false)
    private int instantMinutes;

    @Column(name = "lieu", length = 32)
    private String lieu;

    @Column(name = "mensonge", nullable = false)
    private boolean mensonge;

    @Column(name = "cree_le", nullable = false)
    private LocalDateTime creeLe;

    protected DeclarationEntity() {
    }

    public DeclarationEntity(String partieId, String suspectId, int instantMinutes, String lieu,
                             boolean mensonge, LocalDateTime creeLe) {
        this.partieId = partieId;
        this.suspectId = suspectId;
        this.instantMinutes = instantMinutes;
        this.lieu = lieu;
        this.mensonge = mensonge;
        this.creeLe = creeLe;
    }

    public Long getId() {
        return id;
    }

    public String getPartieId() {
        return partieId;
    }

    public String getSuspectId() {
        return suspectId;
    }

    public int getInstantMinutes() {
        return instantMinutes;
    }

    public String getLieu() {
        return lieu;
    }

    public boolean isMensonge() {
        return mensonge;
    }

    public LocalDateTime getCreeLe() {
        return creeLe;
    }
}
