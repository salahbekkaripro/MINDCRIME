package fr.miage.mindcrime.moteur.contraintes;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.BooleanSupplier;

/** Décision par intersections de domaines, sans construire de paires de conflits. */
public final class VerificateurCoherenceDomaines {
    public static final int LIMITE_PAR_DEFAUT = 200;
    private final int limiteEntrees;

    public VerificateurCoherenceDomaines() { this(LIMITE_PAR_DEFAUT); }

    public VerificateurCoherenceDomaines(int limiteEntrees) {
        if (limiteEntrees < 1) throw new IllegalArgumentException("La limite doit être positive.");
        this.limiteEntrees = limiteEntrees;
    }

    /** Valide toute l'entrée avant qu'une contradiction précoce puisse masquer une erreur. */
    public ContexteVerification preparer(InstantaneContraintes instantane) {
        return new ContexteVerification(instantane, limiteEntrees);
    }

    public ResultatCoherence verifier(InstantaneContraintes instantane) {
        var contexte = preparer(instantane);
        return verifier(contexte, contexte.declarations().keySet());
    }

    public ResultatCoherence verifier(ContexteVerification contexte, Collection<UUID> declarationIds) {
        return verifier(contexte, declarationIds, Integer.MAX_VALUE, () -> false);
    }

    /**
     * Budget en contraintes appliquées, pas en durée CPU. L'annulation est contrôlée avant
     * chaque contrainte ; un ensemble vide est SAT sans consommer de budget.
     */
    public ResultatCoherence verifier(ContexteVerification contexte, Collection<UUID> declarationIds,
                                      int budgetContraintes, BooleanSupplier annulation) {
        if (contexte == null || declarationIds == null || annulation == null || budgetContraintes < 0) {
            throw new ErreurContratAnalyse("Contexte, sélection et contrôle d'exécution invalides.");
        }
        if (contexte.nombreEntrees() > limiteEntrees || declarationIds.size() > limiteEntrees) {
            throw new LimiteAnalyseDepassee(limiteEntrees);
        }
        Set<UUID> selection = new LinkedHashSet<>();
        for (var id : declarationIds) {
            if (id == null || !contexte.declarations().containsKey(id)) {
                throw new ErreurContratAnalyse("La sélection contient une déclaration inconnue du contexte.");
            }
            selection.add(id);
        }
        Map<CleVariable, DomainePossible> domaines = new HashMap<>();
        int appliquees = 0;
        for (var id : selection) {
            if (Thread.currentThread().isInterrupted() || annulation.getAsBoolean()) {
                return resultat(contexte, DecisionCoherence.INDETERMINE, appliquees,
                        Optional.of(ResultatCoherence.CauseArret.ANNULATION));
            }
            if (appliquees >= budgetContraintes) {
                return resultat(contexte, DecisionCoherence.INDETERMINE, appliquees,
                        Optional.of(ResultatCoherence.CauseArret.BUDGET_EPUISE));
            }
            var declaration = contexte.declarations().get(id);
            var domaine = domaines.computeIfAbsent(declaration.variable(),
                    variable -> new DomainePossible(contexte.lieuxReferences().get(variable)));
            domaine.appliquer(declaration);
            appliquees++;
            if (domaine.estVide()) {
                return resultat(contexte, DecisionCoherence.UNSAT, appliquees, Optional.empty());
            }
        }
        return resultat(contexte, DecisionCoherence.SAT, appliquees, Optional.empty());
    }

    private static ResultatCoherence resultat(ContexteVerification contexte, DecisionCoherence decision,
                                               int appliquees, Optional<ResultatCoherence.CauseArret> cause) {
        var exclus = contexte.nonExploitables();
        return new ResultatCoherence(decision,
                exclus.isEmpty() ? CompletudeAnalyse.COMPLETE : CompletudeAnalyse.INCOMPLETE,
                exclus, appliquees, cause);
    }

    /** Marqueur booléen plutôt qu'un faux UUID de lieu, afin d'éviter toute collision. */
    private static final class DomainePossible {
        private final Set<UUID> lieux;
        private boolean autreLieu = true;

        private DomainePossible(Set<UUID> univers) { lieux = new HashSet<>(univers); }

        private void appliquer(DeclarationContrainte declaration) {
            switch (declaration.nature()) {
                case ABSENCE -> lieux.removeAll(declaration.lieuIds());
                case PRESENCE, PRESENCE_PARMI -> {
                    lieux.retainAll(declaration.lieuIds());
                    autreLieu = false;
                }
            }
        }

        private boolean estVide() { return lieux.isEmpty() && !autreLieu; }
    }
}
