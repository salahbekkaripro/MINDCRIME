package fr.miage.mindcrime.infrastructure.configuration;

import fr.miage.mindcrime.application.deduction.*;
import org.springframework.context.annotation.*;

@Configuration
class ConfigurationDeduction {
    @Bean
    ServiceDeduction serviceDeduction(HistoriqueDeduction historique) {
        return new ServiceDeduction(historique);
    }
}
