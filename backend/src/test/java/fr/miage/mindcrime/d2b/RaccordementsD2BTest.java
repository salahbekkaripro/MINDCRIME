package fr.miage.mindcrime.d2b;

import fr.miage.mindcrime.application.alibi.*;
import fr.miage.mindcrime.application.enquetecommune.*;
import fr.miage.mindcrime.application.port.*;
import fr.miage.mindcrime.application.port.chronologies.ReseauLieuxPort;
import fr.miage.mindcrime.moteur.chronologies.StatutDeplacement;
import fr.miage.mindcrime.moteur.contraintes.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import static org.junit.jupiter.api.Assertions.*;

/** Vérifie les frontières D2 sur les vrais ports communs et H2, sans doublure de D1/D3/D4/D5. */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:d2b-raccordements;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1"
})
@ActiveProfiles("demo")
class RaccordementsD2BTest {
    @Autowired ServicePartieLiee commun;
    @Autowired IdentiteLecteur lecteur;
    @Autowired PortPartiesLiees parties;
    @Autowired PortDossierTemoignages dossiersR2;
    @Autowired PortExplicationsContraintes contraintes;
    @Autowired SoumettreContrainte soumettre;
    @Autowired ExpliquerContradiction expliquer;
    @Autowired ReseauLieuxPort reseaux;

    @Test void creationD1InstalleLesReferencesD2EtLesAccesDeLaMemePartie() {
        var p = creer();
        var referentiel = dossiersR2.referentiel(p.uuid(), lecteur.acteurId());
        assertEquals(p.uuid(), referentiel.partieId());
        assertEquals("UTC", referentiel.fuseau());
        assertEquals(p.lieux().stream().map(l -> p.reference("lieu", l.id())).collect(Collectors.toSet()),
                referentiel.lieux().stream().map(ReferenceDossier::id).collect(Collectors.toSet()));
        for (var suspect : p.suspects()) {
            var id = p.reference("suspect", suspect.id());
            assertTrue(referentiel.suspects().stream().anyMatch(r -> r.id().equals(id) && r.nom().equals(suspect.nom())));
            assertEquals(suspect.id(), p.suspect(id));
        }
        var autre = creer();
        assertNotEquals(p.reference("lieu", p.lieux().getFirst().id()), autre.reference("lieu", p.lieux().getFirst().id()));
        assertThrows(ContexteInaccessible.class, () -> contraintes.chargerAccessibles(p.uuid(), UUID.randomUUID()));
        assertThrows(ContexteInaccessible.class, () -> contraintes.chargerAccessibles(autre.uuid(), UUID.randomUUID()));
    }

    @Test void declarationIssueDeD4EstRelueParD2BAvecSesReferencesExactes() {
        var p = creer();
        var memoire = interroger(p);
        var r2 = dossiersR2.chargerAccessibles(p.uuid(), lecteur.acteurId());
        var r3 = contraintes.chargerAccessibles(p.uuid(), lecteur.acteurId());
        var originale = r2.declarations().stream().filter(d -> d.id().equals(memoire.declarationId())).findFirst().orElseThrow();
        var adaptee = r3.declarations().stream().filter(d -> d.id().equals(memoire.declarationId())).findFirst().orElseThrow();
        assertEquals(DeclarationContrainte.depuis(originale), adaptee);
        assertEquals(p.reference("suspect", memoire.suspectId()), adaptee.suspectConcerneId());
        assertEquals(Set.of(p.reference("lieu", memoire.lieuId())), adaptee.lieuIds());
        assertEquals(p.instant(memoire.instant()), adaptee.instant());
        // L'auteur est le lecteur qui consigne la réponse, pas le suspect qui en est le sujet.
        assertEquals(lecteur.acteurId(), adaptee.auteurId());
        assertNotEquals(adaptee.auteurId(), adaptee.suspectConcerneId());
        assertEquals(StatutExtraction.AUCUN_NOYAU, expliquer.executer(p.uuid(), lecteur.acteurId()).statut());
    }

    @Test void declarationD4EtSaisieD2BProduisentUnNoyauSurLaPartieCommune() {
        var p = creer();
        var memoire = interroger(p);
        var autresLieux = p.lieux().stream().filter(l -> !l.id().equals(memoire.lieuId())).limit(2)
                .map(l -> p.reference("lieu", l.id())).collect(Collectors.toSet());
        assertEquals(2, autresLieux.size());
        var nouvelle = soumettre.executer(p.uuid(), lecteur.acteurId(), new CommandeContrainte(
                p.reference("suspect", memoire.suspectId()), p.instant(memoire.instant()), NatureContrainte.PRESENCE_PARMI, autresLieux));
        var instantane = contraintes.chargerAccessibles(p.uuid(), lecteur.acteurId());
        var noyau = expliquer.executer(p.uuid(), lecteur.acteurId(), instantane.revision());
        assertEquals(StatutExtraction.NOYAU_TROUVE, noyau.statut());
        assertEquals(ResultatExtraction.Minimalite.GARANTIE, noyau.minimalite());
        assertEquals(Set.of(memoire.declarationId(), nouvelle.id()), noyau.declarationsNoyau().stream()
                .map(DeclarationContrainte::id).collect(Collectors.toSet()));
        assertEquals(p.uuid(), noyau.partieId());
        assertEquals(instantane.revision(), noyau.revision());
        assertEquals(PortDeclarations.perimetreLecteur(lecteur.acteurId()), noyau.perimetre());
        // Limite volontairement observée : l'état commun continue à analyser uniquement R2.
        var etatCommun = commun.consulter(p.uuid(), lecteur.acteurId());
        assertTrue(etatCommun.contradictions().conflits().isEmpty());
        assertEquals(1, etatCommun.declarations().declarations().size());
    }

