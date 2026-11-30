package fr.miage.mindcrime.moteur.deduction;

import java.util.List;
import java.util.Map;

public record ScenarioAVerifier(Map<String, String> affectations, List<RaisonIncertitude> raisons) {
    public ScenarioAVerifier {
        affectations = new Hypothese(affectations).affectations();
        // Les analyses enregistrées avant l'ajout des raisons ne contiennent que les affectations.
        raisons = raisons == null || raisons.isEmpty()
                ? List.of(RaisonIncertitude.INFORMATIONS_INSUFFISANTES) : List.copyOf(raisons);
    }
}
