package fr.miage.mindcrime.application.interrogatoire;

import fr.miage.mindcrime.application.enqueteur.PartieIntrouvableException;
import fr.miage.mindcrime.application.port.DeclarationRepositoryPort;
import fr.miage.mindcrime.application.port.EnqueteRepositoryPort;
import fr.miage.mindcrime.moteur.interrogatoire.Fait;
import fr.miage.mindcrime.moteur.interrogatoire.Preuve;
import fr.miage.mindcrime.moteur.interrogatoire.Reponse;
import fr.miage.mindcrime.moteur.interrogatoire.ScenarioInterrogatoire;
import fr.miage.mindcrime.moteur.interrogatoire.SelecteurReponse;
import fr.miage.mindcrime.moteur.interrogatoire.SuspectInterroge;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** Cas d'utilisation F4 : poser une question à un suspect et enregistrer sa réponse. */
public class InterrogerSuspectUseCase {

    private final ScenarioInterrogatoire scenario;
    private final SelecteurReponse selecteur;
    private final EnqueteRepositoryPort parties;
    private final DeclarationRepositoryPort declarations;

    public InterrogerSuspectUseCase(ScenarioInterrogatoire scenario, SelecteurReponse selecteur,
                                    EnqueteRepositoryPort parties, DeclarationRepositoryPort declarations) {
        this.scenario = scenario;
        this.selecteur = selecteur;
        this.parties = parties;
        this.declarations = declarations;
    }

    public ScenarioInterrogatoire scenario() {
        return scenario;
    }

    public DeclarationEnregistree executer(String partieId, String suspectId, int instant,
                                           Collection<String> preuvesRevelees) {
        verifierPartie(partieId);
        SuspectInterroge suspect = scenario.suspect(suspectId)
                .orElseThrow(() -> new SuspectIntrouvableException(suspectId));
        if (!scenario.instantValide(instant)) {
            throw new IllegalArgumentException("Instant hors de l'enquete : " + instant);
        }
        Set<String> idsConnues = scenario.preuves().stream().map(Preuve::id).collect(Collectors.toSet());
        Collection<String> demande = preuvesRevelees == null ? List.of() : preuvesRevelees;
        for (String id : demande) {
            if (id == null || !idsConnues.contains(id)) {
                throw new IllegalArgumentException("Preuve inconnue : " + id);
            }
        }
        Set<String> nouvelles = Set.copyOf(demande);
        return declarations.dansTransaction(partieId, () -> {
            Set<String> idsRevelees = new HashSet<>(declarations.preuvesRevelees(partieId));
            idsRevelees.addAll(nouvelles);
            declarations.revelerPreuves(partieId, nouvelles);
            return repondre(partieId, suspect, instant, idsRevelees);
        });
    }

    private DeclarationEnregistree repondre(String partieId, SuspectInterroge suspect,
                                           int instant, Set<String> idsRevelees) {
        // Faits connus : preuves révélées sur ce suspect + ses déclarations passées (hors oublis).
        List<Fait> faits = new ArrayList<>();
        for (Preuve preuve : scenario.preuvesSur(suspect.id())) {
            if (idsRevelees.contains(preuve.id())) {
                faits.add(preuve.enFait());
            }
        }
        for (DeclarationEnregistree passee : declarations.listerParPartie(partieId)) {
            if (passee.suspectId().equals(suspect.id()) && passee.lieu() != null) {
                faits.add(new Fait(passee.lieu(), passee.instant()));
            }
        }

        Reponse reponse = selecteur.choisir(scenario, suspect, instant, faits);
        return declarations.enregistrer(partieId,
                new DeclarationEnregistree(suspect.id(), instant, reponse.lieu(), reponse.mensonge()));
    }

    public List<DeclarationEnregistree> declarations(String partieId) {
        verifierPartie(partieId);
        return declarations.listerParPartie(partieId);
    }

    private void verifierPartie(String partieId) {
        if (!parties.partieExiste(partieId)) {
            throw new PartieIntrouvableException(partieId);
        }
    }
}
