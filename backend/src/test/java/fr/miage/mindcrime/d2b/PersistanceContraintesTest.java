package fr.miage.mindcrime.d2b;

import fr.miage.mindcrime.application.alibi.*;
import fr.miage.mindcrime.application.port.PortDeclarations;
import fr.miage.mindcrime.moteur.contraintes.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import static fr.miage.mindcrime.d2b.BaseContraintesTest.*;
import static fr.miage.mindcrime.moteur.contraintes.NatureContrainte.*;
import static org.junit.jupiter.api.Assertions.*;

class PersistanceContraintesTest {
    final BaseContraintesTest b = new BaseContraintesTest();
    @AfterEach void fermer() { b.close(); }

    @Test void noyauDeTroisReutiliseLesReferencesR2SansCopierLeursLignes() {
        var cuisine = new Declaration(id(20), PARTIE, AUTEUR, SUSPECT, CUISINE, INSTANT, NatureDeclaration.ABSENCE);
        var jardin = new Declaration(id(21), PARTIE, AUTEUR, SUSPECT, JARDIN, INSTANT, NatureDeclaration.ABSENCE);
        b.r2.dansTransaction(PARTIE, AUTEUR, e -> { e.enregistrer(cuisine); e.enregistrer(jardin); return true; });
        var parmi = b.declaration(22, PRESENCE_PARMI, CUISINE, JARDIN);
        b.enregistrer(parmi);
        var instantane = b.depot.chargerAccessibles(PARTIE, AUTEUR);
        assertEquals(List.of(DeclarationContrainte.depuis(cuisine), DeclarationContrainte.depuis(jardin), parmi),
                instantane.declarations());
        var resultat = b.expliquer.executer(PARTIE, AUTEUR, instantane.revision());
        assertEquals(StatutExtraction.NOYAU_TROUVE, resultat.statut());
        assertEquals(instantane.declarations(), resultat.declarationsNoyau());
        assertEquals(PARTIE, resultat.partieId());
        assertEquals(instantane.revision(), resultat.revision());
        assertEquals(PortDeclarations.perimetreLecteur(AUTEUR), resultat.perimetre());
        assertEquals(ResultatExtraction.Minimalite.GARANTIE, resultat.minimalite());
        assertEquals(2, b.compter("d2_temoignage"));
        assertEquals(1, b.compter("d2_presence_parmi"));
        assertEquals(2, b.compter("d2_presence_parmi_lieu"));
        assertEquals(List.of(cuisine, jardin), b.r2.chargerAccessibles(PARTIE, AUTEUR).declarations());
    }

    @Test void presenceEtAbsenceSoumisesParR3RestentLisiblesParR2() {
        b.enregistrer(b.declaration(20, PRESENCE, CUISINE));
        b.enregistrer(b.declaration(21, ABSENCE, CUISINE));
        assertEquals(2, b.r2.chargerAccessibles(PARTIE, AUTEUR).declarations().size());
        assertEquals(0, b.compter("d2_presence_parmi"));
        assertEquals(StatutExtraction.NOYAU_TROUVE, b.expliquer.executer(PARTIE, AUTEUR).statut());
    }

    @Test void partiesIsoleesMemeSiLesActeursEtLieuxOntLesMemesIdentifiants() {
        b.enregistrer(b.declaration(20, PRESENCE_PARMI, CUISINE, JARDIN));
        b.enregistrer(new DeclarationContrainte(id(21), AUTRE_PARTIE, AUTEUR, SUSPECT, INSTANT, PRESENCE, Set.of(SALON)));
        assertEquals(List.of(id(20)), b.depot.chargerAccessibles(PARTIE, AUTEUR).declarations().stream().map(DeclarationContrainte::id).toList());
        assertEquals(List.of(id(21)), b.depot.chargerAccessibles(AUTRE_PARTIE, AUTEUR).declarations().stream().map(DeclarationContrainte::id).toList());
        assertEquals(StatutExtraction.AUCUN_NOYAU, b.expliquer.executer(PARTIE, AUTEUR).statut());
    }

