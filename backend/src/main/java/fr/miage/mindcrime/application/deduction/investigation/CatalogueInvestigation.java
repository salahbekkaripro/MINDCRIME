package fr.miage.mindcrime.application.deduction.investigation;
import fr.miage.mindcrime.moteur.deduction.investigation.IndiceInvestigation;
import java.util.List;
public interface CatalogueInvestigation {
    String version();
    List<String> candidats();
    List<IndiceInvestigation> indices();
}
