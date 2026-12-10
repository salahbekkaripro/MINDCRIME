package fr.miage.mindcrime.application.interrogatoire;

import fr.miage.mindcrime.application.port.PartieAlibiRepositoryPort;
import fr.miage.mindcrime.moteur.interrogatoire.ConseilDetective;
import fr.miage.mindcrime.moteur.interrogatoire.EtatAlibi;
import fr.miage.mindcrime.moteur.interrogatoire.Fait;
import fr.miage.mindcrime.moteur.interrogatoire.ModeleJoueur;
import fr.miage.mindcrime.moteur.interrogatoire.Preuve;
import fr.miage.mindcrime.moteur.interrogatoire.ScenarioInterrogatoire;
import fr.miage.mindcrime.moteur.interrogatoire.StrategieDetective;
import fr.miage.mindcrime.moteur.interrogatoire.SuspectInterroge;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Cas d'utilisation D4-B (mode Alibi) : le joueur incarne le coupable, le détective l'interroge.
 * À chaque réponse, on vérifie si le joueur est démasqué ; sinon le détective choisit
 * sa question suivante par expectimax, en calculant jusqu'à la fin de l'interrogatoire.
 */
public class JouerAlibiUseCase {

    public static final int QUESTIONS_PAR_PARTIE = 3;

    private final ScenarioInterrogatoire scenario;
    private final SuspectInterroge suspect;
    private final StrategieDetective detective;
    private final PartieAlibiRepositoryPort parties;

    public JouerAlibiUseCase(ScenarioInterrogatoire scenario, PartieAlibiRepositoryPort parties) {
        this.scenario = scenario;
        this.parties = parties;
        this.suspect = scenario.suspects().stream().filter(SuspectInterroge::coupable).findFirst()
                .orElseThrow(() -> new IllegalStateException("le scenario n'a pas de coupable a incarner"));
        this.detective = new StrategieDetective(scenario, suspect.id(), new ModeleJoueur());
    }

    public ScenarioInterrogatoire scenario() {
        return scenario;
    }

    /** Le suspect que le joueur incarne (il connaît sa propre vérité, pas les preuves). */
    public SuspectInterroge suspectIncarne() {
        return suspect;
    }

    public PartieAlibi demarrer() {
        return demarrer(UUID.randomUUID().toString());
    }

    public PartieAlibi demarrer(String partieId) {
        PartieAlibi vide = new PartieAlibi(partieId, suspect.id(), List.of(),
                QUESTIONS_PAR_PARTIE, null, 0, StatutAlibi.EN_COURS, null);
        return parties.enregistrer(questionSuivante(vide, List.of(), QUESTIONS_PAR_PARTIE));
    }

    public PartieAlibi consulter(String id) {
        return parties.trouver(id).orElseThrow(() -> new PartieAlibiIntrouvableException(id));
    }

    public PartieAlibi repondre(String id, String lieu) {
        PartieAlibi partie = consulter(id);
        if (partie.statut() != StatutAlibi.EN_COURS || partie.questionCourante() == null) {
            throw new PartieAlibiTermineeException(id);
        }
        if (lieu == null || !scenario.plan().contient(lieu)) {
            throw new IllegalArgumentException("Lieu inconnu : " + lieu);
        }
        Fait reponse = new Fait(lieu, partie.questionCourante());
        EtatAlibi avant = new EtatAlibi(partie.reponses());
        List<Fait> reponses = new ArrayList<>(partie.reponses());
        reponses.add(reponse);
        int restantes = partie.questionsRestantes() - 1;

        Optional<String> motif = motifDemasque(avant, reponse);
        if (motif.isPresent()) {
            return parties.enregistrer(new PartieAlibi(id, partie.suspectId(), reponses, restantes,
                    null, 1, StatutAlibi.DEMASQUE, motif.get()));
        }
        return parties.enregistrer(questionSuivante(partie, reponses, restantes));
    }

    private PartieAlibi questionSuivante(PartieAlibi partie, List<Fait> reponses, int restantes) {
        Optional<ConseilDetective> conseil = restantes == 0
                ? Optional.empty()
                : detective.questionSuivante(new EtatAlibi(reponses), restantes);
        if (conseil.isEmpty()) {
            return new PartieAlibi(partie.id(), partie.suspectId(), reponses, restantes, null, 0,
                    StatutAlibi.RELACHE, "Aucune contradiction trouvee : le detective vous relache faute de preuve.");
        }
        return new PartieAlibi(partie.id(), partie.suspectId(), reponses, restantes,
                conseil.get().instant(), conseil.get().probabiliteDemasquer(), StatutAlibi.EN_COURS, null);
    }

    private Optional<String> motifDemasque(EtatAlibi avant, Fait reponse) {
        String heure = ScenarioInterrogatoire.libelle(reponse.instant());
        if (detective.aveu(reponse)) {
            return Optional.of("Aveu : " + reponse.lieu() + " a " + heure + ", c'est le lieu et l'heure du crime.");
        }
        Optional<Fait> passee = detective.reponseContredite(avant, reponse);
        if (passee.isPresent()) {
            return Optional.of("Vous vous contredisez : vous aviez dit " + passee.get().lieu() + " a "
                    + ScenarioInterrogatoire.libelle(passee.get().instant()) + ", trop loin de "
                    + reponse.lieu() + " a " + heure + ".");
        }
        return detective.preuveContredite(reponse).map(Preuve::description)
                .map(preuve -> "Contredit par une preuve : " + preuve);
    }
}
