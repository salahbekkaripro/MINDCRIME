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
        // Ces scénarios historiques s'arrêtent au socle R2 ; MigrationContraintesTest couvre R2 -> R3.
        return Flyway.configure().dataSource(source).locations("classpath:db/migration")
                .target("2026113003").outOfOrder(true).load();
    }

    @Test void ajouteD1SurUneBaseD2ExistanteSansPerdreLesTemoignages() {
        var source = source();
        Flyway.configure().dataSource(source).locations("classpath:db/migration/contraintes")
                .target("2026112401").load().migrate();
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

        assertEquals(6, commun(source).migrate().migrationsExecuted);
        assertEquals(avant, depot.chargerAccessibles(partie, auteur));
        assertEquals(List.of(declaration), depot.chargerAccessibles(partie, auteur).declarations());
        assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM partie", Integer.class));
        assertEquals(0, commun(source).migrate().migrationsExecuted);
    }

    @Test void ajouteD5SurLesCinqMigrationsIntegreesSansModifierLesDeclarationsD4() {
        var source = source();
        Flyway.configure().dataSource(source).locations("classpath:db/migration")
                .target("2026113001").load().migrate();
        var jdbc = new JdbcTemplate(source);
        jdbc.update("INSERT INTO partie(id) VALUES ('PARTIE-AVANT-D5')");
        jdbc.update("""
                INSERT INTO interrogatoire_declaration(partie_id,suspect_id,instant_minutes,lieu,mensonge,cree_le)
                VALUES ('PARTIE-AVANT-D5','paul',1260,'hall',TRUE,CURRENT_TIMESTAMP)
                """);
        jdbc.update("INSERT INTO interrogatoire_preuve_revelee(partie_id,preuve_id) VALUES ('PARTIE-AVANT-D5','P2')");

        assertEquals(2, commun(source).migrate().migrationsExecuted);
        assertEquals("hall", jdbc.queryForObject("SELECT lieu FROM interrogatoire_declaration", String.class));
        assertEquals("P2", jdbc.queryForObject("SELECT preuve_id FROM interrogatoire_preuve_revelee", String.class));
        assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM d5_analyse", Integer.class));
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

        assertEquals(6, commun(source).migrate().migrationsExecuted);
        assertEquals("PARTIE-EXISTANTE", jdbc.queryForObject("SELECT partie_id FROM enquete WHERE id='ENQ-EXISTANTE'", String.class));
        assertEquals(42L, jdbc.queryForObject("SELECT seed FROM enquete WHERE id='ENQ-EXISTANTE'", Long.class));
        assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM d2_temoignage", Integer.class));
        assertEquals(0, commun(source).migrate().migrationsExecuted);
    }

    @Test void ajouteD4HorsOrdreSurUneBaseD1D2D3SansPerdreLesDonnees() throws Exception {
        Path anciennes = Files.createDirectory(temporaire.resolve("avant-d4"));
        for (String nom : List.of("V1__d1_enquetes.sql",
                "contraintes/V2026112401__d2_temoignages.sql",
                "chronologies/V2026112901__d3_reseaux_deplacements.sql")) {
            try (var contenu = getClass().getResourceAsStream("/db/migration/" + nom)) {
                assertNotNull(contenu);
                Files.copy(contenu, anciennes.resolve(Path.of(nom).getFileName()));
            }
        }
        var source = source();
        Flyway.configure().dataSource(source).locations("filesystem:" + anciennes).load().migrate();
        var jdbc = new JdbcTemplate(source);
        jdbc.update("INSERT INTO partie(id) VALUES ('PARTIE-D3-EXISTANTE')");
        jdbc.update("""
                INSERT INTO verification_deplacement(partie_id,reseau_id,suspect,lieu_depart,heure_depart,
                  lieu_arrivee,heure_arrivee,statut,temps_disponible_minutes,trajet_connu,
                  duree_trajet_connu,borne_inferieure_minutes,motif,cree_le)
                VALUES ('PARTIE-D3-EXISTANTE','MANOIR','Alice','L5',TIME '20:00:00','L3',TIME '20:10:00',
                  'COMPATIBLE',10,'L5,L2,L1,L3',9,9,'Trajet existant',CURRENT_TIMESTAMP)
                """);

        assertEquals(4, commun(source).migrate().migrationsExecuted);
        assertEquals(9, jdbc.queryForObject("SELECT duree_trajet_connu FROM verification_deplacement", Integer.class));
        assertEquals(6, jdbc.queryForObject("SELECT COUNT(*) FROM reseau_lieu", Integer.class));
        jdbc.update("""
                INSERT INTO interrogatoire_declaration(partie_id,suspect_id,instant_minutes,lieu,mensonge,cree_le)
                VALUES ('PARTIE-D3-EXISTANTE','paul',1260,'hall',TRUE,CURRENT_TIMESTAMP)
                """);
        assertEquals("hall", jdbc.queryForObject("SELECT lieu FROM interrogatoire_declaration", String.class));
        assertEquals(7, jdbc.queryForObject("SELECT COUNT(*) FROM flyway_schema_history WHERE success AND version IS NOT NULL", Integer.class));
        assertEquals(0, commun(source).migrate().migrationsExecuted);
    }
}
