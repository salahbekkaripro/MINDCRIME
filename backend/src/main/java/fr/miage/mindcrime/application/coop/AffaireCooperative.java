package fr.miage.mindcrime.application.coop;

import fr.miage.mindcrime.moteur.chronologies.EtapeEmploiDuTemps;
import fr.miage.mindcrime.moteur.chronologies.SceneDeCrime;
import fr.miage.mindcrime.moteur.contraintes.NatureDeclaration;

import java.time.LocalTime;
import java.util.List;
import java.util.Objects;

/**
 * Affaire coopérative (F3) : chaque pièce appartient à un rôle et se découvre à un chapitre donné.
 * Le coupable n'en fait pas partie : il reste côté serveur.
 */
public record AffaireCooperative(
        String id,
        String nom,
        String description,
        String reseauId,
        SceneDeCrime scene,
        int chapitres,
        List<SuspectCoop> suspects,
        List<EtapeCoop> etapes,
        List<TemoignageCoop> temoignages
) {

    public record SuspectCoop(String code, String nom) {
    }

    /** Étape de l'emploi du temps déclaré par un suspect, visible par Holmes à partir de {@code chapitre}. */
    public record EtapeCoop(String suspect, int ordre, int chapitre, EtapeEmploiDuTemps etape) {
    }

    /** Témoignage visible par Watson à partir de {@code chapitre}. */
    public record TemoignageCoop(String id, String temoin, String suspect, String lieuId, LocalTime heure,
                                 NatureDeclaration nature, int chapitre) {
    }

    public AffaireCooperative {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(scene, "scene");
        if (chapitres < 1) {
            throw new IllegalArgumentException("Une affaire contient au moins un chapitre");
        }
        suspects = List.copyOf(suspects);
        etapes = List.copyOf(etapes);
        temoignages = List.copyOf(temoignages);
    }

    public boolean contientSuspect(String code) {
        return suspects.stream().anyMatch(s -> s.code().equals(code));
    }
}