    @Test void accesRefuseSansDistinguerPartieInconnueEtLecteurNonAutorise() {
        var inexistante = assertThrows(ContexteInaccessible.class, () -> b.expliquer.executer(id(999), AUTEUR));
        var interdit = assertThrows(ContexteInaccessible.class, () -> b.expliquer.executer(PARTIE, id(999)));
        assertEquals(inexistante.getMessage(), interdit.getMessage());
        b.jdbc.update("DELETE FROM d2_acces WHERE partie_id=? AND lecteur_id=?", PARTIE, AUTEUR);
        assertThrows(ContexteInaccessible.class, () -> b.depot.chargerAccessibles(PARTIE, AUTEUR));
    }

    @Test void priveDesDeuxFormatsNeModifieNiInstantaneNiRevisionNiNoyauDuLecteur() {
        b.enregistrer(b.declaration(20, PRESENCE, CUISINE));
        b.enregistrer(new DeclarationContrainte(id(21), PARTIE, AUTRE_AUTEUR, SUSPECT, INSTANT, ABSENCE, Set.of(CUISINE)));
        b.enregistrer(new DeclarationContrainte(id(22), PARTIE, AUTRE_AUTEUR, SUSPECT, INSTANT, PRESENCE_PARMI, Set.of(JARDIN, SALON)));
        b.jdbc.update("UPDATE d2_temoignage SET visibilite='PRIVE' WHERE id=?", id(21));
        b.jdbc.update("UPDATE d2_presence_parmi SET visibilite='PRIVE' WHERE id=?", id(22));
        var avant = b.depot.chargerAccessibles(PARTIE, AUTEUR);
        var noyauAvant = b.expliquer.executer(PARTIE, AUTEUR);
        assertEquals(1, avant.declarations().size());
        assertEquals(3, b.depot.chargerAccessibles(PARTIE, AUTRE_AUTEUR).declarations().size());
        assertEquals(StatutExtraction.NOYAU_TROUVE, b.expliquer.executer(PARTIE, AUTRE_AUTEUR).statut());
        b.jdbc.update("UPDATE d2_temoignage SET lieu_id=? WHERE id=?", JARDIN, id(21));
        b.jdbc.update("DELETE FROM d2_presence_parmi_lieu WHERE declaration_id=?", id(22));
        // Même une présence privée mal formée n'est ni chargée ni validée pour ce lecteur.
        assertEquals(avant, b.depot.chargerAccessibles(PARTIE, AUTEUR));
        assertEquals(noyauAvant, b.expliquer.executer(PARTIE, AUTEUR));
        assertThrows(ErreurContratAnalyse.class, () -> b.depot.chargerAccessibles(PARTIE, AUTRE_AUTEUR));
    }

    @Test void revisionCanoniqueSensibleAuxDonneesVisiblesEtAuPerimetre() {
        b.enregistrer(b.declaration(20, PRESENCE_PARMI, CUISINE, JARDIN));
        var avant = b.depot.chargerAccessibles(PARTIE, AUTEUR);
        b.depot.dansTransaction(PARTIE, AUTEUR, e -> {
            b.jdbc.update("DELETE FROM d2_presence_parmi_lieu WHERE declaration_id=?", id(20));
            for (var lieu : List.of(JARDIN, CUISINE)) b.jdbc.update(
                    "INSERT INTO d2_presence_parmi_lieu(declaration_id,partie_id,lieu_id) VALUES (?,?,?)", id(20), PARTIE, lieu);
            return true;
        });
        assertEquals(avant, b.depot.chargerAccessibles(PARTIE, AUTEUR));
        assertNotEquals(avant.revision(), b.depot.chargerAccessibles(PARTIE, AUTRE_AUTEUR).revision());
        b.enregistrer(b.declaration(21, ABSENCE, SALON));
        assertNotEquals(avant.revision(), b.depot.chargerAccessibles(PARTIE, AUTEUR).revision());
        assertThrows(RevisionContraintesDepassee.class, () -> b.expliquer.executer(PARTIE, AUTEUR, avant.revision()));
    }

