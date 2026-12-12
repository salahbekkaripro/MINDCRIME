package fr.miage.mindcrime.moteur.chronologies;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Affaire autonome de D3-B : des suspects et les emplois du temps qu'ils déclarent sur un réseau.
 * La solution (le menteur) n'en fait pas partie : elle reste côté serveur.
 */
public record AffaireChronometree(
        String id,
        String nom,
        String description,
        String reseauId,
        List<SuspectEmploiDuTemps> suspects
) {

    /** Suspect de l'affaire et emploi du temps qu'il déclare. */
    public record SuspectEmploiDuTemps(String code, String nom, EmploiDuTemps emploiDuTemps) {
        public SuspectEmploiDuTemps {
            Objects.requireNonNull(code, "code ne peut pas etre null");
            Objects.requireNonNull(nom, "nom ne peut pas etre null");
            Objects.requireNonNull(emploiDuTemps, "emploiDuTemps ne peut pas etre null");
        }
    }

    public AffaireChronometree {
        Objects.requireNonNull(id, "id ne peut pas etre null");
        Objects.requireNonNull(nom, "nom ne peut pas etre null");
        Objects.requireNonNull(reseauId, "reseauId ne peut pas etre null");
        suspects = List.copyOf(suspects);
    }

    public Optional<SuspectEmploiDuTemps> suspect(String code) {
        return suspects.stream().filter(s -> s.code().equals(code)).findFirst();
    }
}
