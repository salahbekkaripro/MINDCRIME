package fr.miage.mindcrime.application.enquetecommune;

import fr.miage.mindcrime.application.deduction.SourcePartieDeduction;
import fr.miage.mindcrime.moteur.chronologies.*;
import fr.miage.mindcrime.moteur.contraintes.*;
import fr.miage.mindcrime.moteur.deduction.*;
import fr.miage.mindcrime.moteur.generation.VerificateurUnicite;
import fr.miage.mindcrime.moteur.modele.*;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.time.*;
import java.util.*;

/** Adaptation des faits visibles aux moteurs existants ; aucune lecture des positions privées. */
public final class EvaluationsPartieLiee {
    private final AnalyseurContraintesUnaires logique = new AnalyseurContraintesUnaires(1000);
    private final VerificateurDeplacement temporel = new VerificateurDeplacement(new CalculateurTrajet());
    private final VerificateurUnicite reglesGeneration = new VerificateurUnicite();

    public List<Declaration> indices(PartieLiee p, UUID lecteur) {
        return p.indices().stream().filter(i -> i.type() == TypeIndice.PRESENCE_LIEU
                || i.type() == TypeIndice.ALIBI_CONFIRME || i.type() == TypeIndice.ABSENCE_LIEU)
                .map(i -> new Declaration(p.reference("indice", i.id()), p.uuid(), lecteur,
                        p.reference("suspect", i.suspectId()), p.reference("lieu", i.lieuId()),
                        p.instant(PartieLiee.minutes(i.creneau().ordre())),
                        i.type() == TypeIndice.ABSENCE_LIEU ? NatureDeclaration.ABSENCE : NatureDeclaration.PRESENCE))
                .toList();
    }
    public boolean coherent(PartieLiee p, UUID lecteur, List<Declaration> base, String suspect, int minute, String lieu) {
        var ensemble = new ArrayList<>(base);
        ensemble.add(candidat(p, lecteur, suspect, minute, lieu));
        return analyser(p, ensemble).conflits().isEmpty();
    }
    private Declaration candidat(PartieLiee p, UUID lecteur, String suspect, int minute, String lieu) {
        return new Declaration(p.reference("hypothese", suspect), p.uuid(), lecteur,
                p.reference("suspect", suspect), p.reference("lieu", lieu), p.instant(minute), NatureDeclaration.PRESENCE);
    }
    private ResultatAnalyse analyser(PartieLiee p, List<Declaration> declarations) {
        return logique.analyser(new InstantaneDeclarations(p.uuid(), "CONTEXTE-VISIBLE", "CONTEXTE-VISIBLE", declarations, List.of()));
    }
    public SourcePartieDeduction.Contexte contexte(PartieLiee p, UUID lecteur,
            InstantaneDeclarations temoignages, ReseauLieux reseau) {
        var base = new ArrayList<>(indices(p, lecteur)); base.addAll(temoignages.declarations());
        var references = new LinkedHashMap<UUID, String>();
        p.indices().forEach(i -> references.put(p.reference("indice", i.id()), i.id()));
        temoignages.declarations().forEach(d -> references.put(d.id(), d.id().toString()));
        var visibles = new LinkedHashSet<>(references.values()); visibles.add("CRIME");
        String empreinte = empreinte(p, temoignages);
        long revision = ByteBuffer.wrap(HexFormat.of().parseHex(empreinte)).getLong() & ((1L << 52) - 1);
        var requete = new RequeteDeduction(p.id(), revision,
                List.of(new VariableHypothese("suspect", p.suspects().stream().map(Suspect::id).toList())),
                "suspect", visibles, 1000);
        boolean incoherent = !analyser(p, base).conflits().isEmpty();

        EvaluateurHypothese evaluationLogique = (h, r) -> {
            if (incoherent) return Evaluation.indeterminee(RaisonIncertitude.DECLARATIONS_CONTRADICTOIRES);
            var suspect = h.valeur("suspect");
            if (suspect.isEmpty()) return Evaluation.indeterminee();
            for (Indice indice : p.indices()) {
                if (indice.suspectId().equals(suspect.get())
                        && reglesGeneration.elimineSuspect(indice, p.crime(), p.graphe())) {
                    return Evaluation.incompatible(new MotifElimination("INDICE_VISIBLE", List.of(indice.id()),
                            indice.description() + " Cet indice exclut la présence au lieu du crime à ce créneau."));
                }
            }
            var ensemble = new ArrayList<>(base);
            ensemble.add(candidat(p, lecteur, suspect.get(), PartieLiee.minutes(p.crime().creneau().ordre()), p.crime().lieuId()));
            var resultat = analyser(p, ensemble);
            var sources = new TreeSet<String>();
            resultat.conflits().forEach(c -> c.faits().forEach(f -> resultat.faits().get(f).sources()
                    .forEach(id -> { if (references.containsKey(id)) sources.add(references.get(id)); })));
            if (!sources.isEmpty()) return Evaluation.incompatible(new MotifElimination("CONTRAINTE_D2", List.copyOf(sources),
                    "Cette présence au lieu du crime contredit les faits visibles retenus."));
            return Evaluation.compatible();
        };
        EvaluateurHypothese evaluationTemps = (h, r) -> {
            if (incoherent) return Evaluation.indeterminee(RaisonIncertitude.DECLARATIONS_CONTRADICTOIRES);
            var suspect = h.valeur("suspect");
            if (suspect.isEmpty()) return Evaluation.indeterminee();
            int crime = PartieLiee.minutes(p.crime().creneau().ordre());
            boolean inconnu = false;
            for (Declaration d : base) {
                if (!d.suspectConcerneId().equals(p.reference("suspect", suspect.get())) || d.nature() != NatureDeclaration.PRESENCE) continue;
                var heure = d.instant().atOffset(ZoneOffset.UTC);
                if (!heure.toLocalDate().toString().equals(p.jour())) { inconnu = true; continue; }
                var heureCrime = LocalTime.ofSecondOfDay(crime * 60L);
                var heureFait = heure.toLocalTime();
                var deplacement = heureFait.compareTo(heureCrime) <= 0
                        ? new DeplacementDeclare(p.lieu(d.lieuId()), heureFait, p.crime().lieuId(), heureCrime)
                        : new DeplacementDeclare(p.crime().lieuId(), heureCrime, p.lieu(d.lieuId()), heureFait);
                var verdict = temporel.verifier(reseau, deplacement);
                if (verdict.statut() == StatutDeplacement.INCOMPATIBLE) {
                    return Evaluation.incompatible(new MotifElimination("TRAJET_D3", List.of(references.get(d.id()), "CRIME"), verdict.motif()));
                }
                inconnu |= verdict.statut() == StatutDeplacement.NON_VERIFIABLE;
            }
            return inconnu ? Evaluation.indeterminee(RaisonIncertitude.HORAIRE_INCONNU) : Evaluation.compatible();
        };
        return new SourcePartieDeduction.Contexte(requete, "LECTEUR:" + lecteur + ":CONTENU:" + empreinte,
                Optional.of(evaluationLogique), Optional.of(evaluationTemps));
    }
    private String empreinte(PartieLiee p, InstantaneDeclarations t) {
        var contenu = new ArrayList<String>();
        contenu.add(p.id() + "/" + p.enqueteId() + "/" + p.jour() + "/" + p.crime());
        p.indices().forEach(i -> contenu.add("INDICE/" + i));
        t.declarations().forEach(d -> contenu.add("DECLARATION/" + d));
        p.graphe().forEach((a, voisins) -> voisins.forEach(b -> contenu.add("LIEN/" + a + "/" + b + "/60")));
        Collections.sort(contenu);
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(String.join("\n", contenu).getBytes(StandardCharsets.UTF_8))); }
        catch (NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
    }
}
