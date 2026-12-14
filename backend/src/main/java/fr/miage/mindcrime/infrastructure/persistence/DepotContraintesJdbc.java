package fr.miage.mindcrime.infrastructure.persistence;

import fr.miage.mindcrime.application.port.PortDeclarations;
import fr.miage.mindcrime.application.port.PortDossierTemoignages;
import fr.miage.mindcrime.application.port.PortExplicationsContraintes;
import fr.miage.mindcrime.moteur.contraintes.Declaration;
import fr.miage.mindcrime.moteur.contraintes.DeclarationContrainte;
import fr.miage.mindcrime.moteur.contraintes.DeclarationNonExploitable;
import fr.miage.mindcrime.moteur.contraintes.ErreurContratAnalyse;
import fr.miage.mindcrime.moteur.contraintes.InstantaneContraintes;
import fr.miage.mindcrime.moteur.contraintes.InstantaneDeclarations;
import fr.miage.mindcrime.moteur.contraintes.NatureContrainte;
import fr.miage.mindcrime.moteur.contraintes.NatureDeclaration;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import org.springframework.jdbc.core.JdbcTemplate;

/** Union visible des deux formats ; la transaction et le verrou sont ceux du port R2 existant. */
public final class DepotContraintesJdbc implements PortExplicationsContraintes {
    private final JdbcTemplate jdbc;
    private final PortDossierTemoignages temoignages;

    public DepotContraintesJdbc(JdbcTemplate jdbc, PortDossierTemoignages temoignages) {
        this.jdbc = Objects.requireNonNull(jdbc, "jdbc");
        this.temoignages = Objects.requireNonNull(temoignages, "temoignages");
    }

    @Override
    public InstantaneContraintes chargerAccessibles(UUID partieId, UUID lecteurId) {
        return dansTransaction(partieId, lecteurId, Ecriture::charger);
    }

    @Override
    public <T> T dansTransaction(UUID partieId, UUID lecteurId, Function<Ecriture, T> operation) {
        Objects.requireNonNull(partieId, "partieId");
        Objects.requireNonNull(lecteurId, "lecteurId");
        Objects.requireNonNull(operation, "operation");
        var retour = temoignages.dansTransaction(partieId, lecteurId, ancien -> new Valeur<>(operation.apply(new Ecriture() {
            @Override public void enregistrer(DeclarationContrainte declaration) {
                if (declaration == null || !partieId.equals(declaration.partieId())
                        || !lecteurId.equals(declaration.auteurId())) {
                    throw new ErreurContratAnalyse("Contexte d'écriture incohérent.");
                }
                for (var lieu : declaration.lieuIds()) ancien.verifierReferences(declaration.suspectConcerneId(), lieu);
                verifierIdentiteLibre(declaration.id());
                switch (declaration.nature()) {
                    case PRESENCE, ABSENCE -> ancien.enregistrer(new Declaration(declaration.id(), partieId, lecteurId,
                            declaration.suspectConcerneId(), declaration.lieuIds().iterator().next(), declaration.instant(),
                            declaration.nature() == NatureContrainte.PRESENCE ? NatureDeclaration.PRESENCE : NatureDeclaration.ABSENCE));
                    case PRESENCE_PARMI -> enregistrerParmi(declaration);
                }
            }
            @Override public InstantaneContraintes charger() {
                return lireInstantane(partieId, lecteurId, ancien.charger());
            }
        })));
        return retour.valeur();
    }

    private void verifierIdentiteLibre(UUID id) {
        var nombre = jdbc.queryForObject("""
                SELECT (SELECT COUNT(*) FROM d2_temoignage WHERE id=?)
                     + (SELECT COUNT(*) FROM d2_presence_parmi WHERE id=?)
                """, Integer.class, id, id);
        if (!Integer.valueOf(0).equals(nombre)) throw new ErreurContratAnalyse("Identifiant de déclaration déjà utilisé.");
    }

    private void enregistrerParmi(DeclarationContrainte declaration) {
        jdbc.update("""
                INSERT INTO d2_presence_parmi(id,partie_id,auteur_id,suspect_id,instant,visibilite)
                VALUES (?,?,?,?,?,'PUBLIC')
                """, declaration.id(), declaration.partieId(), declaration.auteurId(), declaration.suspectConcerneId(),
                OffsetDateTime.ofInstant(declaration.instant(), ZoneOffset.UTC));
        for (var lieu : declaration.lieuIds()) {
            jdbc.update("INSERT INTO d2_presence_parmi_lieu(declaration_id,partie_id,lieu_id) VALUES (?,?,?)",
                    declaration.id(), declaration.partieId(), lieu);
        }
    }

