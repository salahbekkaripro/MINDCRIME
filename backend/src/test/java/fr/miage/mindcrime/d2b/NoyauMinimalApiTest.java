package fr.miage.mindcrime.d2b;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import java.util.List;
import java.util.HashSet;
import java.util.Map;
import java.util.UUID;
import static fr.miage.mindcrime.d2b.BaseContraintesTest.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.datasource.url=jdbc:h2:mem:d2b-api;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1"
})
@ActiveProfiles("demo")
class NoyauMinimalApiTest extends SupportApiContraintes {
    @Test void noyauDeTroisRetourneDeclarationsReferencesMotifEtGarantie() throws Exception {
        var presence = creerTriple();
        var liste = arbre(get(BASE + "/contraintes"));
        var reponse = expliquer(liste.get("revision").asText());
        assertEquals(200, reponse.statusCode(), reponse.body());
        assertTrue(reponse.headers().firstValue("cache-control").orElse("").contains("no-store"));
        var noyau = arbre(reponse);
        assertEquals("NOYAU_TROUVE", noyau.get("statut").asText());
        assertEquals("GARANTIE", noyau.get("minimalite").asText());
        assertEquals("COMPLETE", noyau.get("completude").asText());
        assertEquals("CONTRAINTES_DE_PRESENCE_INCOMPATIBLES", noyau.get("motif").asText());
        assertTrue(noyau.get("message").asText().contains("taille minimum"));
        assertEquals(3, noyau.get("declarationsNoyau").size());
        assertEquals(liste.get("declarations"), noyau.get("declarationsNoyau"));
        assertEquals(liste.get("revision"), noyau.get("revision"));
        assertEquals(PARTIE.toString(), noyau.get("partieId").asText());
        assertEquals("LECTEUR:" + AUTEUR, noyau.get("perimetre").asText());
        assertEquals("D2B_PRESENCE_ENSEMBLES", noyau.get("profilRegles").asText());
        assertEquals(4, noyau.get("nombreAppels").asInt());
        assertTrue(noyau.get("causeInterruption").isNull());
        var ids = new HashSet<String>();
        noyau.get("declarationsNoyau").forEach(d -> ids.add(d.get("id").asText()));
        var references = new HashSet<String>();
        noyau.get("references").forEach(id -> references.add(id.asText()));
        assertEquals(ids, references);
        assertTrue(ids.contains(presence.get("id").asText()));
    }

    @Test void creation201ALocationConsultableEtAuteurIssuDuServeur() throws Exception {
        var reponse = post(BASE + "/presences-parmi", corpsParmi());
        assertEquals(201, reponse.statusCode(), reponse.body());
        var declaration = arbre(reponse);
        assertEquals(AUTEUR.toString(), declaration.get("auteurId").asText());
        assertEquals(SUSPECT.toString(), declaration.get("suspectConcerneId").asText());
        assertEquals("PRESENCE_PARMI", declaration.get("nature").asText());
        assertEquals(2, declaration.get("lieuIds").size());
        var lecture = get(reponse.headers().firstValue("location").orElseThrow());
        assertEquals(200, lecture.statusCode());
        assertEquals(declaration, arbre(lecture));
    }

    @Test void ensembleVideEtAbsencesSeulesNeForcentPasUnConflit() throws Exception {
        var vide = arbre(expliquer(revision()));
        assertEquals("AUCUN_NOYAU", vide.get("statut").asText());
        assertEquals("NON_APPLICABLE", vide.get("minimalite").asText());
        assertEquals(0, vide.get("nombreAppels").asInt());
        assertTrue(vide.get("references").isEmpty());
        assertTrue(vide.get("motif").isNull());
        for (var lieu : List.of(CUISINE, JARDIN, SALON)) assertEquals(201,
                post(BASE + "/temoignages", corpsR2("ABSENCE", lieu)).statusCode());
        var coherente = arbre(expliquer(revision()));
        assertEquals("AUCUN_NOYAU", coherente.get("statut").asText());
        assertEquals(1, coherente.get("nombreAppels").asInt());
        assertTrue(coherente.get("declarationsNoyau").isEmpty());
    }

