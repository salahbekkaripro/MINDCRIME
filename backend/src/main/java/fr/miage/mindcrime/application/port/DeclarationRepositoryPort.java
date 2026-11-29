package fr.miage.mindcrime.application.port;

import fr.miage.mindcrime.application.interrogatoire.DeclarationEnregistree;

import java.util.List;

public interface DeclarationRepositoryPort {

    DeclarationEnregistree enregistrer(String partieId, DeclarationEnregistree declaration);

    /** Déclarations de la partie, dans l'ordre où elles ont été faites. */
    List<DeclarationEnregistree> listerParPartie(String partieId);
}
