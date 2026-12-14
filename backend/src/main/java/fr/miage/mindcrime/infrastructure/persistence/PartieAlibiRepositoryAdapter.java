package fr.miage.mindcrime.infrastructure.persistence;

import fr.miage.mindcrime.application.interrogatoire.PartieAlibi;
import fr.miage.mindcrime.application.interrogatoire.StatutAlibi;
import fr.miage.mindcrime.application.port.PartieAlibiRepositoryPort;
import fr.miage.mindcrime.moteur.interrogatoire.Fait;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/** D4-B : parties Alibi en JDBC (une ligne par partie, une ligne par réponse). */
@Repository
public class PartieAlibiRepositoryAdapter implements PartieAlibiRepositoryPort {

    private final JdbcTemplate jdbc;

    public PartieAlibiRepositoryAdapter(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    @Transactional
    public PartieAlibi enregistrer(PartieAlibi partie) {
        int modifiees = jdbc.update("""
                UPDATE alibi_partie SET questions_restantes=?, question_courante=?, probabilite_demasquer=?,
                       statut=?, verdict=? WHERE id=?
                """, partie.questionsRestantes(), partie.questionCourante(), partie.probabiliteDemasquer(),
                partie.statut().name(), partie.verdict(), partie.id());
        if (modifiees == 0) {
            jdbc.update("""
                    INSERT INTO alibi_partie(id,suspect_id,questions_restantes,question_courante,
                                             probabilite_demasquer,statut,verdict) VALUES (?,?,?,?,?,?,?)
                    """, partie.id(), partie.suspectId(), partie.questionsRestantes(), partie.questionCourante(),
                    partie.probabiliteDemasquer(), partie.statut().name(), partie.verdict());
        }
        jdbc.update("DELETE FROM alibi_reponse WHERE partie_id=?", partie.id());
        for (int ordre = 0; ordre < partie.reponses().size(); ordre++) {
            Fait reponse = partie.reponses().get(ordre);
            jdbc.update("INSERT INTO alibi_reponse(partie_id,ordre,instant_minutes,lieu) VALUES (?,?,?,?)",
                    partie.id(), ordre, reponse.instant(), reponse.lieu());
        }
        return partie;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PartieAlibi> trouver(String id) {
        List<Fait> reponses = jdbc.query(
                "SELECT lieu, instant_minutes FROM alibi_reponse WHERE partie_id=? ORDER BY ordre",
                (rs, n) -> new Fait(rs.getString("lieu"), rs.getInt("instant_minutes")), id);
        return jdbc.query("SELECT * FROM alibi_partie WHERE id=?", (rs, n) -> {
            int courante = rs.getInt("question_courante");
            Integer questionCourante = rs.wasNull() ? null : courante;
            return new PartieAlibi(rs.getString("id"), rs.getString("suspect_id"), reponses,
                    rs.getInt("questions_restantes"), questionCourante, rs.getDouble("probabilite_demasquer"),
                    StatutAlibi.valueOf(rs.getString("statut")), rs.getString("verdict"));
        }, id).stream().findFirst();
    }
}
