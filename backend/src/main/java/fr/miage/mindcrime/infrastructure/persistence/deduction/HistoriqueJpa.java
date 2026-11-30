package fr.miage.mindcrime.infrastructure.persistence.deduction;

import fr.miage.mindcrime.application.deduction.*;
import org.springframework.stereotype.Repository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Optional;

@Repository
class HistoriqueJpa implements HistoriqueDeduction {
    private final DepotAnalyses depot;
    private final ObjectMapper json;

    HistoriqueJpa(DepotAnalyses depot, ObjectMapper json) {
        this.depot = depot;
        this.json = json;
    }

    public void enregistrer(String visibilite, AnalyseDeduction analyse) {
        try {
            depot.save(new AnalyseEnregistree(analyse.partieId(), analyse.revision(), visibilite,
                    json.writeValueAsString(analyse)));
        } catch (JsonProcessingException erreur) {
            throw new IllegalStateException("Impossible de sérialiser l'analyse de déduction", erreur);
        }
    }

    public Optional<AnalyseDeduction> derniere(String partieId, long revision, String visibilite) {
        return depot.findFirstByPartieIdAndRevisionAndVisibiliteOrderByIdDesc(partieId, revision, visibilite)
                .map(ligne -> {
                    try {
                        return json.readValue(ligne.resultat(), AnalyseDeduction.class);
                    } catch (JsonProcessingException erreur) {
                        throw new IllegalStateException("Analyse de déduction enregistrée illisible", erreur);
                    }
                });
    }
}
