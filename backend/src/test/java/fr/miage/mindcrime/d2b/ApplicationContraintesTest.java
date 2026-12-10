package fr.miage.mindcrime.d2b;

import fr.miage.mindcrime.application.alibi.*;
import fr.miage.mindcrime.application.port.PortDeclarations;
import fr.miage.mindcrime.application.port.PortExplicationsContraintes;
import fr.miage.mindcrime.moteur.contraintes.*;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import static fr.miage.mindcrime.d2b.BaseContraintesTest.*;
import static fr.miage.mindcrime.moteur.contraintes.NatureContrainte.*;
import static org.junit.jupiter.api.Assertions.*;

class ApplicationContraintesTest {
    final DoublurePort port = new DoublurePort();
    final ConsulterContraintes consulter = new ConsulterContraintes(port);
    final ExpliquerContradiction expliquer = new ExpliquerContradiction(consulter, new ExtracteurNoyauMinimal());
    final SoumettreContrainte soumettre = new SoumettreContrainte(port, new VerificateurCoherenceDomaines());

    @Test void extractionChargeUnSeulInstantaneEtConserveSonContexteEtSesReferences() {
        port.lignes.addAll(List.of(declaration(20, PRESENCE_PARMI, CUISINE, JARDIN),
                declaration(21, ABSENCE, CUISINE), declaration(22, ABSENCE, JARDIN)));
        var attendu = port.instantane();
        var resultat = expliquer.executer(PARTIE, AUTEUR, attendu.revision());
        assertEquals(1, port.lectures);
        assertEquals(0, port.transactions);
        assertEquals(attendu.declarations(), resultat.declarationsNoyau());
        assertEquals(attendu.partieId(), resultat.partieId());
        assertEquals(attendu.revision(), resultat.revision());
        assertEquals(attendu.perimetre(), resultat.perimetre());
        assertEquals(attendu.profilRegles(), resultat.profilRegles());
    }

    @Test void resultatEstRecalculeEtAncienInstantaneResteImmuable() {
        var avant = consulter.charger(PARTIE, AUTEUR);
        assertEquals(StatutExtraction.AUCUN_NOYAU, expliquer.executer(PARTIE, AUTEUR).statut());
        port.lignes.add(declaration(20, PRESENCE, CUISINE));
        port.lignes.add(declaration(21, ABSENCE, CUISINE));
        assertEquals(StatutExtraction.NOYAU_TROUVE, expliquer.executer(PARTIE, AUTEUR).statut());
        assertTrue(avant.declarations().isEmpty());
        assertThrows(UnsupportedOperationException.class, () -> avant.declarations().add(declaration(22, ABSENCE, JARDIN)));
    }

    @Test void revisionDepasseeOuAbsenteEstDistincteDeLaContradiction() {
        assertThrows(RevisionContraintesDepassee.class, () -> expliquer.executer(PARTIE, AUTEUR, "ancienne"));
        assertEquals(1, port.lectures);
        assertThrows(ErreurContratAnalyse.class, () -> expliquer.executer(PARTIE, AUTEUR, " "));
        assertThrows(ErreurContratAnalyse.class, () -> expliquer.executer(PARTIE, AUTEUR, null));
        assertEquals(1, port.lectures);
    }

    @Test void mauvaisPerimetreMauvaisePartieEtReponseNulleSontRejetes() {
        for (var retour : List.of(
                new InstantaneContraintes(AUTRE_PARTIE, "r", PortDeclarations.perimetreLecteur(AUTEUR), List.of(), List.of()),
                new InstantaneContraintes(PARTIE, "r", PortDeclarations.perimetreLecteur(AUTRE_AUTEUR), List.of(), List.of()))) {
            port.reponseImposee = retour;
            assertThrows(ErreurContratAnalyse.class, () -> expliquer.executer(PARTIE, AUTEUR));
        }
        port.retourNul = true;
        assertThrows(ErreurContratAnalyse.class, () -> consulter.charger(PARTIE, AUTEUR));
    }

