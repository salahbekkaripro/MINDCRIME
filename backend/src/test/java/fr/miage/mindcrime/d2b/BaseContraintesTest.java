package fr.miage.mindcrime.d2b;

import fr.miage.mindcrime.application.alibi.ConsulterContraintes;
import fr.miage.mindcrime.application.alibi.ExpliquerContradiction;
import fr.miage.mindcrime.infrastructure.persistence.DepotContraintesJdbc;
import fr.miage.mindcrime.infrastructure.persistence.DepotTemoignagesJdbc;
import fr.miage.mindcrime.moteur.contraintes.*;
import org.flywaydb.core.Flyway;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.transaction.support.TransactionTemplate;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;

/** Fixture de test uniquement : chaque instance ouvre une base H2 dédiée. */
final class BaseContraintesTest implements AutoCloseable {
    static final UUID PARTIE = id(1), AUTRE_PARTIE = id(2), AUTEUR = id(3), SUSPECT = id(4),
            CUISINE = id(5), JARDIN = id(6), SALON = id(7), AUTRE_AUTEUR = id(8), LIEU_ETRANGER = id(9);
    static final Instant INSTANT = Instant.parse("2026-12-07T20:00:00Z");
    final HikariDataSource source;
    final JdbcTemplate jdbc;
    final DepotTemoignagesJdbc r2;
    final DepotContraintesJdbc depot;
    final ExpliquerContradiction expliquer;

    static UUID id(long n) { return new UUID(0, n); }

    BaseContraintesTest() {
        this("jdbc:h2:mem:d2b_" + UUID.randomUUID()
                + ";MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;LOCK_TIMEOUT=5000", null);
        initialiser();
    }

    BaseContraintesTest(String url, String cible) {
        // Des connexions physiques vivantes pendant le test, comme le DataSource du serveur.
        source = new HikariDataSource();
        source.setJdbcUrl(url);
        source.setUsername("sa");
        source.setPassword("");
        source.setMaximumPoolSize(4);
        source.setMinimumIdle(1);
        var configuration = Flyway.configure().dataSource(source).locations("classpath:db/migration").outOfOrder(true);
        if (cible != null) configuration.target(cible);
        configuration.load().migrate();
        jdbc = new JdbcTemplate(source);
        r2 = new DepotTemoignagesJdbc(jdbc, new TransactionTemplate(new DataSourceTransactionManager(source)));
        depot = new DepotContraintesJdbc(jdbc, r2);
        expliquer = new ExpliquerContradiction(new ConsulterContraintes(depot), new ExtracteurNoyauMinimal());
    }

    void initialiser() {
        for (var partie : Set.of(PARTIE, AUTRE_PARTIE)) {
            jdbc.update("INSERT INTO d2_dossier(id,titre,fuseau) VALUES (?,'Fixture D2-B','UTC')", partie);
            for (var acteur : Set.of(AUTEUR, SUSPECT, AUTRE_AUTEUR)) {
                jdbc.update("INSERT INTO d2_acteur(partie_id,id,nom) VALUES (?,?,'Acteur de test')", partie, acteur);
                jdbc.update("INSERT INTO d2_acces(partie_id,lecteur_id) VALUES (?,?)", partie, acteur);
            }
            for (var lieu : Set.of(CUISINE, JARDIN, SALON)) {
                jdbc.update("INSERT INTO d2_lieu(partie_id,id,nom) VALUES (?,?,'Lieu de test')", partie, lieu);
            }
        }
        jdbc.update("INSERT INTO d2_lieu(partie_id,id,nom) VALUES (?,?,'Seulement autre partie')", AUTRE_PARTIE, LIEU_ETRANGER);
    }

    DeclarationContrainte declaration(long id, NatureContrainte nature, UUID... lieux) {
        return new DeclarationContrainte(id(id), PARTIE, AUTEUR, SUSPECT, INSTANT, nature, Set.of(lieux));
    }

    void enregistrer(DeclarationContrainte d) {
        depot.dansTransaction(d.partieId(), d.auteurId(), e -> { e.enregistrer(d); return true; });
    }

    int compter(String table) { return jdbc.queryForObject("SELECT COUNT(*) FROM " + table, Integer.class); }

    @Override public void close() { source.close(); }
}
