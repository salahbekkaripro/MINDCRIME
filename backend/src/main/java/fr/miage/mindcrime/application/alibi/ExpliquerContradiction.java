package fr.miage.mindcrime.application.alibi;

import fr.miage.mindcrime.moteur.contraintes.ErreurContratAnalyse;
import fr.miage.mindcrime.moteur.contraintes.ExtracteurNoyauMinimal;
import fr.miage.mindcrime.moteur.contraintes.ResultatExtraction;
import java.util.Objects;
import java.util.UUID;

/** Charge un instantané cohérent puis calcule hors du verrou de stockage, sans conserver le résultat. */
public final class ExpliquerContradiction {
    private final ConsulterContraintes consulter;
    private final ExtracteurNoyauMinimal extracteur;
    private final int budgetAppels;
    private final int budgetContraintes;

    public ExpliquerContradiction(ConsulterContraintes consulter, ExtracteurNoyauMinimal extracteur) {
        this(consulter, extracteur, Integer.MAX_VALUE, Integer.MAX_VALUE);
    }

    public ExpliquerContradiction(ConsulterContraintes consulter, ExtracteurNoyauMinimal extracteur,
                                  int budgetAppels, int budgetContraintes) {
        this.consulter = Objects.requireNonNull(consulter, "consulter");
        this.extracteur = Objects.requireNonNull(extracteur, "extracteur");
        if (budgetAppels < 0 || budgetContraintes < 0) {
            throw new ErreurContratAnalyse("Les budgets d'extraction ne peuvent pas être négatifs.");
        }
        this.budgetAppels = budgetAppels;
        this.budgetContraintes = budgetContraintes;
    }

    public ResultatExtraction executer(UUID partieId, UUID lecteurId) {
        return extracteur.extraire(consulter.charger(partieId, lecteurId), budgetAppels, budgetContraintes, () -> false);
    }

    public ResultatExtraction executer(UUID partieId, UUID lecteurId, String revisionAttendue) {
        if (revisionAttendue == null || revisionAttendue.isBlank()) {
            throw new ErreurContratAnalyse("La révision attendue est obligatoire.");
        }
        var instantane = consulter.charger(partieId, lecteurId);
        if (!revisionAttendue.equals(instantane.revision())) throw new RevisionContraintesDepassee();
        return extracteur.extraire(instantane, budgetAppels, budgetContraintes, () -> false);
    }
}
