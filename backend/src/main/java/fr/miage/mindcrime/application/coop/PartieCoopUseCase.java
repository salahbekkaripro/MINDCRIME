package fr.miage.mindcrime.application.coop;

import fr.miage.mindcrime.application.chronologies.ReseauIntrouvableException;
import fr.miage.mindcrime.application.port.chronologies.ReseauLieuxPort;
import fr.miage.mindcrime.moteur.chronologies.ReseauLieux;

import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.List;
import java.util.UUID;

/**
 * F3 : enquête à deux. Holmes (emplois du temps, D3) et Watson (témoignages, D2) ne voient que leurs
 * pièces, découvertes chapitre par chapitre ; ils se transmettent au plus {@value PartieCoop#APPELS_PAR_PARTIE}
 * conclusions par coup de fil et accusent ensemble. La solution n'est jamais renvoyée.
 */
public class PartieCoopUseCase {

    public static final String AFFAIRE_DEMO = "MANOIR-COOP";
    private static final String ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    /** Vue d'une partie pour un joueur : uniquement les pièces de son rôle au chapitre courant. */
    public record Vue(PartieCoop partie, PartieCoop.Joueur joueur, AffaireCooperative affaire, ReseauLieux reseau,
                      List<ConclusionSuspect> analyse) {
    }

    private final PartieCoopPort parties;
    private final ReseauLieuxPort reseaux;
    private final AnalyseHolmes holmes;
    private final AnalyseWatson watson;
    private final VerificateurRepartition repartition;
    private final SecureRandom hasard = new SecureRandom();

    public PartieCoopUseCase(PartieCoopPort parties, ReseauLieuxPort reseaux, AnalyseHolmes holmes,
                             AnalyseWatson watson, VerificateurRepartition repartition) {
        this.parties = parties;
        this.reseaux = reseaux;
        this.holmes = holmes;
        this.watson = watson;
        this.repartition = repartition;
    }

    /** Crée une partie et y inscrit le premier joueur comme Holmes. L'affaire doit exiger la coopération. */
    public PartieCoop.Joueur creer(String nomJoueur) {
        AffaireCooperative affaire = affaire(AFFAIRE_DEMO);
        String coupable = parties.coupable(affaire.id()).orElseThrow();
        VerificateurRepartition.Resultat controle = repartition.verifier(affaire, reseau(affaire), coupable);
        if (!controle.valide()) {
            throw new ErreursCoop.EtatInvalide("Affaire refusee : " + controle.motif());
        }
        String code = nouveauCode();
        PartieCoop.Joueur joueur = new PartieCoop.Joueur(UUID.randomUUID().toString(), code, RoleCoop.HOLMES,
                nom(nomJoueur));
        parties.creer(code, affaire.id(), "COOP-" + code, joueur);
        return joueur;
    }

    public PartieCoop.Joueur rejoindre(String code, String nomJoueur) {
        PartieCoop partie = parties.charger(code).orElseThrow(() -> new ErreursCoop.Introuvable("Partie inconnue : " + code));
        PartieCoop.Joueur joueur = new PartieCoop.Joueur(UUID.randomUUID().toString(), partie.code(), RoleCoop.WATSON,
                nom(nomJoueur));
        if (partie.statut() != PartieCoop.Statut.EN_ATTENTE || !parties.rejoindre(joueur)) {
            throw new ErreursCoop.EtatInvalide("La partie " + code + " a deja ses deux enqueteurs.");
        }
        return joueur;
    }

    public Vue vue(String jeton) {
        PartieCoop.Joueur joueur = joueur(jeton);
        PartieCoop partie = parties.charger(joueur.code()).orElseThrow();
        AffaireCooperative affaire = affaire(partie.affaireId());
        ReseauLieux reseau = reseau(affaire);
        List<ConclusionSuspect> analyse = analyse(joueur.role(), affaire, reseau, partie.chapitre());
        return new Vue(partie, joueur, affaire, reseau, analyse);
    }

    @Transactional
    public Vue chapitreSuivant(String jeton, Integer chapitreAttendu) {
        PartieCoop partie = enCours(jeton, chapitreAttendu);
        AffaireCooperative affaire = affaire(partie.affaireId());
        if (partie.chapitre() >= affaire.chapitres()) {
            throw new ErreursCoop.EtatInvalide("Toutes les pieces sont deja revelees.");
        }
        parties.changerChapitre(partie.code(), partie.chapitre() + 1);
        return vue(jeton);
    }

