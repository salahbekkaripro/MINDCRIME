package fr.miage.mindcrime.api.rest;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Les trois parcours partageant la table partie conservent leurs données et contrats distincts. */
@SpringBootTest
@AutoConfigureMockMvc
class CohabitationDomainesIntegrationTest {
    @Autowired MockMvc http;
    @Autowired ObjectMapper json;

    @Test void generationDeplacementEtInterrogatoireCohabitentSansAltererLEnquete() throws Exception {
        String partie = json.readTree(http.perform(post("/api/v1/parties"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString())
                .get("partieId").asText();
        String base = "/api/v1/parties/" + partie;
        JsonNode enquete = json.readTree(http.perform(post(base + "/enquetes")
                .contentType(MediaType.APPLICATION_JSON).content("{\"seed\":42,\"nombreSuspects\":5}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.coupableId").doesNotExist())
                .andReturn().getResponse().getContentAsString());

        http.perform(post(base + "/deplacements/verifications").contentType(MediaType.APPLICATION_JSON).content("""
                {"reseauId":"MANOIR","suspect":"Alice","lieuDepart":"L5","heureDepart":"20:00",
                 "lieuArrivee":"L3","heureArrivee":"20:10"}
                """))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.statut").value("COMPATIBLE"))
                .andExpect(jsonPath("$.trajetMinimal.dureeMinutes").value(9));
        http.perform(post(base + "/interrogatoires").contentType(MediaType.APPLICATION_JSON).content("""
                {"suspectId":"paul","instant":1260,"preuvesRevelees":["P2"]}
                """))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.lieuId").value("hall"))
                .andExpect(jsonPath("$.mensonge").doesNotExist());

        http.perform(get(base + "/deplacements/verifications"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
        http.perform(get(base + "/interrogatoires"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
        JsonNode conservee = json.readTree(http.perform(get(base + "/enquetes/" + enquete.get("id").asText()))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
        assertEquals(enquete, conservee);
    }
}
