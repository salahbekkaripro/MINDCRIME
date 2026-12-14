package fr.miage.mindcrime.moteur.contraintes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

class ExtracteurNoyauMinimalTest {
    private static final UUID PARTIE = id(1), AUTEUR = id(2), SUSPECT = id(3);
    private static final UUID CUISINE = id(4), JARDIN = id(5), SALON = id(6);
    private static final Instant INSTANT = Instant.parse("2026-12-07T20:00:00Z");
    private final ExtracteurNoyauMinimal extracteur = new ExtracteurNoyauMinimal();
    private final VerificateurCoherenceDomaines verificateur = new VerificateurCoherenceDomaines();

    @Test void entreeVideNeProduitPasDeNoyauNiDAppel() {
        var resultat = extraire(List.of());
        assertEquals(StatutExtraction.AUCUN_NOYAU, resultat.statut());
        assertEquals(ResultatExtraction.Minimalite.NON_APPLICABLE, resultat.minimalite());
        assertEquals(CompletudeAnalyse.COMPLETE, resultat.completude());
        assertEquals(0, resultat.nombreAppels());
        assertTrue(resultat.declarationsNoyau().isEmpty());
        assertTrue(resultat.causeInterruption().isEmpty());
    }

    @Test void ensembleCoherentNecessiteUnSeulControle() {
        var resultat = extraire(List.of(presence(10, CUISINE), absence(11, JARDIN)));
        assertEquals(StatutExtraction.AUCUN_NOYAU, resultat.statut());
        assertEquals(1, resultat.nombreAppels());
        assertTrue(resultat.declarationsNoyau().isEmpty());
    }

    @Test void absenceDeTousLesLieuxReferencesNeCreePasDeNoyau() {
        assertEquals(StatutExtraction.AUCUN_NOYAU,
                extraire(List.of(absence(10, CUISINE), absence(11, JARDIN), absence(12, SALON))).statut());
    }

    @Test void lesDeuxFamillesDeConflitsR2RestentExplicables() {
        for (var deuxieme : List.of(presence(11, JARDIN), absence(11, CUISINE))) {
            var lignes = List.of(presence(10, CUISINE), deuxieme);
            var resultat = extraire(lignes);
            assertMinimal(resultat, instantane(lignes));
            assertEquals(Set.of(id(10), id(11)), ids(resultat.declarationsNoyau()));
            assertEquals(3, resultat.nombreAppels());
        }
    }

    @Test void noyauDeTroisDeclarationsAvecQuatreAppelsReels() {
        var lignes = triple();
        var resultat = extraire(lignes);
        assertMinimal(resultat, instantane(lignes));
        assertEquals(lignes, resultat.declarationsNoyau());
        assertEquals(4, resultat.nombreAppels());
    }

    @Test void declarationsInutilesDisparaissentDuNoyau() {
        var lignes = new ArrayList<>(triple());
        lignes.add(avecSuspect(presence(10, SALON), id(99)));
        lignes.add(new DeclarationContrainte(id(40), PARTIE, AUTEUR, SUSPECT, INSTANT.plusSeconds(3600),
                NatureContrainte.ABSENCE, Set.of(CUISINE)));
        var resultat = extraire(lignes);
        assertMinimal(resultat, instantane(lignes));
        assertEquals(triple(), resultat.declarationsNoyau());
        assertEquals(lignes.size() + 1, resultat.nombreAppels());
    }

    @Test void doublonsSemantiquesNeGonflentPasLeNoyauEtGardentLeBonAuteur() {
        var premier = presence(10, CUISINE);
        var autreAuteur = new DeclarationContrainte(id(11), PARTIE, id(99), SUSPECT, INSTANT,
                NatureContrainte.PRESENCE, Set.of(CUISINE));
        var oppose = presence(12, JARDIN);
        var lignes = List.of(premier, autreAuteur, oppose);
        var resultat = extraire(lignes);
        assertMinimal(resultat, instantane(lignes));
        assertEquals(List.of(autreAuteur, oppose), resultat.declarationsNoyau());
        assertEquals(id(99), resultat.declarationsNoyau().get(0).auteurId());
        assertEquals(4, resultat.nombreAppels());
    }