    /** Coup de fil : transmet au partenaire la conclusion actuelle de l'appelant sur un suspect. */
    @Transactional
    public Vue appeler(String jeton, String suspect, Integer chapitreAttendu, Integer appelsAttendus) {
        PartieCoop partie = enCours(jeton, chapitreAttendu);
        PartieCoop.Joueur joueur = joueur(jeton);
        AffaireCooperative affaire = affaire(partie.affaireId());
        if (!affaire.contientSuspect(suspect)) {
            throw new IllegalArgumentException("Suspect inconnu : " + suspect);
        }
        if (appelsAttendus != null && appelsAttendus != partie.appelsRestants()) {
            throw new ErreursCoop.EtatInvalide("Le nombre d’appels disponibles a changé.");
        }
        ConclusionSuspect conclusion = analyse(joueur.role(), affaire, reseau(affaire), partie.chapitre()).stream()
                .filter(c -> c.suspect().equals(suspect)).findFirst().orElseThrow();
        if (!parties.consommerAppel(partie.code())) {
            throw new ErreursCoop.EtatInvalide("Plus aucun coup de fil disponible.");
        }
        parties.ajouterAppel(partie.code(), joueur.role(), suspect, conclusion.verdict(), conclusion.motif(),
                partie.chapitre());
        return vue(jeton);
    }

    /**
     * Chaque enquêteur propose un suspect. Quand les deux propositions concordent, le serveur juge l'accusation,
     * sans révéler la solution en cas d'erreur ; tant qu'elles diffèrent, chacun peut changer d'avis.
     */
    @Transactional
    public Vue accuser(String jeton, String suspect) {
        PartieCoop partie = enCours(jeton, null);
        PartieCoop.Joueur joueur = joueur(jeton);
        AffaireCooperative affaire = affaire(partie.affaireId());
        if (!affaire.contientSuspect(suspect)) {
            throw new IllegalArgumentException("Suspect inconnu : " + suspect);
        }
        parties.proposer(partie.code(), joueur.role(), suspect);
        PartieCoop apres = parties.charger(partie.code()).orElseThrow();
        String holmes = apres.propositions().get(RoleCoop.HOLMES);
        String watson = apres.propositions().get(RoleCoop.WATSON);
        if (holmes != null && holmes.equals(watson)) {
            boolean juste = parties.coupable(affaire.id()).orElseThrow().equals(holmes);
            parties.terminer(partie.code(), juste ? PartieCoop.Statut.RESOLUE : PartieCoop.Statut.ECHOUEE, holmes);
        }
        return vue(jeton);
    }

    private List<ConclusionSuspect> analyse(RoleCoop role, AffaireCooperative affaire, ReseauLieux reseau, int chapitre) {
        return role == RoleCoop.HOLMES ? holmes.analyser(affaire, reseau, chapitre) : watson.analyser(affaire, chapitre);
    }

    private PartieCoop enCours(String jeton, Integer chapitreAttendu) {
        String code = joueur(jeton).code();
        parties.verrouiller(code);
        PartieCoop partie = parties.charger(code).orElseThrow();
        if (partie.statut() != PartieCoop.Statut.EN_COURS) {
            throw new ErreursCoop.EtatInvalide(partie.statut() == PartieCoop.Statut.EN_ATTENTE
                    ? "En attente du second enqueteur." : "La partie est terminee.");
        }
        if (chapitreAttendu != null && chapitreAttendu != partie.chapitre()) {
            throw new ErreursCoop.EtatInvalide("Le chapitre a déjà changé.");
        }
        return partie;
    }

    private PartieCoop.Joueur joueur(String jeton) {
        return parties.joueur(jeton).orElseThrow(() -> new ErreursCoop.Introuvable("Joueur inconnu."));
    }

    private AffaireCooperative affaire(String id) {
        return parties.affaire(id).orElseThrow(() -> new ErreursCoop.Introuvable("Affaire inconnue : " + id));
    }

    private ReseauLieux reseau(AffaireCooperative affaire) {
        return reseaux.trouver(affaire.reseauId()).orElseThrow(() -> new ReseauIntrouvableException(affaire.reseauId()));
    }

    private String nouveauCode() {
        for (int essai = 0; essai < 20; essai++) {
            StringBuilder code = new StringBuilder();
            for (int i = 0; i < 6; i++) {
                code.append(ALPHABET.charAt(hasard.nextInt(ALPHABET.length())));
            }
            if (!parties.codeExiste(code.toString())) {
                return code.toString();
            }
        }
        throw new IllegalStateException("Impossible de generer un code de partie libre.");
    }

    private static String nom(String nom) {
        String propre = nom == null ? "" : nom.strip();
        return propre.isEmpty() ? "Enqueteur" : propre;
    }
}
