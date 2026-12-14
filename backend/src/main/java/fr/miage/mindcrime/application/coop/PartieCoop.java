package fr.miage.mindcrime.application.coop;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** État persistant d'une partie coopérative. */
public record PartieCoop(
        String code,
        String affaireId,
        String partieId,
        int chapitre,
        int appelsRestants,
        Statut statut,
        String suspectAccuse,
        Map<RoleCoop, Joueur> joueurs,
        List<Appel> appels,
        Map<RoleCoop, String> propositions
) {

    public static final int APPELS_PAR_PARTIE = 3;

    public enum Statut { EN_ATTENTE, EN_COURS, RESOLUE, ECHOUEE }

    public record Joueur(String jeton, String code, RoleCoop role, String nom) {
    }

    /** Coup de fil : une conclusion transmise par un rôle à son partenaire. */
    public record Appel(long id, RoleCoop role, String suspect, String verdict, String motif, int chapitre,
                        LocalDateTime creeLe) {
    }

    public PartieCoop {
        joueurs = Map.copyOf(joueurs);
        appels = List.copyOf(appels);
        propositions = Map.copyOf(propositions);
    }

    public Optional<Joueur> partenaire(RoleCoop role) {
        return Optional.ofNullable(joueurs.get(role == RoleCoop.HOLMES ? RoleCoop.WATSON : RoleCoop.HOLMES));
    }

    public boolean terminee() {
        return statut == Statut.RESOLUE || statut == Statut.ECHOUEE;
    }
}
