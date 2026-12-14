package fr.miage.mindcrime.moteur.contraintes;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.Supplier;
import java.util.stream.LongStream;
import java.util.stream.Stream;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;

class ModeleContraintesTest {
    private static final UUID PARTIE = id(1), AUTEUR = id(2), SUSPECT = id(3), CUISINE = id(4), JARDIN = id(5);
    private static final Instant INSTANT = Instant.parse("2026-12-07T20:00:00Z");

    @TestFactory
    Stream<DynamicTest> champsObligatoiresDeLaDeclaration() {
        List<Supplier<DeclarationContrainte>> cas = List.of(
                () -> new DeclarationContrainte(null, PARTIE, AUTEUR, SUSPECT, INSTANT, NatureContrainte.PRESENCE, Set.of(CUISINE)),
                () -> new DeclarationContrainte(id(10), null, AUTEUR, SUSPECT, INSTANT, NatureContrainte.PRESENCE, Set.of(CUISINE)),
                () -> new DeclarationContrainte(id(10), PARTIE, null, SUSPECT, INSTANT, NatureContrainte.PRESENCE, Set.of(CUISINE)),
                () -> new DeclarationContrainte(id(10), PARTIE, AUTEUR, null, INSTANT, NatureContrainte.PRESENCE, Set.of(CUISINE)),
                () -> new DeclarationContrainte(id(10), PARTIE, AUTEUR, SUSPECT, null, NatureContrainte.PRESENCE, Set.of(CUISINE)),
                () -> new DeclarationContrainte(id(10), PARTIE, AUTEUR, SUSPECT, INSTANT, null, Set.of(CUISINE)),
                () -> new DeclarationContrainte(id(10), PARTIE, AUTEUR, SUSPECT, INSTANT, NatureContrainte.PRESENCE, null));
        return Stream.iterate(0, i -> i + 1).limit(cas.size()).map(i ->
                DynamicTest.dynamicTest("champ obligatoire " + i,
                        () -> assertThrows(ErreurContratAnalyse.class, cas.get(i)::get)));
    }

    @TestFactory
    Stream<DynamicTest> cardinalitesSelonLaNature() {
        return Arrays.stream(NatureContrainte.values()).flatMap(nature -> {
            var invalides = nature == NatureContrainte.PRESENCE_PARMI
                    ? List.of(Set.<UUID>of(), Set.of(CUISINE))
                    : List.of(Set.<UUID>of(), Set.of(CUISINE, JARDIN));
            return invalides.stream().map(lieux -> DynamicTest.dynamicTest(nature + " / " + lieux.size(),
                    () -> assertThrows(ErreurContratAnalyse.class, () -> creer(nature, lieux))));
        });
    }

    @Test void uneAbsenceSansPrecisionTemporelleNEstPasArrondie() {
        assertThrows(ErreurContratAnalyse.class, () -> new DeclarationContrainte(id(10), PARTIE, AUTEUR,
                SUSPECT, INSTANT.plusNanos(1), NatureContrainte.ABSENCE, Set.of(CUISINE)));
    }

    @Test void unLieuNullEstUneErreurDeDonnee() {
        var lieux = new HashSet<UUID>();
        lieux.add(null);
        assertThrows(ErreurContratAnalyse.class, () -> creer(NatureContrainte.PRESENCE, lieux));
    }

    @Test void repeterUnLieuNeCreePasDeuxPossibilites() {
        var lieux = new HashSet<>(List.of(CUISINE, CUISINE));
        assertThrows(ErreurContratAnalyse.class, () -> creer(NatureContrainte.PRESENCE_PARMI, lieux));
    }

    @Test void limiteDeVingtLieuxParAffirmation() {
        var vingt = new HashSet<>(LongStream.range(100, 120).mapToObj(ModeleContraintesTest::id).toList());
        assertDoesNotThrow(() -> creer(NatureContrainte.PRESENCE_PARMI, vingt));
        vingt.add(id(120));
        assertThrows(ErreurContratAnalyse.class, () -> creer(NatureContrainte.PRESENCE_PARMI, vingt));
    }

