package fr.miage.mindcrime.infrastructure.persistence.chronologies;

import fr.miage.mindcrime.application.chronologies.AccusationEnregistree;
import fr.miage.mindcrime.application.chronologies.EmploiDuTempsVerifie;
import fr.miage.mindcrime.application.port.chronologies.AffaireChronometreePort;
import fr.miage.mindcrime.application.port.chronologies.EmploiDuTempsPort;
import fr.miage.mindcrime.moteur.chronologies.AffaireChronometree;
import fr.miage.mindcrime.moteur.chronologies.AffaireChronometree.SuspectEmploiDuTemps;
import fr.miage.mindcrime.moteur.chronologies.EmploiDuTemps;
import fr.miage.mindcrime.moteur.chronologies.EtapeEmploiDuTemps;
import fr.miage.mindcrime.moteur.chronologies.StatutDeplacement;
import fr.miage.mindcrime.moteur.chronologies.Trajet;
import fr.miage.mindcrime.moteur.chronologies.VerificationEmploiDuTemps;
import fr.miage.mindcrime.moteur.chronologies.VerificationEtape;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Adaptateur JDBC des ports D3-B. Les requêtes sont explicites car une vérification se lit et s'écrit
 * avec ses étapes ; la table commune {@code partie} sert uniquement à contrôler l'existence d'une partie.
 */
@Repository
public class EmploisDuTempsJdbc implements EmploiDuTempsPort, AffaireChronometreePort {

    private static final String SEPARATEUR = ",";

    private final JdbcTemplate jdbc;

