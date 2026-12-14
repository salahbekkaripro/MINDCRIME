package fr.miage.mindcrime.application.enquetecommune;

import fr.miage.mindcrime.application.alibi.*;
import fr.miage.mindcrime.application.chronologies.*;
import fr.miage.mindcrime.application.deduction.*;
import fr.miage.mindcrime.application.enqueteur.GenererEnqueteUseCase;
import fr.miage.mindcrime.application.port.*;
import fr.miage.mindcrime.application.port.chronologies.ReseauLieuxPort;
import fr.miage.mindcrime.moteur.chronologies.*;
import fr.miage.mindcrime.moteur.contraintes.*;
import fr.miage.mindcrime.moteur.generation.GenerateurEnqueteBacktracking;
import fr.miage.mindcrime.moteur.interrogatoire.*;
import java.time.*;
import java.util.*;

/** Orchestration des cinq domaines, sans recopier leurs algorithmes. */
public final class ServicePartieLiee {
    private final PortPartiesLiees parties;
    private final EnqueteRepositoryPort enquetes;
    private final GenererEnqueteUseCase generer;
    private final GenerateurEnqueteBacktracking generateur;
    private final PortDossierTemoignages dossiers;
    private final ReseauLieuxPort reseaux;
    private final ServiceDeduction deductions;
    private final VerifierDeplacementUseCase deplacements;
    private final EvaluationsPartieLiee evaluations = new EvaluationsPartieLiee();
    private final AnalyseurContraintesUnaires contraintes = new AnalyseurContraintesUnaires();
    private final SelecteurReponse selecteur = new SelecteurReponse();

    public ServicePartieLiee(PortPartiesLiees parties, EnqueteRepositoryPort enquetes,
            GenererEnqueteUseCase generer, GenerateurEnqueteBacktracking generateur,
            PortDossierTemoignages dossiers, ReseauLieuxPort reseaux, ServiceDeduction deductions,
            VerifierDeplacementUseCase deplacements) {
        this.parties = parties; this.enquetes = enquetes; this.generer = generer; this.generateur = generateur;
        this.dossiers = dossiers; this.reseaux = reseaux; this.deductions = deductions; this.deplacements = deplacements;
    }
    public record Etat(PartieLiee partie, InstantaneDeclarations declarations, ResultatAnalyse contradictions,
            List<PortPartiesLiees.Memoire> reponses, ReseauLieux reseau, List<VerificationEnregistree> deplacements,
            Optional<AnalyseDeduction> deduction) { }

    public Etat creer(IdentiteLecteur lecteur, long seed, int nombreSuspects) {
        return creer(lecteur,seed,nombreSuspects,fr.miage.mindcrime.moteur.modele.NiveauDifficulte.MOYEN,
                fr.miage.mindcrime.moteur.modele.NiveauDifficulte.MOYEN.budgetIndicesParDefaut(nombreSuspects));
    }
    public Etat creer(IdentiteLecteur lecteur, long seed, int nombreSuspects,
                     fr.miage.mindcrime.moteur.modele.NiveauDifficulte difficulte, int budget) {
        return parties.creation(() -> {
            UUID id = UUID.randomUUID(); enquetes.creerPartie(id.toString());
            var p = PartieLiee.depuis(generer.executer(id.toString(), seed, nombreSuspects,difficulte,budget), generateur.grapheLieuxParDefaut());
            parties.initialiser(p, lecteur.acteurId(), lecteur.nom());
            return dossiers.dansTransaction(id, lecteur.acteurId(), e -> etat(p, lecteur.acteurId(), e.charger()));
        });
    }
    private PartieLiee charger(UUID id, UUID lecteur) {
        return parties.charger(id, lecteur).orElseThrow(() -> new ContexteInaccessible());
    }
    private ReseauLieux reseau(PartieLiee p) {
        return reseaux.trouver(p.reseauId()).orElseThrow(() -> new IllegalStateException("Réseau manquant"));
    }
    private Etat etat(PartieLiee p, UUID lecteur, InstantaneDeclarations declarations) {
        var reseau = reseau(p);
        return new Etat(p, declarations, contraintes.analyser(declarations), parties.reponses(p.uuid()), reseau,
                deplacements.historique(p.id()), deductions.consulter(evaluations.contexte(p, lecteur, declarations, reseau)));
    }
    public Etat consulter(UUID id, UUID lecteur) {
        return parties.transaction(id, () -> {
            var p = charger(id, lecteur);
            return dossiers.dansTransaction(id, lecteur, e -> etat(p, lecteur, e.charger()));
        });
    }
    public Etat interroger(UUID id, UUID lecteur, String suspect, int minute) {
        return parties.transaction(id, () -> {
            var p = charger(id, lecteur);
            var scenario = new ScenarioPartieLiee().construire(p, reseau(p));
            var personne = scenario.suspect(suspect).orElseThrow(() -> new IllegalArgumentException("Suspect inconnu"));
            if (!scenario.instantValide(minute)) throw new IllegalArgumentException("Créneau inconnu");
            return dossiers.dansTransaction(id, lecteur, e -> {
                var faits = new ArrayList<Fait>();
                scenario.preuvesSur(suspect).forEach(preuve -> faits.add(preuve.enFait()));
                var regles = new ArrayList<>(evaluations.indices(p, lecteur));
                parties.reponses(id).stream().filter(r -> r.suspectId().equals(suspect) && r.lieuId() != null).forEach(r -> {
                    faits.add(new Fait(r.lieuId(), r.instant()));
                    regles.add(new Declaration(r.declarationId(), id, lecteur, p.reference("suspect", suspect),
                            p.reference("lieu", r.lieuId()), p.instant(r.instant()), NatureDeclaration.PRESENCE));
                });
                var reponse = selecteur.choisir(scenario, personne, minute, faits,
                        f -> evaluations.coherent(p, lecteur, regles, suspect, f.instant(), f.lieu()));
                UUID declaration = null;
                if (reponse.lieu() != null) {
                    declaration = UUID.randomUUID();
                    e.verifierReferences(p.reference("suspect", suspect), p.reference("lieu", reponse.lieu()));
                    e.enregistrer(new Declaration(declaration, id, lecteur, p.reference("suspect", suspect),
                            p.reference("lieu", reponse.lieu()), p.instant(minute), NatureDeclaration.PRESENCE));
                }
                parties.memoriser(id, new PortPartiesLiees.Memoire(suspect, minute, reponse.lieu(), reponse.mensonge(), declaration));
                return etat(p, lecteur, e.charger());
            });
        });
    }
    public AnalyseDeduction analyser(UUID id, UUID lecteur) {
        return parties.transaction(id, () -> {
            var p = charger(id, lecteur);
            return dossiers.dansTransaction(id, lecteur,
                    e -> deductions.analyser(evaluations.contexte(p, lecteur, e.charger(), reseau(p))));
        });
    }
    public VerificationEnregistree deplacement(UUID id, UUID lecteur, String suspect, String depart,
            String arrivee, LocalTime heureDepart, LocalTime heureArrivee) {
        return parties.transaction(id, () -> {
            var p = charger(id, lecteur);
            if (p.suspects().stream().noneMatch(s -> s.id().equals(suspect))) throw new IllegalArgumentException("Suspect inconnu");
            return deplacements.executer(id.toString(), p.reseauId(), suspect,
                    new DeplacementDeclare(depart, heureDepart, arrivee, heureArrivee));
        });
    }
}
