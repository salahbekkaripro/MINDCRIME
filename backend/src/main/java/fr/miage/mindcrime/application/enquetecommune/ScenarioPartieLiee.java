package fr.miage.mindcrime.application.enquetecommune;

import fr.miage.mindcrime.moteur.chronologies.*;
import fr.miage.mindcrime.moteur.interrogatoire.*;
import fr.miage.mindcrime.moteur.modele.TypeIndice;
import java.util.*;

/** Alimente D4 avec la vérité privée D1 et les trajets calculés par D3. */
public final class ScenarioPartieLiee {
    public ScenarioInterrogatoire construire(PartieLiee p, ReseauLieux reseau) {
        var plan = plan(p,reseau);
        var suspects = p.suspects().stream().map(s -> new SuspectInterroge(s.id(), s.nom(),
                s.id().equals(p.coupable()), p.positions().get(s.id()))).toList();
        var preuves = p.indices().stream().filter(i -> i.type() == TypeIndice.PRESENCE_LIEU
                || i.type() == TypeIndice.ALIBI_CONFIRME || i.type() == TypeIndice.INDICE_MATERIEL)
                .map(i -> new Preuve(i.id(), i.suspectId(), i.lieuId(), PartieLiee.minutes(i.creneau().ordre()), i.description())).toList();
        return new ScenarioInterrogatoire(plan, p.crime().lieuId(), PartieLiee.minutes(p.crime().creneau().ordre()),
                0, p.creneaux().stream().map(c -> PartieLiee.minutes(c.ordre())).toList(), 60, suspects, preuves);
    }
    public Plan plan(PartieLiee p, ReseauLieux reseau) {
        var plan = new Plan(p.lieux().stream().map(l -> l.id()).toList());
        var calcul = new CalculateurTrajet();
        for (String a : plan.lieux()) for (String b : plan.lieux()) {
            if (a.compareTo(b) < 0) {
                var trajet = calcul.plusCourt(reseau, a, b, CalculateurTrajet.PolitiqueDureeInconnue.IGNORER)
                        .orElseThrow(() -> new IllegalStateException("Plan de partie non vérifiable"));
                plan.relier(a, b, trajet.dureeMinutes());
            }
        }
        return plan;
    }
}