    @Test void uneIdentiteRepeteeNeCreePasDeCandidatsSupplementaires() {
        var a = presence(10, CUISINE);
        var b = presence(11, JARDIN);
        var resultat = extraire(List.of(a, a, b, b));
        assertMinimal(resultat, instantane(List.of(a, a, b, b)));
        assertEquals(List.of(a, b), resultat.declarationsNoyau());
        assertEquals(3, resultat.nombreAppels());
    }

    @Test void ordreCanoniqueChoisitUnNoyauStableParmiPlusieurs() {
        var lignes = List.of(presence(10, CUISINE), presence(11, JARDIN), presence(12, SALON));
        var reference = extraire(lignes);
        assertEquals(List.of(lignes.get(1), lignes.get(2)), reference.declarationsNoyau());
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (i == j) continue;
                int k = 3 - i - j;
                var resultat = extraire(List.of(lignes.get(i), lignes.get(j), lignes.get(k)));
                assertEquals(reference, resultat);
                assertMinimal(resultat, instantane(lignes));
            }
        }
    }

    @Test void ordreDesUuidEstCeluiDeLeurRepresentationCanonique() {
        var petit = new DeclarationContrainte(UUID.fromString("00000000-0000-0000-0000-000000000010"),
                PARTIE, AUTEUR, SUSPECT, INSTANT, NatureContrainte.PRESENCE, Set.of(CUISINE));
        var grand = new DeclarationContrainte(UUID.fromString("ffffffff-ffff-ffff-ffff-ffffffffffff"),
                PARTIE, AUTEUR, SUSPECT, INSTANT, NatureContrainte.ABSENCE, Set.of(CUISINE));
        assertEquals(List.of(petit, grand), extraire(List.of(grand, petit)).declarationsNoyau());
    }

    @Test void minimalParInclusionNeSignifiePasTailleMinimumNiReparationDeTouteLaPartie() {
        var paire = List.of(avecSuspect(presence(10, CUISINE), id(99)),
                avecSuspect(absence(11, CUISINE), id(99)));
        var lignes = new ArrayList<>(paire);
        lignes.addAll(triple());
        var resultat = extraire(lignes);
        assertMinimal(resultat, instantane(lignes));
        assertEquals(triple(), resultat.declarationsNoyau());
        assertFalse(coherentParEnumeration(paire));
        assertTrue(paire.size() < resultat.declarationsNoyau().size());
        var partieApresRetrait = new ArrayList<>(lignes);
        partieApresRetrait.remove(resultat.declarationsNoyau().get(0));
        assertFalse(coherentParEnumeration(partieApresRetrait));
    }

    @Test void lesReferencesEtLeContexteSontConservesSansMutation() {
        var lignes = new ArrayList<>(triple());
        Collections.reverse(lignes);
        var avant = List.copyOf(lignes);
        var resultat = extracteur.extraire(new InstantaneContraintes(PARTIE, "revision-42", "LECTEUR:camille", lignes, List.of()));
        assertEquals(avant, lignes);
        assertEquals(PARTIE, resultat.partieId());
        assertEquals("revision-42", resultat.revision());
        assertEquals("LECTEUR:camille", resultat.perimetre());
        assertEquals(InstantaneContraintes.PROFIL_REGLES, resultat.profilRegles());
        assertEquals(triple(), resultat.declarationsNoyau());
        assertThrows(UnsupportedOperationException.class, () -> resultat.declarationsNoyau().clear());
        assertTrue(resultat.explication().contains("groupe"));
    }

    @Test void entreesUniquementNonExploitablesSontNonVerifiablesSansAppel() {
        var entree = incomplete();
        var resultat = extracteur.extraire(new InstantaneContraintes(PARTIE, "r", "p", List.of(), List.of(entree, entree)));
        assertEquals(StatutExtraction.NON_VERIFIABLE, resultat.statut());
        assertEquals(ResultatExtraction.Minimalite.NON_APPLICABLE, resultat.minimalite());
        assertEquals(CompletudeAnalyse.INCOMPLETE, resultat.completude());
        assertEquals(List.of(entree), resultat.nonExploitables());
        assertEquals(0, resultat.nombreAppels());
    }

    @Test void noyauGarantiEtAnalyseGlobaleIncompletePeuventCoexister() {
        var donnees = new InstantaneContraintes(PARTIE, "r", "p", triple(), List.of(incomplete()));
        var resultat = extracteur.extraire(donnees);
        assertMinimal(resultat, donnees);
        assertEquals(CompletudeAnalyse.INCOMPLETE, resultat.completude());
        assertEquals(ResultatExtraction.Minimalite.GARANTIE, resultat.minimalite());
        assertEquals(List.of(incomplete()), resultat.nonExploitables());
    }

    @Test void aucunNoyauSurLesSeulesDonneesExploitablesNeSignifiePasControleGlobalComplet() {
        var resultat = extracteur.extraire(new InstantaneContraintes(PARTIE, "r", "p",
                List.of(presence(10, CUISINE)), List.of(incomplete())));
        assertEquals(StatutExtraction.AUCUN_NOYAU, resultat.statut());
        assertEquals(CompletudeAnalyse.INCOMPLETE, resultat.completude());
        assertEquals(1, resultat.nombreAppels());
        assertTrue(resultat.explication().contains("exploitables"));
    }

    @Test void budgetDAppelsInterromptSansAfficherUnNoyauProvisoire() {
        for (int budget = 0; budget < 4; budget++) {
            var resultat = extracteur.extraire(instantane(triple()), budget, 3, () -> false);
            assertInterrompu(resultat, ResultatExtraction.CauseInterruption.LIMITE_APPELS, budget);
            assertEquals(CompletudeAnalyse.COMPLETE, resultat.completude());
        }
        assertMinimal(extracteur.extraire(instantane(triple()), 4, 3, () -> false), instantane(triple()));
    }

    @Test void budgetDuVerificateurEstDistinctDeLaLimiteDAppels() {
        var resultat = extracteur.extraire(instantane(triple()), 4, 1, () -> false);
        assertInterrompu(resultat, ResultatExtraction.CauseInterruption.BUDGET_VERIFICATION, 1);
    }

    @Test void annulationAvantUnAppelNeConsommePasUnFauxAppel() {
        var resultat = extracteur.extraire(instantane(triple()), 4, 3, () -> true);
        assertInterrompu(resultat, ResultatExtraction.CauseInterruption.ANNULATION, 0);
        assertMinimal(extraire(triple()), instantane(triple()));
    }

    @Test void annulationPendantLeVerificateurResteNonGarantie() {
        var lectures = new AtomicInteger();
        var resultat = extracteur.extraire(instantane(triple()), 4, 3, () -> lectures.incrementAndGet() > 2);
        assertInterrompu(resultat, ResultatExtraction.CauseInterruption.ANNULATION, 1);
    }

    @Test void interruptionDuThreadNEstPasEffacee() {
        try {
            Thread.currentThread().interrupt();
            assertInterrompu(extraire(triple()), ResultatExtraction.CauseInterruption.ANNULATION, 0);
            assertTrue(Thread.currentThread().isInterrupted());
        } finally {
            Thread.interrupted();
        }
    }

    @Test void erreurDeDonneeNEstPasMasqueeParUneAnnulationOuUnConflit() {
        var lignes = List.of(presence(10, CUISINE), presence(11, JARDIN), absence(10, SALON));
        assertThrows(ErreurContratAnalyse.class,
                () -> extracteur.extraire(instantane(lignes), 0, 0, () -> true));
        var autrePartie = new DeclarationContrainte(id(99), id(999), AUTEUR, SUSPECT,
                INSTANT, NatureContrainte.PRESENCE, Set.of(CUISINE));
        assertThrows(ErreurContratAnalyse.class, () -> extraire(List.of(presence(10, CUISINE), autrePartie)));
    }

    @Test void limitesDEnveloppeSontRespecteesSansTroncature() {
        var a = presence(10, CUISINE);
        var lignes = new ArrayList<>(Collections.nCopies(199, a));
        lignes.add(absence(11, CUISINE));
        var resultat = extraire(lignes);
        assertMinimal(resultat, instantane(lignes));
        assertEquals(3, resultat.nombreAppels());
        lignes.add(a);
        assertThrows(LimiteAnalyseDepassee.class, () -> extraire(lignes));
        var petit = new ExtracteurNoyauMinimal(new VerificateurCoherenceDomaines(1));
        assertThrows(LimiteAnalyseDepassee.class,
                () -> petit.extraire(instantane(List.of(a, absence(11, CUISINE)))));
    }

    @Test void parametresInvalidesRestentDesErreurs() {
        assertThrows(ErreurContratAnalyse.class, () -> new ExtracteurNoyauMinimal(null));
        assertThrows(ErreurContratAnalyse.class, () -> extracteur.extraire(null));
        assertThrows(ErreurContratAnalyse.class, () -> extracteur.extraire(instantane(List.of()), -1, 0, () -> false));
        assertThrows(ErreurContratAnalyse.class, () -> extracteur.extraire(instantane(List.of()), 0, -1, () -> false));
        assertThrows(ErreurContratAnalyse.class, () -> extracteur.extraire(instantane(List.of()), 0, 0, null));
    }

    @Test void explorationExhaustiveCompareAuxTousLesNoyauxDesPetitsJeux() {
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
                    lignes.add(new DeclarationContrainte(id(1000 + i), PARTIE, i % 2 == 0 ? AUTEUR : id(99),
                            SUSPECT, INSTANT, f.nature(), f.lieux()));
                }
                var noyauxPossibles = noyauxExhaustifs(lignes);
                var resultat = extraire(lignes);
                if (noyauxPossibles.isEmpty()) {
                    assertEquals(StatutExtraction.AUCUN_NOYAU, resultat.statut(), lignes.toString());
                    assertEquals(taille == 0 ? 0 : 1, resultat.nombreAppels());
                } else {
                    assertEquals(StatutExtraction.NOYAU_TROUVE, resultat.statut(), lignes.toString());
                    assertTrue(noyauxPossibles.contains(ids(resultat.declarationsNoyau())), lignes.toString());
                    assertEquals(taille + 1, resultat.nombreAppels());
                }
                assertTrue(resultat.nombreAppels() <= taille + 1);
                total++;
            }
        }
        assertEquals(11111, total);
    }

    private static Set<Set<UUID>> noyauxExhaustifs(List<DeclarationContrainte> lignes) {
        boolean[] coherent = new boolean[1 << lignes.size()];
        for (int masque = 0; masque < coherent.length; masque++) {
            var selection = new ArrayList<DeclarationContrainte>();
            for (int i = 0; i < lignes.size(); i++) {
                if ((masque & (1 << i)) != 0) selection.add(lignes.get(i));
            }
            coherent[masque] = coherentParEnumeration(selection);
        }
        Set<Set<UUID>> noyaux = new HashSet<>();
        for (int masque = 1; masque < coherent.length; masque++) {
            if (coherent[masque]) continue;
            boolean minimal = true;
            Set<UUID> references = new HashSet<>();
            for (int i = 0; i < lignes.size(); i++) {
                if ((masque & (1 << i)) != 0) {
                    minimal &= coherent[masque ^ (1 << i)];
                    references.add(lignes.get(i).id());
                }
            }
            if (minimal) noyaux.add(references);
        }
        return noyaux;
    }

    private void assertMinimal(ResultatExtraction resultat, InstantaneContraintes original) {
        assertEquals(StatutExtraction.NOYAU_TROUVE, resultat.statut());
        assertEquals(ResultatExtraction.Minimalite.GARANTIE, resultat.minimalite());
        assertTrue(resultat.causeInterruption().isEmpty());
        var noyau = resultat.declarationsNoyau();
        assertEquals(noyau.size(), ids(noyau).size());
        assertTrue(original.declarations().containsAll(noyau));
        assertEquals(noyau.stream().map(DeclarationContrainte::id).sorted(Comparator.comparing(UUID::toString)).toList(),
                noyau.stream().map(DeclarationContrainte::id).toList());
        assertFalse(coherentParEnumeration(noyau));
        var contexte = verificateur.preparer(original);
        assertEquals(DecisionCoherence.UNSAT, verificateur.verifier(contexte, ids(noyau)).decision());
        for (var declaration : noyau) {
            var sans = new ArrayList<>(noyau);
            sans.remove(declaration);
            assertTrue(coherentParEnumeration(sans), declaration.toString());
            assertEquals(DecisionCoherence.SAT, verificateur.verifier(contexte, ids(sans)).decision());
        }
    }

    private static boolean coherentParEnumeration(List<DeclarationContrainte> declarations) {
        Map<CleVariable, List<DeclarationContrainte>> groupes = new HashMap<>();
        declarations.forEach(d -> groupes.computeIfAbsent(d.variable(), ignore -> new ArrayList<>()).add(d));
        for (var groupe : groupes.values()) {
            boolean positionTrouvee = false;
            // null n'est qu'une position extérieure dans cet oracle, jamais un lieu du modèle.
            for (var lieu : Arrays.asList(CUISINE, JARDIN, SALON, null)) {
                boolean satisfait = true;
                for (var declaration : groupe) {
                    satisfait &= switch (declaration.nature()) {
                        case ABSENCE -> lieu == null || !declaration.lieuIds().contains(lieu);
                        case PRESENCE, PRESENCE_PARMI -> lieu != null && declaration.lieuIds().contains(lieu);
                    };
                }
                if (satisfait) positionTrouvee = true;
            }
            if (!positionTrouvee) return false;
        }
        return true;
    }

    private static void assertInterrompu(ResultatExtraction resultat, ResultatExtraction.CauseInterruption cause,
                                         int appels) {
        assertEquals(StatutExtraction.INTERROMPUE, resultat.statut());
        assertEquals(ResultatExtraction.Minimalite.NON_GARANTIE, resultat.minimalite());
        assertEquals(Optional.of(cause), resultat.causeInterruption());
        assertEquals(appels, resultat.nombreAppels());
        assertTrue(resultat.declarationsNoyau().isEmpty());
    }

    private ResultatExtraction extraire(List<DeclarationContrainte> declarations) {
        return extracteur.extraire(instantane(declarations));
    }

    private static InstantaneContraintes instantane(List<DeclarationContrainte> declarations) {
        return new InstantaneContraintes(PARTIE, "r", "p", declarations, List.of());
    }

    private static List<DeclarationContrainte> triple() {
        return List.of(new DeclarationContrainte(id(20), PARTIE, AUTEUR, SUSPECT, INSTANT,
                NatureContrainte.PRESENCE_PARMI, Set.of(CUISINE, JARDIN)), absence(21, CUISINE), absence(22, JARDIN));
    }

    private static DeclarationNonExploitable incomplete() {
        return new DeclarationNonExploitable(id(999), Set.of("instant manquant"));
    }

    private static DeclarationContrainte avecSuspect(DeclarationContrainte declaration, UUID suspect) {
        return new DeclarationContrainte(declaration.id(), declaration.partieId(), declaration.auteurId(),
                suspect, declaration.instant(), declaration.nature(), declaration.lieuIds());
    }

    private static Set<UUID> ids(List<DeclarationContrainte> declarations) {
        return declarations.stream().map(DeclarationContrainte::id).collect(Collectors.toSet());
    }

    private static DeclarationContrainte presence(long id, UUID lieu) {
        return new DeclarationContrainte(id(id), PARTIE, AUTEUR, SUSPECT, INSTANT, NatureContrainte.PRESENCE, Set.of(lieu));
    }

    private static DeclarationContrainte absence(long id, UUID lieu) {
        return new DeclarationContrainte(id(id), PARTIE, AUTEUR, SUSPECT, INSTANT, NatureContrainte.ABSENCE, Set.of(lieu));
    }

    private static UUID id(long n) { return new UUID(0, n); }
}
