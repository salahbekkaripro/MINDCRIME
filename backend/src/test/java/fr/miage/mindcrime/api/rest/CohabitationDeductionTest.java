package fr.miage.mindcrime.api.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class CohabitationDeductionTest {
    @Autowired MockMvc http;
    @Autowired ObjectMapper json;

    @Test void leParcoursD5AutonomeNeModifiePasLEnqueteEtConserveLaSecuriteD2() throws Exception {
        String partie = json.readTree(http.perform(post("/api/v1/parties"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString())
                .get("partieId").asText();
        String base = "/api/v1/parties/" + partie + "/enquetes";
        var enquete = json.readTree(http.perform(post(base).contentType(MediaType.APPLICATION_JSON)
                .content("{\"seed\":42,\"nombreSuspects\":5}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString());
        http.perform(post("/api/v1/parties/exemple/deduction"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.conclusion").value("SCENARIO_UNIQUE"));
        http.perform(get("/api/v1/parties/exemple/deduction"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.eliminations[0].motifs[0].indices[0]").value("I-02"));
        var relue = json.readTree(http.perform(get(base + "/" + enquete.get("id").asText()))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
        assertEquals(enquete, relue);
        http.perform(get("/api/v1/session")).andExpect(status().isUnauthorized());
    }
}
