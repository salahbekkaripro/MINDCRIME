package fr.miage.mindcrime.infrastructure.demo;

import fr.miage.mindcrime.moteur.contraintes.DecisionCoherence;
import fr.miage.mindcrime.moteur.contraintes.DeclarationContrainte;
import fr.miage.mindcrime.moteur.contraintes.ExtracteurNoyauMinimal;
import fr.miage.mindcrime.moteur.contraintes.InstantaneContraintes;
import fr.miage.mindcrime.moteur.contraintes.NatureContrainte;
import fr.miage.mindcrime.moteur.contraintes.ResultatExtraction;
import fr.miage.mindcrime.moteur.contraintes.StatutExtraction;
import fr.miage.mindcrime.moteur.contraintes.VerificateurCoherenceDomaines;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** Données fictives préparées : démonstration du moteur D2-B sans autre domaine, SQL, HTTP ou Spring. */
public final class DemonstrationNoyauMinimal {
    private DemonstrationNoyauMinimal() { }

    public static void main(String[] args) {
        var partie = new UUID(0, 1);
        var auteur = new UUID(0, 3);
        var suspect = new UUID(0, 4);
        var cuisine = new UUID(0, 5);
        var jardin = new UUID(0, 6);
        var instant = Instant.parse("2026-12-07T20:00:00Z");
        var presence = new DeclarationContrainte(new UUID(0, 20), partie, auteur, suspect, instant,
                NatureContrainte.PRESENCE_PARMI, Set.of(cuisine, jardin));
        var absenceCuisine = new DeclarationContrainte(new UUID(0, 21), partie, auteur, suspect, instant,
                NatureContrainte.ABSENCE, Set.of(cuisine));
        var absenceJardin = new DeclarationContrainte(new UUID(0, 22), partie, auteur, suspect, instant,
                NatureContrainte.ABSENCE, Set.of(jardin));
        var donnees = new InstantaneContraintes(partie, "DEMO-PREPAREE-1", "DEMO-FICTIVE", List.of(
                presence, absenceCuisine, absenceJardin), List.of());
        var extracteur = new ExtracteurNoyauMinimal();
        var verificateur = new VerificateurCoherenceDomaines();
        var noyau = extracteur.extraire(donnees);
        exiger(noyau.statut() == StatutExtraction.NOYAU_TROUVE && noyau.declarationsNoyau().size() == 3
                && noyau.minimalite() == ResultatExtraction.Minimalite.GARANTIE, "Le noyau doit être garanti et contenir trois déclarations.");
        System.out.println("Données fictives préparées ; auteur distinct du suspect ; aucun module externe.");
        System.out.println("Triple : " + noyau.statut() + ", taille=" + noyau.declarationsNoyau().size()
                + ", minimalité=" + noyau.minimalite() + ", appels=" + noyau.nombreAppels());
        for (var declaration : noyau.declarationsNoyau()) {
            var reste = new ArrayList<>(noyau.declarationsNoyau());
            reste.remove(declaration);
            var decision = verificateur.verifier(new InstantaneContraintes(partie, "DEMO-RETRAIT", "DEMO-FICTIVE", reste, List.of()));
            exiger(decision.decision() == DecisionCoherence.SAT, "Chaque retrait doit rendre le groupe cohérent.");
            System.out.println("Retrait " + declaration.id() + " : " + decision.decision());
        }
        var absences = new InstantaneContraintes(partie, "DEMO-AUTRE-LIEU", "DEMO-FICTIVE",
                List.of(absenceCuisine, absenceJardin), List.of());
        var sansPresence = extracteur.extraire(absences);
        exiger(sansPresence.statut() == StatutExtraction.AUCUN_NOYAU, "Les absences seules laissent un autre lieu possible.");
        System.out.println("Absences seules, autre lieu possible : " + sansPresence.statut());
        var doublon = new DeclarationContrainte(new UUID(0, 23), partie, auteur, suspect, instant,
                NatureContrainte.PRESENCE_PARMI, Set.of(cuisine, jardin));
        var avecDoublon = new ArrayList<>(donnees.declarations());
        avecDoublon.add(doublon);
        var repete = extracteur.extraire(new InstantaneContraintes(partie, "DEMO-DOUBLON", "DEMO-FICTIVE", avecDoublon, List.of()));
        exiger(repete.declarationsNoyau().size() == 3, "Le doublon ne doit pas gonfler le noyau.");
        System.out.println("Quatre déclarations avec doublon : noyau de " + repete.declarationsNoyau().size());
        var interrompu = extracteur.extraire(donnees, 1, 200, () -> false);
        exiger(interrompu.statut() == StatutExtraction.INTERROMPUE && interrompu.declarationsNoyau().isEmpty(),
                "Une interruption ne doit pas fournir de noyau provisoire.");
        System.out.println("Budget d'un appel : " + interrompu.statut() + ", minimalité=" + interrompu.minimalite());
    }

    private static void exiger(boolean condition, String message) {
        if (!condition) throw new IllegalStateException(message);
    }
}