    @Test void routesR2EtLeurFormatRestentInchanges() throws Exception {
        creerTriple();
        var liste = arbre(get(BASE + "/temoignages"));
        var analyse = arbre(get(BASE + "/contradictions"));
        assertEquals(2, liste.get("declarations").size());
        assertFalse(liste.has("profilRegles"));
        assertEquals("AUCUNE_CONTRADICTION_DETECTEE", analyse.get("verdict").asText());
        assertFalse(analyse.has("minimalite"));
        assertEquals("NOYAU_TROUVE", arbre(expliquer(revision())).get("statut").asText());
    }

    @Test void jsonIllisibleTypesInvalidesEtChampsInconnusDonnent400() throws Exception {
        for (var corps : List.of("{", corpsParmi().replace(CUISINE.toString(), "pas-un-uuid"),
                corpsParmi().replace(INSTANT.toString(), "ce soir"),
                corpsParmi().replace("}", ",\"auteurId\":\"" + AUTRE_AUTEUR + "\"}"),
                corpsParmi().replace("}", ",\"visibilite\":\"PRIVE\"}"))) {
            probleme(post(BASE + "/presences-parmi", corps), 400);
        }
        for (var corps : List.of("{", "{\"revisionAttendue\":\"r\",\"perimetre\":\"TOUT\"}",
                "{\"revisionAttendue\":\"r\",\"budgetAppels\":99999}"))
            probleme(post(BASE + "/explications/noyau-minimal", corps), 400);
        probleme(get("/api/v1/parties/pas-un-uuid/contraintes"), 400);
        assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM d2_presence_parmi", Integer.class));
    }

    @Test void champsObligatoiresCardinalitesDoublonsEtSousSecondeDonnent422() throws Exception {
        for (var corps : List.of("{}", "{\"lieuIds\":null}",
                corpsParmi().replace("\"" + JARDIN + "\"", "null"),
                corpsParmi().replace("\"" + CUISINE + "\",\"" + JARDIN + "\"", "\"" + CUISINE + "\""),
                corpsParmi().replace(JARDIN.toString(), CUISINE.toString()),
                corpsParmi().replace(INSTANT.toString(), "2026-12-07T20:00:00.001Z"))) {
            probleme(post(BASE + "/presences-parmi", corps), 422);
        }
        var trop = json.createObjectNode().put("suspectConcerneId", SUSPECT.toString()).put("instant", INSTANT.toString());
        var lieux = trop.putArray("lieuIds");
        for (int i = 0; i < 21; i++) lieux.add(UUID.randomUUID().toString());
        probleme(post(BASE + "/presences-parmi", trop.toString()), 422);
        for (var corps : List.of("{}", "{\"revisionAttendue\":null}", "{\"revisionAttendue\":\" \"}",
                "{\"revisionAttendue\":\"" + "r".repeat(129) + "\"}"))
            probleme(post(BASE + "/explications/noyau-minimal", corps), 422);
        assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM d2_presence_parmi", Integer.class));
    }

    @Test void contexteEtReferencesInaccessiblesDonnent404SansAnalyse() throws Exception {
        var ancienneRevision = revision();
        for (var partie : List.of(id(99), AUTRE_PARTIE)) {
            if (partie.equals(AUTRE_PARTIE)) jdbc.update("INSERT INTO d2_dossier(id,titre,fuseau) VALUES (?,'Non autorisé','UTC')", partie);
            var prefixe = "/api/v1/parties/" + partie;
            probleme(get(prefixe + "/contraintes"), 404);
            probleme(post(prefixe + "/explications/noyau-minimal", "{\"revisionAttendue\":\"" + ancienneRevision + "\"}"), 404);
            probleme(post(prefixe + "/presences-parmi", corpsParmi()), 404);
        }
        probleme(post(BASE + "/presences-parmi", corpsParmi().replace(JARDIN.toString(), id(99).toString())), 404);
        probleme(post(BASE + "/presences-parmi", corpsParmi().replace(SUSPECT.toString(), id(99).toString())), 404);
        probleme(get(BASE + "/contraintes/" + id(99)), 404);
        assertEquals(ancienneRevision, revision());
    }

