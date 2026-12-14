package fr.miage.mindcrime;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;
import java.util.concurrent.TimeUnit;
import static org.junit.jupiter.api.Assertions.*;

class MigrationR3RepriseTest {
    @TempDir Path temp;
    private Flyway flyway(String url) {return Flyway.configure().dataSource(url,"sa","").locations("classpath:db/migration").outOfOrder(true).load();}
    private JdbcTemplate jdbc(String url) {return new JdbcTemplate(new DriverManagerDataSource(url,"sa",""));}
    @Test void ancienneBaseD5ConserveSesAnalysesEtSaMigration() {
        String url="jdbc:h2:file:"+temp.resolve("d5")+";MODE=PostgreSQL";
        Flyway.configure().dataSource(url,"sa","").locations("classpath:db/migration").target("2026120901").outOfOrder(true).load().migrate();
        var j=jdbc(url);j.update("INSERT INTO partie(id) VALUES ('D5-EXISTANT')");
        j.update("INSERT INTO d5_investigation(id,proprietaire,catalogue,resultat_prive,revision,observations) VALUES ('D5-EXISTANT',?,'D5_DEMO_V1','Alice',0,'{}')",UUID.randomUUID().toString());
        int checksum=j.queryForObject("SELECT \"checksum\" FROM \"flyway_schema_history\" WHERE \"version\"='2026120901'",Integer.class);
        // +1 : migration D3-B V2026121201 (emplois du temps).
        assertEquals(4,flyway(url).migrate().migrationsExecuted);
        assertEquals("Alice",j.queryForObject("SELECT resultat_prive FROM d5_investigation WHERE id='D5-EXISTANT'",String.class));
        assertEquals(checksum,j.queryForObject("SELECT \"checksum\" FROM \"flyway_schema_history\" WHERE \"version\"='2026120901'",Integer.class));
        assertEquals(0,flyway(url).migrate().migrationsExecuted);
    }
    @Test void repriseD1TravailleSurUneCopieEtConserveLaBaseOriginale() throws Exception {
        Path anciennes=Files.createDirectory(temp.resolve("anciennes"));
        for(String nom:List.of("V1__d1_enquetes.sql","V4__d4_interrogatoire.sql","contraintes/V2026112401__d2_temoignages.sql",
            "chronologies/V2026112901__d3_reseaux_deplacements.sql","V2026113001__d4_preuves_revelees.sql","V2026113002__d5_analyses.sql","V2026113003__parcours_commun.sql")) {
            try(var in=getClass().getResourceAsStream("/db/migration/"+nom)) {assertNotNull(in);Files.copy(in,anciennes.resolve(Path.of(nom).getFileName()));}
        }
        try(var in=getClass().getResourceAsStream("/db/migration/V2026120902__d1_difficulte_budget.sql")) {
            assertNotNull(in);Files.copy(in,anciennes.resolve("V2026120901__d1_difficulte_budget.sql"));
        }
        Path origine=temp.resolve("d1-origine"),copie=temp.resolve("d1-reprise");
        String src="jdbc:h2:file:"+origine+";MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE";
        Flyway.configure().dataSource(src,"sa","").locations("filesystem:"+anciennes).outOfOrder(true).load().migrate();
        jdbc(src).update("INSERT INTO partie(id) VALUES ('PARTIE-A-CONSERVER')");
        byte[] avant=MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(Path.of(origine+".mv.db")));
        String h2=Path.of(Class.forName("org.h2.Driver").getProtectionDomain().getCodeSource().getLocation().toURI()).toString();
        Path programme=Path.of("../scripts/integration/ReprendreBaseD1.java").toAbsolutePath().normalize();
        Path sortie=temp.resolve("reprise.log");
        var process=new ProcessBuilder(System.getProperty("java.home")+"/bin/java","-cp",h2,programme.toString(),origine.toString(),copie.toString())
                .redirectErrorStream(true).redirectOutput(sortie.toFile()).start();
        assertTrue(process.waitFor(30,TimeUnit.SECONDS));assertEquals(0,process.exitValue(),Files.readString(sortie));
        assertArrayEquals(avant,MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(Path.of(origine+".mv.db"))));
        String dst="jdbc:h2:file:"+copie+";MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE";
        // +1 : migration D3-B V2026121201 (emplois du temps).
        assertEquals(5,flyway(dst).migrate().migrationsExecuted);
        assertEquals("PARTIE-A-CONSERVER",jdbc(dst).queryForObject("SELECT id FROM partie",String.class));
        assertEquals("V2026120901__d1_difficulte_budget.sql",jdbc(src).queryForObject("SELECT \"script\" FROM \"flyway_schema_history\" WHERE \"version\"='2026120901'",String.class));
        assertEquals("V2026120902__d1_difficulte_budget.sql",jdbc(dst).queryForObject("SELECT \"script\" FROM \"flyway_schema_history\" WHERE \"version\"='2026120902'",String.class));
    }
}
