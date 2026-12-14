package fr.miage.mindcrime.d2b;

import fr.miage.mindcrime.moteur.contraintes.*;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import java.util.List;
import static fr.miage.mindcrime.d2b.BaseContraintesTest.*;
import static fr.miage.mindcrime.moteur.contraintes.NatureContrainte.*;
import static org.junit.jupiter.api.Assertions.*;

class MigrationContraintesTest {
    @TempDir Path dossierTemporaire;

    @Test void migrationAdditivePreserveTemoignagesR2ChecksumsEtDonneesApresRedemarrage() {
        var url = "jdbc:h2:file:" + dossierTemporaire.resolve("migration-r2-r3").toAbsolutePath().toString().replace('\\', '/')
                + ";MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE";
        InstantaneDeclarations ancien;
        List<java.util.Map<String, Object>> historique;
        try (var avant = new BaseContraintesTest(url, "2026113003")) {
            avant.initialiser();
            var absence = new Declaration(id(20), PARTIE, AUTEUR, SUSPECT, CUISINE, INSTANT, NatureDeclaration.ABSENCE);
            avant.r2.dansTransaction(PARTIE, AUTEUR, e -> { e.enregistrer(absence); return true; });
            ancien = avant.r2.chargerAccessibles(PARTIE, AUTEUR);
            historique = historique(avant);
            assertEquals(7, historique.size());
            assertEquals(0, avant.jdbc.queryForObject("SELECT COUNT(*) FROM information_schema.tables WHERE table_name='d2_presence_parmi'", Integer.class));
        }
        InstantaneContraintes instantane;
        ResultatExtraction noyau;
        try (var apres = new BaseContraintesTest(url, null)) {
            assertEquals(ancien, apres.r2.chargerAccessibles(PARTIE, AUTEUR));
            assertEquals(historique, historique(apres).subList(0, historique.size()));
            // 14 : les migrations D3-B V2026121201 et F3 V2026121202 s'ajoutent à l'historique.
            assertEquals(14, historique(apres).size());
            var reprise = apres.depot.chargerAccessibles(PARTIE, AUTEUR);
            assertEquals(List.of(DeclarationContrainte.depuis(ancien.declarations().getFirst())), reprise.declarations());
            apres.enregistrer(apres.declaration(21, ABSENCE, JARDIN));
            apres.enregistrer(apres.declaration(22, PRESENCE_PARMI, CUISINE, JARDIN));
            instantane = apres.depot.chargerAccessibles(PARTIE, AUTEUR);
            noyau = apres.expliquer.executer(PARTIE, AUTEUR);
            assertEquals(StatutExtraction.NOYAU_TROUVE, noyau.statut());
            assertEquals(3, noyau.declarationsNoyau().size());
        }
        try (var redemarrage = new BaseContraintesTest(url, null)) {
            var verification = Flyway.configure().dataSource(redemarrage.source).locations("classpath:db/migration").outOfOrder(true).load();
            assertEquals(0, verification.migrate().migrationsExecuted);
            assertTrue(verification.validateWithResult().validationSuccessful);
            assertEquals(instantane, redemarrage.depot.chargerAccessibles(PARTIE, AUTEUR));
            assertEquals(noyau, redemarrage.expliquer.executer(PARTIE, AUTEUR));
        }
    }

    private static List<java.util.Map<String, Object>> historique(BaseContraintesTest b) {
        return b.jdbc.queryForList("SELECT version,script,checksum,success FROM flyway_schema_history WHERE version IS NOT NULL ORDER BY installed_rank");
    }
}
