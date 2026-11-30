package fr.miage.mindcrime.moteur.chronologies;

import java.util.Objects;
import java.util.Optional;

/**
 * Résultat de vérification d'un déplacement déclaré.
 *
 * @param statut                 compatible, incompatible ou non vérifiable
 * @param tempsDisponibleMinutes temps écoulé entre départ et arrivée déclarés
 * @param trajetConnu            plus court trajet dont toutes les durées sont connues, ou {@code null} s'il n'en existe pas
 * @param borneInferieureMinutes durée minimale possible en comptant 0 pour les durées inconnues, ou {@code null}
 *                               si aucun chemin n'existe
 * @param motif                  explication lisible, sans désignation de coupable
 */
public record VerificationDeplacement(
        StatutDeplacement statut,
        int tempsDisponibleMinutes,
        Trajet trajetConnu,
        Integer borneInferieureMinutes,
        String motif
) {

    public VerificationDeplacement {
        Objects.requireNonNull(statut, "statut ne peut pas etre null");
        Objects.requireNonNull(motif, "motif ne peut pas etre null");
        if (statut == StatutDeplacement.COMPATIBLE && trajetConnu == null) {
            throw new IllegalArgumentException("Un deplacement compatible doit etre justifie par un trajet connu");
        }
    }

    public Optional<Trajet> trajetConnuOptionnel() {
        return Optional.ofNullable(trajetConnu);
    }
}
