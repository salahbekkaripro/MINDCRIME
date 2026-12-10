package fr.miage.mindcrime.api.rest;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class EnqueteControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void generePersisteEtConsulteEnqueteSansDivulguerLeCoupable() throws Exception {
        MvcResult partieRes = mockMvc.perform(post("/api/v1/parties"))
                .andExpect(status().isCreated())
                .andReturn();

        String partieId = objectMapper.readTree(partieRes.getResponse().getContentAsString())
                .get("partieId").asText();

        MvcResult enqueteRes = mockMvc.perform(post("/api/v1/parties/" + partieId + "/enquetes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"seed\": 42, \"nombreSuspects\": 5}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.partieId").value(partieId))
                .andExpect(jsonPath("$.seed").value(42))
                .andExpect(jsonPath("$.suspects.length()").value(5))
                .andExpect(jsonPath("$.indicesVisibles.length()").isNotEmpty())
                .andExpect(jsonPath("$.statutUnicite").value("COUPABLE_UNIQUE"))
                .andExpect(jsonPath("$.difficulte").value("MOYEN"))
                .andExpect(jsonPath("$.budgetIndicesMax").value(5))
                .andReturn();

        String body = enqueteRes.getResponse().getContentAsString();
        assertFalse(body.contains("coupable"));
        assertFalse(body.contains("veriteTerrain"));

        JsonNode json = objectMapper.readTree(body);
        String enqueteId = json.get("id").asText();

        mockMvc.perform(get("/api/v1/parties/" + partieId + "/enquetes/" + enqueteId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(enqueteId))
                .andExpect(jsonPath("$.seed").value(42))
                .andExpect(jsonPath("$.suspects.length()").value(5))
                .andExpect(jsonPath("$.difficulte").value("MOYEN"))
                .andExpect(jsonPath("$.scoreDifficulte").value(json.get("scoreDifficulte").asInt()));
    }

    @Test
    void genereAvecDifficulteEtBudgetEtConserveAuRechargement() throws Exception {
        MvcResult partieRes = mockMvc.perform(post("/api/v1/parties"))
                .andExpect(status().isCreated())
                .andReturn();
        String partieId = objectMapper.readTree(partieRes.getResponse().getContentAsString())
                .get("partieId").asText();

        MvcResult facileRes = mockMvc.perform(post("/api/v1/parties/" + partieId + "/enquetes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"seed\": 42, \"nombreSuspects\": 5, \"difficulte\": \"FACILE\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.difficulte").value("FACILE"))
                .andExpect(jsonPath("$.budgetIndicesMax").value(5))
                .andExpect(jsonPath("$.scoreDifficulte").value(4))
                .andReturn();

        int scoreFacile = objectMapper.readTree(facileRes.getResponse().getContentAsString())
                .get("scoreDifficulte").asInt();

        MvcResult difficileRes = mockMvc.perform(post("/api/v1/parties/" + partieId + "/enquetes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"seed\": 42, \"nombreSuspects\": 5, \"difficulte\": \"DIFFICILE\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.difficulte").value("DIFFICILE"))
                .andExpect(jsonPath("$.budgetIndicesMax").value(4))
                .andExpect(jsonPath("$.indicesVisibles.length()").value(4))
                .andReturn();

        JsonNode diffJson = objectMapper.readTree(difficileRes.getResponse().getContentAsString());
        int scoreDifficile = diffJson.get("scoreDifficulte").asInt();
        assertTrue(scoreDifficile > scoreFacile);

        String enqueteId = diffJson.get("id").asText();
        mockMvc.perform(get("/api/v1/parties/" + partieId + "/enquetes/" + enqueteId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.difficulte").value("DIFFICILE"))
                .andExpect(jsonPath("$.budgetIndicesMax").value(4))
                .andExpect(jsonPath("$.scoreDifficulte").value(scoreDifficile));
    }

    @Test
    void retourne422ProblemJsonSiBudgetIndicesInsuffisant() throws Exception {
        MvcResult partieRes = mockMvc.perform(post("/api/v1/parties"))
                .andExpect(status().isCreated())
                .andReturn();
        String partieId = objectMapper.readTree(partieRes.getResponse().getContentAsString())
                .get("partieId").asText();

        mockMvc.perform(post("/api/v1/parties/" + partieId + "/enquetes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"seed\": 42, \"nombreSuspects\": 5, \"difficulte\": \"MOYEN\", \"budgetIndicesMax\": 2}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    void retourne400ProblemJsonSiDifficulteInvalide() throws Exception {
        MvcResult partieRes = mockMvc.perform(post("/api/v1/parties"))
                .andExpect(status().isCreated())
                .andReturn();
        String partieId = objectMapper.readTree(partieRes.getResponse().getContentAsString())
                .get("partieId").asText();

        mockMvc.perform(post("/api/v1/parties/" + partieId + "/enquetes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"seed\": 42, \"nombreSuspects\": 5, \"difficulte\": \"INCONNU\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    void verifieAccusationCoteServeurSansExposerLeCoupable() throws Exception {
        MvcResult partieRes = mockMvc.perform(post("/api/v1/parties"))
                .andExpect(status().isCreated())
                .andReturn();
        String partieId = objectMapper.readTree(partieRes.getResponse().getContentAsString())
                .get("partieId").asText();

        MvcResult enqueteRes = mockMvc.perform(post("/api/v1/parties/" + partieId + "/enquetes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"seed\": 42, \"nombreSuspects\": 5, \"difficulte\": \"MOYEN\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        String enqueteId = objectMapper.readTree(enqueteRes.getResponse().getContentAsString())
                .get("id").asText();

        MvcResult fauxRes = mockMvc.perform(post("/api/v1/parties/" + partieId + "/enquetes/" + enqueteId + "/accusations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"suspectId\": \"S2\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.suspectAccuseId").value("S2"))
                .andExpect(jsonPath("$.correct").value(false))
                .andReturn();

        String fauxBody = fauxRes.getResponse().getContentAsString();
        assertFalse(fauxBody.contains("S1"));
        assertFalse(fauxBody.contains("Alice"));

        mockMvc.perform(post("/api/v1/parties/" + partieId + "/enquetes/" + enqueteId + "/accusations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"suspectId\": \"S1\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.suspectAccuseId").value("S1"))
                .andExpect(jsonPath("$.correct").value(true));

        mockMvc.perform(post("/api/v1/parties/" + partieId + "/enquetes/" + enqueteId + "/accusations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"suspectId\": \"S99\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    void retourne400ProblemJsonSiNombreSuspectsInvalide() throws Exception {
        MvcResult partieRes = mockMvc.perform(post("/api/v1/parties"))
                .andExpect(status().isCreated())
                .andReturn();
        String partieId = objectMapper.readTree(partieRes.getResponse().getContentAsString())
                .get("partieId").asText();

        mockMvc.perform(post("/api/v1/parties/" + partieId + "/enquetes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"seed\": 42, \"nombreSuspects\": 2}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    void retourne404ProblemJsonSiPartieInexistante() throws Exception {
        mockMvc.perform(post("/api/v1/parties/PARTIE-INCONNUE/enquetes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"seed\": 42, \"nombreSuspects\": 4}"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    void retourne404ProblemJsonSiEnqueteInexistante() throws Exception {
        MvcResult partieRes = mockMvc.perform(post("/api/v1/parties"))
                .andExpect(status().isCreated())
                .andReturn();
        String partieId = objectMapper.readTree(partieRes.getResponse().getContentAsString())
                .get("partieId").asText();

        mockMvc.perform(get("/api/v1/parties/" + partieId + "/enquetes/ENQ-INEXISTANTE"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
    }
}