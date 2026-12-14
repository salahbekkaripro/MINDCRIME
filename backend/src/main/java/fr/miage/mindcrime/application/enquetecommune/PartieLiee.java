package fr.miage.mindcrime.application.enquetecommune;

import fr.miage.mindcrime.moteur.modele.*;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.util.*;

/** Instantané serveur privé. Ce type ne doit jamais être renvoyé directement par une API. */
public record PartieLiee(String id, String enqueteId, long seed, String jour, Crime crime,
        List<Suspect> suspects, List<Lieu> lieux, List<Creneau> creneaux, List<Indice> indices,
        String coupable, Map<String, Map<Integer, String>> positions, Map<String, Set<String>> graphe) {
    public PartieLiee {
        suspects = List.copyOf(suspects); lieux = List.copyOf(lieux);
        creneaux = List.copyOf(creneaux); indices = List.copyOf(indices);
        var copie = new LinkedHashMap<String, Map<Integer, String>>();
        positions.forEach((s, p) -> copie.put(s, Map.copyOf(p))); positions = Map.copyOf(copie);
        var liens = new LinkedHashMap<String, Set<String>>();
        graphe.forEach((l, voisins) -> liens.put(l, Set.copyOf(voisins))); graphe = Map.copyOf(liens);
    }
    public static PartieLiee depuis(Enquete e, Map<String, Set<String>> graphe) {
        var positions = new LinkedHashMap<String, Map<Integer, String>>();
        e.veriteTerrain().presences().forEach((s, p) -> {
            var horaires = new LinkedHashMap<Integer, String>();
            p.forEach((c, lieu) -> horaires.put(minutes(c.ordre()), lieu)); positions.put(s, horaires);
        });
        return new PartieLiee(e.partieId(), e.id(), e.seed(), LocalDate.now(ZoneOffset.UTC).toString(),
                e.crime(), e.suspects(), e.lieux(), e.creneaux(), e.indicesVisibles(),
                e.veriteTerrain().coupableId(), positions, graphe);
    }
    public UUID uuid() { return UUID.fromString(id); }
    public PartieLiee avecIndices(List<Indice> visibles) {
        return new PartieLiee(id,enqueteId,seed,jour,crime,suspects,lieux,creneaux,visibles,coupable,positions,graphe);
    }
    public String reseauId() { return "JEU-" + id; }
    public static int minutes(int ordre) { return 20 * 60 + ordre * 60; }
    public Instant instant(int minutes) { return LocalDate.parse(jour).atStartOfDay().plusMinutes(minutes).toInstant(ZoneOffset.UTC); }
    public UUID reference(String type, String code) {
        return UUID.nameUUIDFromBytes((id + "/" + type + "/" + code).getBytes(StandardCharsets.UTF_8));
    }
    public String suspect(UUID reference) {
        return suspects.stream().filter(s -> reference("suspect", s.id()).equals(reference))
                .map(Suspect::id).findFirst().orElseThrow(() -> new IllegalArgumentException("Suspect inconnu"));
    }
    public String lieu(UUID reference) {
        return lieux.stream().filter(l -> reference("lieu", l.id()).equals(reference))
                .map(Lieu::id).findFirst().orElseThrow(() -> new IllegalArgumentException("Lieu inconnu"));
    }
    public Enquete enquetePublique() {
        return new Enquete(enqueteId, id, seed, crime, suspects, lieux, creneaux, indices,
                new VeriteTerrain("NON_EXPOSE", Map.of()), StatutUnicite.COUPABLE_UNIQUE);
    }
}
