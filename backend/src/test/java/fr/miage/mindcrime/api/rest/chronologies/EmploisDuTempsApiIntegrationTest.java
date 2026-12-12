package fr.miage.mindcrime.api.rest.chronologies;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** D3-B de bout en bout : migration Flyway (H2), JDBC, cas d'utilisation, moteur et API. */
@SpringBootTest
@AutoConfigureMockMvc
class EmploisDuTempsApiIntegrationTest {

    private static final String AFFAIRE = "/api/v1/affaires-chronometrees/MANOIR-ALIBIS";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String partieId;

    @BeforeEach
    void creerPartie() throws Exception {
        String corps = mockMvc.perform(post("/api/v1/parties"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        partieId = objectMapper.readTree(corps).get("partieId").asText();
    }

    private JsonNode affaire() throws Exception {
        return objectMapper.readTree(mockMvc.perform(get(AFFAIRE)).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString());
    }

    /** Vérifie l'emploi du temps d'un suspect de l'affaire, tel qu'il est déclaré. */
    private ResultActions verifierSuspect(JsonNode suspect) throws Exception {
        ObjectNode requete = objectMapper.createObjectNode();
        requete.put("reseauId", "MANOIR");
        requete.put("suspect", suspect.get("nom").asText());
        requete.set("etapes", suspect.get("etapes"));
        return verifier(requete.toString());
    }

    private ResultActions verifier(String json) throws Exception {
        return mockMvc.perform(post("/api/v1/parties/" + partieId + "/emplois-du-temps/verifications")
                .contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private ResultActions accuser(String suspectCode) throws Exception {
        return mockMvc.perform(post("/api/v1/parties/" + partieId
                + "/affaires-chronometrees/MANOIR-ALIBIS/accusations")
                .contentType(MediaType.APPLICATION_JSON).content("{\"suspectCode\":\"" + suspectCode + "\"}"));
    }

    @Test
    void lAffaireMontreLesEmploisDuTempsSansRevelerLeMenteur() throws Exception {
        String corps = mockMvc.perform(get(AFFAIRE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reseauId").value("MANOIR"))
                .andExpect(jsonPath("$.suspects.length()").value(3))
                .andExpect(jsonPath("$.suspects[0].etapes.length()").value(3))
                .andExpect(jsonPath("$.suspects[0].etapes[1].arriveeAuPlusTard").value("20:20"))
                .andReturn().getResponse().getContentAsString();
        assertThat(corps).doesNotContainIgnoringCase("menteur");
    }

    @Test
    void verifieLesTroisSuspectsEtEnregistreLHistorique() throws Exception {
        Map<String, JsonNode> suspects = new HashMap<>();
        affaire().get("suspects").forEach(s -> suspects.put(s.get("code").asText(), s));

        verifierSuspect(suspects.get("ALICE"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.statut").value("COMPATIBLE"))
                .andExpect(jsonPath("$.etapeDecisive").value(nullValue()))
                .andExpect(jsonPath("$.etapes[1].arriveeProuvee").value("20:19"))
                .andExpect(jsonPath("$.etapes[1].trajet.dureeMinutes").value(9))
                .andExpect(jsonPath("$.etapes[2].attenteMinutes").value(7))
                .andExpect(jsonPath("$.etapes[2].lieuNom").value("Salon"));

        verifierSuspect(suspects.get("BRUNO"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.statut").value("INCOMPATIBLE"))
                .andExpect(jsonPath("$.etapeDecisive").value(2))
                .andExpect(jsonPath("$.etapesNonEvaluees").value(1))
                .andExpect(jsonPath("$.etapes.length()").value(2))
                .andExpect(jsonPath("$.etapes[1].arriveeMinimale").value("20:25"));

        verifierSuspect(suspects.get("CHLOE"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.statut").value("NON_VERIFIABLE"))
                .andExpect(jsonPath("$.etapeDecisive").value(2));

        mockMvc.perform(get("/api/v1/parties/" + partieId + "/emplois-du-temps/verifications"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].suspect").value("Alice Moreau"))
                .andExpect(jsonPath("$[0].etapes[2].attenteMinutes").value(7))
                .andExpect(jsonPath("$[1].statut").value("INCOMPATIBLE"))
                .andExpect(jsonPath("$[1].etapes[1].trajet.etapes.length()").value(3))
                .andExpect(jsonPath("$[2].statut").value("NON_VERIFIABLE"))
                .andExpect(jsonPath("$[2].etapes[2].arriveeProuvee").value(nullValue()));
    }

    @Test
    void laSolutionEnregistreeCorrespondAuSeulEmploiDuTempsImpossible() throws Exception {
        JsonNode suspects = affaire().get("suspects");
        int impossibles = 0;
        String impossible = null;
        for (JsonNode s : suspects) {
            String statut = objectMapper.readTree(verifierSuspect(s).andReturn().getResponse().getContentAsString())
                    .get("statut").asText();
            if (statut.equals("INCOMPATIBLE")) {
                impossibles++;
                impossible = s.get("code").asText();
            }
        }
        assertThat(impossibles).isEqualTo(1);
        accuser(impossible).andExpect(status().isCreated()).andExpect(jsonPath("$.correct").value(true));
    }

    @Test
    void lAccusationDitSeulementSiElleEstJuste() throws Exception {
        accuser("CHLOE").andExpect(status().isCreated())
                .andExpect(jsonPath("$.correct").value(false))
                .andExpect(content().string(org.hamcrest.Matchers.not(containsString("BRUNO"))));
        accuser("BRUNO").andExpect(status().isCreated()).andExpect(jsonPath("$.correct").value(true));
        accuser("INCONNU").andExpect(status().isBadRequest());
    }

    @Test
    void erreursDeSaisieEtRessourcesInconnues() throws Exception {
        verifier("""
                {"reseauId":"MANOIR","etapes":[]}""").andExpect(status().isBadRequest());
        verifier("""
                {"reseauId":"MANOIR","etapes":[{"lieuId":"L1","arriveeAuPlusTot":"21:00","arriveeAuPlusTard":"20:00","dureeSurPlaceMinutes":0}]}""")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(containsString("inversee")));
        verifier("""
                {"reseauId":"MANOIR","etapes":[{"lieuId":"L1","arriveeAuPlusTot":"20h","arriveeAuPlusTard":"20:00","dureeSurPlaceMinutes":0}]}""")
                .andExpect(status().isBadRequest());
        verifier("""
                {"reseauId":"MANOIR","etapes":[{"lieuId":"L1","arriveeAuPlusTot":"20:00","arriveeAuPlusTard":"20:00","dureeSurPlaceMinutes":0},
                 {"lieuId":"L9","arriveeAuPlusTot":"20:00","arriveeAuPlusTard":"21:00","dureeSurPlaceMinutes":0}]}""")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(containsString("L9")));
        verifier("""
                {"reseauId":"ABSENT","etapes":[{"lieuId":"L1","arriveeAuPlusTot":"20:00","arriveeAuPlusTard":"20:00","dureeSurPlaceMinutes":0}]}""")
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/v1/affaires-chronometrees/ABSENTE"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
        mockMvc.perform(get("/api/v1/parties/PARTIE-absente/emplois-du-temps/verifications"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/v1/parties/" + partieId + "/emplois-du-temps/verifications"))
                .andExpect(jsonPath("$.length()").value(0));
    }
}
