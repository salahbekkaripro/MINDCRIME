package fr.miage.mindcrime.application.deduction.investigation;
import fr.miage.mindcrime.moteur.deduction.*;
import fr.miage.mindcrime.moteur.deduction.investigation.*;
import org.springframework.stereotype.Service;
import java.security.SecureRandom;
import java.util.*;
@Service
public class ServiceInvestigation {
    public static final class Introuvable extends RuntimeException { }
    public static final class ContexteInvalide extends RuntimeException { }
    public record IndicePublic(String id, String titre, boolean examine) { }
    public record EliminationPublique(String candidat, String indiceId, String observation, String explication) { }
    public record Etat(UUID id, long revision, List<String> candidats, Map<String,String> observations,
                       List<IndicePublic> indices, List<EliminationPublique> eliminations, String scenario, String methode) { }
    private final PortInvestigations depot;
    private final CatalogueInvestigation catalogue;
    private final SecureRandom aleatoire = new SecureRandom();
    public ServiceInvestigation(PortInvestigations depot, CatalogueInvestigation catalogue) {
        this.depot = depot; this.catalogue = catalogue;
    }
    public Etat creer(UUID lecteur) {
        var candidats = catalogue.candidats();
        var etat = new Investigation(UUID.randomUUID(), lecteur, catalogue.version(),
                candidats.get(aleatoire.nextInt(candidats.size())), 0, Map.of());
        depot.creer(etat); return projection(etat);
    }
    public Etat consulter(UUID id, UUID lecteur) { return depot.transaction(id, lecteur, this::projection); }
    private ResultatDeduction analyser(Investigation etat) {
        if (!catalogue.version().equals(etat.catalogue())) throw new ContexteInvalide();
        // Un même ensemble d'observations doit fournir le même premier motif après reprise.
        var observations = new TreeMap<>(etat.observations());
        var requete = new RequeteDeduction(etat.id().toString(), etat.revision(),
                List.of(new VariableHypothese("suspect", catalogue.candidats())), "suspect", etat.observations().keySet(), 1000);
        EvaluateurHypothese regles = (h,r) -> {
            var suspect = h.valeur("suspect");
            if (suspect.isEmpty()) return Evaluation.indeterminee();
            boolean informationManquante = false;
            for (var observation : observations.entrySet()) {
                var indice = indice(observation.getKey());
                var prediction = indice.predictions().get(suspect.get());
                if (prediction == null) {
                    informationManquante = true;
                } else if (!prediction.equals(observation.getValue())) {
                    return Evaluation.incompatible(new MotifElimination("INDICE_EXAMINE", List.of(indice.id()), "Résultat observé incompatible avec cette hypothèse."));
                }
            }
            return informationManquante ? Evaluation.indeterminee() : Evaluation.compatible();
        };
        var resultat = new MoteurDeduction(List.of(regles)).analyser(requete);
        if (!resultat.rechercheExhaustive() || !resultat.scenariosAVerifier().isEmpty()) throw new ContexteInvalide();
        return resultat;
    }
    private List<String> candidats(ResultatDeduction resultat) {
        return resultat.scenariosCompatibles().stream().map(h -> h.valeur("suspect").orElseThrow()).sorted().toList();
    }
    private Etat projection(Investigation e) {
        var analyse = analyser(e);
        var eliminations = new ArrayList<EliminationPublique>();
        for (var elimination : analyse.eliminations()) {
            var candidat = elimination.hypothese().valeur("suspect").orElseThrow();
            for (var motif : elimination.motifs()) {
                for (String indiceId : motif.indices()) {
                    String observation = e.observations().get(indiceId);
                    if (observation == null) throw new ContexteInvalide();
                    eliminations.add(new EliminationPublique(candidat, indiceId, observation,
                            candidat + " est écarté : l’indice " + indiceId + " donne « " + observation
                                    + " », ce qui ne correspond pas à cette hypothèse."));
                }
            }
        }
        eliminations.sort(Comparator.comparing(EliminationPublique::candidat).thenComparing(EliminationPublique::indiceId));
        return new Etat(e.id(), e.revision(), candidats(analyse), new TreeMap<>(e.observations()),
                catalogue.indices().stream().map(i -> new IndicePublic(i.id(), i.titre(), e.observations().containsKey(i.id()))).toList(),
                List.copyOf(eliminations),
                "Démonstration fictive autonome D5", "Suspects équiprobables ; coût des examens identique");
    }
    private IndiceInvestigation indice(String id) { return catalogue.indices().stream().filter(i -> i.id().equals(id)).findFirst().orElseThrow(Introuvable::new); }
    public Etat examiner(UUID id, UUID lecteur, String indiceId) {
        return depot.transaction(id, lecteur, e -> {
            projection(e);
            var indice = indice(indiceId);
            if (e.observations().containsKey(indiceId)) return projection(e);
            var reponse = indice.predictions().get(e.resultatPrive());
            if (reponse == null) throw new ContexteInvalide();
            var suivant = e.observer(indiceId, reponse);
            depot.sauver(suivant); return projection(suivant);
        });
    }
    public ClasseurIndices.Classement recommander(UUID id, UUID lecteur) {
        return depot.transaction(id, lecteur, e -> {
            var classement = new ClasseurIndices().classer(candidats(analyser(e)), catalogue.indices().stream()
                    .filter(i -> !e.observations().containsKey(i.id())).toList(), true);
            depot.enregistrer(e, classement); return classement;
        });
    }
    public Optional<ClasseurIndices.Classement> derniere(UUID id, UUID lecteur) {
        return depot.transaction(id, lecteur, e -> { projection(e); return depot.derniere(e); });
    }
}
