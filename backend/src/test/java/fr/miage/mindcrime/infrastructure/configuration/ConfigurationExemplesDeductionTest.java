package fr.miage.mindcrime.infrastructure.configuration;

import fr.miage.mindcrime.application.deduction.SourcePartieDeduction;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class ConfigurationExemplesDeductionTest {
    private final ApplicationContextRunner contexte = new ApplicationContextRunner()
            .withInitializer(c -> c.getEnvironment().setActiveProfiles("demo"));

    @Test void fournitLesExemplesQuandAucuneAutreSourceNestRaccordee() {
        contexte.withUserConfiguration(ConfigurationExemplesDeduction.class).run(c -> {
            assertEquals(1, c.getBeansOfType(SourcePartieDeduction.class).size());
            assertTrue(c.getBean(SourcePartieDeduction.class).charger("exemple", Optional.empty()).isPresent());
        });
    }

    @Test void unFournisseurRaccordeRemplaceLaSourceFictiveSansModifierLeMoteur() {
        contexte.withUserConfiguration(Fournisseur.class, ConfigurationExemplesDeduction.class).run(c -> {
            assertEquals(1, c.getBeansOfType(SourcePartieDeduction.class).size());
            assertSame(c.getBean("sourceRaccordee"), c.getBean(SourcePartieDeduction.class));
            assertTrue(c.getBean(SourcePartieDeduction.class).charger("exemple", Optional.empty()).isEmpty());
        });
    }

    /** Doublure de contrat : ce fournisseur n'est pas l'implémentation d'un autre domaine. */
    @Configuration(proxyBeanMethods = false)
    static class Fournisseur {
        @Bean SourcePartieDeduction sourceRaccordee() { return (id, joueur) -> Optional.empty(); }
    }
}
