package fr.miage.mindcrime.application.port;

import fr.miage.mindcrime.application.interrogatoire.DeclarationEnregistree;

import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

public interface DeclarationRepositoryPort {

    /** Sérialise lecture, révélation et réponse pour une partie ; annule le tout en cas d'erreur. */
    <T> T dansTransaction(String partieId, Supplier<T> operation);

    /** Preuves déjà révélées, à lire et compléter dans la transaction de la partie. */
    Set<String> preuvesRevelees(String partieId);

    void revelerPreuves(String partieId, Set<String> preuves);

    DeclarationEnregistree enregistrer(String partieId, DeclarationEnregistree declaration);

    /** Déclarations de la partie, dans l'ordre où elles ont été faites. */
    List<DeclarationEnregistree> listerParPartie(String partieId);
}
