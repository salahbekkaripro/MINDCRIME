package fr.miage.mindcrime;

import fr.miage.mindcrime.infrastructure.persistence.DepotTemoignagesJdbc;
import fr.miage.mindcrime.moteur.contraintes.*;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.transaction.support.TransactionTemplate;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

/** Simule les deux historiques publiés, sans effacer ni renuméroter leurs migrations. */
class MigrationsCommunesTest {
    @TempDir Path temporaire;

    private DriverManagerDataSource source() {
        // Une base sur disque, fermée puis rouverte entre les connexions, reproduit
        // aussi le changement de version du serveur entre les deux migrations.
        return new DriverManagerDataSource("jdbc:h2:file:"
                + temporaire.resolve("compat-" + UUID.randomUUID()).toAbsolutePath().toString().replace('\\', '/')
                + ";MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE", "sa", "");
    }
    private Flyway commun(DriverManagerDataSource source) {
        return Flyway.configure().dataSource(source).locations("classpath:db/migration").outOfOrder(true).load();
    }

    @Test void ajouteD1SurUneBaseD2ExistanteSansPerdreLesTemoignages() {
        var source = source();
        Flyway.configure().dataSource(source).locations("classpath:db/migration/contraintes").load().migrate();
        var jdbc = new JdbcTemplate(source);
        var partie = new UUID(0, 1); var auteur = new UUID(0, 3); var lieu = new UUID(0, 5);
        jdbc.update("INSERT INTO d2_dossier(id,titre,fuseau) VALUES (?,'Dossier existant','UTC')", partie);
        jdbc.update("INSERT INTO d2_acteur(partie_id,id,nom) VALUES (?,?,'Témoin')", partie, auteur);
        jdbc.update("INSERT INTO d2_lieu(partie_id,id,nom) VALUES (?,?,'Cuisine')", partie, lieu);
        jdbc.update("INSERT INTO d2_acces(partie_id,lecteur_id) VALUES (?,?)", partie, auteur);
        var depot = new DepotTemoignagesJdbc(jdbc, new TransactionTemplate(new DataSourceTransactionManager(source)));
        var declaration = new Declaration(UUID.randomUUID(), partie, auteur, auteur, lieu,
                Instant.parse("2026-11-24T20:00:00Z"), NatureDeclaration.PRESENCE);
        depot.dansTransaction(partie, auteur, ecriture -> { ecriture.enregistrer(declaration); return true; });
        var avant = depot.chargerAccessibles(partie, auteur);

        assertEquals(1, commun(source).migrate().migrationsExecuted);
        assertEquals(avant, depot.chargerAccessibles(partie, auteur));
        assertEquals(List.of(declaration), depot.chargerAccessibles(partie, auteur).declarations());
        assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM partie", Integer.class));
        assertEquals(0, commun(source).migrate().migrationsExecuted);
    }

    @Test void ajouteD2SurUneBaseD1ExistanteSansPerdreLesEnquetes() throws Exception {
        // Copier à l'identique V1 dans un emplacement isolé simule l'ancien paquet D1 seul.
        try (var migration = getClass().getResourceAsStream("/db/migration/V1__d1_enquetes.sql")) {
            assertNotNull(migration);
            Files.copy(migration, temporaire.resolve("V1__d1_enquetes.sql"));
        }
        var source = source();
        Flyway.configure().dataSource(source).locations("filesystem:" + temporaire.toAbsolutePath()).load().migrate();
        var jdbc = new JdbcTemplate(source);
        jdbc.update("INSERT INTO partie(id) VALUES ('PARTIE-EXISTANTE')");
        jdbc.update("""
                INSERT INTO enquete(id,partie_id,seed,lieu_crime,creneau_crime_ordre,creneau_crime_libelle,coupable_id,statut_unicite)
                VALUES ('ENQ-EXISTANTE','PARTIE-EXISTANTE',42,'L1',0,'20h','S1','COUPABLE_UNIQUE')
                """);

        assertEquals(1, commun(source).migrate().migrationsExecuted);
        assertEquals("PARTIE-EXISTANTE", jdbc.queryForObject("SELECT partie_id FROM enquete WHERE id='ENQ-EXISTANTE'", String.class));
        assertEquals(42L, jdbc.queryForObject("SELECT seed FROM enquete WHERE id='ENQ-EXISTANTE'", Long.class));
        assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM d2_temoignage", Integer.class));
        assertEquals(0, commun(source).migrate().migrationsExecuted);
    }
}
