package fr.miage.mindcrime.infrastructure.configuration;

import fr.miage.mindcrime.application.coop.AnalyseHolmes;
import fr.miage.mindcrime.application.coop.AnalyseWatson;
import fr.miage.mindcrime.application.coop.PartieCoopPort;
import fr.miage.mindcrime.application.coop.PartieCoopUseCase;
import fr.miage.mindcrime.application.coop.VerificateurRepartition;
import fr.miage.mindcrime.application.port.chronologies.ReseauLieuxPort;
import fr.miage.mindcrime.moteur.chronologies.VerificateurAlibi;
import fr.miage.mindcrime.moteur.chronologies.VerificateurEmploiDuTemps;
import fr.miage.mindcrime.moteur.contraintes.AnalyseurContraintesUnaires;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Assemblage de F3 (enquête à deux). L'analyseur D2 est instancié ici, sans modification de son code,
 * pour ne pas dépendre de la configuration propre au parcours D2.
 */
@Configuration
public class CoopConfiguration {

    @Bean
    public AnalyseHolmes analyseHolmes(VerificateurEmploiDuTemps verificateurEmploiDuTemps) {
        return new AnalyseHolmes(new VerificateurAlibi(verificateurEmploiDuTemps));
    }

    @Bean
    public AnalyseWatson analyseWatson() {
        return new AnalyseWatson(new AnalyseurContraintesUnaires());
    }

    @Bean
    public VerificateurRepartition verificateurRepartition(AnalyseHolmes holmes, AnalyseWatson watson) {
        return new VerificateurRepartition(holmes, watson);
    }

    @Bean
    public PartieCoopUseCase partieCoopUseCase(PartieCoopPort parties, ReseauLieuxPort reseaux, AnalyseHolmes holmes,
                                               AnalyseWatson watson, VerificateurRepartition repartition) {
        return new PartieCoopUseCase(parties, reseaux, holmes, watson, repartition);
    }
}
