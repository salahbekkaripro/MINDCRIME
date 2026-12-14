package fr.miage.mindcrime.infrastructure.configuration;

import fr.miage.mindcrime.application.alibi.AnalyserTemoignages;
import fr.miage.mindcrime.application.alibi.ConsulterContraintes;
import fr.miage.mindcrime.application.alibi.ConsulterTemoignages;
import fr.miage.mindcrime.application.alibi.ExpliquerContradiction;
import fr.miage.mindcrime.application.alibi.SoumettreContrainte;
import fr.miage.mindcrime.application.alibi.SoumettreTemoignage;
import fr.miage.mindcrime.application.port.PortDossierTemoignages;
import fr.miage.mindcrime.application.port.PortExplicationsContraintes;
import fr.miage.mindcrime.application.port.IdentiteLecteur;
import fr.miage.mindcrime.infrastructure.persistence.DepotTemoignagesJdbc;
import fr.miage.mindcrime.infrastructure.persistence.DepotContraintesJdbc;
import fr.miage.mindcrime.moteur.contraintes.AnalyseurContraintesUnaires;
import fr.miage.mindcrime.moteur.contraintes.ExtracteurNoyauMinimal;
import fr.miage.mindcrime.moteur.contraintes.VerificateurCoherenceDomaines;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import java.util.UUID;

@Configuration
public class ConfigurationApplication {
    @Bean AnalyseurContraintesUnaires analyseur() { return new AnalyseurContraintesUnaires(); }
    @Bean PortDossierTemoignages depot(JdbcTemplate jdbc, PlatformTransactionManager transactions) {
        return new DepotTemoignagesJdbc(jdbc, new TransactionTemplate(transactions));
    }
    @Bean AnalyserTemoignages analyserTemoignages(PortDossierTemoignages depot, AnalyseurContraintesUnaires analyseur) {
        return new AnalyserTemoignages(depot, analyseur);
    }
    @Bean ConsulterTemoignages consulterTemoignages(PortDossierTemoignages depot) { return new ConsulterTemoignages(depot); }
    @Bean VerificateurCoherenceDomaines verificateurCoherence() { return new VerificateurCoherenceDomaines(); }
    @Bean ExtracteurNoyauMinimal extracteurNoyau(VerificateurCoherenceDomaines verificateur) {
        return new ExtracteurNoyauMinimal(verificateur);
    }
    @Bean PortExplicationsContraintes depotContraintes(JdbcTemplate jdbc, PortDossierTemoignages depot) {
        return new DepotContraintesJdbc(jdbc, depot);
    }
    @Bean ConsulterContraintes consulterContraintes(PortExplicationsContraintes depot) {
        return new ConsulterContraintes(depot);
    }
    @Bean ExpliquerContradiction expliquerContradiction(ConsulterContraintes consulter, ExtracteurNoyauMinimal extracteur,
            @Value("${mindcrime.d2.extraction.budget-appels:201}") int budgetAppels,
            @Value("${mindcrime.d2.extraction.budget-contraintes:200}") int budgetContraintes) {
        return new ExpliquerContradiction(consulter, extracteur, budgetAppels, budgetContraintes);
    }
    @Bean SoumettreContrainte soumettreContrainte(PortExplicationsContraintes depot, VerificateurCoherenceDomaines verificateur) {
        return new SoumettreContrainte(depot, verificateur);
    }
    @Bean SoumettreTemoignage soumettreTemoignage(PortDossierTemoignages depot, AnalyseurContraintesUnaires analyseur) {
        return new SoumettreTemoignage(depot, analyseur);
    }
    @Bean IdentiteLecteur identite(@Value("${mindcrime.compte.acteur-id}") UUID acteur,
                                 @Value("${mindcrime.compte.nom}") String nom,
                                 @Value("${mindcrime.dossier-id:00000000-0000-0000-0000-000000000001}") UUID dossier) {
        return new IdentiteLecteur(acteur, nom, dossier);
    }
}
