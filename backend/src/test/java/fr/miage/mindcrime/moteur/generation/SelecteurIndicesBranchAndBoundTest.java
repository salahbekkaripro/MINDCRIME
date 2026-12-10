package fr.miage.mindcrime.moteur.generation;

import fr.miage.mindcrime.moteur.modele.Enquete;
import fr.miage.mindcrime.moteur.modele.Indice;
import fr.miage.mindcrime.moteur.modele.NiveauDifficulte;
import fr.miage.mindcrime.moteur.modele.StatutUnicite;
import fr.miage.mindcrime.moteur.modele.TypeIndice;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SelecteurIndicesBranchAndBoundTest {

    private final GenerateurEnqueteBacktracking generateur = new GenerateurEnqueteBacktracking();
    private final VerificateurUnicite verificateur = new VerificateurUnicite();

    @Test
    void respecteBudgetEtUnicitePourChaqueNiveauDeDifficulte() {
        for (NiveauDifficulte niveau : NiveauDifficulte.values()) {
            ParametresGeneration params = new ParametresGeneration("PARTIE-BB", 42L, 5, niveau);
            ResultatGeneration res = generateur.generer(params);

            assertEquals(StatutUnicite.COUPABLE_UNIQUE, res.statut());
            assertNotNull(res.enquete());

            Enquete enquete = res.enquete();
            assertEquals(niveau, enquete.difficulte());
            assertTrue(enquete.indicesVisibles().size() <= params.budgetIndicesMax());

            Set<String> compatibles = verificateur.suspectsCompatibles(
                    enquete.suspects(),
                    enquete.crime(),
                    enquete.indicesVisibles(),
                    generateur.grapheLieuxParDefaut()
            );
            assertEquals(Set.of(enquete.veriteTerrain().coupableId()), compatibles);
        }
    }

    @Test
    void ordonneLesScoresEntreFacileMoyenEtDifficileSurTrenteGraines() {
        for (long seed = 1L; seed <= 30L; seed++) {
            int scoreFacile = generateur.generer(new ParametresGeneration("P-" + seed, seed, 5, NiveauDifficulte.FACILE))
                    .scoreDifficulte();
            int scoreMoyen = generateur.generer(new ParametresGeneration("P-" + seed, seed, 5, NiveauDifficulte.MOYEN))
                    .scoreDifficulte();
            int scoreDifficile = generateur.generer(new ParametresGeneration("P-" + seed, seed, 5, NiveauDifficulte.DIFFICILE))
                    .scoreDifficulte();

            assertTrue(scoreFacile <= scoreMoyen);
            assertTrue(scoreMoyen <= scoreDifficile);
            assertTrue(scoreFacile < scoreDifficile);
        }
    }

    @Test
    void moyenCombinePlusieursTypesDIndicesPourAtteindreLeScoreCible() {
        ParametresGeneration params = new ParametresGeneration("PARTIE-MIX", 42L, 5, NiveauDifficulte.MOYEN);
        ResultatGeneration res = generateur.generer(params);

        assertEquals(StatutUnicite.COUPABLE_UNIQUE, res.statut());
        assertEquals(8, res.scoreDifficulte());

        Set<TypeIndice> typesEliminants = res.enquete().indicesVisibles().stream()
                .map(Indice::type)
                .filter(t -> t != TypeIndice.INDICE_MATERIEL)
                .collect(Collectors.toSet());
        assertEquals(3, typesEliminants.size());
    }

    @Test
    void retourneBudgetInsuffisantSiBudgetTropPetit() {
        ParametresGeneration params = new ParametresGeneration("PARTIE-BUDGET", 42L, 5, NiveauDifficulte.MOYEN, 3);
        ResultatGeneration res = generateur.generer(params);

        assertEquals(StatutUnicite.BUDGET_INSUFFISANT, res.statut());
        assertNull(res.enquete());
        assertTrue(res.branchesSelectionElaguees() > 0);
    }

    @Test
    void difficileExclutIndiceMaterielEtRespecteBudgetMinimal() {
        ParametresGeneration params = new ParametresGeneration("PARTIE-HARD", 42L, 5, NiveauDifficulte.DIFFICILE);
        ResultatGeneration res = generateur.generer(params);

        assertEquals(StatutUnicite.COUPABLE_UNIQUE, res.statut());
        Enquete enquete = res.enquete();
        assertEquals(4, enquete.indicesVisibles().size());
        boolean contientMateriel = enquete.indicesVisibles().stream()
                .map(Indice::type)
                .anyMatch(t -> t == TypeIndice.INDICE_MATERIEL);
        assertFalse(contientMateriel);
    }

    @Test
    void facilePrivilegeAlibisDirectsEtInclutIndiceMateriel() {
        ParametresGeneration params = new ParametresGeneration("PARTIE-EASY", 42L, 5, NiveauDifficulte.FACILE);
        ResultatGeneration res = generateur.generer(params);

        assertEquals(StatutUnicite.COUPABLE_UNIQUE, res.statut());
        Enquete enquete = res.enquete();
        assertEquals(4, enquete.scoreDifficulte());
        boolean contientMateriel = enquete.indicesVisibles().stream()
                .map(Indice::type)
                .anyMatch(t -> t == TypeIndice.INDICE_MATERIEL);
        assertTrue(contientMateriel);
    }

    @Test
    void elagueDesBranchesEtResteStrictementReproductible() {
        ParametresGeneration params = new ParametresGeneration("PARTIE-REP", 42L, 6, NiveauDifficulte.DIFFICILE, 7);

        ResultatGeneration r1 = generateur.generer(params);
        ResultatGeneration r2 = generateur.generer(params);

        assertEquals(StatutUnicite.COUPABLE_UNIQUE, r1.statut());
        assertTrue(r1.noeudsSelectionExplores() > 0);
        assertTrue(r1.branchesSelectionElaguees() > 0);
        assertEquals(r1, r2);
    }
}