package fr.miage.mindcrime.application.enquetecommune;

import fr.miage.mindcrime.application.deduction.SourcePartieDeduction;
import fr.miage.mindcrime.moteur.chronologies.ReseauLieux;
import fr.miage.mindcrime.moteur.contraintes.*;
import fr.miage.mindcrime.moteur.deduction.*;
import fr.miage.mindcrime.moteur.deduction.investigation.ModeleTrajets;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.*;

/** Adapte exclusivement les faits visibles D2-B et le réseau D3 au moteur D5. */
public final class ContexteDeductionR3 {
    public record Prepare(ModeleTrajets.Resultat modele, boolean contradiction, SourcePartieDeduction.Contexte contexte) { }
    public Prepare preparer(PartieLiee visible, UUID lecteur, InstantaneContraintes faits, ReseauLieux reseau) {
        // Les parties R2 conservent leurs indices déjà visibles, même avant leur import D2.
        var sources = new LinkedHashMap<UUID,DeclarationContrainte>();
        faits.declarations().forEach(d->sources.put(d.id(),d));
        for(var i:visible.indices()) sources.putIfAbsent(visible.reference("indice",i.id()),new DeclarationContrainte(
            visible.reference("indice",i.id()),visible.uuid(),lecteur,visible.reference("suspect",i.suspectId()),
            visible.instant(PartieLiee.minutes(i.creneau().ordre())),
            i.type()==fr.miage.mindcrime.moteur.modele.TypeIndice.ABSENCE_LIEU?NatureContrainte.ABSENCE:NatureContrainte.PRESENCE,
            Set.of(visible.reference("lieu",i.lieuId()))));
        faits = new InstantaneContraintes(faits.partieId(),faits.revision(),faits.perimetre(),List.copyOf(sources.values()),faits.nonExploitables());
        var coherence = new VerificateurCoherenceDomaines().verifier(faits);
        var conditions = new ArrayList<ModeleTrajets.Condition>();
        boolean connus = faits.nonExploitables().isEmpty();
        for (var d : faits.declarations()) {
            var heure = d.instant().atOffset(java.time.ZoneOffset.UTC);
            if (!heure.toLocalDate().toString().equals(visible.jour()) || heure.getSecond()!=0) { connus=false; continue; }
            try { conditions.add(new ModeleTrajets.Condition(visible.suspect(d.suspectConcerneId()),heure.getHour()*60+heure.getMinute(),
                    d.lieuIds().stream().map(visible::lieu).collect(java.util.stream.Collectors.toSet()),d.nature()!=NatureContrainte.ABSENCE)); }
            catch(IllegalArgumentException ex) { connus=false; }
        }
        boolean contradiction = coherence.decision()==DecisionCoherence.UNSAT;
        var planPublic = new ScenarioPartieLiee().plan(visible,reseau);
        var reseauModele = new ModeleTrajets.Reseau(planPublic.lieux(),planPublic::trajet);
        var modele = !connus || contradiction ? new ModeleTrajets.Resultat(false,List.of(),List.of(),0)
                : new ModeleTrajets(100000).calculer(visible.suspects().stream().map(s->s.id()).toList(),
                    reseauModele,visible.creneaux().stream().map(c->PartieLiee.minutes(c.ordre())).toList(),
                    visible.crime().lieuId(),PartieLiee.minutes(visible.crime().creneau().ordre()),conditions);
        var references = new LinkedHashSet<String>();
        faits.declarations().forEach(d->references.add(d.id().toString())); references.add("CRIME");
        String empreinte;
        try { empreinte=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(
                ("R3-TRAJETS-V2/"+visible.id()+"/"+faits.revision()).getBytes(StandardCharsets.UTF_8))); }
        catch(NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
        long revision=Long.parseLong(empreinte.substring(0,13),16);
        var requete=new RequeteDeduction(visible.id(),revision,List.of(new VariableHypothese("suspect",
                visible.suspects().stream().map(s->s.id()).toList())),"suspect",references,1000);
        EvaluateurHypothese evaluateur=(h,r)->{
            if(contradiction) return Evaluation.indeterminee(RaisonIncertitude.DECLARATIONS_CONTRADICTOIRES);
            if(!modele.exhaustive() || h.valeur("suspect").isEmpty()) return Evaluation.indeterminee();
            return modele.candidats().contains(h.valeur("suspect").orElseThrow()) ? Evaluation.compatible()
                    : Evaluation.incompatible(new MotifElimination("REGLES_D1_D2_D3",List.copyOf(references),
                        "Aucune trajectoire compatible avec les faits visibles et les règles du crime pour cette hypothèse."));
        };
        return new Prepare(modele,contradiction,new SourcePartieDeduction.Contexte(requete,
                "LECTEUR:"+lecteur+":R3:"+empreinte,Optional.of(evaluateur),Optional.of((h,r)->
                    // L'énumération précédente vérifie déjà les trajets D3 pour chaque hypothèse.
                    modele.exhaustive()?Evaluation.compatible():Evaluation.indeterminee(RaisonIncertitude.VERIFICATION_TEMPORELLE_INDISPONIBLE))));
    }
}
