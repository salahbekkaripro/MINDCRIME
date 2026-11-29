package fr.miage.mindcrime.api.dto.chronologies;

import fr.miage.mindcrime.api.dto.LieuDto;
import fr.miage.mindcrime.moteur.chronologies.ReseauLieux;

import java.util.List;

/** Réseau de lieux visible par le joueur : toutes ces informations sont publiques. */
public record ReseauLieuxDto(String id, String nom, boolean complet, List<LieuDto> lieux, List<LiaisonDto> liaisons) {

    /** @param dureeMinutes {@code null} si la durée de la liaison est inconnue */
    public record LiaisonDto(String lieuA, String lieuB, Integer dureeMinutes) {
    }

    public static ReseauLieuxDto depuisDomaine(ReseauLieux reseau) {
        return new ReseauLieuxDto(
                reseau.id(),
                reseau.nom(),
                reseau.complet(),
                reseau.lieux().stream().map(l -> new LieuDto(l.id(), l.nom())).toList(),
                reseau.liaisons().stream().map(l -> new LiaisonDto(l.lieuA(), l.lieuB(), l.dureeMinutes())).toList()
        );
    }
}
