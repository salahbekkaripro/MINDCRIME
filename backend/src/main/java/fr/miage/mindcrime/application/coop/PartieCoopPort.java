package fr.miage.mindcrime.application.coop;

import java.util.Optional;

/** Persistance des affaires et parties coopératives (F3). */
public interface PartieCoopPort {

    Optional<AffaireCooperative> affaire(String affaireId);

    /** Solution privée de l'affaire, lue uniquement pour juger une accusation. */
    Optional<String> coupable(String affaireId);

    /** Crée la ligne commune {@code partie}, la partie coopérative et son premier joueur (Holmes). */
    void creer(String code, String affaireId, String partieId, PartieCoop.Joueur holmes);

    /** Ajoute Watson ; renvoie faux si le rôle est déjà pris. */
    boolean rejoindre(PartieCoop.Joueur watson);

    Optional<PartieCoop> charger(String code);

    Optional<PartieCoop.Joueur> joueur(String jeton);

    void verrouiller(String code);

    boolean codeExiste(String code);

    void changerChapitre(String code, int chapitre);

    /** Décrémente le nombre d'appels restants s'il est positif ; renvoie faux sinon (opération atomique). */
    boolean consommerAppel(String code);

    void ajouterAppel(String code, RoleCoop role, String suspect, String verdict, String motif, int chapitre);

    void proposer(String code, RoleCoop role, String suspect);

    void terminer(String code, PartieCoop.Statut statut, String suspectAccuse);
}
