package fr.miage.mindcrime.moteur.chronologies;

import fr.miage.mindcrime.moteur.chronologies.CalculateurTrajet.PolitiqueDureeInconnue;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Vérifie un emploi du temps complet : Dijkstra entre étapes successives et propagation de l'heure
 * d'arrivée au plus tôt, avec attente possible avant l'ouverture d'une fenêtre.
 *
 * <p><b>Dominance :</b> l'attente étant permise, arriver plus tôt n'empêche jamais la suite ; suivre
 * l'arrivée au plus tôt suffit donc pour décider s'il existe un emploi du temps réalisable.</p>
 *
 * <p>Deux propagations sont menées en parallèle : une <em>prouvée</em> (durées connues seulement) et une
 * <em>optimiste</em> (durées inconnues comptées 0), qui donne une borne inférieure de chaque arrivée.
 * Complexité : O(k · (V + E) log V) pour k étapes.</p>
 */
public class VerificateurEmploiDuTemps {

    private final CalculateurTrajet calculateur;

    public VerificateurEmploiDuTemps(CalculateurTrajet calculateur) {
        this.calculateur = Objects.requireNonNull(calculateur, "calculateur ne peut pas etre null");
    }

    public VerificationEmploiDuTemps verifier(ReseauLieux reseau, EmploiDuTemps emploiDuTemps) {
        Objects.requireNonNull(reseau, "reseau ne peut pas etre null");
        Objects.requireNonNull(emploiDuTemps, "emploiDuTemps ne peut pas etre null");
        return verifierEtapes(reseau, emploiDuTemps.etapes());
    }

    // Une scène insérée par le moteur peut s’ajouter aux vingt étapes saisies par le joueur.
    VerificationEmploiDuTemps verifierEtapes(ReseauLieux reseau, List<EtapeEmploiDuTemps> etapes) {
        for (EtapeEmploiDuTemps etape : etapes) {
            if (!reseau.contient(etape.lieuId())) {
                throw new LieuInconnuException(reseau.id(), etape.lieuId());
            }
        }

        List<VerificationEtape> resultats = new ArrayList<>();
        EtapeEmploiDuTemps premiere = etapes.getFirst();
        Integer prouvee = premiere.ouvertureMinutes();
        Integer minimale = premiere.ouvertureMinutes();
        resultats.add(new VerificationEtape(1, premiere, StatutDeplacement.COMPATIBLE, null, prouvee, minimale, 0,
                "Point de depart de l'emploi du temps."));

        Integer premiereNonVerifiable = null;
        for (int i = 1; i < etapes.size(); i++) {
            EtapeEmploiDuTemps precedente = etapes.get(i - 1);
            EtapeEmploiDuTemps courante = etapes.get(i);
            int ordre = i + 1;

            Optional<Trajet> connu = calculateur.plusCourt(reseau, precedente.lieuId(), courante.lieuId(),
                    PolitiqueDureeInconnue.IGNORER);
            Optional<Trajet> optimiste = calculateur.plusCourt(reseau, precedente.lieuId(), courante.lieuId(),
                    PolitiqueDureeInconnue.COMPTER_ZERO);

            Integer arriveeProuvee = (prouvee != null && connu.isPresent())
                    ? depart(prouvee, precedente) + connu.get().dureeMinutes() : null;
            // minimale est null seulement dans un réseau incomplet sans chemin : plus aucune borne n'est connue.
            Integer arriveeMinimale = (minimale != null && optimiste.isPresent())
                    ? depart(minimale, precedente) + optimiste.get().dureeMinutes() : null;
            int fermeture = courante.fermetureMinutes();

            VerificationEtape resultat;
            if (arriveeMinimale == null || arriveeMinimale > fermeture) {
                if (reseau.complet()) {
                    String raison = arriveeMinimale == null
                            ? "Aucun chemin ne relie " + precedente.lieuId() + " a " + courante.lieuId() + "."
                            : "Arrivee au plus tot a " + heure(arriveeMinimale) + ", apres la fin de la fenetre ("
                            + heure(fermeture) + ").";
                    resultats.add(new VerificationEtape(ordre, courante, StatutDeplacement.INCOMPATIBLE,
                            connu.orElse(null), arriveeProuvee, arriveeMinimale, null, raison));
                    int restantes = etapes.size() - ordre;
                    return new VerificationEmploiDuTemps(StatutDeplacement.INCOMPATIBLE, resultats, ordre, restantes,
                            "Emploi du temps impossible a l'etape " + ordre + " (" + courante.lieuId() + ") : " + raison);
                }
                resultat = new VerificationEtape(ordre, courante, StatutDeplacement.NON_VERIFIABLE, connu.orElse(null),
                        null, arriveeMinimale, null,
                        "Aucun trajet connu n'arrive a temps, mais le reseau est declare incomplet.");
                prouvee = null;
            } else if (arriveeProuvee != null && arriveeProuvee <= fermeture) {
                int attente = Math.max(0, courante.ouvertureMinutes() - arriveeProuvee);
                resultat = new VerificationEtape(ordre, courante, StatutDeplacement.COMPATIBLE, connu.orElse(null),
                        arriveeProuvee, arriveeMinimale, attente,
                        "Arrivee a " + heure(arriveeProuvee) + " dans la fenetre " + heure(courante.ouvertureMinutes())
                                + "-" + heure(fermeture) + (attente > 0 ? ", puis " + attente + " min d'attente." : "."));
                prouvee = arriveeProuvee;
            } else {
                String raison = prouvee == null
                        ? "Une etape precedente n'est pas prouvee ; au mieux, arrivee a " + heure(arriveeMinimale) + "."
                        : connu.isEmpty()
                        ? "Seul un chemin de duree inconnue relie ces lieux (au mieux, arrivee a "
                        + heure(arriveeMinimale) + ")."
                        : "Le trajet connu arrive a " + heure(arriveeProuvee) + ", trop tard, mais une liaison de duree "
                        + "inconnue permettrait d'arriver des " + heure(arriveeMinimale) + ".";
                resultat = new VerificationEtape(ordre, courante, StatutDeplacement.NON_VERIFIABLE, connu.orElse(null),
                        null, arriveeMinimale, null, raison);
                prouvee = null;
            }
            if (resultat.statut() == StatutDeplacement.NON_VERIFIABLE && premiereNonVerifiable == null) {
                premiereNonVerifiable = ordre;
            }
            resultats.add(resultat);
            minimale = arriveeMinimale;
        }

        if (premiereNonVerifiable == null) {
            return new VerificationEmploiDuTemps(StatutDeplacement.COMPATIBLE, resultats, null, 0,
                    "Toutes les etapes sont realisables avec les durees connues.");
        }
        return new VerificationEmploiDuTemps(StatutDeplacement.NON_VERIFIABLE, resultats, premiereNonVerifiable, 0,
                "Aucune etape n'est prouvee impossible, mais l'etape " + premiereNonVerifiable
                        + " depend d'une information manquante.");
    }

    /** Heure de départ d'une étape : on attend l'ouverture de la fenêtre si l'on arrive en avance. */
    private static int depart(int arrivee, EtapeEmploiDuTemps etape) {
        return Math.max(arrivee, etape.ouvertureMinutes()) + etape.dureeSurPlaceMinutes();
    }

    static String heure(int minutes) {
        return String.format("%02d:%02d", minutes / 60, minutes % 60);
    }
}
