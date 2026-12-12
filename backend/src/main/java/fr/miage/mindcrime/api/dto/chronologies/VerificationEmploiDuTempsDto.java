package fr.miage.mindcrime.api.dto.chronologies;

import fr.miage.mindcrime.api.dto.LieuDto;
import fr.miage.mindcrime.application.chronologies.EmploiDuTempsVerifie;
import fr.miage.mindcrime.moteur.chronologies.Trajet;
import fr.miage.mindcrime.moteur.chronologies.VerificationEmploiDuTemps;
import fr.miage.mindcrime.moteur.chronologies.VerificationEtape;

import java.util.List;
import java.util.function.Function;

/** Résultat d'une vérification d'emploi du temps. Les heures calculées sont au format HH:mm. */
public record VerificationEmploiDuTempsDto(
        long id,
        String partieId,
        String reseauId,
        String suspect,
        String statut,
        Integer etapeDecisive,
        int etapesNonEvaluees,
        String motif,
        List<EtapeVerifieeDto> etapes
) {

    /**
     * @param trajet          trajet de durée connue depuis l'étape précédente, ou {@code null}
     * @param arriveeProuvee  arrivée au plus tôt prouvée, ou {@code null}
     * @param arriveeMinimale arrivée la plus précoce possible si les durées inconnues valaient 0, ou {@code null}
     */
    public record EtapeVerifieeDto(
            int ordre,
            EtapeEmploiDuTempsDto etape,
            String lieuNom,
            String statut,
            VerificationDeplacementDto.TrajetDto trajet,
            String arriveeProuvee,
            String arriveeMinimale,
            Integer attenteMinutes,
            String motif
    ) {
    }

    public static VerificationEmploiDuTempsDto depuisDomaine(EmploiDuTempsVerifie v, Function<String, String> nomDuLieu) {
        VerificationEmploiDuTemps r = v.resultat();
        List<EtapeVerifieeDto> etapes = r.etapes().stream().map(e -> etape(e, nomDuLieu)).toList();
        return new VerificationEmploiDuTempsDto(v.id(), v.partieId(), v.reseauId(), v.suspect(), r.statut().name(),
                r.etapeDecisive(), r.etapesNonEvaluees(), r.motif(), etapes);
    }

    private static EtapeVerifieeDto etape(VerificationEtape e, Function<String, String> nomDuLieu) {
        Trajet t = e.trajetConnu();
        VerificationDeplacementDto.TrajetDto trajet = t == null ? null : new VerificationDeplacementDto.TrajetDto(
                t.etapes().stream().map(code -> new LieuDto(code, nomDuLieu.apply(code))).toList(), t.dureeMinutes());
        return new EtapeVerifieeDto(e.ordre(), EtapeEmploiDuTempsDto.depuisDomaine(e.etape()),
                nomDuLieu.apply(e.etape().lieuId()), e.statut().name(), trajet, heure(e.arriveeProuveeMinutes()),
                heure(e.arriveeMinimaleMinutes()), e.attenteMinutes(), e.motif());
    }

    /** Minutes depuis minuit vers HH:mm ; au-delà de minuit, l'heure continue (24:05). */
    static String heure(Integer minutes) {
        return minutes == null ? null : String.format("%02d:%02d", minutes / 60, minutes % 60);
    }
}
