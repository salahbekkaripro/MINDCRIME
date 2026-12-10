package fr.miage.mindcrime.d2b;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.json.JsonMapper;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import java.net.CookieManager;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;
import static fr.miage.mindcrime.d2b.BaseContraintesTest.*;
import static org.junit.jupiter.api.Assertions.*;

/** Support HTTP de test seulement ; chaque sous-classe démarre un serveur sur sa base H2 dédiée. */
abstract class SupportApiContraintes {
    static final String BASE = "/api/v1/parties/" + PARTIE;
    static final String AUTH = "Basic " + Base64.getEncoder().encodeToString("demo:mindcrime-demo".getBytes(StandardCharsets.UTF_8));
    final JsonMapper json = JsonMapper.builder().build();
    @LocalServerPort int port;
    @Autowired JdbcTemplate jdbc;
    HttpClient client;
    String csrf;

    @BeforeEach void initialiserHttp() throws Exception {
        jdbc.update("DELETE FROM d2_presence_parmi_lieu");
        jdbc.update("DELETE FROM d2_presence_parmi");
        jdbc.update("DELETE FROM d2_temoignage");
        for (var table : java.util.List.of("d2_acces", "d2_lieu", "d2_acteur"))
            jdbc.update("DELETE FROM " + table + " WHERE partie_id=?", AUTRE_PARTIE);
        jdbc.update("DELETE FROM d2_dossier WHERE id=?", AUTRE_PARTIE);
        client = HttpClient.newBuilder().cookieHandler(new CookieManager()).connectTimeout(Duration.ofSeconds(5)).build();
        var session = envoyer("GET", "/api/v1/session", null, true, false);
        assertEquals(200, session.statusCode(), session.body());
        csrf = arbre(session).get("csrfToken").asText();
    }

    HttpResponse<String> envoyer(String methode, String chemin, String corps, boolean authentifie, boolean jeton) throws Exception {
        var requete = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + chemin)).timeout(Duration.ofSeconds(10));
        if (authentifie) requete.header("Authorization", AUTH);
        if (jeton) requete.header("X-XSRF-TOKEN", csrf);
        if (corps != null) requete.header("Content-Type", "application/json");
        return client.send(requete.method(methode, corps == null ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(corps)).build(), HttpResponse.BodyHandlers.ofString());
    }
    HttpResponse<String> get(String chemin) throws Exception { return envoyer("GET", chemin, null, true, false); }
    HttpResponse<String> post(String chemin, String corps) throws Exception { return envoyer("POST", chemin, corps, true, true); }
    JsonNode arbre(HttpResponse<String> r) throws Exception { return json.readTree(r.body()); }
    String revision() throws Exception {
        var r = get(BASE + "/contraintes");
        assertEquals(200, r.statusCode(), r.body());
        return arbre(r).get("revision").asText();
    }
    HttpResponse<String> expliquer(String revision) throws Exception {
        return post(BASE + "/explications/noyau-minimal", json.writeValueAsString(Map.of("revisionAttendue", revision)));
    }
    String corpsParmi() {
        return "{\"suspectConcerneId\":\"" + SUSPECT + "\",\"instant\":\"" + INSTANT
                + "\",\"lieuIds\":[\"" + CUISINE + "\",\"" + JARDIN + "\"]}";
    }
    String corpsR2(String nature, UUID lieu) {
        return "{\"suspectConcerneId\":\"" + SUSPECT + "\",\"instant\":\"" + INSTANT
                + "\",\"nature\":\"" + nature + "\",\"lieuId\":\"" + lieu + "\"}";
    }
    JsonNode creerTriple() throws Exception {
        assertEquals(201, post(BASE + "/temoignages", corpsR2("ABSENCE", CUISINE)).statusCode());
        assertEquals(201, post(BASE + "/temoignages", corpsR2("ABSENCE", JARDIN)).statusCode());
        var presence = post(BASE + "/presences-parmi", corpsParmi());
        assertEquals(201, presence.statusCode(), presence.body());
        return arbre(presence);
    }
    void insererCache(UUID id) {
        jdbc.update("""
                INSERT INTO d2_presence_parmi(id,partie_id,auteur_id,suspect_id,instant,visibilite)
                VALUES (?,?,?,?,TIMESTAMP WITH TIME ZONE '2026-12-07 20:00:00+00','PRIVE')
                """, id, PARTIE, AUTRE_AUTEUR, SUSPECT);
        for (var lieu : java.util.List.of(CUISINE, JARDIN)) jdbc.update(
                "INSERT INTO d2_presence_parmi_lieu(declaration_id,partie_id,lieu_id) VALUES (?,?,?)", id, PARTIE, lieu);
    }
    void probleme(HttpResponse<String> reponse, int statut) throws Exception {
        assertEquals(statut, reponse.statusCode(), reponse.body());
        assertTrue(reponse.headers().firstValue("content-type").orElse("").contains("application/problem+json"));
        assertEquals(statut, arbre(reponse).get("status").asInt());
        assertFalse(reponse.body().contains("stackTrace"));
    }
}
