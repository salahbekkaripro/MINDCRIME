package fr.miage.mindcrime.moteur.chronologies;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Test d'alibi par insertion (F3) : un suspect pouvait-il glisser un passage sur la scène du crime dans
 * l'emploi du temps qu'il a déclaré ?
 *
 * <p>On insère l'étape « scène du crime, à l'heure exacte » à chacune des k + 1 positions possibles, puis on
 * vérifie chaque suite avec {@link VerificateurEmploiDuTemps} (Dijkstra et arrivée au plus tôt) :</p>
 * <ul>
 *     <li>une insertion compatible : COUPABLE_POSSIBLE ;</li>
 *     <li>toutes les insertions incompatibles : alibi SOLIDE ;</li>
 *     <li>sinon : NON_VERIFIABLE (une information manquante n'innocente personne).</li>
 * </ul>
 * <p>Si l'emploi du temps déclaré est déjà impossible, le suspect ment : il reste COUPABLE_POSSIBLE.
 * Complexité : O(k² · (V + E) log V) pour k étapes.</p>
 */
public class VerificateurAlibi {

    private final VerificateurEmploiDuTemps verificateur;

    public VerificateurAlibi(VerificateurEmploiDuTemps verificateur) {
        this.verificateur = Objects.requireNonNull(verificateur, "verificateur ne peut pas etre null");
    }

    public ResultatAlibi tester(ReseauLieux reseau, EmploiDuTemps declare, SceneDeCrime scene) {
        Objects.requireNonNull(reseau, "reseau ne peut pas etre null");
        Objects.requireNonNull(declare, "declare ne peut pas etre null");
        Objects.requireNonNull(scene, "scene ne peut pas etre null");
        if (!reseau.contient(scene.lieuId())) {
            throw new LieuInconnuException(reseau.id(), scene.lieuId());
        }
        VerificationEmploiDuTemps seul = verificateur.verifier(reseau, declare);
        if (seul.statut() == StatutDeplacement.INCOMPATIBLE) {
            return new ResultatAlibi(StatutAlibi.COUPABLE_POSSIBLE, null,
                    "L'emploi du temps declare est lui-meme impossible (etape " + seul.etapeDecisive()
                            + ") : cet alibi ne peut innocenter personne.");
        }

        boolean incertain = false;
        List<EtapeEmploiDuTemps> etapes = declare.etapes();
        for (int position = 0; position <= etapes.size(); position++) {
            List<EtapeEmploiDuTemps> avecScene = new ArrayList<>(etapes);
            avecScene.add(position, scene.commeEtape());
            VerificationEmploiDuTemps resultat = verificateur.verifierEtapes(reseau, avecScene);
            if (resultat.statut() == StatutDeplacement.COMPATIBLE) {
                return new ResultatAlibi(StatutAlibi.COUPABLE_POSSIBLE, position,
                        "Un passage par " + scene.lieuId() + " a " + scene.heure()
                                + " reste compatible avec l'emploi du temps declare (" + description(position, etapes)
                                + ").");
            }
            incertain |= resultat.statut() == StatutDeplacement.NON_VERIFIABLE;
        }
        // L’insertion entre deux étapes ne couvre pas un crime commis pendant un séjour.
        int crime = scene.heure().toSecondOfDay() / 60;
        for (int i = 0; i < etapes.size(); i++) {
            var e = etapes.get(i);
            if (!e.lieuId().equals(scene.lieuId())) continue;
            int debut = Math.max(e.ouvertureMinutes(), crime - e.dureeSurPlaceMinutes());
            int fin = Math.min(e.fermetureMinutes(), crime);
            if (debut > fin) continue;
            var surPlace = new ArrayList<>(etapes);
            surPlace.set(i, new EtapeEmploiDuTemps(e.lieuId(), java.time.LocalTime.ofSecondOfDay(debut * 60L),
                    java.time.LocalTime.ofSecondOfDay(fin * 60L), e.dureeSurPlaceMinutes()));
            var statut = verificateur.verifierEtapes(reseau, surPlace).statut();
            if (statut == StatutDeplacement.COMPATIBLE) {
                return new ResultatAlibi(StatutAlibi.COUPABLE_POSSIBLE, i,
                        "Le suspect peut être sur place pendant le séjour de l’étape " + (i + 1) + ".");
            }
            incertain |= statut == StatutDeplacement.NON_VERIFIABLE;
        }
        if (incertain) {
            return new ResultatAlibi(StatutAlibi.NON_VERIFIABLE, null,
                    "Aucun passage par " + scene.lieuId() + " a " + scene.heure()
                            + " n'est prouve possible, mais une duree ou une liaison inconnue empeche de l'exclure.");
        }
        return new ResultatAlibi(StatutAlibi.SOLIDE, null,
                "Impossible d'etre a " + scene.lieuId() + " a " + scene.heure()
                        + " en respectant l'emploi du temps declare : alibi solide.");
    }

    private static String description(int position, List<EtapeEmploiDuTemps> etapes) {
        if (position == 0) {
            return "avant " + etapes.getFirst().lieuId();
        }
        if (position == etapes.size()) {
            return "apres " + etapes.getLast().lieuId();
        }
        return "entre " + etapes.get(position - 1).lieuId() + " et " + etapes.get(position).lieuId();
    }
}
