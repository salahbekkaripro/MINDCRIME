package fr.miage.mindcrime.moteur.contraintes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class VerificateurCoherenceDomainesTest {
    private static final UUID PARTIE = id(1), AUTEUR = id(2), SUSPECT = id(3);
    private static final UUID CUISINE = id(4), JARDIN = id(5), SALON = id(6);
    private static final Instant INSTANT = Instant.parse("2026-12-07T20:00:00Z");
    private final VerificateurCoherenceDomaines moteur = new VerificateurCoherenceDomaines();

    @Test void listeVideSatisfiableSansDeduireDePosition() {
        var resultat = verifier(List.of());
        assertEquals(DecisionCoherence.SAT, resultat.decision());
        assertEquals(CompletudeAnalyse.COMPLETE, resultat.completude());
        assertEquals(0, resultat.contraintesAppliquees());
        assertTrue(resultat.causeArret().isEmpty());
    }

    @Test void deuxPresencesDistinctesAuMemeInstantSontIncompatibles() {
        assertEquals(DecisionCoherence.UNSAT, verifier(List.of(presence(10, CUISINE), presence(11, JARDIN))).decision());
    }

    @Test void presenceEtAbsenceAuMemeLieuSontIncompatibles() {
        assertEquals(DecisionCoherence.UNSAT, verifier(List.of(presence(10, CUISINE), absence(11, CUISINE))).decision());
    }

    @Test void presenceEtAbsenceDansDesLieuxDifferentsSontCompatibles() {
        assertEquals(DecisionCoherence.SAT, verifier(List.of(presence(10, CUISINE), absence(11, JARDIN))).decision());
    }

    @Test void instantsEtSuspectsDistinctsSontIndependants() {
        var autreHeure = new DeclarationContrainte(id(11), PARTIE, AUTEUR, SUSPECT,
                INSTANT.plusSeconds(3600), NatureContrainte.PRESENCE, Set.of(JARDIN));
        var autreSuspect = new DeclarationContrainte(id(12), PARTIE, AUTEUR, id(8),
                INSTANT, NatureContrainte.PRESENCE, Set.of(SALON));
        assertEquals(DecisionCoherence.SAT, verifier(List.of(presence(10, CUISINE), autreHeure, autreSuspect)).decision());
    }

    @Test void partiesSepareesNeSeContraignentPas() {
        var autrePartie = new DeclarationContrainte(id(11), id(99), AUTEUR, SUSPECT,
                INSTANT, NatureContrainte.PRESENCE, Set.of(JARDIN));
        assertEquals(DecisionCoherence.SAT, verifier(List.of(presence(10, CUISINE))).decision());
        assertEquals(DecisionCoherence.SAT, moteur.verifier(new InstantaneContraintes(id(99), "r", "p",
                List.of(autrePartie), List.of())).decision());
        assertThrows(ErreurContratAnalyse.class, () -> verifier(List.of(presence(10, CUISINE), autrePartie)));
    }

    @Test void toutesLesAbsencesConnuesLaissentUnAutreLieu() {
        assertEquals(DecisionCoherence.SAT,
                verifier(List.of(absence(10, CUISINE), absence(11, JARDIN), absence(12, SALON))).decision());
    }

    @Test void conflitDeTroisDeclarationsEtChacunDesRetraits() {
        var declarations = triple();
        var contexte = moteur.preparer(instantane(declarations));
        assertEquals(DecisionCoherence.UNSAT, moteur.verifier(contexte, ids(declarations)).decision());
        for (var retiree : declarations) {
            var selection = new ArrayList<>(ids(declarations));
            selection.remove(retiree.id());
            assertEquals(DecisionCoherence.SAT, moteur.verifier(contexte, selection).decision(), retiree.toString());
        }
        assertEquals(DecisionCoherence.UNSAT, moteur.verifier(contexte, ids(declarations)).decision());
    }

    @Test void deuxPresencesParmiSeReduisentALeurIntersection() {
        var a = parmi(10, CUISINE, JARDIN);
        var b = parmi(11, JARDIN, SALON);
        assertEquals(DecisionCoherence.SAT, verifier(List.of(a, b)).decision());
        assertEquals(DecisionCoherence.UNSAT, verifier(List.of(a, b, absence(12, JARDIN))).decision());
    }

    @Test void ensemblesDisjointsEtPresenceHorsEnsembleSontIncompatibles() {
        var a = parmi(10, CUISINE, JARDIN);
        assertEquals(DecisionCoherence.UNSAT, verifier(List.of(a, parmi(11, SALON, id(7)))).decision());
        assertEquals(DecisionCoherence.UNSAT, verifier(List.of(a, presence(12, SALON))).decision());
        assertEquals(DecisionCoherence.SAT, verifier(List.of(a, presence(12, CUISINE))).decision());
    }

    @Test void permutationsDesTroisDeclarationsConserventLeVerdict() {
        var lignes = triple();
        int verifiees = 0;
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (i == j) continue;
                int k = 3 - i - j;
                assertEquals(DecisionCoherence.UNSAT, verifier(List.of(lignes.get(i), lignes.get(j), lignes.get(k))).decision());
                verifiees++;
            }
        }
        assertEquals(6, verifiees);
    }

    @Test void doublonsDeFaitsGardentLeursIdentifiantsEtAuteurs() {
        var a = presence(10, CUISINE);
        var b = new DeclarationContrainte(id(11), PARTIE, id(99), SUSPECT, INSTANT,
                NatureContrainte.PRESENCE, Set.of(CUISINE));
        var contexte = moteur.preparer(instantane(List.of(a, a, b)));
        assertEquals(3, contexte.nombreEntrees());
        assertEquals(2, contexte.declarations().size());
        assertEquals(id(99), contexte.declarations().get(b.id()).auteurId());
        assertEquals(DecisionCoherence.SAT, moteur.verifier(contexte, List.of(a.id(), a.id(), b.id())).decision());
        assertEquals(1, moteur.verifier(contexte, List.of(a.id(), a.id()), 1, () -> false).contraintesAppliquees());
    }

    @Test void conflitNeMasquePasUnIdentifiantIncoherentPlacePlusLoin() {
        assertThrows(ErreurContratAnalyse.class,
                () -> verifier(List.of(presence(10, CUISINE), presence(11, JARDIN), absence(10, SALON))));
    }

    @Test void identitesCompletesEtNonExploitablesNeSontPasConfondables() {
        var a = presence(10, CUISINE);
        assertThrows(ErreurContratAnalyse.class, () -> moteur.preparer(new InstantaneContraintes(PARTIE, "r", "p",
                List.of(a), List.of(new DeclarationNonExploitable(a.id(), Set.of("heure manquante"))))));
    }

    @Test void unControlePartielNeTransformePasLeManqueEnConflit() {
        var entree = new DeclarationNonExploitable(id(99), Set.of("lieu manquant"));
        var contexte = moteur.preparer(new InstantaneContraintes(PARTIE, "r", "p", List.of(), List.of(entree, entree)));
        var resultat = moteur.verifier(contexte, List.of());
        assertEquals(DecisionCoherence.SAT, resultat.decision());
        assertEquals(CompletudeAnalyse.INCOMPLETE, resultat.completude());
        assertEquals(List.of(entree), resultat.nonExploitables());
        assertThrows(UnsupportedOperationException.class, () -> resultat.nonExploitables().clear());
    }

    @Test void conflitProuveEtDonneeNonExploitablePeuventCoexister() {
        var entree = new DeclarationNonExploitable(id(99), Set.of("heure manquante"));
        var resultat = moteur.verifier(new InstantaneContraintes(PARTIE, "r", "p", triple(), List.of(entree)));
        assertEquals(DecisionCoherence.UNSAT, resultat.decision());
        assertEquals(CompletudeAnalyse.INCOMPLETE, resultat.completude());
        assertTrue(resultat.causeArret().isEmpty());
    }

    @Test void signalementsDifferentsSousMemeIdentifiantSontRefuses() {
        var a = new DeclarationNonExploitable(id(99), Set.of("lieu manquant"));
        var b = new DeclarationNonExploitable(id(99), Set.of("heure manquante"));
        assertThrows(ErreurContratAnalyse.class, () -> moteur.preparer(
                new InstantaneContraintes(PARTIE, "r", "p", List.of(), List.of(a, b))));
    }

    @Test void contexteEtUniversSontImmuables() {
        var declarations = triple();
        var contexte = moteur.preparer(instantane(declarations));
        var avant = contexte.lieuxReferences();
        assertThrows(UnsupportedOperationException.class, () -> contexte.declarations().clear());
        assertThrows(UnsupportedOperationException.class, () -> contexte.lieuxReferences().clear());
        assertThrows(UnsupportedOperationException.class,
                () -> contexte.lieuxReferences().get(declarations.get(0).variable()).clear());
        moteur.verifier(contexte, ids(declarations));
        moteur.verifier(contexte, List.of(declarations.get(1).id(), declarations.get(2).id()));
        assertEquals(avant, contexte.lieuxReferences());
        assertEquals(Set.of(CUISINE, JARDIN), contexte.lieuxReferences().get(declarations.get(0).variable()));
    }

    @Test void selectionEtrangereOuNullEstUneErreurMemeSiAnnulee() {
        var contexte = moteur.preparer(instantane(triple()));
        assertThrows(ErreurContratAnalyse.class, () -> moteur.verifier(contexte, List.of(id(999)), 0, () -> true));
        assertThrows(ErreurContratAnalyse.class, () -> moteur.verifier(contexte, Arrays.asList((UUID) null)));
        assertThrows(ErreurContratAnalyse.class, () -> moteur.verifier(contexte, null));
    }

    @Test void budgetEpuiseEstIndetermineEtNonSatisfiableParDefaut() {
        var contexte = moteur.preparer(instantane(triple()));
        var resultat = moteur.verifier(contexte, ids(triple()), 2, () -> false);
        assertEquals(DecisionCoherence.INDETERMINE, resultat.decision());
        assertEquals(Optional.of(ResultatCoherence.CauseArret.BUDGET_EPUISE), resultat.causeArret());
        assertEquals(2, resultat.contraintesAppliquees());
        assertEquals(DecisionCoherence.UNSAT, moteur.verifier(contexte, ids(triple()), 3, () -> false).decision());
        assertEquals(DecisionCoherence.INDETERMINE, moteur.verifier(contexte, ids(triple()), 0, () -> false).decision());
        assertEquals(DecisionCoherence.SAT, moteur.verifier(contexte, List.of(), 0, () -> false).decision());
    }

    @Test void annulationEstDistincteDuBudgetEtNeModifiePasLeContexte() {
        var contexte = moteur.preparer(instantane(triple()));
        var resultat = moteur.verifier(contexte, ids(triple()), 3, () -> true);
        assertEquals(DecisionCoherence.INDETERMINE, resultat.decision());
        assertEquals(Optional.of(ResultatCoherence.CauseArret.ANNULATION), resultat.causeArret());
        assertEquals(0, resultat.contraintesAppliquees());
        assertEquals(DecisionCoherence.UNSAT, moteur.verifier(contexte, ids(triple())).decision());
    }

    @Test void annulationEntreDeuxContraintesNePretendPasAvoirTermine() {
        var contexte = moteur.preparer(instantane(triple()));
        var appels = new AtomicInteger();
        var resultat = moteur.verifier(contexte, ids(triple()), 3, () -> appels.incrementAndGet() > 1);
        assertEquals(DecisionCoherence.INDETERMINE, resultat.decision());
        assertEquals(1, resultat.contraintesAppliquees());
    }

    @Test void interruptionDuThreadEstObserveeSansEffacerSonSignal() {
        var contexte = moteur.preparer(instantane(triple()));
        try {
            Thread.currentThread().interrupt();
            var resultat = moteur.verifier(contexte, ids(triple()));
            assertEquals(DecisionCoherence.INDETERMINE, resultat.decision());
            assertTrue(Thread.currentThread().isInterrupted());
        } finally {
            Thread.interrupted();
        }
    }

    @Test void limiteCompteAussiRepetitionsEtEntreesNonExploitablesSansTronquer() {
        var declaration = presence(10, CUISINE);
        assertEquals(DecisionCoherence.SAT, verifier(Collections.nCopies(200, declaration)).decision());
        assertThrows(LimiteAnalyseDepassee.class, () -> verifier(Collections.nCopies(201, declaration)));
        var entree = new DeclarationNonExploitable(id(99), Set.of("lieu manquant"));
        var petit = new VerificateurCoherenceDomaines(1);
        assertThrows(LimiteAnalyseDepassee.class, () -> petit.preparer(new InstantaneContraintes(PARTIE, "r", "p",
                List.of(declaration), List.of(entree))));
        var contexte = moteur.preparer(instantane(List.of(declaration, declaration)));
        assertThrows(LimiteAnalyseDepassee.class, () -> petit.verifier(contexte, List.of(declaration.id())));
        assertThrows(LimiteAnalyseDepassee.class, () -> moteur.verifier(contexte, Collections.nCopies(201, declaration.id())));
    }

    @Test void parametresInvalidesRestentDesErreursDeContrat() {
        assertThrows(IllegalArgumentException.class, () -> new VerificateurCoherenceDomaines(0));
        assertThrows(ErreurContratAnalyse.class, () -> moteur.preparer(null));
        var contexte = moteur.preparer(instantane(triple()));
        assertThrows(ErreurContratAnalyse.class, () -> moteur.verifier(null, List.of()));
        assertThrows(ErreurContratAnalyse.class, () -> moteur.verifier(contexte, List.of(), -1, () -> false));
        assertThrows(ErreurContratAnalyse.class, () -> moteur.verifier(contexte, List.of(), 3, null));
    }

    @Test void arretPrecoceSurPreuveSansParcourirLesDeclarationsInutiles() {
        var resultat = verifier(List.of(presence(10, CUISINE), absence(11, CUISINE), presence(12, SALON)));
        assertEquals(DecisionCoherence.UNSAT, resultat.decision());
        assertEquals(2, resultat.contraintesAppliquees());
    }

    @Test void explorationExhaustiveCompareALenumerationIndependanteDesPositions() {
        record Forme(NatureContrainte nature, Set<UUID> lieux) { }
        var formes = List.of(
                new Forme(NatureContrainte.PRESENCE, Set.of(CUISINE)),
                new Forme(NatureContrainte.PRESENCE, Set.of(JARDIN)),
                new Forme(NatureContrainte.PRESENCE, Set.of(SALON)),
                new Forme(NatureContrainte.ABSENCE, Set.of(CUISINE)),
                new Forme(NatureContrainte.ABSENCE, Set.of(JARDIN)),
                new Forme(NatureContrainte.ABSENCE, Set.of(SALON)),
                new Forme(NatureContrainte.PRESENCE_PARMI, Set.of(CUISINE, JARDIN)),
                new Forme(NatureContrainte.PRESENCE_PARMI, Set.of(CUISINE, SALON)),
                new Forme(NatureContrainte.PRESENCE_PARMI, Set.of(JARDIN, SALON)),
                new Forme(NatureContrainte.PRESENCE_PARMI, Set.of(CUISINE, JARDIN, SALON)));
        int total = 0;
        for (int taille = 0; taille <= 4; taille++) {
            int nombre = (int) Math.pow(formes.size(), taille);
            for (int code = 0; code < nombre; code++) {
                var lignes = new ArrayList<DeclarationContrainte>();
                int reste = code;
                for (int i = 0; i < taille; i++) {
                    var f = formes.get(reste % formes.size());
                    reste /= formes.size();
                    lignes.add(new DeclarationContrainte(id(100 + i), PARTIE, AUTEUR, SUSPECT,
                            INSTANT, f.nature(), f.lieux()));
                }
                var attendue = positionsPossibles(lignes) ? DecisionCoherence.SAT : DecisionCoherence.UNSAT;
                assertEquals(attendue, verifier(lignes).decision(), lignes.toString());
                total++;
            }
        }
        assertEquals(11111, total);
    }

    private static boolean positionsPossibles(List<DeclarationContrainte> declarations) {
        // null représente ici une position extérieure, uniquement dans cet oracle de test.
        for (var lieu : Arrays.asList(CUISINE, JARDIN, SALON, null)) {
            boolean satisfait = true;
            for (var declaration : declarations) {
                satisfait &= switch (declaration.nature()) {
                    case ABSENCE -> lieu == null || !declaration.lieuIds().contains(lieu);
                    case PRESENCE, PRESENCE_PARMI -> lieu != null && declaration.lieuIds().contains(lieu);
                };
            }
            if (satisfait) return true;
        }
        return false;
    }

    private ResultatCoherence verifier(List<DeclarationContrainte> declarations) {
        return moteur.verifier(instantane(declarations));
    }

    private static InstantaneContraintes instantane(List<DeclarationContrainte> declarations) {
        return new InstantaneContraintes(PARTIE, "revision-visible", "LECTEUR:" + AUTEUR, declarations, List.of());
    }

    private static List<DeclarationContrainte> triple() {
        return List.of(parmi(10, CUISINE, JARDIN), absence(11, CUISINE), absence(12, JARDIN));
    }

    private static List<UUID> ids(List<DeclarationContrainte> declarations) {
        return declarations.stream().map(DeclarationContrainte::id).toList();
    }

    private static DeclarationContrainte presence(long id, UUID lieu) {
        return contrainte(id, NatureContrainte.PRESENCE, lieu);
    }

    private static DeclarationContrainte absence(long id, UUID lieu) {
        return contrainte(id, NatureContrainte.ABSENCE, lieu);
    }

    private static DeclarationContrainte parmi(long id, UUID... lieux) {
        return contrainte(id, NatureContrainte.PRESENCE_PARMI, lieux);
    }

    private static DeclarationContrainte contrainte(long id, NatureContrainte nature, UUID... lieux) {
        return new DeclarationContrainte(id(id), PARTIE, AUTEUR, SUSPECT, INSTANT, nature, Set.of(lieux));
    }

    private static UUID id(long n) { return new UUID(0, n); }
}
