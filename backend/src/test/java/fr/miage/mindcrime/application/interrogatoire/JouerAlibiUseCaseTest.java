package fr.miage.mindcrime.application.interrogatoire;

import fr.miage.mindcrime.application.port.PartieAlibiRepositoryPort;
import fr.miage.mindcrime.moteur.interrogatoire.ScenarioDemo;
import fr.miage.mindcrime.moteur.interrogatoire.SuspectInterroge;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static fr.miage.mindcrime.moteur.interrogatoire.ScenarioDemo.CUISINE;
import static fr.miage.mindcrime.moteur.interrogatoire.ScenarioDemo.H20_45;
import static fr.miage.mindcrime.moteur.interrogatoire.ScenarioDemo.H21_00;
import static fr.miage.mindcrime.moteur.interrogatoire.ScenarioDemo.H21_15;
import static fr.miage.mindcrime.moteur.interrogatoire.ScenarioDemo.HALL;
import static fr.miage.mindcrime.moteur.interrogatoire.ScenarioDemo.SALON;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** D4-B sans Spring : un dépôt en mémoire suffit (la feature se joue seule). */
class JouerAlibiUseCaseTest {

    private final JouerAlibiUseCase alibi = new JouerAlibiUseCase(ScenarioDemo.manoir(), new DepotMemoire());
    private final SuspectInterroge paul = alibi.suspectIncarne();

    @Test
    void leJoueurIncarneLeCoupableEtLeDetectivePoseSaMeilleureQuestion() {
        PartieAlibi partie = alibi.demarrer();

        assertEquals("paul", partie.suspectId());
        assertEquals(StatutAlibi.EN_COURS, partie.statut());
        assertEquals(JouerAlibiUseCase.QUESTIONS_PAR_PARTIE, partie.questionsRestantes());
        assertEquals(H20_45, (int) partie.questionCourante());
    }

    @Test
    void uneReponseQuiContreditUnePreuveDemasqueLeJoueur() {
        PartieAlibi partie = alibi.demarrer();

        PartieAlibi apres = alibi.repondre(partie.id(), CUISINE);

        assertEquals(StatutAlibi.DEMASQUE, apres.statut());
        assertTrue(apres.verdict().contains("Louis a croise Paul"), apres.verdict());
        assertThrows(PartieAlibiTermineeException.class, () -> alibi.repondre(partie.id(), HALL));
    }

    @Test
    void mentirSeulementSurLHeureDuCrimePermetDEtreRelache() {
        PartieAlibi partie = alibi.demarrer();
        while (partie.statut() == StatutAlibi.EN_COURS) {
            int instant = partie.questionCourante();
            String lieu = instant == H21_00 ? HALL : paul.lieuA(instant);
            partie = alibi.repondre(partie.id(), lieu);
        }

        assertEquals(StatutAlibi.RELACHE, partie.statut(), partie.verdict());
        assertEquals(JouerAlibiUseCase.QUESTIONS_PAR_PARTIE, partie.reponses().size());
    }

    @Test
    void seContredireSoiMemeDemasqueAussi() {
        PartieAlibi partie = alibi.demarrer();
        partie = alibi.repondre(partie.id(), HALL);    // 20h45 : vrai
        assertEquals(H21_00, (int) partie.questionCourante());
        partie = alibi.repondre(partie.id(), SALON);   // 21h00 : mensonge, cohérent avec les preuves
        assertEquals(H21_15, (int) partie.questionCourante());

        partie = alibi.repondre(partie.id(), CUISINE); // 21h15 : la cuisine est à 20 min du salon

        assertEquals(StatutAlibi.DEMASQUE, partie.statut());
        assertTrue(partie.verdict().startsWith("Vous vous contredisez"), partie.verdict());
    }

    @Test
    void erreursDeSaisie() {
        PartieAlibi partie = alibi.demarrer();

        assertThrows(IllegalArgumentException.class, () -> alibi.repondre(partie.id(), "grenier"));
        assertThrows(PartieAlibiIntrouvableException.class, () -> alibi.consulter("inconnue"));
    }

    private static final class DepotMemoire implements PartieAlibiRepositoryPort {
        private final Map<String, PartieAlibi> parties = new HashMap<>();

        @Override
        public PartieAlibi enregistrer(PartieAlibi partie) {
            parties.put(partie.id(), partie);
            return partie;
        }

        @Override
        public Optional<PartieAlibi> trouver(String id) {
            return Optional.ofNullable(parties.get(id));
        }
    }
}
