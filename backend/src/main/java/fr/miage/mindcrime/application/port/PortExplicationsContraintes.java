package fr.miage.mindcrime.application.port;

import fr.miage.mindcrime.moteur.contraintes.DeclarationContrainte;
import fr.miage.mindcrime.moteur.contraintes.InstantaneContraintes;
import java.util.UUID;
import java.util.function.Function;

/** Anciennes et nouvelles déclarations visibles, matérialisées sous une même coordination d'écriture. */
public interface PortExplicationsContraintes {
    InstantaneContraintes chargerAccessibles(UUID partieId, UUID lecteurId);

    /** Toute exception propagée annule l'opération ; le verrou est commun aux écritures R2. */
    <T> T dansTransaction(UUID partieId, UUID lecteurId, Function<Ecriture, T> operation);

    interface Ecriture {
        /** Contrôle les références, la partie et l'auteur avant toute écriture. */
        void enregistrer(DeclarationContrainte declaration);
        InstantaneContraintes charger();
    }
}
