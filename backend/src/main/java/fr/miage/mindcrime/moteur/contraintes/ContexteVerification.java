package fr.miage.mindcrime.moteur.contraintes;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Contexte immuable validé ; les univers restent fixes entre les contrôles de sous-ensembles. */
public final class ContexteVerification {
    private final InstantaneContraintes instantane;
    private final Map<UUID, DeclarationContrainte> declarations;
    private final Map<CleVariable, Set<UUID>> lieuxReferences;
    private final List<DeclarationNonExploitable> nonExploitables;
    private final int nombreEntrees;

    ContexteVerification(InstantaneContraintes instantane, int limite) {
        if (instantane == null) throw new ErreurContratAnalyse("L'instantané est obligatoire.");
        long nombre = (long) instantane.declarations().size() + instantane.nonExploitables().size();
        if (nombre > limite) throw new LimiteAnalyseDepassee(limite);
        this.instantane = instantane;
        nombreEntrees = (int) nombre;
        Map<UUID, Object> identites = new HashMap<>();
        Map<UUID, DeclarationContrainte> candidats = new LinkedHashMap<>();
        Map<CleVariable, Set<UUID>> lieux = new HashMap<>();
        Map<UUID, DeclarationNonExploitable> exclus = new LinkedHashMap<>();
        for (var declaration : instantane.declarations()) {
            if (!instantane.partieId().equals(declaration.partieId())) {
                throw new ErreurContratAnalyse("L'instantané contient une autre partie.");
            }
            verifierIdentite(identites, declaration.id(), declaration);
            candidats.putIfAbsent(declaration.id(), declaration);
            lieux.computeIfAbsent(declaration.variable(), ignore -> new HashSet<>()).addAll(declaration.lieuIds());
        }
        for (var entree : instantane.nonExploitables()) {
            verifierIdentite(identites, entree.id(), entree);
            exclus.putIfAbsent(entree.id(), entree);
        }
        Map<CleVariable, Set<UUID>> univers = new HashMap<>();
        lieux.forEach((variable, valeurs) -> univers.put(variable, Set.copyOf(valeurs)));
        declarations = Collections.unmodifiableMap(new LinkedHashMap<>(candidats));
        lieuxReferences = Map.copyOf(univers);
        nonExploitables = List.copyOf(exclus.values());
    }

    private static void verifierIdentite(Map<UUID, Object> identites, UUID id, Object entree) {
        var precedente = identites.putIfAbsent(id, entree);
        if (precedente != null && !precedente.equals(entree)) {
            throw new ErreurContratAnalyse("Un identifiant désigne plusieurs déclarations différentes.");
        }
    }

    public InstantaneContraintes instantane() { return instantane; }
    public Map<UUID, DeclarationContrainte> declarations() { return declarations; }

    /** Valeurs réelles seulement ; AUTRE_LIEU est un marqueur séparé dans le vérificateur. */
    public Map<CleVariable, Set<UUID>> lieuxReferences() { return lieuxReferences; }
    public List<DeclarationNonExploitable> nonExploitables() { return nonExploitables; }
    public int nombreEntrees() { return nombreEntrees; }
}
