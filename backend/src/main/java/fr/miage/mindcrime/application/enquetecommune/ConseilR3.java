package fr.miage.mindcrime.application.enquetecommune;
import fr.miage.mindcrime.moteur.deduction.investigation.ModeleTrajets;
import java.util.List;
public record ConseilR3(String revision, String statut, String recommande, List<ModeleTrajets.Question> scores,
                        String explication, String methode) { }
