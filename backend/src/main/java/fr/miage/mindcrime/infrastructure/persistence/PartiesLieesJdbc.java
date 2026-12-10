package fr.miage.mindcrime.infrastructure.persistence;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import fr.miage.mindcrime.application.enquetecommune.*;
import jakarta.persistence.EntityManager;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.util.function.Supplier;

@Component
public class PartiesLieesJdbc implements PortPartiesLiees {
    private final JdbcTemplate jdbc;
    private final ObjectMapper json;
    private final EntityManager entites;
    public PartiesLieesJdbc(JdbcTemplate jdbc, ObjectMapper json, EntityManager entites) {
        this.jdbc = jdbc; this.json = json; this.entites = entites;
    }
    @Override @Transactional public <T> T creation(Supplier<T> operation) { return operation.get(); }
    @Override @Transactional public <T> T transaction(UUID partie, Supplier<T> operation) {
        jdbc.queryForList("SELECT partie_id FROM jeu_partie WHERE partie_id=? FOR UPDATE", partie.toString());
        return operation.get();
    }
    @Override public void initialiser(PartieLiee p, UUID lecteur, String nomLecteur) {
        // Les écritures JPA D1 doivent exister avant les clés étrangères JDBC.
        entites.flush();
        jdbc.update("INSERT INTO d2_dossier(id,titre,fuseau) VALUES (?,?,'UTC')", p.uuid(), "Enquête " + p.id());
        jdbc.update("INSERT INTO d2_acteur(partie_id,id,nom) VALUES (?,?,?)", p.uuid(), lecteur, nomLecteur);
        p.suspects().forEach(s -> jdbc.update("INSERT INTO d2_acteur(partie_id,id,nom) VALUES (?,?,?)",
                p.uuid(), p.reference("suspect", s.id()), s.nom()));
        p.lieux().forEach(l -> jdbc.update("INSERT INTO d2_lieu(partie_id,id,nom) VALUES (?,?,?)",
                p.uuid(), p.reference("lieu", l.id()), l.nom()));
        jdbc.update("INSERT INTO d2_acces(partie_id,lecteur_id) VALUES (?,?)", p.uuid(), lecteur);
        jdbc.update("INSERT INTO reseau_lieux(id,nom,complet) VALUES (?,?,TRUE)", p.reseauId(), "Plan de l'enquête");
        p.lieux().forEach(l -> jdbc.update("INSERT INTO reseau_lieu(reseau_id,lieu_code,nom) VALUES (?,?,?)",
                p.reseauId(), l.id(), l.nom()));
        p.graphe().forEach((a, voisins) -> voisins.stream().filter(b -> a.compareTo(b) < 0)
                .forEach(b -> jdbc.update("INSERT INTO reseau_liaison(reseau_id,lieu_a,lieu_b,duree_minutes) VALUES (?,?,?,60)",
                        p.reseauId(), a, b)));
        try {
            jdbc.update("INSERT INTO jeu_partie(partie_id,enquete_id,dossier_id,lecteur_id,instantane_prive) VALUES (?,?,?,?,?)",
                    p.id(), p.enqueteId(), p.uuid(), lecteur, json.writeValueAsString(p));
        } catch (JsonProcessingException e) { throw new IllegalStateException("Instantané non enregistrable", e); }
    }
    @Override @Transactional(readOnly = true) public Optional<PartieLiee> charger(UUID partie, UUID lecteur) {
        var modes = jdbc.queryForList("SELECT mode_jeu FROM jeu_r3 WHERE partie_id=?",String.class,partie.toString());
        if (modes.contains("ALIBI")) return Optional.empty();
        var original = chargerPrive(partie,lecteur);
        if (modes.isEmpty()) return original;
        var reveles = jdbc.queryForList("SELECT indice_id FROM jeu_indice_revele WHERE partie_id=?",String.class,partie.toString());
        return original.map(p -> p.avecIndices(p.indices().stream().filter(i -> reveles.contains(i.id())).toList()));
    }
    @Override @Transactional(readOnly = true) public Optional<PartieLiee> chargerPrive(UUID partie, UUID lecteur) {
        return jdbc.query("SELECT instantane_prive FROM jeu_partie WHERE partie_id=? AND lecteur_id=?",
                (ligne, n) -> decoder(ligne.getString(1)), partie.toString(), lecteur).stream().findFirst();
    }
    private PartieLiee decoder(String texte) {
        try { return json.readValue(texte, PartieLiee.class); }
        catch (JsonProcessingException e) { throw new IllegalStateException("Instantané illisible", e); }
    }
    @Override public List<Memoire> reponses(UUID partie) {
        return jdbc.query("SELECT suspect_id,instant_minutes,lieu_id,mensonge,declaration_id FROM jeu_reponse WHERE partie_id=? ORDER BY id",
                (r, n) -> new Memoire(r.getString(1), r.getInt(2), r.getString(3), r.getBoolean(4), r.getObject(5, UUID.class)),
                partie.toString());
    }
    @Override public void memoriser(UUID partie, Memoire r) {
        jdbc.update("INSERT INTO jeu_reponse(partie_id,suspect_id,instant_minutes,lieu_id,mensonge,declaration_id) VALUES (?,?,?,?,?,?)",
                partie.toString(), r.suspectId(), r.instant(), r.lieuId(), r.mensonge(), r.declarationId());
    }
}
