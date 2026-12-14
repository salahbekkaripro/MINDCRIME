package fr.miage.mindcrime.infrastructure.persistence.deduction;
import fr.miage.mindcrime.application.deduction.investigation.*;
import fr.miage.mindcrime.moteur.deduction.investigation.ClasseurIndices.Classement;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.support.TransactionTemplate;
import java.util.*;
import java.util.function.Function;
@Repository
public class InvestigationsJdbc implements PortInvestigations {
    private final JdbcTemplate jdbc; private final TransactionTemplate tx; private final ObjectMapper json;
    public InvestigationsJdbc(JdbcTemplate jdbc, TransactionTemplate tx, ObjectMapper json) { this.jdbc=jdbc; this.tx=tx; this.json=json; }
    private String encoder(Object value) { try { return json.writeValueAsString(value); } catch (Exception ex) { throw new IllegalStateException("Sérialisation indisponible", ex); } }
    private Map<String,String> observations(String value) { try { return json.readValue(value, new TypeReference<Map<String,String>>(){}); } catch (Exception ex) { throw new IllegalStateException("État illisible", ex); } }
    public void creer(Investigation e) {
        tx.executeWithoutResult(t -> {
            jdbc.update("INSERT INTO partie(id) VALUES (?)", e.id().toString());
            jdbc.update("INSERT INTO d5_investigation(id,proprietaire,catalogue,resultat_prive,revision,observations) VALUES (?,?,?,?,?,?)",
                e.id().toString(),e.proprietaire().toString(),e.catalogue(),e.resultatPrive(),e.revision(),encoder(e.observations()));
        });
    }
    public <T> T transaction(UUID id, UUID lecteur, Function<Investigation,T> operation) {
        return tx.execute(t -> {
            var rows=jdbc.query("SELECT * FROM d5_investigation WHERE id=? AND proprietaire=? FOR UPDATE", (r,n) ->
                new Investigation(UUID.fromString(r.getString("id")),UUID.fromString(r.getString("proprietaire")),r.getString("catalogue"),r.getString("resultat_prive"),r.getLong("revision"),observations(r.getString("observations"))),id.toString(),lecteur.toString());
            if(rows.isEmpty()) throw new ServiceInvestigation.Introuvable();
            return operation.apply(rows.getFirst());
        });
    }
    public void sauver(Investigation e) { jdbc.update("UPDATE d5_investigation SET revision=?,observations=? WHERE id=? AND proprietaire=?", e.revision(),encoder(e.observations()),e.id().toString(),e.proprietaire().toString()); }
    public void enregistrer(Investigation e, Classement c) { jdbc.update("INSERT INTO d5_recommandation(investigation_id,revision,catalogue,resultat) VALUES (?,?,?,?)",e.id().toString(),e.revision(),e.catalogue(),encoder(c)); }
    public Optional<Classement> derniere(Investigation e) {
        return jdbc.query("SELECT resultat FROM d5_recommandation WHERE investigation_id=? AND revision=? AND catalogue=? ORDER BY id DESC FETCH FIRST 1 ROW ONLY",
            (r,n) -> { try { return json.readValue(r.getString(1),Classement.class); } catch(Exception ex) { throw new IllegalStateException("Recommandation illisible",ex); } },e.id().toString(),e.revision(),e.catalogue()).stream().findFirst();
    }
}
