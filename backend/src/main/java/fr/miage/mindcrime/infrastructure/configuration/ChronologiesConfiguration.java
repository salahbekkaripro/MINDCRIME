package fr.miage.mindcrime.infrastructure.configuration;

import fr.miage.mindcrime.application.chronologies.ConsulterReseauUseCase;
import fr.miage.mindcrime.application.chronologies.VerifierDeplacementUseCase;
import fr.miage.mindcrime.application.port.chronologies.ReseauLieuxPort;
import fr.miage.mindcrime.application.port.chronologies.VerificationDeplacementPort;
import fr.miage.mindcrime.moteur.chronologies.CalculateurTrajet;
import fr.miage.mindcrime.moteur.chronologies.VerificateurDeplacement;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Assemblage Spring du domaine Chronologies (D3). */
@Configuration
public class ChronologiesConfiguration {

    @Bean
    public VerificateurDeplacement verificateurDeplacement() {
        return new VerificateurDeplacement(new CalculateurTrajet());
    }

    @Bean
    public ConsulterReseauUseCase consulterReseauUseCase(ReseauLieuxPort reseaux) {
        return new ConsulterReseauUseCase(reseaux);
    }

    @Bean
    public VerifierDeplacementUseCase verifierDeplacementUseCase(
            ReseauLieuxPort reseaux,
            VerificationDeplacementPort verifications,
            VerificateurDeplacement verificateur
    ) {
        return new VerifierDeplacementUseCase(reseaux, verifications, verificateur);
    }
}
