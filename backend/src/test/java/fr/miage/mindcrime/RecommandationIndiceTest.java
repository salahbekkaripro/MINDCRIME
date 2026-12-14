package fr.miage.mindcrime;
import fr.miage.mindcrime.moteur.deduction.investigation.*;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
class RecommandationIndiceTest {
    private final ClasseurIndices moteur = new ClasseurIndices();
    private final List<String> candidats = List.of("A","B","C","D");
    private IndiceInvestigation indice(String id, Map<String,String> p) { return new IndiceInvestigation(id,id,p); }
    @Test void classeParGainEtDepartageDeFaconStable() {
        var equilibre = indice("I-01",Map.of("A","x","B","x","C","y","D","y"));
        var inegal = indice("I-03",Map.of("A","x","B","x","C","x","D","y"));
        var c=moteur.classer(candidats,List.of(inegal,equilibre),true);
        assertEquals("I-01",c.recommande());
        assertEquals(1,c.scores().getFirst().gainBits(),1e-10);
        assertEquals(.811278124459,c.scores().get(1).gainBits(),1e-10);
        assertEquals(c,moteur.classer(List.of("D","B","A","C"),List.of(equilibre,inegal),true));
        assertEquals("I-01",moteur.classer(candidats,List.of(indice("I-02",equilibre.predictions()),equilibre),true).recommande());
    }
    @Test void distingueManqueInformationGainNulEtDiscriminationTotale() {
        var scores=moteur.classer(candidats,List.of(indice("I-1",Map.of("A","a","B","b","C","c","D","d")),
            indice("I-2",Map.of("A","x","B","x","C","x","D","x")),indice("I-3",Map.of("A","x"))),true).scores();
        assertEquals(2,scores.get(0).gainBits(),1e-10);
        assertEquals(0,scores.get(1).gainBits(),1e-10);
        assertNull(scores.get(2).gainBits());
        assertEquals("NON_ESTIMABLE",scores.get(2).statut());
        var nul=moteur.classer(candidats,List.of(indice("NUL",Map.of("A","x","B","x","C","x","D","x"))),true);
        assertNull(nul.recommande());
        assertEquals("AUCUN_INDICE_DISCRIMINANT",nul.statut());
    }
    @Test void neConclutPasSansContexteValide() {
        assertNull(moteur.classer(List.of(),List.of(),true).recommande());
        assertEquals("UN_CANDIDAT",moteur.classer(List.of("A"),List.of(),true).statut());
        assertThrows(IllegalArgumentException.class,()->moteur.classer(candidats,List.of(),false));
        assertThrows(IllegalArgumentException.class,()->moteur.classer(List.of("A","A"),List.of(),true));
        var i=indice("I",Map.of("A","x"));
        assertThrows(IllegalArgumentException.class,()->moteur.classer(candidats,List.of(i,i),true));
    }
}
