package fr.miage.mindcrime.infrastructure.configuration;

import fr.miage.mindcrime.application.interrogatoire.InterrogerSuspectUseCase;
import fr.miage.mindcrime.application.interrogatoire.JouerAlibiUseCase;
import fr.miage.mindcrime.application.port.DeclarationRepositoryPort;
import fr.miage.mindcrime.application.port.EnqueteRepositoryPort;
import fr.miage.mindcrime.application.port.PartieAlibiRepositoryPort;
import fr.miage.mindcrime.moteur.interrogatoire.ScenarioDemo;
import fr.miage.mindcrime.moteur.interrogatoire.ScenarioInterrogatoire;
import fr.miage.mindcrime.moteur.interrogatoire.SelecteurReponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class InterrogatoireConfiguration {

    @Bean
    public ScenarioInterrogatoire scenarioInterrogatoire() {
        return ScenarioDemo.manoir();
    }

    @Bean
    public SelecteurReponse selecteurReponse() {
        return new SelecteurReponse();
    }

    @Bean
    public InterrogerSuspectUseCase interrogerSuspectUseCase(
            ScenarioInterrogatoire scenario,
            SelecteurReponse selecteur,
            EnqueteRepositoryPort parties,
            DeclarationRepositoryPort declarations
    ) {
        return new InterrogerSuspectUseCase(scenario, selecteur, parties, declarations);
    }

    /** D4-B : mode Alibi, jouable seul sur le même manoir. */
    @Bean
    public JouerAlibiUseCase jouerAlibiUseCase(ScenarioInterrogatoire scenario, PartieAlibiRepositoryPort parties) {
        return new JouerAlibiUseCase(scenario, parties);
    }
}
