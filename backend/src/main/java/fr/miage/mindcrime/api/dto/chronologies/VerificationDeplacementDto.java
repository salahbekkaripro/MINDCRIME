package fr.miage.mindcrime.api.dto.chronologies;

import fr.miage.mindcrime.api.dto.LieuDto;
import fr.miage.mindcrime.application.chronologies.VerificationEnregistree;
import fr.miage.mindcrime.moteur.chronologies.DeplacementDeclare;
import fr.miage.mindcrime.moteur.chronologies.ReseauLieux;
import fr.miage.mindcrime.moteur.chronologies.Trajet;
import fr.miage.mindcrime.moteur.chronologies.VerificationDeplacement;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.Function;

/**
 * Résultat d'une vérification renvoyé au joueur.
 *
 * @param trajetMinimal          plus court trajet de durée connue, ou {@code null}
 * @param borneInferieureMinutes durée minimale possible en comptant 0 pour les durées inconnues, ou {@code null}
 */
public record VerificationDeplacementDto(
        long id,
        String partieId,
        String reseauId,
        String suspect,
        String lieuDepart,
        String heureDepart,
        String lieuArrivee,
        String heureArrivee,
        String statut,
        int tempsDisponibleMinutes,
        TrajetDto trajetMinimal,
        Integer borneInferieureMinutes,
        String motif
) {

    private static final DateTimeFormatter HH_MM = DateTimeFormatter.ofPattern("HH:mm");

    public record TrajetDto(List<LieuDto> etapes, int dureeMinutes) {
    }

    /**
     * @param nomDuLieu résout le nom affichable d'un code de lieu (le code lui-même si inconnu)
     */
    public static VerificationDeplacementDto depuisDomaine(VerificationEnregistree v, Function<String, String> nomDuLieu) {
        DeplacementDeclare d = v.deplacement();
        VerificationDeplacement r = v.resultat();
        Trajet t = r.trajetConnu();
        TrajetDto trajet = t == null ? null : new TrajetDto(
                t.etapes().stream().map(code -> new LieuDto(code, nomDuLieu.apply(code))).toList(),
                t.dureeMinutes());
        return new VerificationDeplacementDto(
                v.id(),
                v.partieId(),
                v.reseauId(),
                v.suspect(),
                d.lieuDepart(),
                d.heureDepart().format(HH_MM),
                d.lieuArrivee(),
                d.heureArrivee().format(HH_MM),
                r.statut().name(),
                r.tempsDisponibleMinutes(),
                trajet,
                r.borneInferieureMinutes(),
                r.motif()
        );
    }

    public static Function<String, String> nomsDepuis(ReseauLieux reseau) {
        return code -> reseau.lieu(code).map(l -> l.nom()).orElse(code);
    }
}