    @Test void donneesNonExploitablesNeDeviennentPasUneContradiction() {
        port.exclus = List.of(new DeclarationNonExploitable(id(99), Set.of("INSTANT_MANQUANT")));
        var resultat = expliquer.executer(PARTIE, AUTEUR);
        assertEquals(StatutExtraction.NON_VERIFIABLE, resultat.statut());
        assertEquals(CompletudeAnalyse.INCOMPLETE, resultat.completude());
        assertEquals(port.exclus, resultat.nonExploitables());
        assertTrue(resultat.declarationsNoyau().isEmpty());
    }

    @Test void erreursDeDroitsEtDeStockageSontPropageesSansFauxResultat() {
        port.erreur = new ContexteInaccessible();
        assertSame(port.erreur, assertThrows(ContexteInaccessible.class, () -> expliquer.executer(PARTIE, AUTEUR)));
        port.erreur = new IllegalStateException("Stockage indisponible");
        assertSame(port.erreur, assertThrows(IllegalStateException.class, () -> expliquer.executer(PARTIE, AUTEUR)));
        assertSame(port.erreur, assertThrows(IllegalStateException.class, () -> soumettre.executer(PARTIE, AUTEUR,
                new CommandeContrainte(SUSPECT, INSTANT, ABSENCE, Set.of(CUISINE)))));
    }

    @Test void soumissionAssigneIdentiteEtAuteurSansConfondreAuteurEtSuspect() {
        var commande = new CommandeContrainte(SUSPECT, INSTANT, PRESENCE_PARMI, Set.of(CUISINE, JARDIN));
        var premiere = soumettre.executer(PARTIE, AUTEUR, commande);
        var seconde = soumettre.executer(PARTIE, AUTEUR, commande);
        assertNotEquals(premiere.id(), seconde.id());
        assertEquals(AUTEUR, premiere.auteurId());
        assertEquals(SUSPECT, premiere.suspectConcerneId());
        assertEquals(PARTIE, premiere.partieId());
        assertEquals(List.of(premiere, seconde), port.lignes);
        assertEquals(2, port.transactions);
    }

    @Test void contradictionValideEstEnregistreeEtNonTraiteeCommeErreurDeSaisie() {
        soumettre.executer(PARTIE, AUTEUR, new CommandeContrainte(SUSPECT, INSTANT, PRESENCE, Set.of(CUISINE)));
        soumettre.executer(PARTIE, AUTEUR, new CommandeContrainte(SUSPECT, INSTANT, ABSENCE, Set.of(CUISINE)));
        assertEquals(2, port.lignes.size());
        assertEquals(StatutExtraction.NOYAU_TROUVE, expliquer.executer(PARTIE, AUTEUR).statut());
    }

    @Test void cardinaliteEtPrecisionInvalidesSontRejeteesAvantTouteTransaction() {
        for (var commande : List.of(
                new CommandeContrainte(SUSPECT, INSTANT, PRESENCE_PARMI, Set.of(CUISINE)),
                new CommandeContrainte(SUSPECT, INSTANT, ABSENCE, Set.of(CUISINE, JARDIN)),
                new CommandeContrainte(SUSPECT, INSTANT.plusNanos(1), PRESENCE, Set.of(CUISINE)))) {
            assertThrows(ErreurContratAnalyse.class, () -> soumettre.executer(PARTIE, AUTEUR, commande));
        }
        assertEquals(0, port.transactions);
        assertTrue(port.lignes.isEmpty());
    }

