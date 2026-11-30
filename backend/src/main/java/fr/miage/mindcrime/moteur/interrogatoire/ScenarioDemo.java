package fr.miage.mindcrime.moteur.interrogatoire;

import java.util.List;
import java.util.Map;

/**
 * Enquête de démonstration écrite à la main pour la v0.1.0 : un manoir de 5 pièces,
 * 3 suspects, un crime dans la bibliothèque à 21 h 00. Elle sera remplacée par les enquêtes
 * générées (D1) et les trajets calculés (D3) dans les versions suivantes.
 */
public final class ScenarioDemo {

    public static final String BIBLIOTHEQUE = "bibliotheque";
    public static final String SALON = "salon";
    public static final String HALL = "hall";
    public static final String CUISINE = "cuisine";
    public static final String JARDIN = "jardin";

    public static final int H20_30 = 20 * 60 + 30;
    public static final int H20_45 = 20 * 60 + 45;
    public static final int H21_00 = 21 * 60;
    public static final int H21_15 = 21 * 60 + 15;
    public static final int H21_30 = 21 * 60 + 30;

    private ScenarioDemo() {
    }

    public static ScenarioInterrogatoire manoir() {
        Plan plan = new Plan(List.of(BIBLIOTHEQUE, SALON, HALL, CUISINE, JARDIN))
                .relier(BIBLIOTHEQUE, SALON, 5)
                .relier(BIBLIOTHEQUE, HALL, 5)
                .relier(SALON, HALL, 5)
                .relier(HALL, CUISINE, 10)
                .relier(HALL, JARDIN, 10)
                .relier(CUISINE, JARDIN, 15)
                .relier(CUISINE, BIBLIOTHEQUE, 20)
                .relier(CUISINE, SALON, 20)
                .relier(JARDIN, BIBLIOTHEQUE, 20)
                .relier(JARDIN, SALON, 20);

        SuspectInterroge paul = new SuspectInterroge("paul", "Paul Mercier", true, Map.of(
                H20_30, HALL, H20_45, HALL, H21_00, BIBLIOTHEQUE, H21_15, SALON, H21_30, SALON));
        SuspectInterroge marie = new SuspectInterroge("marie", "Marie Lenoir", false, Map.of(
                H20_30, CUISINE, H20_45, CUISINE, H21_00, CUISINE, H21_15, JARDIN, H21_30, JARDIN));
        SuspectInterroge louis = new SuspectInterroge("louis", "Louis Garnier", false, Map.of(
                H20_30, SALON, H20_45, HALL, H21_00, HALL, H21_15, SALON, H21_30, CUISINE));

        List<Preuve> preuves = List.of(
                new Preuve("P1", "paul", HALL, H20_45, "Louis a croise Paul dans le hall a 20h45."),
                new Preuve("P2", "paul", SALON, H21_15, "La camera du salon filme Paul a 21h15."),
                new Preuve("P3", "marie", CUISINE, H21_00, "Le chef confirme que Marie etait en cuisine a 21h00."));

        return new ScenarioInterrogatoire(plan, BIBLIOTHEQUE, H21_00, 15,
                List.of(H20_30, H20_45, H21_00, H21_15, H21_30), 15,
                List.of(paul, marie, louis), preuves);
    }
}
