package fr.miage.mindcrime.infrastructure.persistence.deduction;

import jakarta.persistence.*;

@Entity
@Table(name = "d5_analyse")
class AnalyseEnregistree {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "partie_id", nullable = false) private String partieId;
    @Column(nullable = false) private long revision;
    @Column(nullable = false) private String visibilite;
    @Column(nullable = false, columnDefinition = "text") private String resultat;

    protected AnalyseEnregistree() {}

    AnalyseEnregistree(String partieId, long revision, String visibilite, String resultat) {
        this.partieId = partieId;
        this.revision = revision;
        this.visibilite = visibilite;
        this.resultat = resultat;
    }

    String resultat() { return resultat; }
}
