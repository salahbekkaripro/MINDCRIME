package fr.miage.mindcrime.d2b;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.datasource.url=jdbc:h2:mem:d2b-api-budget;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "mindcrime.d2.extraction.budget-appels=1"
})
@ActiveProfiles("demo")
class NoyauMinimalInterrompuApiTest extends SupportApiContraintes {
    @Test void vraiCalculBorneRetourne200InterrompuSansFausseMinimalite() throws Exception {
        creerTriple();
        var r = revision();
        var reponse = expliquer(r);
        assertEquals(200, reponse.statusCode(), reponse.body());
        var resultat = arbre(reponse);
        assertEquals("INTERROMPUE", resultat.get("statut").asText());
        assertEquals("NON_GARANTIE", resultat.get("minimalite").asText());
        assertEquals("COMPLETE", resultat.get("completude").asText());
        assertEquals("LIMITE_APPELS", resultat.get("causeInterruption").asText());
        assertEquals(1, resultat.get("nombreAppels").asInt());
        assertEquals(r, resultat.get("revision").asText());
        assertTrue(resultat.get("references").isEmpty());
        assertTrue(resultat.get("declarationsNoyau").isEmpty());
        assertTrue(resultat.get("motif").isNull());
    }

    @Test void priveNeChangePasLeCompteurNiLaCauseDeLInterruption() throws Exception {
        creerTriple();
        var r = revision();
        var avant = arbre(expliquer(r));
        insererCache(UUID.randomUUID());
        assertEquals(r, revision());
        assertEquals(avant, arbre(expliquer(r)));
    }
}
