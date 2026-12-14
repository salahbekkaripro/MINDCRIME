package fr.miage.mindcrime.d2b;

import fr.miage.mindcrime.api.dto.NoyauMinimalReponse;
import fr.miage.mindcrime.application.alibi.ConsulterContraintes;
import fr.miage.mindcrime.application.alibi.ExpliquerContradiction;
import fr.miage.mindcrime.application.port.PortExplicationsContraintes;
import fr.miage.mindcrime.moteur.contraintes.*;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import static fr.miage.mindcrime.d2b.BaseContraintesTest.*;
import static fr.miage.mindcrime.moteur.contraintes.NatureContrainte.*;
import static org.junit.jupiter.api.Assertions.*;

class ContratNoyauMinimalTest {
    final ExtracteurNoyauMinimal extracteur = new ExtracteurNoyauMinimal();
    final List<DeclarationContrainte> triple = List.of(declaration(20, PRESENCE_PARMI, CUISINE, JARDIN),
            declaration(21, ABSENCE, CUISINE), declaration(22, ABSENCE, JARDIN));

    @Test void nonVerifiableEtAucuneContradictionSontDistincts() {
        var exclue = new DeclarationNonExploitable(id(99), Set.of("LIEU_MANQUANT", "INSTANT_MANQUANT"));
        var resultat = NoyauMinimalReponse.depuis(extracteur.extraire(instantane(List.of(), List.of(exclue))));
        assertEquals(StatutExtraction.NON_VERIFIABLE, resultat.statut());
        assertEquals(ResultatExtraction.Minimalite.NON_APPLICABLE, resultat.minimalite());
        assertEquals(CompletudeAnalyse.INCOMPLETE, resultat.completude());
        assertEquals(List.of("INSTANT_MANQUANT", "LIEU_MANQUANT"), resultat.nonExploitables().getFirst().raisons());
        assertEquals(id(99), resultat.nonExploitables().getFirst().id());
        assertTrue(resultat.references().isEmpty());
        assertNull(resultat.motif());
        var partiel = NoyauMinimalReponse.depuis(extracteur.extraire(instantane(List.of(triple.getFirst()), List.of(exclue))));
        assertEquals(StatutExtraction.AUCUN_NOYAU, partiel.statut());
        assertEquals(CompletudeAnalyse.INCOMPLETE, partiel.completude());
    }

    @Test void noyauProuveSurDonneesPartiellesConserveLaLimiteDuControle() {
        var resultat = NoyauMinimalReponse.depuis(extracteur.extraire(instantane(triple,
                List.of(new DeclarationNonExploitable(id(99), Set.of("INSTANT_MANQUANT"))))));
        assertEquals(StatutExtraction.NOYAU_TROUVE, resultat.statut());
        assertEquals(ResultatExtraction.Minimalite.GARANTIE, resultat.minimalite());
        assertEquals(CompletudeAnalyse.INCOMPLETE, resultat.completude());
        assertEquals(List.of(id(20), id(21), id(22)), resultat.references());
        assertEquals(3, resultat.declarationsNoyau().size());
    }

    @Test void budgetsApplicatifsPilotentLesVraisAppelsDuMoteur() {
        var consulter = new ConsulterContraintes(new PortLectureTest(instantane(triple, List.of())));
        var sansAppel = new ExpliquerContradiction(consulter, extracteur, 0, 200).executer(PARTIE, AUTEUR, "r");
        assertEquals(StatutExtraction.INTERROMPUE, sansAppel.statut());
        assertEquals(ResultatExtraction.CauseInterruption.LIMITE_APPELS, sansAppel.causeInterruption().orElseThrow());
        var contraintesBornees = new ExpliquerContradiction(consulter, extracteur, 201, 2).executer(PARTIE, AUTEUR);
        assertEquals(StatutExtraction.INTERROMPUE, contraintesBornees.statut());
        assertEquals(ResultatExtraction.CauseInterruption.BUDGET_VERIFICATION, contraintesBornees.causeInterruption().orElseThrow());
        assertTrue(NoyauMinimalReponse.depuis(contraintesBornees).declarationsNoyau().isEmpty());
        assertThrows(ErreurContratAnalyse.class, () -> new ExpliquerContradiction(consulter, extracteur, -1, 200));
        assertThrows(ErreurContratAnalyse.class, () -> new ExpliquerContradiction(consulter, extracteur, 201, -1));
    }

    private static InstantaneContraintes instantane(List<DeclarationContrainte> lignes, List<DeclarationNonExploitable> exclus) {
        return new InstantaneContraintes(PARTIE, "r", "LECTEUR:" + AUTEUR, lignes, exclus);
    }
    private static DeclarationContrainte declaration(long n, NatureContrainte nature, UUID... lieux) {
        return new DeclarationContrainte(id(n), PARTIE, AUTEUR, SUSPECT, INSTANT, nature, Set.of(lieux));
    }
    /** Doublure explicite : seuls les cas non exploitables sans stockage SQL sont construits ici. */
    private record PortLectureTest(InstantaneContraintes instantane) implements PortExplicationsContraintes {
        @Override public InstantaneContraintes chargerAccessibles(UUID partie, UUID lecteur) { return instantane; }
        @Override public <T> T dansTransaction(UUID partie, UUID lecteur, Function<Ecriture, T> operation) {
            throw new UnsupportedOperationException("Port de lecture de test");
        }
    }
}
