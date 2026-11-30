package fr.miage.mindcrime.infrastructure.configuration;

import fr.miage.mindcrime.application.chronologies.VerifierDeplacementUseCase;
import fr.miage.mindcrime.application.deduction.ServiceDeduction;
import fr.miage.mindcrime.application.enquetecommune.*;
import fr.miage.mindcrime.application.enqueteur.GenererEnqueteUseCase;
import fr.miage.mindcrime.application.port.*;
import fr.miage.mindcrime.application.port.chronologies.ReseauLieuxPort;
import fr.miage.mindcrime.moteur.generation.GenerateurEnqueteBacktracking;
import org.springframework.context.annotation.*;

@Configuration
public class ConfigurationPartieLiee {
    @Bean ServicePartieLiee servicePartieLiee(PortPartiesLiees parties, EnqueteRepositoryPort enquetes,
            GenererEnqueteUseCase generer, GenerateurEnqueteBacktracking generateur,
            PortDossierTemoignages dossiers, ReseauLieuxPort reseaux, ServiceDeduction deductions,
            VerifierDeplacementUseCase deplacements) {
        return new ServicePartieLiee(parties, enquetes, generer, generateur, dossiers, reseaux, deductions, deplacements);
    }
}
