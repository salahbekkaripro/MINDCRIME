package fr.miage.mindcrime.api.rest.chronologies;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Parcours S3 de bout en bout : migration Flyway (H2), JPA, cas d'utilisation, moteur et API. */
@SpringBootTest
@AutoConfigureMockMvc
class DeplacementsApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String partieId;

    @BeforeEach
    void creerPartie() throws Exception {
        String corps = mockMvc.perform(post("/api/v1/parties"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        partieId = objectMapper.readTree(corps).get("partieId").asText();
    }

    private ResultActions verifier(String json) throws Exception {
        return mockMvc.perform(post("/api/v1/parties/" + partieId + "/deplacements/verifications")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));
    }

    private static String deplacement(String depart, String heureDepart, String arrivee, String heureArrivee) {
        return """
                {"reseauId": "MANOIR", "suspect": "Alice", "lieuDepart": "%s", "heureDepart": "%s",
                 "lieuArrivee": "%s", "heureArrivee": "%s"}
                """.formatted(depart, heureDepart, arrivee, heureArrivee);
    }

    @Test
    void consulteLeReseauDeDemonstration() throws Exception {
        mockMvc.perform(get("/api/v1/reseaux/MANOIR"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.complet").value(true))
                .andExpect(jsonPath("$.lieux.length()").value(6))
                .andExpect(jsonPath("$.liaisons.length()").value(7))
                .andExpect(jsonPath("$.liaisons[5].lieuA").value("L4"))
                .andExpect(jsonPath("$.liaisons[5].lieuB").value("L6"))
                .andExpect(jsonPath("$.liaisons[5].dureeMinutes").value(nullValue()))
                .andExpect(jsonPath("$.liaisons[0].dureeMinutes").value(3));
    }

    @Test
    void verifieEnregistreEtRestitueLesTroisStatuts() throws Exception {
        verifier(deplacement("L5", "20:00", "L3", "20:10"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.partieId").value(partieId))
                .andExpect(jsonPath("$.statut").value("COMPATIBLE"))
                .andExpect(jsonPath("$.tempsDisponibleMinutes").value(10))
                .andExpect(jsonPath("$.trajetMinimal.dureeMinutes").value(9))
                .andExpect(jsonPath("$.trajetMinimal.etapes[1].nom").value("Bibliotheque"))
                .andExpect(jsonPath("$.suspect").value("Alice"));

        verifier(deplacement("L5", "20:00", "L3", "20:05"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.statut").value("INCOMPATIBLE"));

        verifier(deplacement("L1", "21:00", "L6", "21:07"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.statut").value("NON_VERIFIABLE"))
                .andExpect(jsonPath("$.trajetMinimal.dureeMinutes").value(9))
                .andExpect(jsonPath("$.borneInferieureMinutes").value(6));

        mockMvc.perform(get("/api/v1/parties/" + partieId + "/deplacements/verifications"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].statut").value("COMPATIBLE"))
                .andExpect(jsonPath("$[0].trajetMinimal.etapes.length()").value(4))
                .andExpect(jsonPath("$[1].statut").value("INCOMPATIBLE"))
                .andExpect(jsonPath("$[2].statut").value("NON_VERIFIABLE"))
                .andExpect(jsonPath("$[2].heureArrivee").value("21:07"));
    }

    @Test
    void lHistoriqueEstPropreAChaquePartie() throws Exception {
        verifier(deplacement("L1", "20:00", "L2", "20:30")).andExpect(status().isCreated());
        String autre = objectMapper.readTree(mockMvc.perform(post("/api/v1/parties"))
                .andReturn().getResponse().getContentAsString()).get("partieId").asText();

        mockMvc.perform(get("/api/v1/parties/" + autre + "/deplacements/verifications"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void partieInconnueRenvoie404() throws Exception {
        mockMvc.perform(post("/api/v1/parties/PARTIE-absente/deplacements/verifications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(deplacement("L1", "20:00", "L2", "20:30")))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    void reseauInconnuRenvoie404() throws Exception {
        mockMvc.perform(get("/api/v1/reseaux/ABSENT"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));

        verifier("""
                {"reseauId": "ABSENT", "lieuDepart": "L1", "heureDepart": "20:00",
                 "lieuArrivee": "L2", "heureArrivee": "20:30"}
                """)
                .andExpect(status().isNotFound());
    }

    @Test
    void saisiesInvalidesRenvoient400SansRienEnregistrer() throws Exception {
        verifier(deplacement("L1", "20h00", "L2", "20:30"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
        verifier(deplacement("L1", "21:00", "L2", "20:30"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(org.hamcrest.Matchers.containsString("precede")));
        verifier(deplacement("L1", "20:00", "L9", "20:30"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(org.hamcrest.Matchers.containsString("L9")));

        mockMvc.perform(get("/api/v1/parties/" + partieId + "/deplacements/verifications"))
                .andExpect(jsonPath("$.length()").value(0));
    }
}