    @Test void referencesDoiventAppartenirALaPartieEtAuteurAuContexte() {
        assertThrows(ContexteInaccessible.class, () -> b.enregistrer(b.declaration(20, PRESENCE_PARMI, CUISINE, LIEU_ETRANGER)));
        assertThrows(ContexteInaccessible.class, () -> b.enregistrer(new DeclarationContrainte(
                id(21), PARTIE, AUTEUR, id(999), INSTANT, PRESENCE_PARMI, Set.of(CUISINE, JARDIN))));
        var autreAuteur = new DeclarationContrainte(id(22), PARTIE, AUTRE_AUTEUR, SUSPECT, INSTANT, PRESENCE, Set.of(CUISINE));
        assertThrows(ErreurContratAnalyse.class, () -> b.depot.dansTransaction(PARTIE, AUTEUR, e -> { e.enregistrer(autreAuteur); return true; }));
        assertThrows(ErreurContratAnalyse.class, () -> b.depot.dansTransaction(AUTRE_PARTIE, AUTEUR, e -> { e.enregistrer(b.declaration(23, ABSENCE, CUISINE)); return true; }));
        assertEquals(0, b.compter("d2_presence_parmi"));
        assertEquals(0, b.compter("d2_temoignage"));
    }

    @Test void clesEtrangeresCompositesInterdisentUnLieuOuUneDeclarationDuneAutrePartie() {
        b.enregistrer(b.declaration(20, PRESENCE_PARMI, CUISINE, JARDIN));
        assertThrows(DataIntegrityViolationException.class, () -> b.jdbc.update(
                "INSERT INTO d2_presence_parmi_lieu(declaration_id,partie_id,lieu_id) VALUES (?,?,?)", id(20), PARTIE, LIEU_ETRANGER));
        assertThrows(DataIntegrityViolationException.class, () -> b.jdbc.update(
                "INSERT INTO d2_presence_parmi_lieu(declaration_id,partie_id,lieu_id) VALUES (?,?,?)", id(20), AUTRE_PARTIE, SALON));
        assertEquals(2, b.compter("d2_presence_parmi_lieu"));
    }

    @Test void identifiantNePeutPasEtreReutiliseDansLesDeuxFormats() {
        b.enregistrer(b.declaration(20, ABSENCE, CUISINE));
        assertThrows(ErreurContratAnalyse.class, () -> b.enregistrer(b.declaration(20, PRESENCE_PARMI, CUISINE, JARDIN)));
        b.enregistrer(b.declaration(21, PRESENCE_PARMI, CUISINE, JARDIN));
        assertThrows(ErreurContratAnalyse.class, () -> b.enregistrer(b.declaration(21, PRESENCE, CUISINE)));
        assertThrows(ErreurContratAnalyse.class, () -> b.enregistrer(b.declaration(21, PRESENCE_PARMI, CUISINE, JARDIN)));
        assertEquals(1, b.compter("d2_presence_parmi"));
        assertEquals(1, b.compter("d2_temoignage"));
    }

    @Test void erreurApresInsertionAnnuleEnteteEtLieux() {
        var avant = b.depot.chargerAccessibles(PARTIE, AUTEUR);
        assertThrows(IllegalStateException.class, () -> b.depot.dansTransaction(PARTIE, AUTEUR, e -> {
            e.enregistrer(b.declaration(20, PRESENCE_PARMI, CUISINE, JARDIN));
            assertEquals(1, e.charger().declarations().size());
            throw new IllegalStateException("Échec simulé après écriture");
        }));
        assertEquals(avant, b.depot.chargerAccessibles(PARTIE, AUTEUR));
        assertEquals(0, b.compter("d2_presence_parmi_lieu"));
    }

