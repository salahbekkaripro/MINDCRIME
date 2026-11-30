package fr.miage.mindcrime.api.dto;

import fr.miage.mindcrime.api.dto.chronologies.*;
import fr.miage.mindcrime.application.deduction.AnalyseDeduction;
import fr.miage.mindcrime.application.enquetecommune.*;
import fr.miage.mindcrime.moteur.contraintes.Declaration;
import java.util.*;
import java.util.stream.Collectors;

/** Projection exclusivement publique du parcours commun. */
public record EtatEnqueteJeu(String partieId, String jour, EnqueteVisibleDto enquete,
        List<Reference> suspects, List<Reference> lieux, List<Horaire> horaires,
        List<Declaration> temoignages, AnalyseReponse contradictions, List<Reponse> reponses,
        ReseauLieuxDto reseau, List<VerificationDeplacementDto> deplacements, AnalyseDeduction deduction) {
    public record Reference(String id, String nom, UUID reference) { }
    public record Horaire(int minutes, String libelle) { }
    public record Reponse(String suspectId, int instant, String lieuId, String texte, UUID declarationId) { }
    public static EtatEnqueteJeu depuis(ServicePartieLiee.Etat etat) {
        var p = etat.partie();
        var noms = p.lieux().stream().collect(Collectors.toMap(l -> l.id(), l -> l.nom()));
        return new EtatEnqueteJeu(p.id(), p.jour(), EnqueteVisibleDto.depuisDomaine(p.enquetePublique()),
                p.suspects().stream().map(s -> new Reference(s.id(), s.nom(), p.reference("suspect", s.id()))).toList(),
                p.lieux().stream().map(l -> new Reference(l.id(), l.nom(), p.reference("lieu", l.id()))).toList(),
                p.creneaux().stream().map(c -> new Horaire(PartieLiee.minutes(c.ordre()), c.libelle())).toList(),
                etat.declarations().declarations(), AnalyseReponse.depuis(etat.contradictions()),
                etat.reponses().stream().map(r -> new Reponse(r.suspectId(), r.instant(), r.lieuId(),
                        r.lieuId() == null ? "Je ne m'en souviens pas." : "À %02dh%02d, j’étais dans le lieu : %s."
                                .formatted(r.instant() / 60, r.instant() % 60, noms.get(r.lieuId())), r.declarationId())).toList(),
                ReseauLieuxDto.depuisDomaine(etat.reseau()),
                etat.deplacements().stream().map(d -> VerificationDeplacementDto.depuisDomaine(d, noms::get)).toList(),
                etat.deduction().orElse(null));
    }
}
