package fr.miage.mindcrime.moteur.contraintes;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

/** L'application fournit les seules données autorisées, leurs références et leur révision. */
public record InstantaneContraintes(UUID partieId, String revision, String perimetre,
                                    List<DeclarationContrainte> declarations,
                                    List<DeclarationNonExploitable> nonExploitables) {
    public static final String PROFIL_REGLES = "D2B_PRESENCE_ENSEMBLES";

    public InstantaneContraintes {
        if (partieId == null || revision == null || revision.isBlank()
                || perimetre == null || perimetre.isBlank()
                || declarations == null || nonExploitables == null) {
            throw new ErreurContratAnalyse("L'instantané doit préciser partie, révision, périmètre et listes.");
        }
        if (declarations.stream().anyMatch(Objects::isNull)
                || nonExploitables.stream().anyMatch(Objects::isNull)) {
            throw new ErreurContratAnalyse("Une entrée d'instantané ne peut pas être nulle.");
        }
        declarations = List.copyOf(declarations);
        nonExploitables = List.copyOf(nonExploitables);
    }

    public String profilRegles() { return PROFIL_REGLES; }
}
