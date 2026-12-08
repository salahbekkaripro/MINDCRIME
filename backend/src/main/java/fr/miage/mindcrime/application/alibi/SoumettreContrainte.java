package fr.miage.mindcrime.application.alibi;

import fr.miage.mindcrime.application.port.PortExplicationsContraintes;
import fr.miage.mindcrime.moteur.contraintes.DeclarationContrainte;
import fr.miage.mindcrime.moteur.contraintes.VerificateurCoherenceDomaines;
import java.util.Objects;
import java.util.UUID;

/** Enregistre une déclaration valide ; une contradiction est une information conservée dans le jeu. */
public final class SoumettreContrainte {
    private final PortExplicationsContraintes depot;
    private final VerificateurCoherenceDomaines verificateur;

    public SoumettreContrainte(PortExplicationsContraintes depot, VerificateurCoherenceDomaines verificateur) {
        this.depot = Objects.requireNonNull(depot, "depot");
        this.verificateur = Objects.requireNonNull(verificateur, "verificateur");
    }

    public DeclarationContrainte executer(UUID partieId, UUID auteurId, CommandeContrainte commande) {
        Objects.requireNonNull(commande, "commande");
        var declaration = new DeclarationContrainte(UUID.randomUUID(), partieId, auteurId,
                commande.suspectConcerneId(), commande.instant(), commande.nature(), commande.lieuIds());
        return depot.dansTransaction(partieId, auteurId, ecriture -> {
            ecriture.enregistrer(declaration);
            var instantane = ecriture.charger();
            ConsulterContraintes.verifierContexte(instantane, partieId, auteurId);
            // Contrôles linéaires d'identités et de limite ; pas d'extraction sous le verrou d'écriture.
            verificateur.preparer(instantane);
            return declaration;
        });
    }
}
