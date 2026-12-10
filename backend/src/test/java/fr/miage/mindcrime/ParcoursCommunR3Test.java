package fr.miage.mindcrime;

import com.fasterxml.jackson.databind.*;
import fr.miage.mindcrime.application.enquetecommune.*;
import fr.miage.mindcrime.application.port.IdentiteLecteur;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties={"spring.profiles.active=demo","spring.datasource.url=jdbc:h2:mem:communr3;MODE=PostgreSQL;DB_CLOSE_DELAY=-1"})
@AutoConfigureMockMvc
class ParcoursCommunR3Test {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired PortPartiesLiees parties;
    @Autowired IdentiteLecteur identite;
    @Autowired fr.miage.mindcrime.application.alibi.ConsulterContraintes contraintes;
    @Autowired fr.miage.mindcrime.application.port.chronologies.ReseauLieuxPort reseaux;
    private static final String BASE="/api/v1/enquetes-jeu-r3";
    private JsonNode requete(MockHttpServletRequestBuilder q,int statut) throws Exception {
        return json.readTree(mvc.perform(q.with(httpBasic("demo","mindcrime-demo")).with(csrf()))
                .andExpect(status().is(statut)).andReturn().getResponse().getContentAsString());
    }
    private JsonNode creer(String mode) throws Exception {
        return requete(post(BASE).contentType("application/json").content("{\"generation\":{\"seed\":42,\"nombreSuspects\":5,\"difficulte\":\"FACILE\",\"budgetIndicesMax\":12},\"mode\":\""+mode+"\"}"),201);
    }
    private JsonNode poster(String url,String body) throws Exception {return requete(post(url).contentType("application/json").content(body),200);}
    @Test void enqueteD1D2D3D4D5EtReprisePartagentLaMemePartie() throws Exception {
        var e=creer("ENQUETE");String id=e.get("dossier").get("partieId").asText(),url=BASE+"/"+id;
        assertEquals(0,e.get("dossier").get("enquete").get("indicesVisibles").size());assertEquals("FACILE",e.get("difficulte").asText());
        assertEquals("NON_ANALYSE",e.get("dossier").get("enquete").get("statutUnicite").asText());
        var conseil=poster(url+"/recommandations","{}");assertEquals("RECOMMANDATION",conseil.get("statut").asText());
        var question=conseil.get("scores").get(0);assertTrue(question.get("gainBits").asDouble()>0);
        poster(url+"/deduction","{}");
        var examen=poster(url+"/examens",json.writeValueAsString(Map.of("suspectId",question.get("suspect").asText(),"instant",question.get("instant").asInt())));
        assertEquals(1,examen.get("examens").size());assertEquals(1,examen.get("contraintes").get("declarations").size());
        assertTrue(examen.get("conseil").isNull());assertTrue(examen.get("dossier").get("deduction").isNull());
        assertEquals(11,examen.get("budgetRestant").asInt());
        var doubleExamen=poster(url+"/examens",json.writeValueAsString(Map.of("suspectId",question.get("suspect").asText(),"instant",question.get("instant").asInt())));
        assertEquals(11,doubleExamen.get("budgetRestant").asInt());
        var interro=poster(url+"/questions","{\"suspectId\":\"S2\",\"instant\":1200}");
        assertEquals(1,interro.get("dossier").get("reponses").size());
        var trajet=poster(url+"/deplacements","{\"suspectId\":\"S2\",\"lieuDepart\":\"L1\",\"heureDepart\":\"20:00\",\"lieuArrivee\":\"L1\",\"heureArrivee\":\"21:00\"}");
        assertEquals("COMPATIBLE",trajet.get("statut").asText());
        String piece=e.get("pieces").get(0).get("id").asText();
        var revele=poster(url+"/pieces/"+piece,"{}");assertEquals(1,revele.get("dossier").get("enquete").get("indicesVisibles").size());
        assertEquals(revele.get("examens"),requete(get(url),200).get("examens"));
        String enqueteId=e.get("dossier").get("enquete").get("id").asText();
        mvc.perform(get("/api/v1/parties/"+id+"/enquetes/"+enqueteId)).andExpect(status().isNotFound());
        mvc.perform(get(url)).andExpect(status().isUnauthorized());
        mvc.perform(get(url).with(user("intrus"))).andExpect(status().isNotFound());
    }
    @Test void presenceParmiEtAbsencesExpliquentLeConflitEtPerimentLesCalculs() throws Exception {
        var e=creer("ENQUETE");String url=BASE+"/"+e.get("dossier").get("partieId").asText();
        var ancien=poster(url+"/recommandations","{}").get("revision").asText();
        poster(url+"/declarations","{\"suspectId\":\"S1\",\"instant\":1200,\"nature\":\"PRESENCE_PARMI\",\"lieux\":[\"L1\",\"L2\"]}");
        for(String lieu:List.of("L1","L2"))poster(url+"/declarations","{\"suspectId\":\"S1\",\"instant\":1200,\"nature\":\"ABSENCE\",\"lieux\":[\""+lieu+"\"]}");
        var courant=requete(get(url),200);assertTrue(courant.get("conseil").isNull());
        var noyau=poster(url+"/noyau-minimal","{\"revision\":\""+courant.get("contraintes").get("revision").asText()+"\"}");
        assertEquals("NOYAU_TROUVE",noyau.get("statut").asText());assertEquals(3,noyau.get("references").size());
        requete(post(url+"/noyau-minimal").contentType("application/json").content("{\"revision\":\""+ancien+"\"}"),409);
        var analyse=poster(url+"/deduction","{}");assertFalse(analyse.get("dossier").get("deduction").get("coupableUnique").asBoolean());
        assertEquals("CONTRADICTIONS",poster(url+"/recommandations","{}").get("statut").asText());
    }
    @Test void modeAlibiUtiliseLeScenarioGenereEtConserveLesPreuvesPrivees() throws Exception {
        var e=creer("ALIBI");String id=e.get("dossier").get("partieId").asText(),url=BASE+"/"+id;
        assertEquals("ALIBI",e.get("mode").asText());assertEquals(0,e.get("pieces").size());
        assertTrue(e.get("alibi").get("probabiliteDemasquerPourcent")==null);
        String lieu=e.get("scenarioAlibi").get("emploiDuTemps").get(0).get("lieuId").asText();
        var apres=poster(url+"/alibi/reponses",json.writeValueAsString(Map.of("lieu",lieu,"questionInstant",e.get("alibi").get("questionInstant").asInt())));
        assertEquals(1,apres.get("alibi").get("reponses").size());assertEquals(1,apres.get("contraintes").get("declarations").size());
        assertEquals(apres.get("alibi"),requete(get(url),200).get("alibi"));
        requete(post(url+"/alibi/reponses").contentType("application/json").content(json.writeValueAsString(Map.of("lieu",lieu,"questionInstant",e.get("alibi").get("questionInstant").asInt()))),409);
        mvc.perform(post("/api/v1/parties/"+id+"/temoignages").with(httpBasic("demo","mindcrime-demo")).with(csrf()).contentType("application/json").content("{}"))
            .andExpect(status().isConflict());
        requete(post(url+"/recommandations").contentType("application/json").content("{}"),409);
        mvc.perform(get("/api/v1/alibi/parties/"+id)).andExpect(status().isNotFound());
        mvc.perform(get("/api/v1/enquetes-jeu/"+id).with(httpBasic("demo","mindcrime-demo"))).andExpect(status().isNotFound());
    }
    @Test void preuveD1AuCrimePermetUneConclusionCompleteAvecVerificationD3() throws Exception {
        var e=creer("ENQUETE");UUID id=UUID.fromString(e.get("dossier").get("partieId").asText());
        var p=parties.chargerPrive(id,identite.acteurId()).orElseThrow();
        poster(BASE+"/"+id+"/examens",json.writeValueAsString(Map.of("suspectId",p.coupable(),"instant",PartieLiee.minutes(p.crime().creneau().ordre()))));
        var analyse=poster(BASE+"/"+id+"/deduction","{}").get("dossier").get("deduction");
        assertTrue(analyse.get("coupableUnique").asBoolean());assertTrue(analyse.get("exhaustive").asBoolean());
        assertEquals(1,analyse.get("compatibles").size());assertEquals(0,analyse.get("nonResolus").size());
    }
    @Test void absenceDeTrajectoireD3EstDistingueeDuManqueInformation() throws Exception {
        var e=creer("ENQUETE");UUID id=UUID.fromString(e.get("dossier").get("partieId").asText());
        var p=parties.chargerPrive(id,identite.acteurId()).orElseThrow();
        var plan=new ScenarioPartieLiee().plan(p,reseaux.trouver(p.reseauId()).orElseThrow());
        String a=null,b=null;
        for(String x:plan.lieux())for(String y:plan.lieux())if(plan.trajet(x,y)>60){a=x;b=y;}
        assertNotNull(a);String url=BASE+"/"+id;
        poster(url+"/declarations",json.writeValueAsString(Map.of("suspectId","S1","instant",1200,"nature","PRESENCE","lieux",List.of(a))));
        poster(url+"/declarations",json.writeValueAsString(Map.of("suspectId","S1","instant",1260,"nature","PRESENCE","lieux",List.of(b))));
        assertEquals("AUCUN_CANDIDAT",poster(url+"/recommandations","{}").get("statut").asText());
        assertEquals("AUCUN_SCENARIO",poster(url+"/deduction","{}").get("dossier").get("deduction").get("conclusion").asText());
    }
    @Test void modeleNeLitPasLaVeritePrivee() throws Exception {
        var e=creer("ENQUETE");UUID id=UUID.fromString(e.get("dossier").get("partieId").asText());
        var p=parties.chargerPrive(id,identite.acteurId()).orElseThrow();
        var autre=new PartieLiee(p.id(),p.enqueteId(),p.seed(),p.jour(),p.crime(),p.suspects(),p.lieux(),p.creneaux(),p.indices(),"AUTRE",Map.of(),p.graphe());
        var f=contraintes.charger(id,identite.acteurId());var reseau=reseaux.trouver(p.reseauId()).orElseThrow();
        var adaptateur=new ContexteDeductionR3();
        assertEquals(adaptateur.preparer(p,identite.acteurId(),f,reseau).modele(),adaptateur.preparer(autre,identite.acteurId(),f,reseau).modele());
    }
}
