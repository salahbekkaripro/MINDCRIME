package fr.miage.mindcrime.moteur.interrogatoire;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static fr.miage.mindcrime.moteur.interrogatoire.ScenarioDemo.BIBLIOTHEQUE;
import static fr.miage.mindcrime.moteur.interrogatoire.ScenarioDemo.CUISINE;
import static fr.miage.mindcrime.moteur.interrogatoire.ScenarioDemo.H20_30;
import static fr.miage.mindcrime.moteur.interrogatoire.ScenarioDemo.H20_45;
import static fr.miage.mindcrime.moteur.interrogatoire.ScenarioDemo.H21_00;
import static fr.miage.mindcrime.moteur.interrogatoire.ScenarioDemo.H21_15;
import static fr.miage.mindcrime.moteur.interrogatoire.ScenarioDemo.H21_30;
import static fr.miage.mindcrime.moteur.interrogatoire.ScenarioDemo.HALL;
import static fr.miage.mindcrime.moteur.interrogatoire.ScenarioDemo.SALON;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Valeurs attendues calculées à la main sur le manoir de démonstration.
 * Le joueur incarne Paul ; le détective connaît P1 (hall à 20h45) et P2 (salon à 21h15).
 */
class StrategieDetectiveTest {

    private static final double PRECISION = 1e-9;

    private final ScenarioInterrogatoire manoir = ScenarioDemo.manoir();
    private final StrategieDetective detective = new StrategieDetective(manoir, "paul", new ModeleJoueur());

    @Test
    void uneSeuleQuestion_valeurDeChaqueInstant() {
        EtatAlibi debut = EtatAlibi.initial();
        // 20h30 : les 5 lieux sont à 10 min ou moins du hall (P1, 15 min plus tard) → jamais pris.
        assertEquals(0.0, detective.valeurHasard(debut, H20_30, 1), PRECISION);
        // 20h45 : P1 place Paul au hall ; 4 lieux sur 5 la contredisent.
        assertEquals(0.8, detective.valeurHasard(debut, H20_45, 1), PRECISION);
        // 21h00 : bibliothèque = aveu ; cuisine et jardin à 20 min du salon (P2) → 3 sur 5.
        assertEquals(0.6, detective.valeurHasard(debut, H21_00, 1), PRECISION);
        // 21h15 : P2 place Paul au salon ; 4 lieux sur 5 la contredisent.
        assertEquals(0.8, detective.valeurHasard(debut, H21_15, 1), PRECISION);
        // 21h30 : cuisine et jardin à 20 min du salon (P2, 15 min plus tôt) → 2 sur 5.
        assertEquals(0.4, detective.valeurHasard(debut, H21_30, 1), PRECISION);
    }

    @Test
    void uneSeuleQuestion_leDetectiveChoisitLaMeilleure() {
        ConseilDetective conseil = detective.questionSuivante(EtatAlibi.initial(), 1).orElseThrow();

        // 20h45 et 21h15 valent 0,8 : à égalité, l'instant le plus tôt.
        assertEquals(H20_45, conseil.instant());
        assertEquals(0.8, conseil.probabiliteDemasquer(), PRECISION);
    }

    @Test
    void deuxQuestions_onAnticipeLaSuite() {
        ConseilDetective conseil = detective.questionSuivante(EtatAlibi.initial(), 2).orElseThrow();

        // 0,8 tout de suite, sinon (Paul a dit « hall », probabilité 0,2) 0,8 à 21h15 : 0,8 + 0,2 × 0,8.
        assertEquals(H20_45, conseil.instant());
        assertEquals(0.96, conseil.probabiliteDemasquer(), PRECISION);
    }

    @Test
    void apresUneReponse_leDetectiveChangeDeQuestion() {
        EtatAlibi etat = EtatAlibi.initial().apres(new Fait(HALL, H20_45));

        ConseilDetective conseil = detective.questionSuivante(etat, 1).orElseThrow();

        assertEquals(H21_15, conseil.instant());
        assertEquals(0.8, conseil.probabiliteDemasquer(), PRECISION);
    }

    @Test
    void voirPlusLoinNeFaitJamaisBaisserLaValeur() {
        double precedente = 0;
        for (int k = 1; k <= 3; k++) {
            double valeur = detective.valeurMax(EtatAlibi.initial(), k);
            assertTrue(valeur >= precedente - PRECISION, "k=" + k);
            assertTrue(valeur <= 1 + PRECISION, "k=" + k);
            precedente = valeur;
        }
    }

    @Test
    void sansQuestionRestante_laValeurEstNulle() {
        assertEquals(0.0, detective.valeurMax(EtatAlibi.initial(), 0), PRECISION);

        EtatAlibi tout = EtatAlibi.initial();
        for (int instant : manoir.instants()) {
            tout = tout.apres(new Fait(HALL, instant));
        }
        assertEquals(0.0, detective.valeurMax(tout, 2), PRECISION);
        assertTrue(detective.questionSuivante(tout, 2).isEmpty());
    }

    @Test
    void unJoueurSansReponseCoherenteEstDemasque() {
        // Deux pièces à 30 min l'une de l'autre : A à 0 min, B à 30 min, rien n'est possible à 15 min.
        Plan plan = new Plan(List.of("A", "B")).relier("A", "B", 30);
        ScenarioInterrogatoire petit = new ScenarioInterrogatoire(plan, "A", 0, 0, List.of(0, 15, 30), 15,
                List.of(new SuspectInterroge("x", "X", true, Map.of(0, "A", 15, "A", 30, "B"))), List.of());
        StrategieDetective strategie = new StrategieDetective(petit, "x", new ModeleJoueur());
        EtatAlibi etat = EtatAlibi.initial().apres(new Fait("A", 0)).apres(new Fait("B", 30));

        assertEquals(1.0, strategie.valeurHasard(etat, 15, 1), PRECISION);
    }

    @Test
    void demasque_aveuOuPreuveContredite() {
        assertTrue(detective.aveu(new Fait(BIBLIOTHEQUE, H21_00)));
        assertTrue(detective.demasque(new Fait(BIBLIOTHEQUE, H21_00)));
        assertEquals("P2", detective.preuveContredite(new Fait(CUISINE, H21_00)).orElseThrow().id());
        assertFalse(detective.demasque(new Fait(HALL, H21_00)));
        assertFalse(detective.demasque(new Fait(SALON, H21_15)));
    }

    @Test
    void horizonInvalideOuSuspectInconnu() {
        assertThrows(IllegalArgumentException.class, () -> detective.questionSuivante(EtatAlibi.initial(), 0));
        assertThrows(IllegalArgumentException.class, () -> new StrategieDetective(manoir, "inconnu", new ModeleJoueur()));
    }
}
