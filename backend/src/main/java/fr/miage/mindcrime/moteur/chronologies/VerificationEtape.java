package fr.miage.mindcrime.moteur.chronologies;

import java.util.Objects;

/**
 * Résultat d'une étape d'un emploi du temps. Les heures sont en minutes depuis minuit ; elles peuvent
 * dépasser 1439 si le trajet fait passer minuit (l'étape est alors forcément hors fenêtre).
 *
 * @param ordre                     position de l'étape, à partir de 1
 * @param statut                    verdict de l'étape
 * @param trajetConnu               plus court trajet de durée connue depuis l'étape précédente, ou {@code null}
 *                                  (première étape ou aucun trajet connu)
 * @param arriveeProuveeMinutes     arrivée au plus tôt prouvée, ou {@code null} si la chaîne prouvée est rompue
 * @param arriveeMinimaleMinutes    borne inférieure de l'arrivée (durées inconnues comptées 0), ou {@code null}
 *                                  si aucun chemin n'existe
 * @param attenteMinutes            attente avant l'ouverture de la fenêtre, selon l'emploi du temps prouvé
 *                                  ({@code null} si non prouvé)
 * @param motif                     explication lisible
 */
public record VerificationEtape(
        int ordre,
        EtapeEmploiDuTemps etape,
        StatutDeplacement statut,
        Trajet trajetConnu,
        Integer arriveeProuveeMinutes,
        Integer arriveeMinimaleMinutes,
        Integer attenteMinutes,
        String motif
) {

    public VerificationEtape {
        Objects.requireNonNull(etape, "etape ne peut pas etre null");
        Objects.requireNonNull(statut, "statut ne peut pas etre null");
        Objects.requireNonNull(motif, "motif ne peut pas etre null");
        if (statut == StatutDeplacement.COMPATIBLE && arriveeProuveeMinutes == null) {
            throw new IllegalArgumentException("Une etape compatible doit avoir une arrivee prouvee");
        }
    }
}