    @Test void revisionObsoleteDonne409EtRechargerPermetDeRecalculer() throws Exception {
        var ancienne = revision();
        creerTriple();
        var erreur = expliquer(ancienne);
        probleme(erreur, 409);
        assertFalse(arbre(erreur).has("declarationsNoyau"));
        var actuelle = revision();
        assertNotEquals(ancienne, actuelle);
        assertEquals("NOYAU_TROUVE", arbre(expliquer(actuelle)).get("statut").asText());
    }

    @Test void routesDeLectureDemandentAuthentification() throws Exception {
        for (var chemin : List.of(BASE + "/contraintes", BASE + "/contraintes/" + id(99)))
            probleme(envoyer("GET", chemin, null, false, false), 401);
    }

    @Test void routesPostDemandentAuthentificationEtCsrf() throws Exception {
        for (var entree : Map.of(BASE + "/presences-parmi", corpsParmi(), BASE + "/explications/noyau-minimal",
                "{\"revisionAttendue\":\"" + revision() + "\"}").entrySet()) {
            probleme(envoyer("POST", entree.getKey(), entree.getValue(), false, true), 401);
            probleme(envoyer("POST", entree.getKey(), entree.getValue(), true, false), 403);
            var ancien = csrf;
            csrf = "invalide";
            try { probleme(post(entree.getKey(), entree.getValue()), 403); }
            finally { csrf = ancien; }
        }
        assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM d2_presence_parmi", Integer.class));
    }

    @Test void donneesCacheesNeChangentNiResultatNiMetadonneesNiRevision() throws Exception {
        creerTriple();
        var listeAvant = arbre(get(BASE + "/contraintes"));
        var r = listeAvant.get("revision").asText();
        var noyauAvant = arbre(expliquer(r));
        var cache = UUID.randomUUID();
        insererCache(cache);
        jdbc.update("INSERT INTO d2_temoignage(id,partie_id,auteur_id,suspect_id,lieu_id,instant,nature,visibilite) VALUES (?,?,?,?,?,CURRENT_TIMESTAMP,'PRESENCE','PRIVE')",
                UUID.randomUUID(), PARTIE, AUTRE_AUTEUR, SUSPECT, SALON);
        assertEquals(listeAvant, arbre(get(BASE + "/contraintes")));
        assertEquals(noyauAvant, arbre(expliquer(r)));
        probleme(get(BASE + "/contraintes/" + cache), 404);
        jdbc.update("DELETE FROM d2_presence_parmi_lieu WHERE declaration_id=?", cache);
        assertEquals(noyauAvant, arbre(expliquer(r)));
        assertEquals(listeAvant, arbre(get(BASE + "/contraintes?lecteurId=" + AUTRE_AUTEUR + "&perimetre=TOUT")));
        assertFalse(json.writeValueAsString(noyauAvant).contains(cache.toString()));
    }