    @Test void indicesD1OntUnAdaptateurR2MaisNeSontPasChargesAutomatiquementParLePortR3() {
        var p = creer();
        var indices = new EvaluationsPartieLiee().indices(p, lecteur.acteurId());
        assertFalse(indices.isEmpty(), "Le jeu généré choisi doit fournir des indices visibles adaptables.");
        assertTrue(contraintes.chargerAccessibles(p.uuid(), lecteur.acteurId()).declarations().isEmpty());
        var adaptes = indices.stream().map(DeclarationContrainte::depuis).toList();
        assertEquals(indices.stream().map(Declaration::id).toList(), adaptes.stream().map(DeclarationContrainte::id).toList());
        // Assemblage explicite de test, pas un nouveau flux de production ou un accès à la vérité privée.
        var prepare = new InstantaneContraintes(p.uuid(), "TEST-INDICES-D1", "INDICES-VISIBLES-PREPARES", adaptes, List.of());
        assertEquals(StatutExtraction.AUCUN_NOYAU, new ExtracteurNoyauMinimal().extraire(prepare).statut());
        assertTrue(parties.charger(p.uuid(), lecteur.acteurId()).isPresent());
    }

    @Test void conventionsTempsPartageesNImpliquentPasUneVerificationDesTrajetsParD2() {
        var p = creer();
        for (var creneau : p.creneaux()) {
            var attendu = LocalDate.parse(p.jour()).atStartOfDay().plusMinutes(20 * 60L + creneau.ordre() * 60L).toInstant(ZoneOffset.UTC);
            assertEquals(attendu, p.instant(PartieLiee.minutes(creneau.ordre())));
            assertEquals(0, attendu.getNano());
        }
        assertTrue(reseaux.trouver(p.reseauId()).isPresent());
        var depart = p.lieux().get(0).id();
        var arrivee = p.lieux().get(1).id();
        var sujet = p.suspects().getFirst().id();
        soumettre.executer(p.uuid(), lecteur.acteurId(), new CommandeContrainte(p.reference("suspect", sujet),
                p.instant(1200), NatureContrainte.PRESENCE, Set.of(p.reference("lieu", depart))));
        soumettre.executer(p.uuid(), lecteur.acteurId(), new CommandeContrainte(p.reference("suspect", sujet),
                p.instant(1259), NatureContrainte.PRESENCE, Set.of(p.reference("lieu", arrivee))));
        assertEquals(StatutExtraction.AUCUN_NOYAU, expliquer.executer(p.uuid(), lecteur.acteurId()).statut());
        var trajet = commun.deplacement(p.uuid(), lecteur.acteurId(), sujet, depart, arrivee, LocalTime.of(20, 0), LocalTime.of(20, 59));
        assertEquals(p.id(), trajet.partieId());
        assertEquals(p.reseauId(), trajet.reseauId());
        assertEquals(StatutDeplacement.INCOMPATIBLE, trajet.resultat().statut());
    }

    @Test void ajoutD2BNInvalidePasEncoreLaDeductionD5DuContexteR2() {
        var p = creer();
        var avant = commun.analyser(p.uuid(), lecteur.acteurId());
        assertEquals(avant, commun.consulter(p.uuid(), lecteur.acteurId()).deduction().orElseThrow());
        var revisionR3 = contraintes.chargerAccessibles(p.uuid(), lecteur.acteurId()).revision();
        var r2 = dossiersR2.chargerAccessibles(p.uuid(), lecteur.acteurId());
        var evaluations = new EvaluationsPartieLiee();
        var contexteAvant = evaluations.contexte(p, lecteur.acteurId(), r2, reseaux.trouver(p.reseauId()).orElseThrow());
        soumettre.executer(p.uuid(), lecteur.acteurId(), new CommandeContrainte(p.reference("suspect", p.suspects().getFirst().id()),
                p.instant(1200), NatureContrainte.PRESENCE_PARMI,
                Set.of(p.reference("lieu", p.lieux().get(0).id()), p.reference("lieu", p.lieux().get(1).id()))));
        assertNotEquals(revisionR3, contraintes.chargerAccessibles(p.uuid(), lecteur.acteurId()).revision());
        assertEquals(r2, dossiersR2.chargerAccessibles(p.uuid(), lecteur.acteurId()));
        var contexteApres = evaluations.contexte(p, lecteur.acteurId(), dossiersR2.chargerAccessibles(p.uuid(), lecteur.acteurId()),
                reseaux.trouver(p.reseauId()).orElseThrow());
        assertEquals(contexteAvant.requete(), contexteApres.requete());
        assertEquals(contexteAvant.visibilite(), contexteApres.visibilite());
        // Observation d'une frontière non raccordée, pas validation d'une déduction prenant D2-B en compte.
        assertEquals(avant, commun.consulter(p.uuid(), lecteur.acteurId()).deduction().orElseThrow());
    }

    private PartieLiee creer() { return commun.creer(lecteur, 42, 5).partie(); }

    private PortPartiesLiees.Memoire interroger(PartieLiee p) {
        var etat = commun.interroger(p.uuid(), lecteur.acteurId(), p.suspects().getFirst().id(), PartieLiee.minutes(p.creneaux().getFirst().ordre()));
        var memoire = etat.reponses().getLast();
        assertNotNull(memoire.declarationId(), "Une réponse située est nécessaire pour tester l'échange effectif.");
        assertNotNull(memoire.lieuId());
        return memoire;
    }
}
