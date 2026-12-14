package fr.miage.mindcrime.api.dto;

import fr.miage.mindcrime.moteur.contraintes.CompletudeAnalyse;
import fr.miage.mindcrime.moteur.contraintes.ResultatExtraction;
import fr.miage.mindcrime.moteur.contraintes.StatutExtraction;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/** Contrat public explicite : résultat, garantie et données d'entrée incomplètes sont distincts. */
public record NoyauMinimalReponse(UUID partieId, String revision, String perimetre, String profilRegles,
                                 StatutExtraction statut, ResultatExtraction.Minimalite minimalite,
                                 Motif motif, String message, List<UUID> references,
                                 List<DeclarationContrainteReponse> declarationsNoyau,
                                 CompletudeAnalyse completude, List<NonExploitableReponse> nonExploitables,
                                 int nombreAppels, ResultatExtraction.CauseInterruption causeInterruption) {
    public enum Motif { CONTRAINTES_DE_PRESENCE_INCOMPATIBLES }
    public record NonExploitableReponse(UUID id, List<String> raisons) { }

    public static NoyauMinimalReponse depuis(ResultatExtraction resultat) {
        var declarations = resultat.declarationsNoyau().stream().map(DeclarationContrainteReponse::depuis).toList();
        var exclus = resultat.nonExploitables().stream().sorted(Comparator.comparing(d -> d.id().toString()))
                .map(d -> new NonExploitableReponse(d.id(), d.raisons().stream().sorted().toList())).toList();
        return new NoyauMinimalReponse(resultat.partieId(), resultat.revision(), resultat.perimetre(), resultat.profilRegles(),
                resultat.statut(), resultat.minimalite(), resultat.statut() == StatutExtraction.NOYAU_TROUVE
                ? Motif.CONTRAINTES_DE_PRESENCE_INCOMPATIBLES : null, resultat.explication(),
                declarations.stream().map(DeclarationContrainteReponse::id).toList(), declarations,
                resultat.completude(), exclus, resultat.nombreAppels(), resultat.causeInterruption().orElse(null));
    }
}
