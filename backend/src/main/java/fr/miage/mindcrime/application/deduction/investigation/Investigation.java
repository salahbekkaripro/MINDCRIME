package fr.miage.mindcrime.application.deduction.investigation;
import java.util.*;
/** État serveur privé : ne jamais retourner cet objet dans une API. */
public record Investigation(UUID id, UUID proprietaire, String catalogue, String resultatPrive,
                             long revision, Map<String,String> observations) {
    public Investigation { observations = Map.copyOf(observations); }
    public Investigation observer(String indice, String resultat) {
        var copie = new TreeMap<>(observations); copie.put(indice, resultat);
        return new Investigation(id, proprietaire, catalogue, resultatPrive, revision + 1, copie);
    }
}
