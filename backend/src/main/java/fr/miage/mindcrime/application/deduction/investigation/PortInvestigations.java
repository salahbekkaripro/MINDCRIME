package fr.miage.mindcrime.application.deduction.investigation;
import fr.miage.mindcrime.moteur.deduction.investigation.ClasseurIndices.Classement;
import java.util.*;
import java.util.function.Function;
public interface PortInvestigations {
    void creer(Investigation etat);
    <T> T transaction(UUID id, UUID proprietaire, Function<Investigation,T> operation);
    void sauver(Investigation etat);
    void enregistrer(Investigation etat, Classement resultat);
    Optional<Classement> derniere(Investigation etat);
}
