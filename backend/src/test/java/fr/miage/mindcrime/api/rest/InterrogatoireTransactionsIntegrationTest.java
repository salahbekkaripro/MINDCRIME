package fr.miage.mindcrime.api.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import fr.miage.mindcrime.application.interrogatoire.DeclarationEnregistree;
import fr.miage.mindcrime.application.interrogatoire.InterrogerSuspectUseCase;
import fr.miage.mindcrime.application.port.DeclarationRepositoryPort;
import fr.miage.mindcrime.moteur.interrogatoire.ScenarioInterrogatoire;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class InterrogatoireTransactionsIntegrationTest {
    @Autowired MockMvc http;
    @Autowired ObjectMapper json;
    @Autowired InterrogerSuspectUseCase interroger;
    @Autowired DeclarationRepositoryPort stockage;
    @Autowired ScenarioInterrogatoire scenario;

    private String partie() throws Exception {
        return json.readTree(http.perform(post("/api/v1/parties")).andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString()).get("partieId").asText();
    }

    @Test void unePreuveReveleeResteConnueSansEtreRenvoyeeEtNeContaminePasUneAutrePartie() throws Exception {
        String partie = partie();
        http.perform(post("/api/v1/parties/" + partie + "/interrogatoires")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"suspectId\":\"paul\",\"instant\":1230,\"preuvesRevelees\":[\"P2\"]}"))
                .andExpect(status().isCreated());
        http.perform(post("/api/v1/parties/" + partie + "/interrogatoires")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"suspectId\":\"paul\",\"instant\":1260}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.lieuId").value("hall"));
        assertEquals(Set.of("P2"), stockage.preuvesRevelees(partie));

        String autre = partie();
        interroger.executer(autre, "paul", 1230, List.of());
        assertEquals("cuisine", interroger.executer(autre, "paul", 1260, List.of()).lieu());
        assertTrue(stockage.preuvesRevelees(autre).isEmpty());
    }

    @Test void huitQuestionsConcurrentesConserventUnHistoriqueCoherentEtLesPreuves() throws Exception {
        String partie = partie();
        var depart = new CountDownLatch(1);
        List<Future<DeclarationEnregistree>> futures = new ArrayList<>();
        try (var executants = Executors.newFixedThreadPool(4)) {
            for (int instant : List.of(1230, 1245, 1260, 1275, 1290, 1245, 1260, 1275)) {
                futures.add(executants.submit(() -> {
                    depart.await();
                    return interroger.executer(partie, "paul", instant, List.of("P2"));
                }));
            }
            depart.countDown();
            for (var future : futures) future.get(10, TimeUnit.SECONDS);
        }
        var historique = interroger.declarations(partie);
        assertEquals(8, historique.size());
        assertEquals(Set.of("P2"), stockage.preuvesRevelees(partie));
        for (var a : historique) {
            if (a.lieu() == null) continue;
            for (var b : historique) {
                if (b.lieu() == null) continue;
                assertTrue(scenario.plan().trajet(a.lieu(), b.lieu()) <= Math.abs(a.instant() - b.instant()));
            }
        }
    }

    @Test void uneErreurAnnuleEnsembleLaPreuveJdbcEtLaDeclarationJpa() throws Exception {
        String partie = partie();
        RuntimeException interruption = new RuntimeException("Interruption simulée");
        assertSame(interruption, assertThrows(RuntimeException.class, () -> stockage.dansTransaction(partie, () -> {
            stockage.revelerPreuves(partie, Set.of("P2"));
            stockage.enregistrer(partie, new DeclarationEnregistree("paul", 1260, "hall", true));
            throw interruption;
        })));
        assertTrue(stockage.preuvesRevelees(partie).isEmpty());
        assertTrue(interroger.declarations(partie).isEmpty());
    }
}
