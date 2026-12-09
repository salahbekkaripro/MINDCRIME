package fr.miage.mindcrime.infrastructure.configuration;
import fr.miage.mindcrime.application.deduction.investigation.CatalogueInvestigation;
import fr.miage.mindcrime.moteur.deduction.investigation.IndiceInvestigation;
import org.springframework.context.annotation.*;
import java.util.*;
@Configuration(proxyBeanMethods = false)
public class ScenarioInvestigationD5 {
    @Bean CatalogueInvestigation catalogueInvestigation() {
        return new CatalogueInvestigation() {
            public String version() { return "D5_DEMO_V1"; }
            public List<String> candidats() { return List.of("Alice", "Bruno", "Chloe", "David"); }
            public List<IndiceInvestigation> indices() {
                return List.of(
                    new IndiceInvestigation("I-01", "Examiner la couleur de la trace", Map.of("Alice","Claire","Bruno","Claire","Chloe","Sombre","David","Sombre")),
                    new IndiceInvestigation("I-02", "Examiner la forme du badge", Map.of("Alice","Cercle","Bruno","Carré","Chloe","Cercle","David","Carré")),
                    new IndiceInvestigation("I-03", "Examiner la taille du gant", Map.of("Alice","Petite","Bruno","Petite","Chloe","Petite","David","Grande")));
            }
        };
    }
}