    private InstantaneContraintes lireInstantane(UUID partieId, UUID lecteurId, InstantaneDeclarations ancien) {
        var perimetre = PortDeclarations.perimetreLecteur(lecteurId);
        if (ancien == null || !partieId.equals(ancien.partieId()) || !perimetre.equals(ancien.perimetre())) {
            throw new ErreurContratAnalyse("Le stockage R2 retourne un contexte différent du contexte demandé.");
        }
        var declarations = new ArrayList<>(ancien.declarations().stream().map(DeclarationContrainte::depuis).toList());
        var lignes = jdbc.query("""
                SELECT p.id,p.partie_id,p.auteur_id,p.suspect_id,p.instant,l.lieu_id
                FROM d2_presence_parmi p LEFT JOIN d2_presence_parmi_lieu l
                  ON l.declaration_id=p.id AND l.partie_id=p.partie_id
                WHERE p.partie_id=? AND (p.visibilite='PUBLIC' OR p.auteur_id=?)
                ORDER BY p.id,l.lieu_id
                """, (rs, i) -> new LigneParmi(rs.getObject("id", UUID.class), rs.getObject("partie_id", UUID.class),
                rs.getObject("auteur_id", UUID.class), rs.getObject("suspect_id", UUID.class),
                rs.getObject("instant", OffsetDateTime.class).toInstant(), rs.getObject("lieu_id", UUID.class)),
                partieId, lecteurId);
        Map<UUID, ChargeParmi> groupes = new LinkedHashMap<>();
        for (var ligne : lignes) {
            var groupe = groupes.computeIfAbsent(ligne.id(), ignore -> new ChargeParmi(ligne, new HashSet<>()));
            if (ligne.lieuId() != null) groupe.lieux().add(ligne.lieuId());
        }
        for (var groupe : groupes.values()) {
            var p = groupe.entete();
            declarations.add(new DeclarationContrainte(p.id(), p.partieId(), p.auteurId(), p.suspectId(),
                    p.instant(), NatureContrainte.PRESENCE_PARMI, groupe.lieux()));
        }
        verifierIdentites(declarations, ancien.nonExploitables());
        declarations.sort(Comparator.comparing(d -> d.id().toString()));
        return new InstantaneContraintes(partieId, revisionVisible(partieId, perimetre, declarations, ancien.nonExploitables()),
                perimetre, declarations, ancien.nonExploitables());
    }

    private static void verifierIdentites(List<DeclarationContrainte> declarations,
                                          List<DeclarationNonExploitable> exclus) {
        Map<UUID, Object> identites = new HashMap<>();
        for (var d : declarations) verifierIdentite(identites, d.id(), d);
        for (var d : exclus) verifierIdentite(identites, d.id(), d);
    }

    private static void verifierIdentite(Map<UUID, Object> identites, UUID id, Object contenu) {
        var precedent = identites.putIfAbsent(id, contenu);
        if (precedent != null && !precedent.equals(contenu)) {
            throw new ErreurContratAnalyse("Un identifiant désigne plusieurs déclarations différentes.");
        }
    }

    private static String revisionVisible(UUID partieId, String perimetre, List<DeclarationContrainte> declarations,
                                           List<DeclarationNonExploitable> exclus) {
        try {
            var digest = MessageDigest.getInstance("SHA-256");
            ajouter(digest, InstantaneContraintes.PROFIL_REGLES);
            ajouter(digest, partieId.toString());
            ajouter(digest, perimetre);
            for (var declaration : declarations) {
                ajouter(digest, "declaration");
                ajouter(digest, declaration.id().toString());
                ajouter(digest, declaration.auteurId().toString());
                ajouter(digest, declaration.suspectConcerneId().toString());
                ajouter(digest, declaration.instant().toString());
                ajouter(digest, declaration.nature().name());
                ajouter(digest, Integer.toString(declaration.lieuIds().size()));
                declaration.lieuIds().stream().map(UUID::toString).sorted().forEach(lieu -> ajouter(digest, lieu));
            }
            exclus.stream().sorted(Comparator.comparing(d -> d.id().toString())).forEach(d -> {
                ajouter(digest, "non_exploitable");
                ajouter(digest, d.id().toString());
                ajouter(digest, Integer.toString(d.raisons().size()));
                d.raisons().stream().sorted().forEach(raison -> ajouter(digest, raison));
            });
            return HexFormat.of().formatHex(digest.digest());
        } catch (NoSuchAlgorithmException impossible) {
            throw new IllegalStateException("SHA-256 indisponible", impossible);
        }
    }

    /** Préfixe de longueur pour éviter les ambiguïtés de concaténation. */
    private static void ajouter(MessageDigest digest, String valeur) {
        var octets = valeur.getBytes(StandardCharsets.UTF_8);
        digest.update(ByteBuffer.allocate(Integer.BYTES).putInt(octets.length).array());
        digest.update(octets);
    }

    private record Valeur<T>(T valeur) { }
    private record LigneParmi(UUID id, UUID partieId, UUID auteurId, UUID suspectId, Instant instant, UUID lieuId) { }
    private record ChargeParmi(LigneParmi entete, Set<UUID> lieux) { }
}
