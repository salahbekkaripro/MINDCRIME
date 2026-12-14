package fr.miage.mindcrime.moteur.contraintes;

import java.time.Instant;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/** Une affirmation indivisible ; son auteur peut être différent du suspect concerné. */
public record DeclarationContrainte(UUID id, UUID partieId, UUID auteurId, UUID suspectConcerneId,
                                    Instant instant, NatureContrainte nature, Set<UUID> lieuIds) {
    public static final int LIMITE_LIEUX_PARMI = 20;

    public DeclarationContrainte {
        if (id == null || partieId == null || auteurId == null || suspectConcerneId == null
                || instant == null || nature == null || lieuIds == null) {
            throw new ErreurContratAnalyse("Les champs de la contrainte sont obligatoires.");
        }
        if (instant.getNano() != 0) {
            throw new ErreurContratAnalyse("L'instant doit être précis à la seconde, sans arrondi.");
        }
        if (lieuIds.stream().anyMatch(Objects::isNull)) {
            throw new ErreurContratAnalyse("Un lieu ne peut pas être absent.");
        }
        lieuIds = Set.copyOf(lieuIds);
        boolean cardinaliteValide = switch (nature) {
            case PRESENCE, ABSENCE -> lieuIds.size() == 1;
            case PRESENCE_PARMI -> lieuIds.size() >= 2 && lieuIds.size() <= LIMITE_LIEUX_PARMI;
        };
        if (!cardinaliteValide) {
            throw new ErreurContratAnalyse("Un lieu est requis pour présence/absence ; de 2 à "
                    + LIMITE_LIEUX_PARMI + " lieux distincts pour une présence parmi plusieurs lieux.");
        }
    }

    public CleVariable variable() {
        return new CleVariable(partieId, suspectConcerneId, instant);
    }

    /** Adaptation sans modifier Declaration, NatureDeclaration ou les routes R2. */
    public static DeclarationContrainte depuis(Declaration declaration) {
        if (declaration == null) throw new ErreurContratAnalyse("La déclaration R2 est obligatoire.");
        var nature = switch (declaration.nature()) {
            case PRESENCE -> NatureContrainte.PRESENCE;
            case ABSENCE -> NatureContrainte.ABSENCE;
        };
        return new DeclarationContrainte(declaration.id(), declaration.partieId(), declaration.auteurId(),
                declaration.suspectConcerneId(), declaration.instant(), nature, Set.of(declaration.lieuId()));
    }
}