    @Test void commandeCopieLesLieuxEtRejetteLesChampsManquants() {
        var lieux = new HashSet<>(Set.of(CUISINE, JARDIN));
        var commande = new CommandeContrainte(SUSPECT, INSTANT, PRESENCE_PARMI, lieux);
        lieux.clear();
        assertEquals(Set.of(CUISINE, JARDIN), commande.lieuIds());
        assertThrows(UnsupportedOperationException.class, () -> commande.lieuIds().clear());
        assertThrows(ErreurContratAnalyse.class, () -> new CommandeContrainte(null, INSTANT, PRESENCE, Set.of(CUISINE)));
        assertThrows(ErreurContratAnalyse.class, () -> new CommandeContrainte(SUSPECT, null, PRESENCE, Set.of(CUISINE)));
        assertThrows(ErreurContratAnalyse.class, () -> new CommandeContrainte(SUSPECT, INSTANT, null, Set.of(CUISINE)));
        assertThrows(ErreurContratAnalyse.class, () -> new CommandeContrainte(SUSPECT, INSTANT, PRESENCE, null));
        var avecNull = new HashSet<UUID>();
        avecNull.add(null);
        assertThrows(ErreurContratAnalyse.class, () -> new CommandeContrainte(SUSPECT, INSTANT, PRESENCE, avecNull));
    }

    @Test void instantaneDeMauvaisContexteApresEcritureProvoqueUnRollback() {
        port.reponseImposee = new InstantaneContraintes(AUTRE_PARTIE, "r", "autre", List.of(), List.of());
        assertThrows(ErreurContratAnalyse.class, () -> soumettre.executer(PARTIE, AUTEUR,
                new CommandeContrainte(SUSPECT, INSTANT, ABSENCE, Set.of(CUISINE))));
        assertTrue(port.lignes.isEmpty());
    }

    @Test void calculInterrompuNeSePresentePasCommeUnNoyauGaranti() {
        port.lignes.add(declaration(20, PRESENCE, CUISINE));
        port.lignes.add(declaration(21, ABSENCE, CUISINE));
        try {
            Thread.currentThread().interrupt();
            var resultat = expliquer.executer(PARTIE, AUTEUR);
            assertEquals(StatutExtraction.INTERROMPUE, resultat.statut());
            assertEquals(ResultatExtraction.Minimalite.NON_GARANTIE, resultat.minimalite());
            assertTrue(resultat.declarationsNoyau().isEmpty());
            assertTrue(Thread.currentThread().isInterrupted());
        } finally {
            Thread.interrupted();
        }
    }

    private static DeclarationContrainte declaration(long n, NatureContrainte nature, UUID... lieux) {
        return new DeclarationContrainte(id(n), PARTIE, AUTEUR, SUSPECT, INSTANT, nature, Set.of(lieux));
    }

    /** Doublure applicative uniquement ; les garanties SQL sont testées avec H2 ailleurs. */
    private static final class DoublurePort implements PortExplicationsContraintes {
        final List<DeclarationContrainte> lignes = new ArrayList<>();
        List<DeclarationNonExploitable> exclus = List.of();
        int lectures, transactions;
        RuntimeException erreur;
        InstantaneContraintes reponseImposee;
        boolean retourNul;

        InstantaneContraintes instantane() {
            if (retourNul) return null;
            if (reponseImposee != null) return reponseImposee;
            return new InstantaneContraintes(PARTIE, "revision-" + lignes.size(),
                    PortDeclarations.perimetreLecteur(AUTEUR), lignes, exclus);
        }
        @Override public InstantaneContraintes chargerAccessibles(UUID partie, UUID lecteur) {
            lectures++;
            if (erreur != null) throw erreur;
            return instantane();
        }
        @Override public <T> T dansTransaction(UUID partie, UUID lecteur, Function<Ecriture, T> operation) {
            transactions++;
            if (erreur != null) throw erreur;
            var avant = List.copyOf(lignes);
            try {
                return operation.apply(new Ecriture() {
                    @Override public void enregistrer(DeclarationContrainte d) { lignes.add(d); }
                    @Override public InstantaneContraintes charger() { return instantane(); }
                });
            } catch (RuntimeException e) {
                lignes.clear();
                lignes.addAll(avant);
                throw e;
            }
        }
    }
}
