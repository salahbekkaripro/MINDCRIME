package fr.miage.mindcrime.moteur.chronologies;

import fr.miage.mindcrime.moteur.modele.Lieu;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ReseauLieuxTest {

    private static final List<Lieu> AB = List.of(new Lieu("A", "A"), new Lieu("B", "B"));

    @Test
    void indexeLesLiaisonsDansLesDeuxSens() {
        ReseauLieux reseau = new ReseauLieux("R", "R", true, AB, List.of(new Liaison("A", "B", 3)));
        assertThat(reseau.liaisonsDepuis("A")).hasSize(1);
        assertThat(reseau.liaisonsDepuis("B")).hasSize(1);
        assertThat(reseau.liaisonsDepuis("B").getFirst().autreExtremite("B")).isEqualTo("A");
    }

    @Test
    void refuseUneLiaisonVersUnLieuAbsent() {
        assertThatThrownBy(() -> new ReseauLieux("R", "R", true, AB, List.of(new Liaison("A", "Z", 1))))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("absent");
    }

    @Test
    void refuseUneLiaisonEnDoubleQuelQueSoitLeSens() {
        assertThatThrownBy(() -> new ReseauLieux("R", "R", true, AB,
                List.of(new Liaison("A", "B", 1), new Liaison("B", "A", 2))))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("double");
    }

    @Test
    void refuseUnLieuEnDouble() {
        assertThatThrownBy(() -> new ReseauLieux("R", "R", true,
                List.of(new Lieu("A", "A"), new Lieu("A", "Autre")), List.of()))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void refuseUneDureeNegativeOuUneBoucle() {
        assertThatThrownBy(() -> new Liaison("A", "B", -1)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Liaison("A", "A", 1)).isInstanceOf(IllegalArgumentException.class);
    }
}
