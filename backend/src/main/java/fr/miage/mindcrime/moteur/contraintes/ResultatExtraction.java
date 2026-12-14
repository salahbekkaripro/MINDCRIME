package fr.miage.mindcrime.moteur.contraintes;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Un seul noyau minimal par inclusion, jamais une promesse de taille minimum ou d'unicité. */
public record ResultatExtraction(UUID partieId, String revision, String perimetre, String profilRegles,
                                 StatutExtraction statut, List<DeclarationContrainte> declarationsNoyau,
                                 CompletudeAnalyse completude, List<DeclarationNonExploitable> nonExploitables,
                                 int nombreAppels, Optional<CauseInterruption> causeInterruption) {
    public enum Minimalite { GARANTIE, NON_APPLICABLE, NON_GARANTIE }
    public enum CauseInterruption { LIMITE_APPELS, BUDGET_VERIFICATION, ANNULATION }

    public ResultatExtraction {
        if (partieId == null || revision == null || revision.isBlank() || perimetre == null || perimetre.isBlank()
                || !InstantaneContraintes.PROFIL_REGLES.equals(profilRegles) || statut == null
                || declarationsNoyau == null || completude == null || nonExploitables == null
                || causeInterruption == null || nombreAppels < 0) {
            throw new ErreurContratAnalyse("Résultat d'extraction incomplet ou invalide.");
        }
        declarationsNoyau = List.copyOf(declarationsNoyau);
        nonExploitables = List.copyOf(nonExploitables);
        if ((statut == StatutExtraction.NOYAU_TROUVE) != !declarationsNoyau.isEmpty()
                || (statut == StatutExtraction.INTERROMPUE) != causeInterruption.isPresent()
                || (completude == CompletudeAnalyse.COMPLETE) != nonExploitables.isEmpty()
                || statut == StatutExtraction.NOYAU_TROUVE && (declarationsNoyau.size() < 2 || nombreAppels == 0)
                || statut == StatutExtraction.NON_VERIFIABLE && (nonExploitables.isEmpty() || nombreAppels != 0)) {
            throw new ErreurContratAnalyse("Statut, noyau, complétude ou interruption incohérents.");
        }
        var identifiants = new HashSet<UUID>();
        for (var declaration : declarationsNoyau) {
            if (!partieId.equals(declaration.partieId()) || !identifiants.add(declaration.id())) {
                throw new ErreurContratAnalyse("Le noyau doit conserver des identités distinctes de la même partie.");
            }
        }
        if (nonExploitables.stream().anyMatch(entree -> identifiants.contains(entree.id()))) {
            throw new ErreurContratAnalyse("Une déclaration du noyau ne peut pas être non exploitable.");
        }
    }

    public Minimalite minimalite() {
        return switch (statut) {
            case NOYAU_TROUVE -> Minimalite.GARANTIE;
            case INTERROMPUE -> Minimalite.NON_GARANTIE;
            case AUCUN_NOYAU, NON_VERIFIABLE -> Minimalite.NON_APPLICABLE;
        };
    }

    public String explication() {
        return switch (statut) {
            case NOYAU_TROUVE -> "Ces déclarations sont incompatibles ; retirer n'importe laquelle rend ce groupe "
                    + "cohérent dans le modèle D2-B. La taille minimum globale et l'unicité ne sont pas garanties.";
            case AUCUN_NOYAU -> "Aucun groupe incompatible détecté parmi les déclarations exploitables.";
            case NON_VERIFIABLE -> "Aucune déclaration n'est exploitable ; le contrôle n'est pas réalisable.";
            case INTERROMPUE -> "L'extraction n'a pas abouti ; aucune minimalité n'est garantie.";
        };
    }
}
