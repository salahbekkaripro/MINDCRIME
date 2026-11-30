package fr.miage.mindcrime.moteur.chronologies;

import fr.miage.mindcrime.moteur.modele.Lieu;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class VerificateurDeplacementTest {

    private final VerificateurDeplacement verificateur = new VerificateurDeplacement(new CalculateurTrajet());

    private static DeplacementDeclare deplacement(String depart, String heureDepart, String arrivee, String heureArrivee) {
        return new DeplacementDeclare(depart, LocalTime.parse(heureDepart), arrivee, LocalTime.parse(heureArrivee));
    }

    @Test
    void compatibleQuandLeTrajetConnuTientDansLeTempsDisponible() {
        VerificationDeplacement resultat = verificateur.verifier(ReseauDemonstration.manoir(),
                deplacement("L5", "20:00", "L3", "20:10"));

        assertThat(resultat.statut()).isEqualTo(StatutDeplacement.COMPATIBLE);
        assertThat(resultat.tempsDisponibleMinutes()).isEqualTo(10);
        assertThat(resultat.trajetConnu().etapes()).containsExactly("L5", "L2", "L1", "L3");
        assertThat(resultat.trajetConnu().dureeMinutes()).isEqualTo(9);
    }

    @Test
    void compatibleALaMinutePres() {
        VerificationDeplacement resultat = verificateur.verifier(ReseauDemonstration.manoir(),
                deplacement("L5", "20:00", "L3", "20:09"));
        assertThat(resultat.statut()).isEqualTo(StatutDeplacement.COMPATIBLE);
    }

    @Test
    void incompatibleQuandMemeLeTrajetMinimalEstTropLong() {
        VerificationDeplacement resultat = verificateur.verifier(ReseauDemonstration.manoir(),
                deplacement("L5", "20:00", "L3", "20:05"));

        assertThat(resultat.statut()).isEqualTo(StatutDeplacement.INCOMPATIBLE);
        assertThat(resultat.borneInferieureMinutes()).isEqualTo(9);
        assertThat(resultat.motif()).contains("9 min").contains("5 min");
    }

    @Test
    void nonVerifiableQuandUneDureeInconnuePourraitSuffire() {
        // Connu : Salon -> Cuisine -> Cave = 9 min > 7 ; via Jardin : 6 min + duree inconnue
        VerificationDeplacement resultat = verificateur.verifier(ReseauDemonstration.manoir(),
                deplacement("L1", "21:00", "L6", "21:07"));

        assertThat(resultat.statut()).isEqualTo(StatutDeplacement.NON_VERIFIABLE);
        assertThat(resultat.trajetConnu().dureeMinutes()).isEqualTo(9);
        assertThat(resultat.borneInferieureMinutes()).isEqualTo(6);
    }

    @Test
    void incompatibleQuandMemeLaBorneOptimisteDepasse() {
        VerificationDeplacement resultat = verificateur.verifier(ReseauDemonstration.manoir(),
                deplacement("L1", "21:00", "L6", "21:05"));
        assertThat(resultat.statut()).isEqualTo(StatutDeplacement.INCOMPATIBLE);
        assertThat(resultat.borneInferieureMinutes()).isEqualTo(6);
    }

    @Test
    void unReseauIncompletNeProuveJamaisUneIncompatibilite() {
        VerificationDeplacement resultat = verificateur.verifier(ReseauDemonstration.manoirIncomplet(),
                deplacement("L5", "20:00", "L3", "20:05"));
        assertThat(resultat.statut()).isEqualTo(StatutDeplacement.NON_VERIFIABLE);

        VerificationDeplacement compatible = verificateur.verifier(ReseauDemonstration.manoirIncomplet(),
                deplacement("L5", "20:00", "L3", "20:30"));
        assertThat(compatible.statut()).isEqualTo(StatutDeplacement.COMPATIBLE);
    }

    @Test
    void aucunCheminDansUnReseauCompletEstIncompatible() {
        ReseauLieux ilots = new ReseauLieux("ILOTS", "Ilots", true,
                List.of(new Lieu("A", "A"), new Lieu("B", "B")), List.of());
        VerificationDeplacement resultat = verificateur.verifier(ilots, deplacement("A", "20:00", "B", "23:00"));
        assertThat(resultat.statut()).isEqualTo(StatutDeplacement.INCOMPATIBLE);
        assertThat(resultat.trajetConnu()).isNull();
        assertThat(resultat.borneInferieureMinutes()).isNull();

        ReseauLieux ilotsIncomplets = new ReseauLieux("ILOTS2", "Ilots", false,
                List.of(new Lieu("A", "A"), new Lieu("B", "B")), List.of());
        assertThat(verificateur.verifier(ilotsIncomplets, deplacement("A", "20:00", "B", "23:00")).statut())
                .isEqualTo(StatutDeplacement.NON_VERIFIABLE);
    }

    @Test
    void cheminUniquementParDureeInconnueEstNonVerifiable() {
        ReseauLieux reseau = new ReseauLieux("INCONNU", "Inconnu", true,
                List.of(new Lieu("A", "A"), new Lieu("B", "B")), List.of(new Liaison("A", "B", null)));
        VerificationDeplacement resultat = verificateur.verifier(reseau, deplacement("A", "20:00", "B", "20:30"));
        assertThat(resultat.statut()).isEqualTo(StatutDeplacement.NON_VERIFIABLE);
        assertThat(resultat.trajetConnu()).isNull();
        assertThat(resultat.borneInferieureMinutes()).isZero();
    }

    @Test
    void resterSurPlaceEstToujoursCompatible() {
        VerificationDeplacement resultat = verificateur.verifier(ReseauDemonstration.manoir(),
                deplacement("L4", "22:00", "L4", "22:00"));
        assertThat(resultat.statut()).isEqualTo(StatutDeplacement.COMPATIBLE);
        assertThat(resultat.trajetConnu().dureeMinutes()).isZero();
    }

    @Test
    void refuseUneArriveeAvantLeDepart() {
        assertThatThrownBy(() -> deplacement("L1", "21:00", "L2", "20:59"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("precede");
    }

    @Test
    void refuseUnLieuInconnu() {
        assertThatThrownBy(() -> verificateur.verifier(ReseauDemonstration.manoir(),
                deplacement("L1", "21:00", "X", "21:30")))
                .isInstanceOf(LieuInconnuException.class);
    }
}