    public EmploisDuTempsJdbc(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public boolean partieExiste(String partieId) {
        Integer n = jdbc.queryForObject("SELECT COUNT(*) FROM partie WHERE id = ?", Integer.class, partieId);
        return n != null && n > 0;
    }

    // ------------------------------------------------------------------ vérifications

    @Override
    @Transactional
    public EmploiDuTempsVerifie enregistrer(String partieId, String reseauId, String suspect,
                                            VerificationEmploiDuTemps resultat) {
        LocalDateTime maintenant = LocalDateTime.now();
        GeneratedKeyHolder cle = new GeneratedKeyHolder();
        jdbc.update(connexion -> {
            PreparedStatement ps = connexion.prepareStatement("""
                    INSERT INTO verification_emploi_du_temps
                      (partie_id, reseau_id, suspect, statut, etape_decisive, etapes_non_evaluees, motif, cree_le)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?)""", new String[]{"id"});
            ps.setString(1, partieId);
            ps.setString(2, reseauId);
            ps.setString(3, suspect);
            ps.setString(4, resultat.statut().name());
            setEntier(ps, 5, resultat.etapeDecisive());
            ps.setInt(6, resultat.etapesNonEvaluees());
            ps.setString(7, resultat.motif());
            ps.setTimestamp(8, Timestamp.valueOf(maintenant));
            return ps;
        }, cle);
        long id = cle.getKey().longValue();

        for (VerificationEtape e : resultat.etapes()) {
            Trajet t = e.trajetConnu();
            jdbc.update("""
                            INSERT INTO verification_emploi_etape
                              (verification_id, ordre, lieu_code, arrivee_au_plus_tot, arrivee_au_plus_tard,
                               duree_sur_place, statut, trajet_connu, duree_trajet_connu,
                               arrivee_prouvee_minutes, arrivee_minimale_minutes, attente_minutes, motif)
                            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)""",
                    id, e.ordre(), e.etape().lieuId(), Time.valueOf(e.etape().arriveeAuPlusTot()),
                    Time.valueOf(e.etape().arriveeAuPlusTard()), e.etape().dureeSurPlaceMinutes(), e.statut().name(),
                    t == null ? null : String.join(SEPARATEUR, t.etapes()), t == null ? null : t.dureeMinutes(),
                    e.arriveeProuveeMinutes(), e.arriveeMinimaleMinutes(), e.attenteMinutes(), e.motif());
        }
        return new EmploiDuTempsVerifie(id, partieId, reseauId, suspect, resultat, maintenant);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmploiDuTempsVerifie> listerParPartie(String partieId) {
        record Entete(long id, String reseauId, String suspect, StatutDeplacement statut, Integer decisive,
                      int nonEvaluees, String motif, LocalDateTime creeLe) {
        }
        List<Entete> entetes = jdbc.query("""
                        SELECT id, reseau_id, suspect, statut, etape_decisive, etapes_non_evaluees, motif, cree_le
                        FROM verification_emploi_du_temps WHERE partie_id = ? ORDER BY id""",
                (rs, i) -> new Entete(rs.getLong("id"), rs.getString("reseau_id"), rs.getString("suspect"),
                        StatutDeplacement.valueOf(rs.getString("statut")), entier(rs, "etape_decisive"),
                        rs.getInt("etapes_non_evaluees"), rs.getString("motif"),
                        rs.getTimestamp("cree_le").toLocalDateTime()),
                partieId);
        List<EmploiDuTempsVerifie> resultat = new ArrayList<>();
        for (Entete e : entetes) {
            List<VerificationEtape> etapes = jdbc.query("""
                            SELECT * FROM verification_emploi_etape WHERE verification_id = ? ORDER BY ordre""",
                    (rs, i) -> new VerificationEtape(
                            rs.getInt("ordre"),
                            new EtapeEmploiDuTemps(rs.getString("lieu_code"),
                                    rs.getTime("arrivee_au_plus_tot").toLocalTime(),
                                    rs.getTime("arrivee_au_plus_tard").toLocalTime(), rs.getInt("duree_sur_place")),
                            StatutDeplacement.valueOf(rs.getString("statut")),
                            trajet(rs),
                            entier(rs, "arrivee_prouvee_minutes"),
                            entier(rs, "arrivee_minimale_minutes"),
                            entier(rs, "attente_minutes"),
                            rs.getString("motif")),
                    e.id());
            resultat.add(new EmploiDuTempsVerifie(e.id(), partieId, e.reseauId(), e.suspect(),
                    new VerificationEmploiDuTemps(e.statut(), etapes, e.decisive(), e.nonEvaluees(), e.motif()),
                    e.creeLe()));
        }
        return resultat;
    }

    // ------------------------------------------------------------------ affaires

    @Override
    @Transactional(readOnly = true)
    public Optional<AffaireChronometree> trouver(String affaireId) {
        List<String[]> entetes = jdbc.query(
                "SELECT nom, description, reseau_id FROM affaire_chronometree WHERE id = ?",
                (rs, i) -> new String[]{rs.getString("nom"), rs.getString("description"), rs.getString("reseau_id")},
                affaireId);
        if (entetes.isEmpty()) {
            return Optional.empty();
        }
        Map<String, String> noms = new LinkedHashMap<>();
        jdbc.query("SELECT suspect_code, nom FROM affaire_suspect WHERE affaire_id = ? ORDER BY suspect_code",
                (ResultSet rs) -> {
                    noms.put(rs.getString("suspect_code"), rs.getString("nom"));
                }, affaireId);
        Map<String, List<EtapeEmploiDuTemps>> etapes = new LinkedHashMap<>();
        noms.keySet().forEach(code -> etapes.put(code, new ArrayList<>()));
        jdbc.query("""
                        SELECT suspect_code, lieu_code, arrivee_au_plus_tot, arrivee_au_plus_tard, duree_sur_place
                        FROM affaire_etape WHERE affaire_id = ? ORDER BY suspect_code, ordre""",
                (ResultSet rs) -> {
                    etapes.get(rs.getString("suspect_code")).add(new EtapeEmploiDuTemps(rs.getString("lieu_code"),
                            rs.getTime("arrivee_au_plus_tot").toLocalTime(),
                            rs.getTime("arrivee_au_plus_tard").toLocalTime(), rs.getInt("duree_sur_place")));
                }, affaireId);
        List<SuspectEmploiDuTemps> suspects = noms.entrySet().stream()
                .map(n -> new SuspectEmploiDuTemps(n.getKey(), n.getValue(), new EmploiDuTemps(etapes.get(n.getKey()))))
                .toList();
        String[] e = entetes.getFirst();
        return Optional.of(new AffaireChronometree(affaireId, e[0], e[1], e[2], suspects));
    }

    @Override
    public Optional<String> menteur(String affaireId) {
        return jdbc.query("SELECT menteur_code FROM affaire_chronometree WHERE id = ?",
                (rs, i) -> rs.getString(1), affaireId).stream().findFirst();
    }

    @Override
    @Transactional
    public AccusationEnregistree enregistrerAccusation(String partieId, String affaireId, String suspectCode,
                                                      boolean correct) {
        LocalDateTime maintenant = LocalDateTime.now();
        GeneratedKeyHolder cle = new GeneratedKeyHolder();
        jdbc.update(connexion -> {
            PreparedStatement ps = connexion.prepareStatement("""
                    INSERT INTO accusation_chronometree (partie_id, affaire_id, suspect_code, correct, cree_le)
                    VALUES (?, ?, ?, ?, ?)""", new String[]{"id"});
            ps.setString(1, partieId);
            ps.setString(2, affaireId);
            ps.setString(3, suspectCode);
            ps.setBoolean(4, correct);
            ps.setTimestamp(5, Timestamp.valueOf(maintenant));
            return ps;
        }, cle);
        return new AccusationEnregistree(cle.getKey().longValue(), partieId, affaireId, suspectCode, correct, maintenant);
    }

    // ------------------------------------------------------------------ utilitaires

    private static Trajet trajet(ResultSet rs) throws SQLException {
        String etapes = rs.getString("trajet_connu");
        return etapes == null ? null
                : new Trajet(Arrays.asList(etapes.split(SEPARATEUR)), rs.getInt("duree_trajet_connu"), false);
    }

    private static Integer entier(ResultSet rs, String colonne) throws SQLException {
        int valeur = rs.getInt(colonne);
        return rs.wasNull() ? null : valeur;
    }

    private static void setEntier(PreparedStatement ps, int index, Integer valeur) throws SQLException {
        if (valeur == null) {
            ps.setNull(index, Types.INTEGER);
        } else {
            ps.setInt(index, valeur);
        }
    }
}