    @Test void ensembleDeLieuxDefensifEtIndependantDeSonOrdre() {
        var lieux = new HashSet<>(Set.of(CUISINE, JARDIN));
        var declaration = creer(NatureContrainte.PRESENCE_PARMI, lieux);
        lieux.clear();
        assertEquals(Set.of(CUISINE, JARDIN), declaration.lieuIds());
        assertThrows(UnsupportedOperationException.class, () -> declaration.lieuIds().add(id(6)));
        var inverse = new LinkedHashSet<>(List.of(JARDIN, CUISINE));
        assertEquals(declaration, creer(NatureContrainte.PRESENCE_PARMI, inverse));
    }

    @TestFactory
    Stream<DynamicTest> adaptationDesDeuxNaturesR2() {
        return Arrays.stream(NatureDeclaration.values()).map(nature -> DynamicTest.dynamicTest(nature.name(), () -> {
            var ancienne = new Declaration(id(10), PARTIE, AUTEUR, SUSPECT, CUISINE, INSTANT, nature);
            var attendue = new DeclarationContrainte(id(10), PARTIE, AUTEUR, SUSPECT, INSTANT,
                    nature == NatureDeclaration.PRESENCE ? NatureContrainte.PRESENCE : NatureContrainte.ABSENCE,
                    Set.of(CUISINE));
            assertEquals(attendue, DeclarationContrainte.depuis(ancienne));
            assertEquals(ancienne.cleFait().variable(), attendue.variable());
        }));
    }

    @Test void uneDeclarationR2AbsenteEstRefusee() {
        assertThrows(ErreurContratAnalyse.class, () -> DeclarationContrainte.depuis(null));
    }

    @TestFactory
    Stream<DynamicTest> enveloppesInvalides() {
        List<Supplier<InstantaneContraintes>> cas = List.of(
                () -> new InstantaneContraintes(null, "r", "p", List.of(), List.of()),
                () -> new InstantaneContraintes(PARTIE, null, "p", List.of(), List.of()),
                () -> new InstantaneContraintes(PARTIE, " ", "p", List.of(), List.of()),
                () -> new InstantaneContraintes(PARTIE, "r", null, List.of(), List.of()),
                () -> new InstantaneContraintes(PARTIE, "r", " ", List.of(), List.of()),
                () -> new InstantaneContraintes(PARTIE, "r", "p", null, List.of()),
                () -> new InstantaneContraintes(PARTIE, "r", "p", List.of(), null),
                () -> new InstantaneContraintes(PARTIE, "r", "p", Arrays.asList((DeclarationContrainte) null), List.of()),
                () -> new InstantaneContraintes(PARTIE, "r", "p", List.of(), Arrays.asList((DeclarationNonExploitable) null)));
        return Stream.iterate(0, i -> i + 1).limit(cas.size()).map(i ->
                DynamicTest.dynamicTest("enveloppe invalide " + i,
                        () -> assertThrows(ErreurContratAnalyse.class, cas.get(i)::get)));
    }

    @Test void instantaneDefensifEtProfilExplicite() {
        var declarations = new ArrayList<>(List.of(creer(NatureContrainte.PRESENCE, Set.of(CUISINE))));
        var incompletes = new ArrayList<>(List.of(new DeclarationNonExploitable(id(99), Set.of("instant manquant"))));
        var instantane = new InstantaneContraintes(PARTIE, "revision-visible", "lecteur", declarations, incompletes);
        declarations.clear();
        incompletes.clear();
        assertEquals(1, instantane.declarations().size());
        assertEquals(1, instantane.nonExploitables().size());
        assertEquals("D2B_PRESENCE_ENSEMBLES", instantane.profilRegles());
        assertThrows(UnsupportedOperationException.class, () -> instantane.declarations().clear());
        assertThrows(UnsupportedOperationException.class, () -> instantane.nonExploitables().clear());
    }

    private static DeclarationContrainte creer(NatureContrainte nature, Set<UUID> lieux) {
        return new DeclarationContrainte(id(10), PARTIE, AUTEUR, SUSPECT, INSTANT, nature, lieux);
    }

    private static UUID id(long n) { return new UUID(0, n); }
}
