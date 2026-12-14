package fr.miage.mindcrime.application.coop;

import fr.miage.mindcrime.moteur.chronologies.EmploiDuTemps;
import fr.miage.mindcrime.moteur.chronologies.EtapeEmploiDuTemps;
import fr.miage.mindcrime.moteur.chronologies.ReseauLieux;
import fr.miage.mindcrime.moteur.chronologies.ResultatAlibi;
import fr.miage.mindcrime.moteur.chronologies.StatutAlibi;
import fr.miage.mindcrime.moteur.chronologies.VerificateurAlibi;

import java.util.Comparator;
import java.util.List;

/** Module Holmes : test d'alibi par insertion sur les étapes révélées jusqu'au chapitre courant. */
public class AnalyseHolmes {

    private final VerificateurAlibi alibi;

    public AnalyseHolmes(VerificateurAlibi alibi) {
        this.alibi = alibi;
    }

    public List<ConclusionSuspect> analyser(AffaireCooperative affaire, ReseauLieux reseau, int chapitre) {
        return affaire.suspects().stream().map(s -> {
            List<EtapeEmploiDuTemps> etapes = affaire.etapes().stream()
                    .filter(e -> e.suspect().equals(s.code()) && e.chapitre() <= chapitre)
                    .sorted(Comparator.comparingInt(AffaireCooperative.EtapeCoop::ordre))
                    .map(AffaireCooperative.EtapeCoop::etape)
                    .toList();
            if (etapes.isEmpty()) {
                return new ConclusionSuspect(s.code(), s.nom(), false, StatutAlibi.NON_VERIFIABLE.name(),
                        "Aucun horaire connu pour l'instant.");
            }
            ResultatAlibi r = alibi.tester(reseau, new EmploiDuTemps(etapes), affaire.scene());
            String verdict = r.statut() == StatutAlibi.SOLIDE ? "ALIBI_SOLIDE" : r.statut().name();
            return new ConclusionSuspect(s.code(), s.nom(), r.statut() == StatutAlibi.SOLIDE, verdict, r.motif());
        }).toList();
    }
}
