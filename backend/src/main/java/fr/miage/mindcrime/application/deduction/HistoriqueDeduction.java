package fr.miage.mindcrime.application.deduction;

import java.util.Optional;

public interface HistoriqueDeduction {
    void enregistrer(String visibilite, AnalyseDeduction analyse);
    Optional<AnalyseDeduction> derniere(String partieId, long revision, String visibilite);
}
