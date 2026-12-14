package fr.miage.mindcrime.api.rest.coop;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import fr.miage.mindcrime.application.coop.AffaireCooperative;
import fr.miage.mindcrime.application.coop.PartieCoopPort;
import fr.miage.mindcrime.application.coop.PartieCoopUseCase;
import fr.miage.mindcrime.application.coop.VerificateurRepartition;
import fr.miage.mindcrime.application.port.chronologies.ReseauLieuxPort;
import fr.miage.mindcrime.moteur.chronologies.ReseauLieux;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** F3 de bout en bout : migration (H2), JDBC, analyses Holmes (D3) et Watson (D2), API. */
@SpringBootTest
@AutoConfigureMockMvc
class CoopApiIntegrationTest {

    private static final String BASE = "/api/v1/coop/parties";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper json;

    @Autowired
    private PartieCoopPort parties;

    @Autowired
    private ReseauLieuxPort reseaux;

    @Autowired
    private VerificateurRepartition repartition;

    private JsonNode corps(ResultActions r) throws Exception {
        return json.readTree(r.andReturn().getResponse().getContentAsString());
    }

    private String[] partieADeux() throws Exception {
        JsonNode alice = corps(mvc.perform(post(BASE).contentType(MediaType.APPLICATION_JSON).content("{\"nom\":\"Alice\"}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.role").value("HOLMES")));
        String code = alice.get("code").asText();
        JsonNode bob = corps(mvc.perform(post(BASE + "/" + code + "/joueurs").contentType(MediaType.APPLICATION_JSON)
                .content("{\"nom\":\"Bob\"}")).andExpect(status().isCreated()).andExpect(jsonPath("$.role").value("WATSON")));
        return new String[]{code, alice.get("jeton").asText(), bob.get("jeton").asText()};
    }

    private ResultActions etat(String jeton) throws Exception {
        return mvc.perform(get(BASE + "/moi").header(CoopController.JETON, jeton));
    }

    private ResultActions action(String chemin, String jeton, String suspect) throws Exception {
        var requete = post(BASE + "/moi/" + chemin).header(CoopController.JETON, jeton);
        return mvc.perform(suspect == null ? requete
                : requete.contentType(MediaType.APPLICATION_JSON).content("{\"suspect\":\"" + suspect + "\"}"));
    }

    private static Map<String, JsonNode> parSuspect(JsonNode analyse) {
        Map<String, JsonNode> m = new HashMap<>();
        analyse.forEach(c -> m.put(c.get("suspect").asText(), c));
        return m;
    }

    @Test
    void lAffaireDeDemonstrationExigeLaCooperation() {
        AffaireCooperative affaire = parties.affaire(PartieCoopUseCase.AFFAIRE_DEMO).orElseThrow();
        ReseauLieux reseau = reseaux.trouver(affaire.reseauId()).orElseThrow();
        VerificateurRepartition.Resultat r = repartition.verifier(affaire, reseau, "BRUNO");
        assertThat(r.valide()).isTrue();
        assertThat(r.possiblesHolmes()).containsExactlyInAnyOrder("BRUNO", "CHLOE");
        assertThat(r.possiblesWatson()).containsExactlyInAnyOrder("ALICE", "BRUNO");

        // Sans le témoignage contradictoire du majordome, Watson pourrait conclure seul : affaire refusée.
        List<AffaireCooperative.TemoignageCoop> sansT4 = new ArrayList<>(affaire.temoignages());
        sansT4.removeIf(t -> t.id().equals("T4"));
        AffaireCooperative desequilibree = new AffaireCooperative(affaire.id(), affaire.nom(), affaire.description(),
                affaire.reseauId(), affaire.scene(), affaire.chapitres(), affaire.suspects(), affaire.etapes(), sansT4);
        VerificateurRepartition.Resultat refus = repartition.verifier(desequilibree, reseau, "BRUNO");
        assertThat(refus.valide()).isFalse();
        assertThat(refus.motif()).contains("Watson peut conclure seul");
    }

    @Test
    void chaqueRoleNeVoitQueSesPiecesEtLEnqueteProgresse() throws Exception {
        String[] p = partieADeux();
        String holmes = p[1], watson = p[2];

        JsonNode vueH = corps(etat(holmes).andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("EN_COURS"))
                .andExpect(jsonPath("$.partenaire").value("Bob"))
                .andExpect(jsonPath("$.chapitre").value(1))
                .andExpect(jsonPath("$.temoignages.length()").value(0)));
        assertThat(vueH.get("emploisDuTemps").size()).isEqualTo(4);
        Map<String, JsonNode> h1 = parSuspect(vueH.get("analyse"));
        assertThat(h1.get("ALICE").get("verdict").asText()).isEqualTo("ALIBI_SOLIDE");
        assertThat(h1.get("DAVID").get("verdict").asText()).isEqualTo("NON_VERIFIABLE");
        assertThat(vueH.toString()).doesNotContainIgnoringCase("coupable_code").doesNotContain("\"coupable\"");

