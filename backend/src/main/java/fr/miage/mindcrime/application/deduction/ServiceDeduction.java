package fr.miage.mindcrime.application.deduction;

import fr.miage.mindcrime.moteur.deduction.MoteurDeduction;
import java.util.Optional;

public final class ServiceDeduction {
    private final HistoriqueDeduction historique;

    public ServiceDeduction(HistoriqueDeduction historique) {
        this.historique = historique;
    }

    public AnalyseDeduction analyser(SourcePartieDeduction.Contexte contexte) {
        var resultat = new MoteurDeduction(contexte.evaluateurs()).analyser(contexte.requete());
        var analyse = AnalyseDeduction.depuis(resultat);
        historique.enregistrer(contexte.visibilite(), analyse);
        return analyse;
    }

    public Optional<AnalyseDeduction> consulter(SourcePartieDeduction.Contexte contexte) {
        return historique.derniere(contexte.requete().partieId(), contexte.requete().revision(), contexte.visibilite());
    }
}
