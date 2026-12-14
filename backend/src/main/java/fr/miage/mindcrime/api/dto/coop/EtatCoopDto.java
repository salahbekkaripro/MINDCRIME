package fr.miage.mindcrime.api.dto.coop;

import fr.miage.mindcrime.application.coop.AffaireCooperative;
import fr.miage.mindcrime.application.coop.ConclusionSuspect;
import fr.miage.mindcrime.application.coop.PartieCoop;
import fr.miage.mindcrime.application.coop.PartieCoopUseCase;
import fr.miage.mindcrime.application.coop.RoleCoop;
import fr.miage.mindcrime.moteur.chronologies.ReseauLieux;

import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Vue d'une partie coopérative pour un joueur. Elle ne contient que les pièces de son rôle révélées au
 * chapitre courant, les coups de fil reçus ou passés et l'état de l'accusation ; jamais la solution.
 */
public record EtatCoopDto(
        String code,
        String role,
        String joueur,
        String partenaire,
        String statut,
        int chapitre,
        int chapitres,
        int appelsRestants,
        AffaireDto affaire,
        List<SuspectDto> suspects,
        List<EmploiDuTempsDto> emploisDuTemps,
        List<TemoignageDto> temoignages,
        List<ConclusionDto> analyse,
        List<AppelDto> appels,
        String maProposition,
        String propositionPartenaire,
        String resultat
) {

    private static final DateTimeFormatter HH_MM = DateTimeFormatter.ofPattern("HH:mm");

    public record AffaireDto(String nom, String description, String sceneLieu, String sceneLieuNom, String sceneHeure) {
    }

    public record SuspectDto(String code, String nom) {
    }

    public record EtapeDto(String lieuId, String lieuNom, String arriveeAuPlusTot, String arriveeAuPlusTard,
                           int dureeSurPlaceMinutes) {
    }

    public record EmploiDuTempsDto(String suspect, String nom, List<EtapeDto> etapes) {
    }

    public record TemoignageDto(String temoin, String suspect, String nom, String lieuId, String lieuNom, String heure,
                                String nature) {
    }

    public record ConclusionDto(String suspect, String nom, boolean ecarte, String verdict, String motif) {
    }

    public record AppelDto(String de, String suspect, String nom, String verdict, String motif, int chapitre) {
    }

    public static EtatCoopDto depuis(PartieCoopUseCase.Vue vue) {
        PartieCoop p = vue.partie();
        AffaireCooperative a = vue.affaire();
        ReseauLieux reseau = vue.reseau();
        Function<String, String> lieu = code -> reseau.lieu(code).map(l -> l.nom()).orElse(code);
        Map<String, String> noms = a.suspects().stream()
                .collect(java.util.stream.Collectors.toMap(AffaireCooperative.SuspectCoop::code,
                        AffaireCooperative.SuspectCoop::nom));
        RoleCoop role = vue.joueur().role();
        int chapitre = p.chapitre();

        List<EmploiDuTempsDto> emplois = role != RoleCoop.HOLMES ? List.of() : a.suspects().stream()
                .map(s -> new EmploiDuTempsDto(s.code(), s.nom(), a.etapes().stream()
                        .filter(e -> e.suspect().equals(s.code()) && e.chapitre() <= chapitre)
                        .sorted(Comparator.comparingInt(AffaireCooperative.EtapeCoop::ordre))
                        .map(e -> new EtapeDto(e.etape().lieuId(), lieu.apply(e.etape().lieuId()),
                                e.etape().arriveeAuPlusTot().format(HH_MM), e.etape().arriveeAuPlusTard().format(HH_MM),
                                e.etape().dureeSurPlaceMinutes()))
                        .toList()))
                .toList();
        List<TemoignageDto> temoignages = role != RoleCoop.WATSON ? List.of() : a.temoignages().stream()
                .filter(t -> t.chapitre() <= chapitre)
                .map(t -> new TemoignageDto(t.temoin(), t.suspect(), noms.get(t.suspect()), t.lieuId(),
                        lieu.apply(t.lieuId()), t.heure().format(HH_MM), t.nature().name()))
                .toList();
        List<ConclusionDto> analyse = vue.analyse().stream()
                .map((ConclusionSuspect c) -> new ConclusionDto(c.suspect(), c.nom(), c.ecarte(), c.verdict(), c.motif()))
                .toList();
        List<AppelDto> appels = p.appels().stream()
                .map(x -> new AppelDto(x.role().name(), x.suspect(), noms.get(x.suspect()), x.verdict(), x.motif(),
                        x.chapitre()))
                .toList();
        RoleCoop autre = role == RoleCoop.HOLMES ? RoleCoop.WATSON : RoleCoop.HOLMES;
        String resultat = switch (p.statut()) {
            case RESOLUE -> "Affaire resolue : " + noms.get(p.suspectAccuse()) + " est bien le coupable.";
            case ECHOUEE -> "Accusation commune incorrecte : " + noms.get(p.suspectAccuse()) + " n'est pas le coupable.";
            default -> null;
        };
        return new EtatCoopDto(p.code(), role.name(), vue.joueur().nom(),
                p.partenaire(role).map(PartieCoop.Joueur::nom).orElse(null), p.statut().name(), chapitre, a.chapitres(),
                p.appelsRestants(),
                new AffaireDto(a.nom(), a.description(), a.scene().lieuId(), lieu.apply(a.scene().lieuId()),
                        a.scene().heure().format(HH_MM)),
                a.suspects().stream().map(s -> new SuspectDto(s.code(), s.nom())).toList(),
                emplois, temoignages, analyse, appels, p.propositions().get(role), p.propositions().get(autre), resultat);
    }
}
