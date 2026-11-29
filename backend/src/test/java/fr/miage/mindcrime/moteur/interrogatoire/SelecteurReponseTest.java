package fr.miage.mindcrime.moteur.interrogatoire;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static fr.miage.mindcrime.moteur.interrogatoire.ScenarioDemo.BIBLIOTHEQUE;
import static fr.miage.mindcrime.moteur.interrogatoire.ScenarioDemo.HALL;
import static fr.miage.mindcrime.moteur.interrogatoire.ScenarioDemo.H21_00;
import static fr.miage.mindcrime.moteur.interrogatoire.ScenarioDemo.H21_15;
import static fr.miage.mindcrime.moteur.interrogatoire.ScenarioDemo.SALON;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SelecteurReponseTest {

    private final ScenarioInterrogatoire manoir = ScenarioDemo.manoir();
    private final SuspectInterroge paul = manoir.suspect("paul").orElseThrow();
    private final SelecteurReponse selecteur = new SelecteurReponse();

    @Test
    void exempleDeLaFiche_paulMentEtDitHall() {
        // Paul est coupable, il a déjà dit « salon à 21h15 » : la bibliothèque l'accuse,
        // la cuisine est trop loin du salon, le hall est cohérent.
        Reponse reponse = selecteur.choisir(manoir, paul, H21_00, List.of(new Fait(SALON, H21_15)));

        assertEquals(HALL, reponse.lieu());
        assertTrue(reponse.mensonge());
    }

    @Test
    void unInnocentNeMentJamais() {
        for (SuspectInterroge suspect : manoir.suspects()) {
            if (suspect.coupable()) {
                continue;
            }
            for (int instant : manoir.instants()) {
                Reponse reponse = selecteur.choisir(manoir, suspect, instant, List.of());
                assertEquals(suspect.lieuA(instant), reponse.lieu());
                assertFalse(reponse.mensonge());
            }
        }
    }

    @Test
    void leCoupableNeSeContreditJamaisEtNeSAccuseJamais() {
        List<List<Integer>> ordres = permutations(manoir.instants());
        List<Preuve> preuves = manoir.preuvesSur(paul.id());
        int reponsesVerifiees = 0;

        // Toutes les façons de révéler les preuves × tous les ordres de questions.
        for (int masque = 0; masque < (1 << preuves.size()); masque++) {
            for (List<Integer> ordre : ordres) {
                List<Fait> faits = new ArrayList<>();
                for (int i = 0; i < preuves.size(); i++) {
                    if ((masque >> i & 1) == 1) {
                        faits.add(preuves.get(i).enFait());
                    }
                }
                for (int instant : ordre) {
                    Reponse reponse = selecteur.choisir(manoir, paul, instant, faits);
                    if (reponse.estOubli()) {
                        continue;
                    }
                    assertTrue(SelecteurReponse.coherent(manoir.plan(), reponse.lieu(), instant, faits),
                            "contradiction a " + instant);
                    assertFalse(SelecteurReponse.accusatrice(manoir, reponse.lieu(), instant),
                            "auto-accusation a " + instant);
                    faits.add(new Fait(reponse.lieu(), instant));
                    reponsesVerifiees++;
                }
            }
        }
        assertTrue(reponsesVerifiees > 0);
    }

    @Test
    void leCoupableNeDitJamaisEtreSurLeLieuDuCrimeALHeureDuCrime() {
        Reponse reponse = selecteur.choisir(manoir, paul, H21_00, List.of());

        assertNotEquals(BIBLIOTHEQUE, reponse.lieu());
    }

    @Test
    void sansReponsePossibleLeSuspectNeSeSouvientPas() {
        // Une preuve le place dans la bibliothèque à 21h00 : toute autre réponse le contredit,
        // et la vérité l'accuse.
        Reponse reponse = selecteur.choisir(manoir, paul, H21_00, List.of(new Fait(BIBLIOTHEQUE, H21_00)));

        assertTrue(reponse.estOubli());
    }

    @Test
    void lAnticipationEcarteUneReponseQuiMeneAUneImpasse() {
        // A--B 5 min, A--C et B--C 30 min. Crime en A à 15. Le suspect était en B à 30 (preuve).
        // À 0, C est cohérent et n'accuse pas, mais à 15 il ne pourrait plus être nulle part.
        Plan plan = new Plan(List.of("A", "B", "C")).relier("A", "B", 5).relier("A", "C", 30).relier("B", "C", 30);
        SuspectInterroge x = new SuspectInterroge("x", "X", true, Map.of(0, "B", 15, "A", 30, "B"));
        ScenarioInterrogatoire scenario = new ScenarioInterrogatoire(plan, "A", 15, 15,
                List.of(0, 15, 30), 15, List.of(x), List.of());
        List<Fait> faits = List.of(new Fait("B", 30));

        assertEquals("C", new SelecteurReponse(0).choisir(scenario, x, 0, faits).lieu());
        assertTrue(new SelecteurReponse(1).choisir(scenario, x, 0, faits).estOubli());
    }

    @Test
    void lesReponsesSontReproductibles() {
        List<Fait> faits = List.of(new Fait(SALON, H21_15));

        assertEquals(selecteur.choisir(manoir, paul, H21_00, faits),
                selecteur.choisir(manoir, paul, H21_00, faits));
    }

    @Test
    void unInstantHorsEnqueteEstRefuse() {
        assertThrows(IllegalArgumentException.class, () -> selecteur.choisir(manoir, paul, 22 * 60, List.of()));
    }

    @Test
    void uneProfondeurNegativeEstRefusee() {
        assertThrows(IllegalArgumentException.class, () -> new SelecteurReponse(-1));
    }

    private static List<List<Integer>> permutations(List<Integer> elements) {
        List<List<Integer>> resultat = new ArrayList<>();
        permuter(new ArrayList<>(elements), 0, resultat);
        return resultat;
    }

    private static void permuter(List<Integer> liste, int debut, List<List<Integer>> resultat) {
        if (debut == liste.size()) {
            resultat.add(new ArrayList<>(liste));
            return;
        }
        for (int i = debut; i < liste.size(); i++) {
            Collections.swap(liste, debut, i);
            permuter(liste, debut + 1, resultat);
            Collections.swap(liste, debut, i);
        }
    }
}