        etat(watson).andExpect(jsonPath("$.emploisDuTemps.length()").value(0))
                .andExpect(jsonPath("$.temoignages.length()").value(1));

        action("chapitre-suivant", watson, null).andExpect(status().isOk()).andExpect(jsonPath("$.chapitre").value(2));
        action("chapitre-suivant", holmes, null).andExpect(status().isOk()).andExpect(jsonPath("$.chapitre").value(3));
        action("chapitre-suivant", holmes, null).andExpect(status().isConflict());

        Map<String, JsonNode> h3 = parSuspect(corps(etat(holmes)).get("analyse"));
        assertThat(h3.get("ALICE").get("ecarte").asBoolean()).isTrue();
        assertThat(h3.get("DAVID").get("ecarte").asBoolean()).isTrue();
        assertThat(h3.get("BRUNO").get("verdict").asText()).isEqualTo("COUPABLE_POSSIBLE");
        assertThat(h3.get("CHLOE").get("ecarte").asBoolean()).isFalse();

        Map<String, JsonNode> w3 = parSuspect(corps(etat(watson)).get("analyse"));
        assertThat(w3.get("CHLOE").get("verdict").asText()).isEqualTo("ECARTE_PAR_TEMOIGNAGE");
        assertThat(w3.get("DAVID").get("ecarte").asBoolean()).isTrue();
        assertThat(w3.get("BRUNO").get("verdict").asText()).isEqualTo("TEMOIGNAGES_CONTRADICTOIRES");
        assertThat(w3.get("ALICE").get("ecarte").asBoolean()).isFalse();
    }

    @Test
    void lesCoupsDeFilSontLimitesEtTransmisAuPartenaire() throws Exception {
        String[] p = partieADeux();
        String holmes = p[1], watson = p[2];

        action("appels", holmes, "ALICE").andExpect(status().isCreated())
                .andExpect(jsonPath("$.appelsRestants").value(2));
        etat(watson).andExpect(jsonPath("$.appels.length()").value(1))
                .andExpect(jsonPath("$.appels[0].de").value("HOLMES"))
                .andExpect(jsonPath("$.appels[0].verdict").value("ALIBI_SOLIDE"))
                .andExpect(jsonPath("$.appels[0].nom").value("Alice Moreau"));
        action("appels", watson, "ALICE").andExpect(status().isCreated());
        action("appels", holmes, "BRUNO").andExpect(status().isCreated()).andExpect(jsonPath("$.appelsRestants").value(0));
        action("appels", watson, "DAVID").andExpect(status().isConflict());
        action("appels", holmes, "INCONNU").andExpect(status().isBadRequest());
    }

    @Test
    void laccusationCommuneEstJugeeQuandLesDeuxConcordent() throws Exception {
        String[] p = partieADeux();
        String holmes = p[1], watson = p[2];

        action("accusations", holmes, "CHLOE").andExpect(jsonPath("$.statut").value("EN_COURS"));
        action("accusations", watson, "BRUNO").andExpect(jsonPath("$.statut").value("EN_COURS"))
                .andExpect(jsonPath("$.propositionPartenaire").value("CHLOE"));
        action("accusations", holmes, "BRUNO").andExpect(jsonPath("$.statut").value("RESOLUE"))
                .andExpect(jsonPath("$.resultat").value(org.hamcrest.Matchers.containsString("Bruno")));
        action("appels", holmes, "ALICE").andExpect(status().isConflict());

        String[] autre = partieADeux();
        action("accusations", autre[1], "ALICE");
        String echec = corps(action("accusations", autre[2], "ALICE").andExpect(jsonPath("$.statut").value("ECHOUEE")))
                .get("resultat").asText();
        assertThat(echec).contains("Alice").doesNotContain("Bruno");
    }

    @Test
    void erreursDeSession() throws Exception {
        JsonNode seul = corps(mvc.perform(post(BASE)).andExpect(status().isCreated()));
        String jeton = seul.get("jeton").asText();
        etat(jeton).andExpect(jsonPath("$.statut").value("EN_ATTENTE")).andExpect(jsonPath("$.joueur").value("Enqueteur"));
        action("chapitre-suivant", jeton, null).andExpect(status().isConflict());

        String code = seul.get("code").asText();
        mvc.perform(post(BASE + "/" + code.toLowerCase() + "/joueurs")).andExpect(status().isCreated());
        mvc.perform(post(BASE + "/" + code + "/joueurs")).andExpect(status().isConflict());
        mvc.perform(post(BASE + "/ZZZZZZ/joueurs")).andExpect(status().isNotFound());
        etat("jeton-inconnu").andExpect(status().isNotFound());
        mvc.perform(get(BASE + "/moi")).andExpect(status().isBadRequest());
        assertThat(Set.of("EN_COURS")).contains(corps(etat(jeton)).get("statut").asText());
    }
}
