package fr.miage.mindcrime.moteur.chronologies;

import fr.miage.mindcrime.moteur.chronologies.CalculateurTrajet.PolitiqueDureeInconnue;

import java.util.Objects;
import java.util.Optional;

/**
 * Décide si un déplacement déclaré est compatible avec un réseau de lieux.
 *
 * <p>Deux recherches de Dijkstra sont faites :</p>
 * <ol>
 *     <li>trajet <em>prouvé</em> : liaisons de durée connue uniquement. S'il tient dans le temps
 *     disponible, le déplacement est COMPATIBLE ;</li>
 *     <li>borne <em>optimiste</em> : durées inconnues comptées 0. Dans un réseau complet, si même cette
 *     borne dépasse le temps disponible (ou si aucun chemin n'existe), le déplacement est INCOMPATIBLE.</li>
 * </ol>
 * <p>Dans tous les autres cas, le résultat est NON_VERIFIABLE : on ne conclut pas faute d'information.</p>
 */
public class VerificateurDeplacement {

    private final CalculateurTrajet calculateur;

    public VerificateurDeplacement(CalculateurTrajet calculateur) {
        this.calculateur = Objects.requireNonNull(calculateur, "calculateur ne peut pas etre null");
    }

    public VerificationDeplacement verifier(ReseauLieux reseau, DeplacementDeclare deplacement) {
        Objects.requireNonNull(reseau, "reseau ne peut pas etre null");
        Objects.requireNonNull(deplacement, "deplacement ne peut pas etre null");

        int disponible = deplacement.tempsDisponibleMinutes();
        String depart = deplacement.lieuDepart();
        String arrivee = deplacement.lieuArrivee();

        Optional<Trajet> prouve = calculateur.plusCourt(reseau, depart, arrivee, PolitiqueDureeInconnue.IGNORER);
        Optional<Trajet> optimiste = calculateur.plusCourt(reseau, depart, arrivee, PolitiqueDureeInconnue.COMPTER_ZERO);
        Trajet trajetConnu = prouve.orElse(null);
        Integer borne = optimiste.map(Trajet::dureeMinutes).orElse(null);

        if (trajetConnu != null && trajetConnu.dureeMinutes() <= disponible) {
            return new VerificationDeplacement(StatutDeplacement.COMPATIBLE, disponible, trajetConnu, borne,
                    "Le trajet minimal connu dure " + trajetConnu.dureeMinutes() + " min pour "
                            + disponible + " min disponibles.");
        }

        if (optimiste.isEmpty()) {
            if (reseau.complet()) {
                return new VerificationDeplacement(StatutDeplacement.INCOMPATIBLE, disponible, null, null,
                        "Aucun chemin ne relie " + depart + " a " + arrivee + " dans ce reseau complet.");
            }
            return new VerificationDeplacement(StatutDeplacement.NON_VERIFIABLE, disponible, null, null,
                    "Aucun chemin connu entre " + depart + " et " + arrivee
                            + ", mais le reseau est declare incomplet.");
        }

        if (reseau.complet() && borne > disponible) {
            return new VerificationDeplacement(StatutDeplacement.INCOMPATIBLE, disponible, trajetConnu, borne,
                    "Meme au plus court, le trajet dure au moins " + borne + " min pour "
                            + disponible + " min disponibles.");
        }

        String raison;
        if (!reseau.complet() && borne > disponible) {
            raison = "Le trajet le plus court trouve depasse le temps disponible, mais le reseau est declare "
                    + "incomplet : une liaison non listee pourrait etre plus courte.";
        } else if (trajetConnu == null) {
            raison = "Seul un chemin passant par une liaison de duree inconnue relie ces lieux (au moins "
                    + borne + " min pour " + disponible + " min disponibles).";
        } else {
            raison = "Le trajet connu dure " + trajetConnu.dureeMinutes() + " min pour " + disponible
                    + " min disponibles, mais un chemin passant par une liaison de duree inconnue pourrait "
                    + "durer seulement " + borne + " min.";
        }
        return new VerificationDeplacement(StatutDeplacement.NON_VERIFIABLE, disponible, trajetConnu, borne, raison);
    }
}
