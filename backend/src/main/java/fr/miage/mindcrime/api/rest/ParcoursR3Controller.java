package fr.miage.mindcrime.api.rest;

import fr.miage.mindcrime.api.dto.*;
import fr.miage.mindcrime.api.dto.chronologies.EtapeEmploiDuTempsDto;
import fr.miage.mindcrime.api.dto.chronologies.VerificationEmploiDuTempsDto;
import fr.miage.mindcrime.moteur.chronologies.EmploiDuTemps;
import fr.miage.mindcrime.api.dto.chronologies.VerificationDeplacementDto;
import fr.miage.mindcrime.application.enquetecommune.*;
import fr.miage.mindcrime.application.port.IdentiteLecteur;
import fr.miage.mindcrime.application.interrogatoire.JouerAlibiUseCase;
import fr.miage.mindcrime.moteur.contraintes.NatureContrainte;
import fr.miage.mindcrime.moteur.modele.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.time.LocalTime;
import java.util.*;

@RestController
@RequestMapping("/api/v1/enquetes-jeu-r3")
public class ParcoursR3Controller {
    private final ServiceParcoursR3 service;
    private final IdentiteLecteur identite;
    public ParcoursR3Controller(ServiceParcoursR3 service,IdentiteLecteur identite) {this.service=service;this.identite=identite;}
    private UUID lecteur(Principal p) {
        if(p==null || !p.getName().equals(identite.nom()))throw new fr.miage.mindcrime.application.alibi.ContexteInaccessible();
        return identite.acteurId();
    }
    @ModelAttribute void pasDeCache(jakarta.servlet.http.HttpServletResponse reponse) { reponse.setHeader("Cache-Control","no-store"); }
    public record Creation(@Valid GenererEnqueteRequest generation,PortParcoursR3.Mode mode) { }
    public record HoraireSuspect(@NotBlank String suspectId,
            @NotNull @Size(min = 1, max = EmploiDuTemps.ETAPES_MAX) List<@NotNull @Valid EtapeEmploiDuTempsDto> etapes) { }
    public record Question(@NotBlank String suspectId,@Min(1200) @Max(1320) int instant) { }
    public record Declaration(@NotBlank String suspectId,@NotNull List<String> lieux,@Min(1200) @Max(1320) int instant,@NotNull NatureContrainte nature) { }
    public record Reponse(@NotBlank String lieu,@NotNull Integer questionInstant) { }
    public record Accusation(@NotBlank String suspectId) { }
    public record Revision(@NotBlank String revision) { }
    public record AlibiPublic(String statut,int questionsRestantes,Integer questionInstant,String questionLibelle,
                              List<PartieAlibiDto.ReponseDto> reponses,String verdict) { }
    public record Vue(EtatEnqueteJeu dossier,String mode,String difficulte,int budgetIndicesMax,int scoreDifficulte,
                      int budgetRestant,InstantaneContraintesReponse contraintes,ConseilR3 conseil,
                      List<ServiceParcoursR3.Piece> pieces,List<PortParcoursR3.Examen> examens,
                      AlibiPublic alibi,ScenarioAlibiDto scenarioAlibi, List<VerificationEmploiDuTempsDto> emploisDuTemps) { }
    private Vue vue(ServiceParcoursR3.Etat e) {
        var ancien=EtatEnqueteJeu.depuis(e.dossier());var p=e.dossier().partie();var m=e.metadonnees();
        var publique=new Enquete(m.id(),m.partieId(),m.seed(),m.crime(),m.suspects(),m.lieux(),m.creneaux(),p.indices(),
                new VeriteTerrain("NON_EXPOSE",Map.of()),e.dossier().deduction().map(a->a.coupableUnique()?StatutUnicite.COUPABLE_UNIQUE:StatutUnicite.SOLUTIONS_MULTIPLES)
                    .orElse(StatutUnicite.SOLUTIONS_MULTIPLES),m.difficulte(),m.budgetIndicesMax(),m.scoreDifficulte());
        var affichage=EnqueteVisibleDto.depuisDomaine(publique);
        String statut=e.dossier().deduction().map(a->switch(a.conclusion()) {
            case SCENARIO_UNIQUE -> "COUPABLE_UNIQUE";
            case PLUSIEURS_SCENARIOS -> "SOLUTIONS_MULTIPLES";
            case AUCUN_SCENARIO -> "AUCUNE_SOLUTION";
            case INDETERMINE -> "INDETERMINE";
        }).orElse("NON_ANALYSE");
        affichage=new EnqueteVisibleDto(affichage.id(),affichage.partieId(),affichage.seed(),affichage.crime(),affichage.suspects(),affichage.lieux(),
            affichage.indicesVisibles(),statut,affichage.difficulte(),affichage.budgetIndicesMax(),affichage.scoreDifficulte());
        var dossier=new EtatEnqueteJeu(ancien.partieId(),ancien.jour(),affichage,ancien.suspects(),ancien.lieux(),ancien.horaires(),
            ancien.temoignages(),ancien.contradictions(),ancien.reponses(),ancien.reseau(),ancien.deplacements(),ancien.deduction());
        PartieAlibiDto a=e.alibi()==null?null:PartieAlibiDto.depuisDomaine(e.alibi());
        return new Vue(dossier,e.mode().name(),m.difficulte().name(),m.budgetIndicesMax(),m.scoreDifficulte(),
            Math.max(0,m.budgetIndicesMax()-e.examens().size()-(int)e.pieces().stream().filter(ServiceParcoursR3.Piece::revelee).count()),
            InstantaneContraintesReponse.depuis(e.contraintes()),e.conseil(),e.pieces(),e.examens(),
            a==null?null:new AlibiPublic(a.statut(),a.questionsRestantes(),a.questionInstant(),a.questionLibelle(),a.reponses(),a.verdict()),
            e.scenarioAlibi()==null?null:ScenarioAlibiDto.depuisDomaine(e.scenarioAlibi(),
                e.scenarioAlibi().suspects().stream().filter(s->s.coupable()).findFirst().orElseThrow(),JouerAlibiUseCase.QUESTIONS_PAR_PARTIE),
            e.emploisDuTemps().stream().map(v -> VerificationEmploiDuTempsDto.depuisDomaine(v,
                    VerificationDeplacementDto.nomsDepuis(e.dossier().reseau()))).toList());
    }
    @PostMapping ResponseEntity<Vue> creer(@Valid @RequestBody Creation c,Principal p) {
        lecteur(p);var r=c.generation()==null?new GenererEnqueteRequest(null,null):c.generation();
        var e=service.creer(identite,r.seedOuDefaut(),r.nombreSuspectsOuDefaut(),r.difficulteOuDefaut(),r.budgetIndicesMaxOuDefaut(),
            c.mode()==null?PortParcoursR3.Mode.ENQUETE:c.mode());
        return ResponseEntity.status(201).cacheControl(CacheControl.noStore()).body(vue(e));
    }
    @GetMapping("/{id}") Vue lire(@PathVariable UUID id,Principal p) {return vue(service.consulter(id,lecteur(p)));}
    @PostMapping("/{id}/pieces/{piece}") Vue reveler(@PathVariable UUID id,@PathVariable String piece,Principal p) {return vue(service.reveler(id,lecteur(p),piece));}
    @PostMapping("/{id}/examens") Vue examiner(@PathVariable UUID id,@Valid @RequestBody Question q,Principal p) {return vue(service.examiner(id,lecteur(p),q.suspectId(),q.instant()));}
    @PostMapping("/{id}/recommandations") ConseilR3 recommander(@PathVariable UUID id,Principal p) {return service.recommander(id,lecteur(p));}
    @PostMapping("/{id}/deduction") Vue analyser(@PathVariable UUID id,Principal p) {return vue(service.analyser(id,lecteur(p)));}
    @PostMapping("/{id}/declarations") Vue declarer(@PathVariable UUID id,@Valid @RequestBody Declaration d,Principal p) {return vue(service.declarer(id,lecteur(p),d.suspectId(),d.lieux(),d.instant(),d.nature()));}
    @PostMapping("/{id}/noyau-minimal") NoyauMinimalReponse expliquer(@PathVariable UUID id,@Valid @RequestBody Revision r,Principal p) {return NoyauMinimalReponse.depuis(service.expliquer(id,lecteur(p),r.revision()));}
    @PostMapping("/{id}/questions") Vue interroger(@PathVariable UUID id,@Valid @RequestBody Question q,Principal p) {return vue(service.interroger(id,lecteur(p),q.suspectId(),q.instant()));}
    @PostMapping("/{id}/alibi/reponses") Vue repondre(@PathVariable UUID id,@Valid @RequestBody Reponse r,Principal p) {return vue(service.repondreAlibi(id,lecteur(p),r.lieu(),r.questionInstant()));}
    @PostMapping("/{id}/accusations") fr.miage.mindcrime.application.enqueteur.ResultatAccusation accuser(@PathVariable UUID id,@Valid @RequestBody Accusation a,Principal p) {return service.accuser(id,lecteur(p),a.suspectId());}
    @PostMapping("/{id}/emplois-du-temps")
    Vue verifierEmploiDuTemps(@PathVariable UUID id, @Valid @RequestBody HoraireSuspect horaire, Principal p) {
        var emploi = new EmploiDuTemps(horaire.etapes().stream().map(EtapeEmploiDuTempsDto::versDomaine).toList());
        return vue(service.verifierEmploiDuTemps(id, lecteur(p), horaire.suspectId(), emploi));
    }

    @PostMapping("/{id}/deplacements") VerificationDeplacementDto trajet(@PathVariable UUID id,@Valid @RequestBody EnqueteJeuController.Deplacement d,Principal p) {
        return VerificationDeplacementDto.depuisDomaine(service.deplacement(id,lecteur(p),d.suspectId(),d.lieuDepart(),d.lieuArrivee(),LocalTime.parse(d.heureDepart()),LocalTime.parse(d.heureArrivee())),x->x);
    }
}
