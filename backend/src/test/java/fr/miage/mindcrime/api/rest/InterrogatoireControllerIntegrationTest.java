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
class InterrogatoireControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String creerPartie() throws Exception {
        MvcResult res = mockMvc.perform(post("/api/v1/parties")).andExpect(status().isCreated()).andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString()).get("partieId").asText();
    }

    @Test
    void scenarioVisibleNeDevoilePasLeCoupable() throws Exception {
        MvcResult res = mockMvc.perform(get("/api/v1/interrogatoires/scenario"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.suspects.length()").value(3))
                .andExpect(jsonPath("$.instants.length()").value(5))
                .andReturn();
        String body = res.getResponse().getContentAsString();
        assertFalse(body.contains("coupable"));
        assertFalse(body.contains("verite"));
    }

    @Test
    void poserUneQuestionEnregistreEtAfficheLaDeclaration() throws Exception {
        String partieId = creerPartie();

        // Preuve P2 révélée (Paul filmé au salon à 21h15) : à 21h00, Paul répond « hall » (exemple de la fiche).
        MvcResult res = mockMvc.perform(post("/api/v1/parties/" + partieId + "/interrogatoires")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"suspectId\": \"paul\", \"instant\": 1260, \"preuvesRevelees\": [\"P2\"]}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.suspectId").value("paul"))
                .andExpect(jsonPath("$.instantLibelle").value("21h00"))
                .andExpect(jsonPath("$.lieuId").value("hall"))
                .andReturn();
        assertFalse(res.getResponse().getContentAsString().contains("mensonge"));

        mockMvc.perform(get("/api/v1/parties/" + partieId + "/interrogatoires"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].lieuId").value("hall"));
    }

    @Test
    void retourne404SiSuspectInconnu() throws Exception {
        String partieId = creerPartie();

        mockMvc.perform(post("/api/v1/parties/" + partieId + "/interrogatoires")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"suspectId\": \"inconnu\", \"instant\": 1260}"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    void retourne400SiInstantHorsEnquete() throws Exception {
        String partieId = creerPartie();

        mockMvc.perform(post("/api/v1/parties/" + partieId + "/interrogatoires")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"suspectId\": \"paul\", \"instant\": 1320}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    void retourne404SiPartieInexistante() throws Exception {
        mockMvc.perform(get("/api/v1/parties/PARTIE-absente/interrogatoires"))
                .andExpect(status().isNotFound());
    }
}
