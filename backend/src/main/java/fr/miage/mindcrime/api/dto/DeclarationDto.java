package fr.miage.mindcrime.api.dto;

import fr.miage.mindcrime.application.interrogatoire.DeclarationEnregistree;
import fr.miage.mindcrime.moteur.interrogatoire.ScenarioInterrogatoire;

/** Réponse visible par le joueur : on n'expose jamais si c'est un mensonge. */
public record DeclarationDto(
        String suspectId,
        int instant,
        String instantLibelle,
        String lieuId,
        String texte
) {
    public static DeclarationDto depuisDomaine(DeclarationEnregistree d) {
        String libelle = ScenarioInterrogatoire.libelle(d.instant());
        String texte = d.lieu() == null
                ? "Je ne m'en souviens pas."
                : "A " + libelle + ", j'etais dans le lieu : " + ScenarioVisibleDto.nomLieu(d.lieu()) + ".";
        return new DeclarationDto(d.suspectId(), d.instant(), libelle, d.lieu(), texte);
    }
}
