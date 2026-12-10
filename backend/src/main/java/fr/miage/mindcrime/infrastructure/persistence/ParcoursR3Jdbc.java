package fr.miage.mindcrime.infrastructure.persistence;
import fr.miage.mindcrime.application.enquetecommune.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.util.*;
@Repository
public class ParcoursR3Jdbc implements PortParcoursR3 {
    private final JdbcTemplate jdbc;
    private final ObjectMapper json;
    public ParcoursR3Jdbc(JdbcTemplate jdbc, ObjectMapper json) { this.jdbc=jdbc; this.json=json; }
    public void initialiser(UUID id, Mode mode) { jdbc.update("INSERT INTO jeu_r3(partie_id,mode_jeu) VALUES (?,?)",id.toString(),mode.name()); }
    public Mode mode(UUID id) {
        return jdbc.query("SELECT mode_jeu FROM jeu_r3 WHERE partie_id=?",(r,n)->Mode.valueOf(r.getString(1)),id.toString())
                .stream().findFirst().orElse(Mode.ENQUETE);
    }
    public boolean estLiee(UUID id) { return !jdbc.queryForList("SELECT partie_id FROM jeu_r3 WHERE partie_id=?",String.class,id.toString()).isEmpty(); }
    public Set<String> indices(UUID id) { return Set.copyOf(jdbc.queryForList("SELECT indice_id FROM jeu_indice_revele WHERE partie_id=?",String.class,id.toString())); }
    public void reveler(UUID id, String indice) { jdbc.update("INSERT INTO jeu_indice_revele(partie_id,indice_id) VALUES (?,?)",id.toString(),indice); }
    public List<Examen> examens(UUID id) { return jdbc.query("SELECT * FROM jeu_examen WHERE partie_id=? ORDER BY suspect_id,instant_minutes",
        (r,n)->new Examen(r.getString("suspect_id"),r.getInt("instant_minutes"),r.getString("lieu_id"),r.getObject("declaration_id",UUID.class)),id.toString()); }
    public void examiner(UUID id, Examen e) { jdbc.update("INSERT INTO jeu_examen(partie_id,suspect_id,instant_minutes,lieu_id,declaration_id) VALUES (?,?,?,?,?)",
        id.toString(),e.suspect(),e.instant(),e.lieu(),e.declaration()); }
    public void conseiller(UUID id, ConseilR3 conseil) {
        try {
            String contenu=json.writeValueAsString(conseil);
            int modifie=jdbc.update("UPDATE jeu_conseil SET revision=?,contenu=? WHERE partie_id=?",conseil.revision(),contenu,id.toString());
            if(modifie==0) jdbc.update("INSERT INTO jeu_conseil(partie_id,revision,contenu) VALUES (?,?,?)",id.toString(),conseil.revision(),contenu);
        } catch(com.fasterxml.jackson.core.JsonProcessingException e) { throw new IllegalStateException("Conseil non enregistrable",e); }
    }
    public Optional<ConseilR3> conseil(UUID id,String revision) {
        return jdbc.query("SELECT contenu FROM jeu_conseil WHERE partie_id=? AND revision=?",(r,n)->{
            try { return json.readValue(r.getString(1),ConseilR3.class); }
            catch(com.fasterxml.jackson.core.JsonProcessingException e) { throw new IllegalStateException("Conseil illisible",e); }
        },id.toString(),revision).stream().findFirst();
    }
}