    @Test void limiteCombineeR2R3AnnuleLaNouvelleSoumission() {
        b.enregistrer(b.declaration(20, ABSENCE, CUISINE));
        b.enregistrer(b.declaration(21, ABSENCE, JARDIN));
        var soumettre = new SoumettreContrainte(b.depot, new VerificateurCoherenceDomaines(2));
        assertThrows(LimiteAnalyseDepassee.class, () -> soumettre.executer(PARTIE, AUTEUR,
                new CommandeContrainte(SUSPECT, INSTANT, PRESENCE_PARMI, Set.of(CUISINE, JARDIN))));
        assertEquals(2, b.compter("d2_temoignage"));
        assertEquals(0, b.compter("d2_presence_parmi"));
        assertEquals(0, b.compter("d2_presence_parmi_lieu"));
    }

    @Test void memesFaitsAvecIdentitesDistinctesSontConserves() {
        b.enregistrer(b.declaration(20, PRESENCE_PARMI, CUISINE, JARDIN));
        b.enregistrer(b.declaration(21, PRESENCE_PARMI, CUISINE, JARDIN));
        assertEquals(2, b.depot.chargerAccessibles(PARTIE, AUTEUR).declarations().size());
        assertEquals(StatutExtraction.AUCUN_NOYAU, b.expliquer.executer(PARTIE, AUTEUR).statut());
    }

    @Test void collisionHistoriqueEntreFormatsEstUneErreurDeDonneePasUneContradiction() {
        b.enregistrer(b.declaration(20, PRESENCE_PARMI, CUISINE, JARDIN));
        // Simule une ancienne voie R2 qui ne connaît pas la nouvelle table.
        b.r2.dansTransaction(PARTIE, AUTEUR, e -> {
            e.enregistrer(new Declaration(id(20), PARTIE, AUTEUR, SUSPECT, CUISINE, INSTANT, NatureDeclaration.ABSENCE));
            return true;
        });
        assertThrows(ErreurContratAnalyse.class, () -> b.expliquer.executer(PARTIE, AUTEUR));
    }

    @Test void panneDuDataSourceNeRetournePasUnVerdictMetier() {
        b.source.close();
        assertThrows(org.springframework.transaction.CannotCreateTransactionException.class,
                () -> b.expliquer.executer(PARTIE, AUTEUR));
    }

    @Test void unionDesFormatsAttendLaFinDeLEcritureSousLeVerrouCommun() throws Exception {
        var milieu = new CountDownLatch(1);
        var liberer = new CountDownLatch(1);
        var lectureLancee = new CountDownLatch(1);
        var pool = Executors.newFixedThreadPool(2);
        try {
            var ecriture = pool.submit(() -> b.depot.dansTransaction(PARTIE, AUTEUR, e -> {
                e.enregistrer(b.declaration(20, ABSENCE, CUISINE));
                milieu.countDown();
                attendre(liberer);
                e.enregistrer(b.declaration(21, PRESENCE_PARMI, CUISINE, JARDIN));
                return true;
            }));
            assertTrue(milieu.await(5, TimeUnit.SECONDS));
            var lecture = pool.submit(() -> {
                lectureLancee.countDown();
                return b.depot.chargerAccessibles(PARTIE, AUTEUR);
            });
            assertTrue(lectureLancee.await(5, TimeUnit.SECONDS));
            assertThrows(TimeoutException.class, () -> lecture.get(150, TimeUnit.MILLISECONDS));
            liberer.countDown();
            assertTrue(ecriture.get(5, TimeUnit.SECONDS));
            var instantane = lecture.get(5, TimeUnit.SECONDS);
            assertEquals(List.of(id(20), id(21)), instantane.declarations().stream().map(DeclarationContrainte::id).toList());
            assertEquals(instantane, b.depot.chargerAccessibles(PARTIE, AUTEUR));
        } finally {
            liberer.countDown();
            pool.shutdownNow();
            assertTrue(pool.awaitTermination(5, TimeUnit.SECONDS));
        }
    }

    private static void attendre(CountDownLatch signal) {
        try {
            if (!signal.await(5, TimeUnit.SECONDS)) throw new IllegalStateException("Délai de test dépassé");
        } catch (InterruptedException erreur) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(erreur);
        }
    }
}
