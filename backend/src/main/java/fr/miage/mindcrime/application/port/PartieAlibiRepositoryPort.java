package fr.miage.mindcrime.application.port;

import fr.miage.mindcrime.application.interrogatoire.PartieAlibi;

import java.util.Optional;

/** D4-B : stockage des parties en mode Alibi. */
public interface PartieAlibiRepositoryPort {

    /** Crée ou remplace la partie et la liste de ses réponses. */
    PartieAlibi enregistrer(PartieAlibi partie);

    Optional<PartieAlibi> trouver(String id);
}
