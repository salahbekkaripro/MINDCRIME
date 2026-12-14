package fr.miage.mindcrime.application.alibi;

import fr.miage.mindcrime.application.port.PortDeclarations;
import fr.miage.mindcrime.application.port.PortExplicationsContraintes;
import fr.miage.mindcrime.moteur.contraintes.ErreurContratAnalyse;
import fr.miage.mindcrime.moteur.contraintes.InstantaneContraintes;
import java.util.Objects;
import java.util.UUID;

public final class ConsulterContraintes {
    private final PortExplicationsContraintes depot;

    public ConsulterContraintes(PortExplicationsContraintes depot) {
        this.depot = Objects.requireNonNull(depot, "depot");
    }

    public InstantaneContraintes charger(UUID partieId, UUID lecteurId) {
        Objects.requireNonNull(partieId, "partieId");
        Objects.requireNonNull(lecteurId, "lecteurId");
        var instantane = depot.chargerAccessibles(partieId, lecteurId);
        verifierContexte(instantane, partieId, lecteurId);
        return instantane;
    }

    static void verifierContexte(InstantaneContraintes instantane, UUID partieId, UUID lecteurId) {
        if (instantane == null || !partieId.equals(instantane.partieId())
                || !PortDeclarations.perimetreLecteur(lecteurId).equals(instantane.perimetre())) {
            throw new ErreurContratAnalyse("Le port retourne un contexte différent du contexte demandé.");
        }
    }
}