    @Test void donneesDuneAutrePartieRestentIsolees() throws Exception {
        // Partie accessible au même lecteur, avec un conflit indépendant.
        jdbc.update("INSERT INTO d2_dossier(id,titre,fuseau) VALUES (?,'Autre partie','UTC')", AUTRE_PARTIE);
        for (var acteur : List.of(AUTEUR, SUSPECT)) jdbc.update("INSERT INTO d2_acteur(partie_id,id,nom) VALUES (?,?,'Test')", AUTRE_PARTIE, acteur);
        jdbc.update("INSERT INTO d2_acces(partie_id,lecteur_id) VALUES (?,?)", AUTRE_PARTIE, AUTEUR);
        for (var lieu : List.of(CUISINE, JARDIN)) jdbc.update("INSERT INTO d2_lieu(partie_id,id,nom) VALUES (?,?,'Test')", AUTRE_PARTIE, lieu);
        var prefixe = "/api/v1/parties/" + AUTRE_PARTIE;
        assertEquals(201, post(prefixe + "/presences-parmi", corpsParmi()).statusCode());
        for (var lieu : List.of(CUISINE, JARDIN)) assertEquals(201, post(prefixe + "/temoignages", corpsR2("ABSENCE", lieu)).statusCode());
        var autreRevision = arbre(get(prefixe + "/contraintes")).get("revision").asText();
        var autre = post(prefixe + "/explications/noyau-minimal", "{\"revisionAttendue\":\"" + autreRevision + "\"}");
        assertEquals("NOYAU_TROUVE", arbre(autre).get("statut").asText());
        assertEquals("AUCUN_NOYAU", arbre(expliquer(revision())).get("statut").asText());
        var autreId = arbre(autre).get("references").get(0).asText();
        probleme(get(BASE + "/contraintes/" + autreId), 404);
    }

    @Test void declarationPriveeDeLauteurResteAccessibleALuiMeme() throws Exception {
        var creation = post(BASE + "/presences-parmi", corpsParmi());
        assertEquals(201, creation.statusCode());
        var avant = arbre(get(BASE + "/contraintes"));
        jdbc.update("UPDATE d2_presence_parmi SET visibilite='PRIVE' WHERE id=?", UUID.fromString(arbre(creation).get("id").asText()));
        assertEquals(avant, arbre(get(BASE + "/contraintes")));
        assertEquals(arbre(creation), arbre(get(creation.headers().firstValue("location").orElseThrow())));
        assertEquals("AUCUN_NOYAU", arbre(expliquer(revision())).get("statut").asText());
    }

    @Test void panneSqlRetourne503SansDetailsInternes() throws Exception {
        var r = revision();
        jdbc.execute("ALTER TABLE d2_presence_parmi_lieu RENAME TO d2_presence_parmi_lieu_indisponible");
        try {
            for (var reponse : List.of(get(BASE + "/contraintes"), expliquer(r), post(BASE + "/presences-parmi", corpsParmi()))) {
                probleme(reponse, 503);
                assertFalse(reponse.body().contains("SELECT"));
                assertFalse(reponse.body().contains("d2_presence"));
                assertFalse(arbre(reponse).has("statut"));
            }
        } finally {
            jdbc.execute("ALTER TABLE d2_presence_parmi_lieu_indisponible RENAME TO d2_presence_parmi_lieu");
        }
        assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM d2_presence_parmi", Integer.class));
    }

    @Test void limiteCombineeAnnuleLaSoumissionEtRefuseLEnsembleTropGrand() throws Exception {
        for (int i = 0; i < 200; i++) jdbc.update(
                "INSERT INTO d2_temoignage(id,partie_id,auteur_id,suspect_id,lieu_id,instant,nature) VALUES (?,?,?,?,?,CURRENT_TIMESTAMP,'ABSENCE')",
                UUID.randomUUID(), PARTIE, AUTEUR, SUSPECT, CUISINE);
        var r = revision();
        probleme(post(BASE + "/presences-parmi", corpsParmi()), 422);
        assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM d2_presence_parmi", Integer.class));
        assertEquals(r, revision());
        jdbc.update("INSERT INTO d2_temoignage(id,partie_id,auteur_id,suspect_id,lieu_id,instant,nature) VALUES (?,?,?,?,?,CURRENT_TIMESTAMP,'ABSENCE')",
                UUID.randomUUID(), PARTIE, AUTEUR, SUSPECT, CUISINE);
        probleme(expliquer(revision()), 422);
    }
}
