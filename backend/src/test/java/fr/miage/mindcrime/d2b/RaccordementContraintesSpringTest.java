package fr.miage.mindcrime.d2b;

import fr.miage.mindcrime.application.alibi.*;
import fr.miage.mindcrime.moteur.contraintes.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import java.util.Set;
import static fr.miage.mindcrime.d2b.BaseContraintesTest.*;
import static fr.miage.mindcrime.moteur.contraintes.NatureContrainte.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:d2b-spring;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1"
})
@ActiveProfiles("demo")
class RaccordementContraintesSpringTest {
    @Autowired SoumettreContrainte soumettre;
    @Autowired ConsulterContraintes consulter;
    @Autowired ExpliquerContradiction expliquer;

    @Test void casUtilisationBranchesAuTransactionManagerCommunSansEndpointR3() {
        var parmi = soumettre.executer(PARTIE, AUTEUR,
                new CommandeContrainte(SUSPECT, INSTANT, PRESENCE_PARMI, Set.of(CUISINE, JARDIN)));
        var cuisine = soumettre.executer(PARTIE, AUTEUR,
                new CommandeContrainte(SUSPECT, INSTANT, ABSENCE, Set.of(CUISINE)));
        var jardin = soumettre.executer(PARTIE, AUTEUR,
                new CommandeContrainte(SUSPECT, INSTANT, ABSENCE, Set.of(JARDIN)));
        var instantane = consulter.charger(PARTIE, AUTEUR);
        var resultat = expliquer.executer(PARTIE, AUTEUR, instantane.revision());
        assertEquals(StatutExtraction.NOYAU_TROUVE, resultat.statut());
        assertEquals(Set.of(parmi, cuisine, jardin), Set.copyOf(resultat.declarationsNoyau()));
        assertEquals(instantane.revision(), resultat.revision());
    }
}
