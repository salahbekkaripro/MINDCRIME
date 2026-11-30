package fr.miage.mindcrime.application.deduction;

import fr.miage.mindcrime.MindcrimeApplication;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.web.servlet.context.ServletWebServerApplicationContext;
import com.fasterxml.jackson.databind.json.JsonMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import java.nio.file.Path;
import java.net.URI;
import java.net.http.*;
import static org.junit.jupiter.api.Assertions.*;

class ParcoursDeductionTest {
    @TempDir Path dossier;
    private final HttpClient client = HttpClient.newHttpClient();
    private final JsonMapper json = JsonMapper.builder().build();
    private String base;

    private ServletWebServerApplicationContext demarrer(boolean activerExemple) {
        var contexte = (ServletWebServerApplicationContext) SpringApplication.run(MindcrimeApplication.class,
                "--server.port=0", "--spring.profiles.active=" + (activerExemple ? "d5-exemple" : "test"),
                "--spring.datasource.url=jdbc:h2:file:" + dossier.resolve("parties"),
                "--mindcrime.compte.nom=demo", "--mindcrime.compte.mot-de-passe=mindcrime-demo",
                "--mindcrime.compte.acteur-id=00000000-0000-0000-0000-000000000003");
        base = "http://127.0.0.1:" + contexte.getWebServer().getPort();
        return contexte;
    }

    private HttpResponse<String> appel(String id, String methode) throws Exception {
        var requete = HttpRequest.newBuilder(URI.create(base + "/api/v1/parties/" + id + "/deduction"))
                .method(methode, HttpRequest.BodyPublishers.noBody()).build();
        return client.send(requete, HttpResponse.BodyHandlers.ofString());
    }

    @Test void analysePubliquePersisteEtRespecteLaVisibilite() throws Exception {
        String premierResultat;
        try (var contexte = demarrer(true)) {
            assertEquals(204, appel("exemple", "GET").statusCode());
            assertEquals(404, appel("inconnue", "POST").statusCode());
            var analyse = appel("exemple", "POST");
            assertEquals(200, analyse.statusCode());
            premierResultat = analyse.body();
            var resultat = json.readTree(premierResultat);
            assertEquals("SCENARIO_UNIQUE", resultat.get("conclusion").asText());
            assertTrue(resultat.get("coupableUnique").asBoolean());
            assertEquals("I-02", resultat.at("/eliminations/0/motifs/0/indices/0").asText());
            var historique = contexte.getBean(HistoriqueDeduction.class);
            assertTrue(historique.derniere("exemple", 2, "exemple-public").isEmpty());
            assertTrue(historique.derniere("exemple", 1, "autre-joueur").isEmpty());

            var sansHoraire = appel("sans-horaire", "POST");
            assertEquals(200, sansHoraire.statusCode());
            assertFalse(sansHoraire.body().contains("I-02"));
            assertEquals("Bruno", json.readTree(sansHoraire.body()).at("/nonResolus/0/affectations/suspect").asText());
            var sansD3 = json.readTree(appel("sans-d3", "POST").body());
            assertEquals("INDETERMINE", sansD3.get("conclusion").asText());
            assertEquals(2, sansD3.get("nonResolus").size());
        }
        try (var contexte = demarrer(true)) {
            var relue = appel("exemple", "GET");
            assertEquals(200, relue.statusCode());
            assertEquals(json.readTree(premierResultat), json.readTree(relue.body()));
        }
    }

    @Test void sourceNonRaccordee() throws Exception {
        try (var contexte = demarrer(false)) {
            var reponse = appel("exemple", "POST");
            assertEquals(503, reponse.statusCode());
            assertTrue(reponse.headers().firstValue("content-type").orElse("").contains("application/problem+json"));
            assertEquals(404, simuler("avant").statusCode());
        }
    }

    @Test void uneAnalyseIllisibleResteUneErreurTechniqueSansDivulgation() throws Exception {
        try (var contexte = demarrer(true)) {
            contexte.getBean(JdbcTemplate.class).update("""
                    INSERT INTO d5_analyse(partie_id,revision,visibilite,resultat)
                    VALUES ('exemple',1,'exemple-public','DONNEE-PRIVEE-ILLISIBLE')
                    """);
            var reponse = appel("exemple", "GET");
            assertEquals(503, reponse.statusCode());
            assertTrue(reponse.headers().firstValue("content-type").orElse("").contains("application/problem+json"));
            assertFalse(reponse.body().contains("DONNEE-PRIVEE"));
            assertFalse(reponse.body().contains("SCENARIO_UNIQUE"));
        }
    }

    private HttpResponse<String> simuler(String etape) throws Exception {
        var url = URI.create(base + "/api/exemples/d5/interrogatoire/" + etape);
        return client.send(HttpRequest.newBuilder(url).POST(HttpRequest.BodyPublishers.noBody()).build(),
                HttpResponse.BodyHandlers.ofString());
    }

    @Test void revelationSurUneMemePartieEtDeuxPointsDeVue() throws Exception {
        try (var contexte = demarrer(true)) {
            var historique = contexte.getBean(HistoriqueDeduction.class);
            var avant = json.readTree(simuler("avant").body());
            var apres = json.readTree(simuler("apres").body());
            String id = avant.get("partieId").asText();
            assertEquals(id, apres.get("partieId").asText());
            assertEquals(1, avant.get("revision").asInt());
            assertEquals(2, apres.get("revision").asInt());
            assertEquals("HORAIRE_INCONNU", avant.at("/nonResolus/0/raisons/0").asText());
            assertEquals("SCENARIO_UNIQUE", apres.get("conclusion").asText());
            assertEquals("I-02", apres.at("/eliminations/0/motifs/0/indices/0").asText());
            assertTrue(historique.derniere(id, 2, "exemple-j2").isEmpty());
            var autre = json.readTree(simuler("autre-joueur").body());
            assertEquals(id, autre.get("partieId").asText());
            assertEquals(2, autre.get("revision").asInt());
            assertEquals("INDETERMINE", autre.get("conclusion").asText());
            assertEquals(avant.get("nonResolus"), autre.get("nonResolus"));
            assertTrue(autre.get("eliminations").isEmpty());
            assertFalse(autre.toString().contains("I-02"));
            assertEquals(json.treeToValue(apres, AnalyseDeduction.class), historique.derniere(id, 2, "exemple-j1").orElseThrow());
            assertEquals(json.treeToValue(autre, AnalyseDeduction.class), historique.derniere(id, 2, "exemple-j2").orElseThrow());
            assertEquals(json.treeToValue(avant, AnalyseDeduction.class), historique.derniere(id, 1, "exemple-j1").orElseThrow());
        }
    }

    @Test void ancienResultatSansRaisonResteLisible() throws Exception {
        String ancien = """
                {"partieId":"p","revision":1,"conclusion":"INDETERMINE","exhaustive":true,
                 "coupableUnique":false,"compatibles":[],"nonResolus":[{"affectations":{"suspect":"Bruno"}}],
                 "eliminations":[]}
                """;
        var analyse = json.readValue(ancien, AnalyseDeduction.class);
        assertEquals("INFORMATIONS_INSUFFISANTES", analyse.nonResolus().getFirst().raisons().getFirst().name());
    }
}
