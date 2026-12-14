package fr.miage.mindcrime.application.enquetecommune;

import fr.miage.mindcrime.application.alibi.*;
import fr.miage.mindcrime.application.deduction.*;
import fr.miage.mindcrime.application.chronologies.VerifierDeplacementUseCase;
import fr.miage.mindcrime.application.chronologies.VerifierEmploiDuTempsUseCase;
import fr.miage.mindcrime.application.chronologies.EmploiDuTempsVerifie;
import fr.miage.mindcrime.moteur.chronologies.EmploiDuTemps;
import fr.miage.mindcrime.application.enqueteur.*;
import fr.miage.mindcrime.application.interrogatoire.*;
import fr.miage.mindcrime.application.port.*;
import fr.miage.mindcrime.application.port.chronologies.ReseauLieuxPort;
import fr.miage.mindcrime.moteur.contraintes.*;
import fr.miage.mindcrime.moteur.interrogatoire.*;
import fr.miage.mindcrime.moteur.modele.*;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.function.Function;

/** Orchestration collective R3, sous verrou de Partie ; aucun algorithme étudiant recopié. */
@Service
public class ServiceParcoursR3 {
    public static final class Conflit extends RuntimeException { public Conflit(String s) { super(s); } }
    public record Piece(String id,String titre,boolean revelee) { }
    public record Etat(ServicePartieLiee.Etat dossier, Enquete metadonnees, PortParcoursR3.Mode mode,
                       InstantaneContraintes contraintes, ConseilR3 conseil, List<Piece> pieces,
                       List<PortParcoursR3.Examen> examens, PartieAlibi alibi, ScenarioInterrogatoire scenarioAlibi,
                       List<EmploiDuTempsVerifie> emploisDuTemps) { }
    private final ServicePartieLiee commun;
    private final PortPartiesLiees parties;
    private final PortParcoursR3 parcours;
    private final EnqueteRepositoryPort enquetes;
    private final PortDossierTemoignages dossiers;
    private final ConsulterContraintes contraintes;
    private final SoumettreContrainte soumettre;
    private final ExpliquerContradiction expliquer;
    private final ReseauLieuxPort reseaux;
    private final ServiceDeduction deductions;
    private final VerifierDeplacementUseCase deplacements;
    private final VerifierEmploiDuTempsUseCase emploisDuTemps;
    private final PartieAlibiRepositoryPort alibis;
    private final AccuserSuspectUseCase accusations;
    public ServiceParcoursR3(ServicePartieLiee commun,PortPartiesLiees parties,PortParcoursR3 parcours,
        EnqueteRepositoryPort enquetes,PortDossierTemoignages dossiers,ConsulterContraintes contraintes,
        SoumettreContrainte soumettre,ExpliquerContradiction expliquer,ReseauLieuxPort reseaux,
        ServiceDeduction deductions,VerifierDeplacementUseCase deplacements,PartieAlibiRepositoryPort alibis,
        AccuserSuspectUseCase accusations, VerifierEmploiDuTempsUseCase emploisDuTemps) {
        this.emploisDuTemps = emploisDuTemps;
        this.commun=commun;this.parties=parties;this.parcours=parcours;this.enquetes=enquetes;
        this.dossiers=dossiers;this.contraintes=contraintes;this.soumettre=soumettre;this.expliquer=expliquer;
        this.reseaux=reseaux;this.deductions=deductions;this.deplacements=deplacements;this.alibis=alibis;this.accusations=accusations;
    }
    private PartieLiee charger(UUID id,UUID lecteur) { return parties.chargerPrive(id,lecteur).orElseThrow(ContexteInaccessible::new); }
    private <T> T transaction(UUID id,UUID lecteur,Function<PartieLiee,T> operation) {
        return parties.transaction(id,()->operation.apply(charger(id,lecteur)));
    }
    private void enquete(PartieLiee p) { if(parcours.mode(p.uuid())!=PortParcoursR3.Mode.ENQUETE) throw new Conflit("Cette action appartient au mode Enquête."); }
    private JouerAlibiUseCase alibi(PartieLiee p) {
        return new JouerAlibiUseCase(new ScenarioPartieLiee().construire(p,reseaux.trouver(p.reseauId()).orElseThrow()),alibis);
    }
    private PartieLiee visible(PartieLiee p) {
        if(!parcours.estLiee(p.uuid()))return p;
        var ids=parcours.indices(p.uuid());
        return p.avecIndices(p.indices().stream().filter(i->ids.contains(i.id())).toList());
    }
    private Enquete metadata(PartieLiee p) { return enquetes.trouverParIdEtPartie(p.id(),p.enqueteId()).orElseThrow(); }
    private InstantaneContraintes faits(PartieLiee p,UUID lecteur) { return contraintes.charger(p.uuid(),lecteur); }
    private ContexteDeductionR3.Prepare modele(PartieLiee p,UUID lecteur,InstantaneContraintes f) {
        return new ContexteDeductionR3().preparer(visible(p),lecteur,f,reseaux.trouver(p.reseauId()).orElseThrow());
    }
    public Etat creer(IdentiteLecteur lecteur,long seed,int n,NiveauDifficulte niveau,int budget,PortParcoursR3.Mode mode) {
        return parties.creation(()->{
            var initial=commun.creer(lecteur,seed,n,niveau,budget).partie();
            parcours.initialiser(initial.uuid(),mode);
            // Les routes autonomes refusent cette Partie ; la projection commune filtre les indices.
            if(mode==PortParcoursR3.Mode.ALIBI) alibi(initial).demarrer(initial.id());
            return etat(initial,lecteur.acteurId());
        });
    }
    public Etat consulter(UUID id,UUID lecteur) { return transaction(id,lecteur,p->etat(p,lecteur)); }
    private Etat etat(PartieLiee p,UUID lecteur) {
        var ancien=dossiers.chargerAccessibles(p.uuid(),lecteur);
        var f=faits(p,lecteur);
        var mode=parcours.mode(p.uuid());
        var calcul=mode==PortParcoursR3.Mode.ENQUETE?modele(p,lecteur,f):null;
        var classique=new ServicePartieLiee.Etat(visible(p),ancien,new AnalyseurContraintesUnaires().analyser(ancien),
                parties.reponses(p.uuid()),reseaux.trouver(p.reseauId()).orElseThrow(),deplacements.historique(p.id()),
                calcul==null?Optional.empty():deductions.consulter(calcul.contexte()));
        var pieces=!parcours.estLiee(p.uuid())?List.<Piece>of():p.indices().stream().sorted(Comparator.comparing(Indice::id)).map(i->new Piece(
                p.reference("piece",i.id()).toString(),"Pièce d’enquête",parcours.indices(p.uuid()).contains(i.id()))).toList();
        return new Etat(classique,metadata(p),mode,f,mode==PortParcoursR3.Mode.ENQUETE?parcours.conseil(p.uuid(),f.revision()).orElse(null):null,
                mode==PortParcoursR3.Mode.ENQUETE?pieces:List.of(),parcours.examens(p.uuid()),
                mode==PortParcoursR3.Mode.ALIBI?alibis.trouver(p.id()).orElseThrow():null,
                mode==PortParcoursR3.Mode.ALIBI?new ScenarioPartieLiee().construire(p,classique.reseau()):null, emploisDuTemps.historique(p.id()));
    }
    private int depenses(PartieLiee p) { return parcours.examens(p.uuid()).size()+parcours.indices(p.uuid()).size(); }
    private void budget(PartieLiee p) { if(!parcours.estLiee(p.uuid()))throw new Conflit("Créez une nouvelle partie pour les examens R3 ; les données R2 restent consultables."); if(depenses(p)>=metadata(p).budgetIndicesMax()) throw new Conflit("Le budget d’examens est épuisé."); }
    public Etat reveler(UUID id,UUID lecteur,String piece) {
        return transaction(id,lecteur,p->{
            enquete(p);
            var i=p.indices().stream().filter(x->p.reference("piece",x.id()).toString().equals(piece)).findFirst().orElseThrow(ContexteInaccessible::new);
            if(!parcours.indices(id).contains(i.id())) {
                budget(p);
                dossiers.dansTransaction(id,lecteur,e->{
                    e.enregistrer(new Declaration(p.reference("indice",i.id()),id,lecteur,p.reference("suspect",i.suspectId()),p.reference("lieu",i.lieuId()),
                        p.instant(PartieLiee.minutes(i.creneau().ordre())),i.type()==TypeIndice.ABSENCE_LIEU?NatureDeclaration.ABSENCE:NatureDeclaration.PRESENCE));
                    parcours.reveler(id,i.id());return true;
                });
            }
            return etat(p,lecteur);
        });
    }
    public Etat examiner(UUID id,UUID lecteur,String suspect,int instant) {
        return transaction(id,lecteur,p->{
            enquete(p);
            if(p.suspects().stream().noneMatch(s->s.id().equals(suspect)) || p.creneaux().stream().noneMatch(c->PartieLiee.minutes(c.ordre())==instant))
                throw new IllegalArgumentException("Vérification inconnue");
            if(parcours.examens(id).stream().noneMatch(e->e.suspect().equals(suspect)&&e.instant()==instant)) {
                budget(p);String lieu=p.positions().get(suspect).get(instant);UUID declaration=UUID.randomUUID();
                dossiers.dansTransaction(id,lecteur,e->{
                    e.enregistrer(new Declaration(declaration,id,lecteur,p.reference("suspect",suspect),p.reference("lieu",lieu),p.instant(instant),NatureDeclaration.PRESENCE));
                    parcours.examiner(id,new PortParcoursR3.Examen(suspect,instant,lieu,declaration));return true;
                });
            }
            return etat(p,lecteur);
        });
    }
    public ConseilR3 recommander(UUID id,UUID lecteur) {
        return transaction(id,lecteur,p->{
            enquete(p);var f=faits(p,lecteur);var calcul=modele(p,lecteur,f);
            var examens=parcours.examens(id);
            var scores=calcul.modele().questions().stream().filter(q->examens.stream().noneMatch(e->e.suspect().equals(q.suspect())&&e.instant()==q.instant())).toList();
            String statut=calcul.contradiction()?"CONTRADICTIONS":!calcul.modele().exhaustive()?"INCOMPLET":
                calcul.modele().candidats().isEmpty()?"AUCUN_CANDIDAT":depenses(p)>=metadata(p).budgetIndicesMax()?"BUDGET_EPUISE":calcul.modele().candidats().size()==1?"UN_CANDIDAT":
                scores.stream().noneMatch(q->q.gainBits()>1e-10)?"AUCUN_GAIN":"RECOMMANDATION";
            var recommande=statut.equals("RECOMMANDATION")?scores.stream().filter(q->q.gainBits()>1e-10).findFirst().orElseThrow().id():null;
            String texte=recommande==null?"Aucune recommandation : "+statut+". Une incertitude ne constitue pas une preuve.":
                "Vérifier cette position devrait le mieux réduire l’incertitude sur le suspect, d’après les trajets compatibles avec les faits connus.";
            var c=new ConseilR3(f.revision(),statut,recommande,statut.equals("RECOMMANDATION")?scores:List.of(),texte,
                "SHANNON_CONDITIONNEL_TRAJETS_UNIFORMES_V1");
            if(parcours.estLiee(id))parcours.conseiller(id,c);return c;
        });
    }
    public Etat analyser(UUID id,UUID lecteur) { return transaction(id,lecteur,p->{enquete(p);deductions.analyser(modele(p,lecteur,faits(p,lecteur)).contexte());return etat(p,lecteur);}); }
    public Etat declarer(UUID id,UUID lecteur,String suspect,List<String> lieux,int instant,NatureContrainte nature) {
        return transaction(id,lecteur,p->{enquete(p);soumettre.executer(id,lecteur,new CommandeContrainte(p.reference("suspect",suspect),p.instant(instant),nature,
            lieux.stream().map(l->p.reference("lieu",l)).collect(java.util.stream.Collectors.toSet())));return etat(p,lecteur);});
    }
    public ResultatExtraction expliquer(UUID id,UUID lecteur,String revision) { return transaction(id,lecteur,p->expliquer.executer(id,lecteur,revision)); }
    public Etat interroger(UUID id,UUID lecteur,String suspect,int instant) {
        return transaction(id,lecteur,p->{
            enquete(p);var scenario=new ScenarioPartieLiee().construire(p,reseaux.trouver(p.reseauId()).orElseThrow());
            var personne=scenario.suspect(suspect).orElseThrow(()->new IllegalArgumentException("Suspect inconnu"));
            if(!scenario.instantValide(instant))throw new IllegalArgumentException("Horaire inconnu");
            return dossiers.dansTransaction(id,lecteur,e->{
                var f=faits(p,lecteur);var sources=new ArrayList<>(f.declarations());
                var precedentes=parties.reponses(id).stream().filter(r->r.suspectId().equals(suspect)&&r.lieuId()!=null)
                    .map(r->new Fait(r.lieuId(),r.instant())).toList();
                var reponse=new SelecteurReponse().choisir(scenario,personne,instant,precedentes,candidat->{
                    var ds=new ArrayList<>(sources);ds.add(new DeclarationContrainte(UUID.randomUUID(),id,lecteur,p.reference("suspect",suspect),p.instant(candidat.instant()),
                        NatureContrainte.PRESENCE,Set.of(p.reference("lieu",candidat.lieu()))));
                    return new VerificateurCoherenceDomaines().verifier(new InstantaneContraintes(id,"QUESTION",f.perimetre(),ds,List.of())).decision()==DecisionCoherence.SAT;
                });
                UUID declaration=null;
                if(reponse.lieu()!=null) { declaration=UUID.randomUUID();e.enregistrer(new Declaration(declaration,id,lecteur,p.reference("suspect",suspect),p.reference("lieu",reponse.lieu()),p.instant(instant),NatureDeclaration.PRESENCE)); }
                parties.memoriser(id,new PortPartiesLiees.Memoire(suspect,instant,reponse.lieu(),reponse.mensonge(),declaration));
                return etat(p,lecteur);
            });
        });
    }
    public Etat repondreAlibi(UUID id,UUID lecteur,String lieu,int questionAttendue) {
        return transaction(id,lecteur,p->{
            if(parcours.mode(id)!=PortParcoursR3.Mode.ALIBI)throw new Conflit("Cette partie n’est pas en mode Alibi.");
            var avant=alibis.trouver(p.id()).orElseThrow();
            if(!Objects.equals(avant.questionCourante(),questionAttendue))throw new Conflit("La question a changé ; actualisez la partie avant de répondre.");
            alibi(p).repondre(p.id(),lieu);
            soumettre.executer(id,lecteur,new CommandeContrainte(p.reference("suspect",p.coupable()),p.instant(avant.questionCourante()),
                NatureContrainte.PRESENCE,Set.of(p.reference("lieu",lieu))));
            return etat(p,lecteur);
        });
    }
    public fr.miage.mindcrime.application.chronologies.VerificationEnregistree deplacement(UUID id,UUID lecteur,String suspect,String depart,String arrivee,java.time.LocalTime h1,java.time.LocalTime h2) {
        return transaction(id,lecteur,p->{
            if(p.suspects().stream().noneMatch(s->s.id().equals(suspect))) throw new IllegalArgumentException("Suspect inconnu");
            return deplacements.executer(p.id(),p.reseauId(),suspect,new fr.miage.mindcrime.moteur.chronologies.DeplacementDeclare(depart,h1,arrivee,h2));
        });
    }
    public Etat verifierEmploiDuTemps(UUID id, UUID lecteur, String suspect, EmploiDuTemps emploi) {
        return transaction(id, lecteur, partie -> {
            if (partie.suspects().stream().noneMatch(s -> s.id().equals(suspect))) {
                throw new IllegalArgumentException("Suspect inconnu");
            }
            emploisDuTemps.executer(partie.id(), partie.reseauId(), suspect, emploi);
            return etat(partie, lecteur);
        });
    }

    public ResultatAccusation accuser(UUID id,UUID lecteur,String suspect) { return transaction(id,lecteur,p->{enquete(p);return accusations.executer(p.id(),p.enqueteId(),suspect);}); }
}
