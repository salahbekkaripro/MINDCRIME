package fr.miage.mindcrime.infrastructure.configuration;

import fr.miage.mindcrime.application.deduction.SourcePartieDeduction;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/** Source fictive explicite ; un fournisseur raccordé aux vraies parties peut la remplacer. */
@Configuration(proxyBeanMethods = false)
@Profile({"demo", "d5-exemple"})
class ConfigurationExemplesDeduction {
    @Bean
    @ConditionalOnMissingBean(SourcePartieDeduction.class)
    SourcePartieDeduction sourceExemplesDeduction() {
        return new PartiesExempleD5();
    }
}
