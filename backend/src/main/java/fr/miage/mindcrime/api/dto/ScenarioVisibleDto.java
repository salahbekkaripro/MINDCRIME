package fr.miage.mindcrime.api.dto;

import fr.miage.mindcrime.moteur.interrogatoire.ScenarioInterrogatoire;

import java.util.List;
import java.util.Map;

/** Ce que le joueur a le droit de voir du scénario : ni le coupable, ni la vérité. */
public record ScenarioVisibleDto(
        String lieuCrime,
        String instantCrimeLibelle,
        List<LieuDto> lieux,
        List<InstantDto> instants,
        List<SuspectVisibleDto> suspects,
        List<PreuveVisibleDto> preuves
) {
    private static final Map<String, String> NOMS = Map.of(
            "bibliotheque", "Bibliotheque",
            "salon", "Salon",
            "hall", "Hall",
            "cuisine", "Cuisine",
            "jardin", "Jardin");

    public record InstantDto(int minutes, String libelle) {
    }

    public record SuspectVisibleDto(String id, String nom) {
    }

    public record PreuveVisibleDto(String id, String suspectId, String description) {
    }

    public static String nomLieu(String id) {
        return NOMS.getOrDefault(id, id);
    }

    public static ScenarioVisibleDto depuisDomaine(ScenarioInterrogatoire s) {
        return new ScenarioVisibleDto(
                nomLieu(s.lieuCrime()),
                ScenarioInterrogatoire.libelle(s.instantCrime()),
                s.plan().lieux().stream().map(id -> new LieuDto(id, nomLieu(id))).toList(),
                s.instants().stream().map(i -> new InstantDto(i, ScenarioInterrogatoire.libelle(i))).toList(),
                s.suspects().stream().map(su -> new SuspectVisibleDto(su.id(), su.nom())).toList(),
                s.preuves().stream().map(p -> new PreuveVisibleDto(p.id(), p.suspectId(), p.description())).toList());
    }
}
