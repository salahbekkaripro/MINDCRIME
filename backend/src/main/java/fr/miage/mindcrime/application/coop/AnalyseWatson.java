package fr.miage.mindcrime.application.coop;

import fr.miage.mindcrime.moteur.contraintes.AnalyseurContraintesUnaires;
import fr.miage.mindcrime.moteur.contraintes.CleFait;
import fr.miage.mindcrime.moteur.contraintes.CleVariable;
import fr.miage.mindcrime.moteur.contraintes.Conflit;
import fr.miage.mindcrime.moteur.contraintes.Declaration;
import fr.miage.mindcrime.moteur.contraintes.InstantaneDeclarations;
import fr.miage.mindcrime.moteur.contraintes.NatureDeclaration;
import fr.miage.mindcrime.moteur.contraintes.ResultatAnalyse;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * Module Watson : les témoignages révélés sont convertis en déclarations D2 et analysés par
 * {@link AnalyseurContraintesUnaires}, utilisé tel quel. La règle d'élimination est propre à F3 :
 * un suspect est écarté si un témoignage <b>non contredit</b> le place ailleurs que sur la scène du crime,
 * ou absent de la scène, à l'heure exacte du crime. Un témoignage contredit n'écarte personne.
 */
public class AnalyseWatson {

    /** Jour conventionnel de l'affaire, pour transformer les heures en instants D2. */
    private static final LocalDate JOUR = LocalDate.of(2026, 12, 12);

    private final AnalyseurContraintesUnaires analyseur;

    public AnalyseWatson(AnalyseurContraintesUnaires analyseur) {
        this.analyseur = analyseur;
    }

    public List<ConclusionSuspect> analyser(AffaireCooperative affaire, int chapitre) {
        UUID partie = uuid("affaire", affaire.id());
        List<AffaireCooperative.TemoignageCoop> visibles = affaire.temoignages().stream()
                .filter(t -> t.chapitre() <= chapitre).toList();
        List<Declaration> declarations = visibles.stream().map(t -> new Declaration(
                uuid("temoignage", t.id()), partie, uuid("temoin", t.temoin()), uuid("suspect", t.suspect()),
                uuid("lieu", t.lieuId()), instant(t.heure()), t.nature())).toList();
        ResultatAnalyse resultat = analyseur.analyser(
                new InstantaneDeclarations(partie, "chapitre-" + chapitre, "WATSON", declarations, List.of()));

        Set<CleVariable> contredites = new HashSet<>();
        for (Conflit conflit : resultat.conflits()) {
            conflit.faits().forEach(f -> contredites.add(f.variable()));
        }
        Instant crime = instant(affaire.scene().heure());
        UUID lieuCrime = uuid("lieu", affaire.scene().lieuId());

        return affaire.suspects().stream().map(s -> {
            UUID suspect = uuid("suspect", s.code());
            CleVariable variable = new CleVariable(partie, suspect, crime);
            if (contredites.contains(variable)) {
                return new ConclusionSuspect(s.code(), s.nom(), false, "TEMOIGNAGES_CONTRADICTOIRES",
                        "Les temoignages sur ce suspect a " + affaire.scene().heure() + " se contredisent.");
            }
            Optional<CleFait> disculpant = resultat.faits().keySet().stream()
                    .filter(f -> f.variable().equals(variable))
                    .filter(f -> f.nature() == NatureDeclaration.PRESENCE ? !f.lieuId().equals(lieuCrime)
                            : f.lieuId().equals(lieuCrime))
                    .findFirst();
            if (disculpant.isPresent()) {
                AffaireCooperative.TemoignageCoop t = visibles.stream()
                        .filter(x -> x.suspect().equals(s.code()) && x.heure().equals(affaire.scene().heure()))
                        .findFirst().orElseThrow();
                return new ConclusionSuspect(s.code(), s.nom(), true, "ECARTE_PAR_TEMOIGNAGE",
                        t.temoin() + " le place " + (t.nature() == NatureDeclaration.PRESENCE ? "a " + t.lieuId()
                                : "hors de " + t.lieuId()) + " a " + t.heure() + ", sans contradiction.");
            }
            return new ConclusionSuspect(s.code(), s.nom(), false, "NON_ECARTE",
                    "Aucun temoignage non contredit ne l'eloigne de la scene du crime.");
        }).toList();
    }

    private static Instant instant(LocalTime heure) {
        return heure.atDate(JOUR).toInstant(ZoneOffset.UTC);
    }

    private static UUID uuid(String type, String code) {
        return UUID.nameUUIDFromBytes((type + ":" + code).getBytes(StandardCharsets.UTF_8));
    }
}
