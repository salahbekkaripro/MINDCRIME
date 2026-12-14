package fr.miage.mindcrime.moteur.contraintes;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BooleanSupplier;

/** Suppressions successives sur un contexte fixe ; au plus m + 1 appels pour m candidats. */
public final class ExtracteurNoyauMinimal {
    private final VerificateurCoherenceDomaines verificateur;

    public ExtracteurNoyauMinimal() { this(new VerificateurCoherenceDomaines()); }

    public ExtracteurNoyauMinimal(VerificateurCoherenceDomaines verificateur) {
        if (verificateur == null) throw new ErreurContratAnalyse("Le vérificateur est obligatoire.");
        this.verificateur = verificateur;
    }

    /** La limite d'entrée du vérificateur borne naturellement le travail à n + 1 appels. */
    public ResultatExtraction extraire(InstantaneContraintes instantane) {
        return extraire(instantane, Integer.MAX_VALUE, Integer.MAX_VALUE, () -> false);
    }

    /** Budgets en appels et contraintes par appel, distincts d'un délai CPU. Zéro est un budget valide. */
    public ResultatExtraction extraire(InstantaneContraintes instantane, int budgetAppels,
                                       int budgetContraintesParAppel, BooleanSupplier annulation) {
        if (budgetAppels < 0 || budgetContraintesParAppel < 0 || annulation == null) {
            throw new ErreurContratAnalyse("Budgets ou contrôle d'annulation invalides.");
        }
        var contexte = verificateur.preparer(instantane);
        var controle = new Controle(contexte, budgetAppels, budgetContraintesParAppel, annulation);
        var ordre = new ArrayList<>(contexte.declarations().keySet());
        ordre.sort(Comparator.comparing(UUID::toString));
        if (ordre.isEmpty()) {
            return controle.resultat(contexte.nonExploitables().isEmpty()
                    ? StatutExtraction.AUCUN_NOYAU : StatutExtraction.NON_VERIFIABLE, List.of());
        }
        var decision = controle.verifier(ordre);
        if (decision == DecisionCoherence.INDETERMINE) {
            return controle.resultat(StatutExtraction.INTERROMPUE, List.of());
        }
        if (decision == DecisionCoherence.SAT) {
            return controle.resultat(StatutExtraction.AUCUN_NOYAU, List.of());
        }
        var groupe = new ArrayList<>(ordre);
        for (var id : ordre) {
            var candidat = new ArrayList<>(groupe);
            candidat.remove(id);
            var verdict = controle.verifier(candidat);
            if (verdict == DecisionCoherence.INDETERMINE) {
                return controle.resultat(StatutExtraction.INTERROMPUE, List.of());
            }
            if (verdict == DecisionCoherence.UNSAT) groupe = candidat;
        }
        var noyau = groupe.stream().map(contexte.declarations()::get).toList();
        return controle.resultat(StatutExtraction.NOYAU_TROUVE, noyau);
    }

    /** État strictement local à une extraction ; aucune conservation entre requêtes. */
    private final class Controle {
        private final ContexteVerification contexte;
        private final int budgetAppels;
        private final int budgetContraintes;
        private final BooleanSupplier annulation;
        private int nombreAppels;
        private Optional<ResultatExtraction.CauseInterruption> cause = Optional.empty();

        private Controle(ContexteVerification contexte, int budgetAppels, int budgetContraintes,
                          BooleanSupplier annulation) {
            this.contexte = contexte;
            this.budgetAppels = budgetAppels;
            this.budgetContraintes = budgetContraintes;
            this.annulation = annulation;
        }

        private DecisionCoherence verifier(List<UUID> selection) {
            if (Thread.currentThread().isInterrupted() || annulation.getAsBoolean()) {
                cause = Optional.of(ResultatExtraction.CauseInterruption.ANNULATION);
                return DecisionCoherence.INDETERMINE;
            }
            if (nombreAppels >= budgetAppels) {
                cause = Optional.of(ResultatExtraction.CauseInterruption.LIMITE_APPELS);
                return DecisionCoherence.INDETERMINE;
            }
            nombreAppels++;
            var resultat = verificateur.verifier(contexte, selection, budgetContraintes, annulation);
            if (resultat.decision() == DecisionCoherence.INDETERMINE) {
                cause = Optional.of(switch (resultat.causeArret().orElseThrow()) {
                    case ANNULATION -> ResultatExtraction.CauseInterruption.ANNULATION;
                    case BUDGET_EPUISE -> ResultatExtraction.CauseInterruption.BUDGET_VERIFICATION;
                });
            }
            return resultat.decision();
        }

        private ResultatExtraction resultat(StatutExtraction statut, List<DeclarationContrainte> noyau) {
            var instantane = contexte.instantane();
            var exclus = contexte.nonExploitables();
            return new ResultatExtraction(instantane.partieId(), instantane.revision(), instantane.perimetre(),
                    instantane.profilRegles(), statut, noyau,
                    exclus.isEmpty() ? CompletudeAnalyse.COMPLETE : CompletudeAnalyse.INCOMPLETE,
                    exclus, nombreAppels, cause);
        }
    }
}
