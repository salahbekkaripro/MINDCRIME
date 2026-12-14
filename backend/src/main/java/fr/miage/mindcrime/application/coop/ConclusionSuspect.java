package fr.miage.mindcrime.application.coop;

/**
 * Conclusion d'un rôle sur un suspect, avec les seules pièces de ce rôle.
 *
 * @param ecarte  vrai si les pièces du rôle prouvent que le suspect n'a pas pu commettre le crime
 * @param verdict libellé court (ALIBI_SOLIDE, COUPABLE_POSSIBLE, NON_VERIFIABLE, ECARTE_PAR_TEMOIGNAGE…)
 */
public record ConclusionSuspect(String suspect, String nom, boolean ecarte, String verdict, String motif) {
}
