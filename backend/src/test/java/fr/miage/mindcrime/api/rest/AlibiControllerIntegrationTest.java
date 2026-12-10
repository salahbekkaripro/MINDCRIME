package fr.miage.mindcrime.api.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AlibiControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String demarrer() throws Exception {
        MvcResult res = mockMvc.perform(post("/api/v1/alibi/parties"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.statut").value("EN_COURS"))
                .andExpect(jsonPath("$.questionLibelle").value("20h45"))
                .andExpect(jsonPath("$.questionsRestantes").value(3))
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString()).get("partieId").asText();
    }

    private MvcResult repondre(String partieId, String lieu) throws Exception {
        return mockMvc.perform(post("/api/v1/alibi/parties/" + partieId + "/reponses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"lieu\": \"" + lieu + "\"}"))
                .andReturn();
    }

    @Test
    void scenarioDonneLEmploiDuTempsDuJoueurMaisPasLesPreuves() throws Exception {
        MvcResult res = mockMvc.perform(get("/api/v1/alibi/scenario"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.suspectNom").value("Paul Mercier"))
                .andExpect(jsonPath("$.emploiDuTemps.length()").value(5))
                .andExpect(jsonPath("$.instantCrimeLibelle").value("21h00"))
                .andReturn();
        String body = res.getResponse().getContentAsString();
        assertFalse(body.contains("camera"));
        assertFalse(body.contains("P1"));
    }

    @Test
    void unePartieEstEnregistreeEtUneContradictionDemasqueLeJoueur() throws Exception {
        String partieId = demarrer();

        mockMvc.perform(post("/api/v1/alibi/parties/" + partieId + "/reponses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"lieu\": \"cuisine\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("DEMASQUE"))
                .andExpect(jsonPath("$.reponses.length()").value(1));

        mockMvc.perform(get("/api/v1/alibi/parties/" + partieId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("DEMASQUE"))
                .andExpect(jsonPath("$.reponses[0].lieuId").value("cuisine"));

        mockMvc.perform(post("/api/v1/alibi/parties/" + partieId + "/reponses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"lieu\": \"hall\"}"))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    void unJoueurPrudentEstRelacheApresTroisQuestions() throws Exception {
        String partieId = demarrer();
        // Vérité partout, sauf à 21h00 où Paul dit « hall » au lieu de « bibliothèque ».
        repondre(partieId, "hall");                       // 20h45
        repondre(partieId, "hall");                       // 21h00
        mockMvc.perform(post("/api/v1/alibi/parties/" + partieId + "/reponses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"lieu\": \"salon\"}"))     // 21h15
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("RELACHE"))
                .andExpect(jsonPath("$.reponses.length()").value(3));
    }

    @Test
    void erreursDeSaisie() throws Exception {
        String partieId = demarrer();

        mockMvc.perform(post("/api/v1/alibi/parties/" + partieId + "/reponses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"lieu\": \"grenier\"}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/v1/alibi/parties/inconnue"))
                .andExpect(status().isNotFound());
    }
}
