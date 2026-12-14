package fr.miage.mindcrime.infrastructure.persistence.coop;

import fr.miage.mindcrime.application.coop.AffaireCooperative;
import fr.miage.mindcrime.application.coop.PartieCoop;
import fr.miage.mindcrime.application.coop.PartieCoopPort;
import fr.miage.mindcrime.application.coop.RoleCoop;
import fr.miage.mindcrime.moteur.chronologies.EtapeEmploiDuTemps;
import fr.miage.mindcrime.moteur.chronologies.SceneDeCrime;
import fr.miage.mindcrime.moteur.contraintes.NatureDeclaration;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Adaptateur JDBC de F3. La table commune {@code partie} reçoit une ligne par partie coopérative. */
@Repository
public class PartiesCoopJdbc implements PartieCoopPort {

    private final JdbcTemplate jdbc;

    public PartiesCoopJdbc(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<AffaireCooperative> affaire(String affaireId) {
        List<AffaireCooperative> entetes = jdbc.query("""
                        SELECT id, nom, description, reseau_id, scene_lieu, scene_heure, chapitres
                        FROM coop_affaire WHERE id = ?""",
                (rs, i) -> new AffaireCooperative(rs.getString("id"), rs.getString("nom"), rs.getString("description"),
                        rs.getString("reseau_id"),
                        new SceneDeCrime(rs.getString("scene_lieu"), rs.getTime("scene_heure").toLocalTime()),
                        rs.getInt("chapitres"), List.of(), List.of(), List.of()),
                affaireId);
        if (entetes.isEmpty()) {
            return Optional.empty();
        }
        AffaireCooperative a = entetes.getFirst();
        List<AffaireCooperative.SuspectCoop> suspects = jdbc.query(
                "SELECT code, nom FROM coop_suspect WHERE affaire_id = ? ORDER BY code",
                (rs, i) -> new AffaireCooperative.SuspectCoop(rs.getString("code"), rs.getString("nom")), affaireId);
        List<AffaireCooperative.EtapeCoop> etapes = jdbc.query("""
                        SELECT suspect_code, ordre, chapitre, lieu_code, arrivee_au_plus_tot, arrivee_au_plus_tard,
                               duree_sur_place
                        FROM coop_etape WHERE affaire_id = ? ORDER BY suspect_code, ordre""",
                (rs, i) -> new AffaireCooperative.EtapeCoop(rs.getString("suspect_code"), rs.getInt("ordre"),
                        rs.getInt("chapitre"), new EtapeEmploiDuTemps(rs.getString("lieu_code"),
                        rs.getTime("arrivee_au_plus_tot").toLocalTime(), rs.getTime("arrivee_au_plus_tard").toLocalTime(),
                        rs.getInt("duree_sur_place"))),
                affaireId);
        List<AffaireCooperative.TemoignageCoop> temoignages = jdbc.query("""
                        SELECT id, temoin, suspect_code, lieu_code, heure, nature, chapitre
                        FROM coop_temoignage WHERE affaire_id = ? ORDER BY chapitre, id""",
                (rs, i) -> new AffaireCooperative.TemoignageCoop(rs.getString("id"), rs.getString("temoin"),
                        rs.getString("suspect_code"), rs.getString("lieu_code"), rs.getTime("heure").toLocalTime(),
                        NatureDeclaration.valueOf(rs.getString("nature")), rs.getInt("chapitre")),
                affaireId);
        return Optional.of(new AffaireCooperative(a.id(), a.nom(), a.description(), a.reseauId(), a.scene(),
                a.chapitres(), suspects, etapes, temoignages));
    }

    @Override
    public Optional<String> coupable(String affaireId) {
        return jdbc.query("SELECT coupable_code FROM coop_affaire WHERE id = ?", (rs, i) -> rs.getString(1), affaireId)
                .stream().findFirst();
    }

    @Override
    @Transactional
    public void creer(String code, String affaireId, String partieId, PartieCoop.Joueur holmes) {
        Timestamp maintenant = Timestamp.valueOf(LocalDateTime.now());
        jdbc.update("INSERT INTO partie (id, cree_le) VALUES (?, ?)", partieId, maintenant);
        jdbc.update("""
                        INSERT INTO coop_partie (code, affaire_id, partie_id, chapitre, appels_restants, statut, cree_le)
                        VALUES (?, ?, ?, 1, ?, 'EN_ATTENTE', ?)""",
                code, affaireId, partieId, PartieCoop.APPELS_PAR_PARTIE, maintenant);
        jdbc.update("INSERT INTO coop_joueur (jeton, code, role, nom) VALUES (?, ?, ?, ?)",
                holmes.jeton(), code, holmes.role().name(), holmes.nom());
    }

    @Override
    @Transactional
    public boolean rejoindre(PartieCoop.Joueur watson) {
        try {
            jdbc.update("INSERT INTO coop_joueur (jeton, code, role, nom) VALUES (?, ?, ?, ?)",
                    watson.jeton(), watson.code(), watson.role().name(), watson.nom());
        } catch (DuplicateKeyException deja) {
            return false;
        }
        jdbc.update("UPDATE coop_partie SET statut = 'EN_COURS' WHERE code = ? AND statut = 'EN_ATTENTE'", watson.code());
        return true;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PartieCoop> charger(String code) {
        record Ligne(String affaireId, String partieId, int chapitre, int appels, String statut, String accuse) {
        }
        List<Ligne> lignes = jdbc.query("""
                        SELECT affaire_id, partie_id, chapitre, appels_restants, statut, suspect_accuse
                        FROM coop_partie WHERE code = ?""",
                (rs, i) -> new Ligne(rs.getString(1), rs.getString(2), rs.getInt(3), rs.getInt(4), rs.getString(5),
                        rs.getString(6)),
                code);
        if (lignes.isEmpty()) {
            return Optional.empty();
        }
        Ligne l = lignes.getFirst();
        Map<RoleCoop, PartieCoop.Joueur> joueurs = new EnumMap<>(RoleCoop.class);
        jdbc.query("SELECT jeton, role, nom FROM coop_joueur WHERE code = ?", rs -> {
            RoleCoop role = RoleCoop.valueOf(rs.getString("role"));
            joueurs.put(role, new PartieCoop.Joueur(rs.getString("jeton"), code, role, rs.getString("nom")));
        }, code);
        List<PartieCoop.Appel> appels = jdbc.query("""
                        SELECT id, role, suspect_code, verdict, motif, chapitre, cree_le
                        FROM coop_appel WHERE code = ? ORDER BY id""",
                (rs, i) -> new PartieCoop.Appel(rs.getLong("id"), RoleCoop.valueOf(rs.getString("role")),
                        rs.getString("suspect_code"), rs.getString("verdict"), rs.getString("motif"),
                        rs.getInt("chapitre"), rs.getTimestamp("cree_le").toLocalDateTime()),
                code);
        Map<RoleCoop, String> propositions = new EnumMap<>(RoleCoop.class);
        jdbc.query("SELECT role, suspect_code FROM coop_proposition WHERE code = ?",
                rs -> {
                    propositions.put(RoleCoop.valueOf(rs.getString(1)), rs.getString(2));
                }, code);
        return Optional.of(new PartieCoop(code, l.affaireId(), l.partieId(), l.chapitre(), l.appels(),
                PartieCoop.Statut.valueOf(l.statut()), l.accuse(), joueurs, appels, propositions));
    }

    @Override
    public Optional<PartieCoop.Joueur> joueur(String jeton) {
        return jdbc.query("SELECT jeton, code, role, nom FROM coop_joueur WHERE jeton = ?",
                (rs, i) -> new PartieCoop.Joueur(rs.getString(1), rs.getString(2), RoleCoop.valueOf(rs.getString(3)),
                        rs.getString(4)),
                jeton).stream().findFirst();
    }

    @Override
    public void verrouiller(String code) {
        jdbc.queryForObject("SELECT code FROM coop_partie WHERE code = ? FOR UPDATE", String.class, code);
    }

    @Override
    public boolean codeExiste(String code) {
        Integer n = jdbc.queryForObject("SELECT COUNT(*) FROM coop_partie WHERE code = ?", Integer.class, code);
        return n != null && n > 0;
    }

    @Override
    public void changerChapitre(String code, int chapitre) {
        jdbc.update("UPDATE coop_partie SET chapitre = ? WHERE code = ?", chapitre, code);
    }

    @Override
    public boolean consommerAppel(String code) {
        return jdbc.update("UPDATE coop_partie SET appels_restants = appels_restants - 1 "
                + "WHERE code = ? AND appels_restants > 0", code) == 1;
    }

    @Override
    public void ajouterAppel(String code, RoleCoop role, String suspect, String verdict, String motif, int chapitre) {
        jdbc.update("""
                        INSERT INTO coop_appel (code, role, suspect_code, verdict, motif, chapitre, cree_le)
                        VALUES (?, ?, ?, ?, ?, ?, ?)""",
                code, role.name(), suspect, verdict, motif, chapitre, Timestamp.valueOf(LocalDateTime.now()));
    }

    @Override
    @Transactional
    public void proposer(String code, RoleCoop role, String suspect) {
        if (jdbc.update("UPDATE coop_proposition SET suspect_code = ? WHERE code = ? AND role = ?",
                suspect, code, role.name()) == 0) {
            jdbc.update("INSERT INTO coop_proposition (code, role, suspect_code) VALUES (?, ?, ?)",
                    code, role.name(), suspect);
        }
    }

    @Override
    public void terminer(String code, PartieCoop.Statut statut, String suspectAccuse) {
        jdbc.update("UPDATE coop_partie SET statut = ?, suspect_accuse = ? WHERE code = ?",
                statut.name(), suspectAccuse, code);
    }
}
