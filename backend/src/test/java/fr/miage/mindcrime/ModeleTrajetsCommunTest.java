package fr.miage.mindcrime;
import fr.miage.mindcrime.moteur.deduction.investigation.ModeleTrajets;
import fr.miage.mindcrime.moteur.interrogatoire.Plan;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
class ModeleTrajetsCommunTest {
    private ModeleTrajets.Reseau plan() {
        var p=new Plan(List.of("A","B","C")).relier("A","B",60).relier("A","C",60).relier("B","C",60);
        return new ModeleTrajets.Reseau(p.lieux(),p::trajet);
    }
    @Test void gainConditionnelPrendEnComptePlusieursReponsesParHypothese() {
        var r=new ModeleTrajets(10000).calculer(List.of("S1","S2"),plan(),List.of(1200,1260,1320),"A",1260,List.of());
        assertTrue(r.exhaustive());assertEquals(List.of("S1","S2"),r.candidats());
        var q=r.questions().stream().filter(x->x.suspect().equals("S1")&&x.instant()==1260).findFirst().orElseThrow();
        assertEquals(1,q.gainBits(),1e-10);
        assertEquals(.5,q.probabilites().get("A"),1e-10);assertEquals(.25,q.probabilites().get("B"),1e-10);
        var apres=new ModeleTrajets(10000).calculer(List.of("S1","S2"),plan(),List.of(1200,1260,1320),"A",1260,
            List.of(new ModeleTrajets.Condition("S1",1260,Set.of("B","C"),true)));
        assertEquals(List.of("S2"),apres.candidats());
    }
    @Test void interruptionEtHoraireInconnuNeProduisentPasDeRecommendation() {
        var r=new ModeleTrajets(1).calculer(List.of("S1","S2"),plan(),List.of(1200,1260),"A",1260,List.of());
        assertFalse(r.exhaustive());assertTrue(r.questions().isEmpty());assertTrue(r.candidats().isEmpty());
        var inconnu=new ModeleTrajets(100).calculer(List.of("S1"),plan(),List.of(1260),"A",1260,
            List.of(new ModeleTrajets.Condition("S1",1261,Set.of("A"),true)));
        assertFalse(inconnu.exhaustive());
    }
}
