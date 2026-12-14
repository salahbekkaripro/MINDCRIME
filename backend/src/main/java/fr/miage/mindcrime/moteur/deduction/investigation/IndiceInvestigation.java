package fr.miage.mindcrime.moteur.deduction.investigation;
import java.util.Map;
public record IndiceInvestigation(String id, String titre, Map<String,String> predictions) {
    public IndiceInvestigation {
        if (id == null || id.isBlank() || titre == null || titre.isBlank()) throw new IllegalArgumentException("Indice invalide");
        predictions = Map.copyOf(predictions);
        if (predictions.entrySet().stream().anyMatch(e -> e.getKey().isBlank() || e.getValue().isBlank()))
            throw new IllegalArgumentException("Prédiction invalide");
    }
}
