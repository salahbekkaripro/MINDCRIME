package fr.miage.mindcrime;
import fr.miage.mindcrime.application.deduction.investigation.*;
import fr.miage.mindcrime.application.port.IdentiteLecteur;
import com.fasterxml.jackson.databind.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import java.util.*;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest(properties={"spring.profiles.active=demo","spring.datasource.url=jdbc:h2:mem:d5r3api;MODE=PostgreSQL;DB_CLOSE_DELAY=-1"})
@AutoConfigureMockMvc
class D5InvestigationApiTest {
 @Autowired MockMvc mvc;
 @Autowired ObjectMapper json;
 @Autowired ServiceInvestigation service;
 @Autowired PortInvestigations depot;
 @Autowired IdentiteLecteur identite;
 @Autowired org.springframework.jdbc.core.JdbcTemplate jdbc;
 private static final String BASE="/api/v1/d5/investigations";
 private JsonNode creer() throws Exception {
  String body=mvc.perform(post(BASE).with(httpBasic("demo","mindcrime-demo")).with(csrf()))
    .andExpect(status().isCreated()).andExpect(header().exists("Location")).andReturn().getResponse().getContentAsString();
  assertFalse(body.contains("resultatPrive"));assertFalse(body.contains("predictions"));assertFalse(body.contains("coupable"));
  return json.readTree(body);
 }
 @Test void parcoursCompletPersisteEtPerimeLeClassement() throws Exception {
  var etat=creer();String url=BASE+"/"+etat.get("id").asText();
  mvc.perform(get(url+"/recommandations").with(httpBasic("demo","mindcrime-demo"))).andExpect(status().isNoContent());
  mvc.perform(post(url+"/recommandations").with(httpBasic("demo","mindcrime-demo")).with(csrf()))
    .andExpect(status().isCreated()).andExpect(jsonPath("$.recommande").value("I-01")).andExpect(jsonPath("$.scores[0].gainBits").value(1.0));
  mvc.perform(get(url+"/recommandations").with(httpBasic("demo","mindcrime-demo"))).andExpect(status().isOk());
  mvc.perform(post(url+"/indices/I-01/examens").with(httpBasic("demo","mindcrime-demo")).with(csrf()))
    .andExpect(status().isOk()).andExpect(jsonPath("$.revision").value(1)).andExpect(jsonPath("$.candidats.length()").value(2));
  mvc.perform(get(url+"/recommandations").with(httpBasic("demo","mindcrime-demo"))).andExpect(status().isNoContent());
  mvc.perform(post(url+"/indices/I-01/examens").with(httpBasic("demo","mindcrime-demo")).with(csrf())).andExpect(jsonPath("$.revision").value(1));
  mvc.perform(post(url+"/indices/I-02/examens").with(httpBasic("demo","mindcrime-demo")).with(csrf()))
    .andExpect(jsonPath("$.candidats.length()").value(1)).andExpect(jsonPath("$.revision").value(2));
  mvc.perform(post(url+"/recommandations").with(httpBasic("demo","mindcrime-demo")).with(csrf())).andExpect(jsonPath("$.statut").value("UN_CANDIDAT"));
  mvc.perform(get(url).with(httpBasic("demo","mindcrime-demo"))).andExpect(jsonPath("$.revision").value(2)).andExpect(jsonPath("$.observations.I-01").exists());
 }
 @Test void authentificationCsrfIsolationEtErreurs() throws Exception {
  mvc.perform(get(BASE+"/"+UUID.randomUUID())).andExpect(status().isUnauthorized());
  mvc.perform(post(BASE).with(csrf())).andExpect(status().isUnauthorized());
  mvc.perform(post(BASE).with(httpBasic("demo","mindcrime-demo"))).andExpect(status().isForbidden());
  String id=creer().get("id").asText();
  mvc.perform(get(BASE+"/"+id).with(user("intrus"))).andExpect(status().isNotFound());
  assertThrows(ServiceInvestigation.Introuvable.class,()->service.consulter(UUID.fromString(id),UUID.randomUUID()));
  mvc.perform(get(BASE+"/"+UUID.randomUUID()).with(httpBasic("demo","mindcrime-demo"))).andExpect(status().isNotFound());
  mvc.perform(get(BASE+"/pas-un-uuid").with(httpBasic("demo","mindcrime-demo"))).andExpect(status().isBadRequest());
  mvc.perform(post(BASE+"/"+id+"/indices/inconnu/examens").with(httpBasic("demo","mindcrime-demo")).with(csrf())).andExpect(status().isNotFound());
  mvc.perform(get(BASE+"/"+id).with(httpBasic("demo","mindcrime-demo"))).andExpect(jsonPath("$.revision").value(0));
 }
 @Test void classementIndependantDuResultatPrive() {
  var e=service.creer(identite.acteurId());
  var premier=service.recommander(e.id(),identite.acteurId());
  for(String prive:List.of("Alice","Bruno","Chloe","David")) {
   jdbc.update("UPDATE d5_investigation SET resultat_prive=? WHERE id=?",prive,e.id().toString());
   assertEquals(premier,service.recommander(e.id(),identite.acteurId()));
  }
 }
 @Test void explicationsReposentUniquementSurLesObservationsEtSurviventALaReprise() throws Exception {
  var e=creer();String id=e.get("id").asText();String url=BASE+"/"+id;
  assertTrue(e.get("eliminations").isEmpty());
  jdbc.update("UPDATE d5_investigation SET resultat_prive=? WHERE id=?","Alice",id);
  String recommandation=mvc.perform(post(url+"/recommandations").with(httpBasic("demo","mindcrime-demo")).with(csrf()))
    .andExpect(jsonPath("$.explication").value(org.hamcrest.Matchers.containsString("4 candidats en 2 groupes de 2 candidats")))
    .andExpect(jsonPath("$.explication").value(org.hamcrest.Matchers.containsString("égalité")))
    .andReturn().getResponse().getContentAsString();
  mvc.perform(get(url+"/recommandations").with(httpBasic("demo","mindcrime-demo")))
    .andExpect(content().json(recommandation));
  String apres=mvc.perform(post(url+"/indices/I-01/examens").with(httpBasic("demo","mindcrime-demo")).with(csrf()))
    .andExpect(jsonPath("$.eliminations.length()").value(2))
    .andExpect(jsonPath("$.eliminations[0].candidat").value("Chloe"))
    .andExpect(jsonPath("$.eliminations[0].indiceId").value("I-01"))
    .andExpect(jsonPath("$.eliminations[0].observation").value("Claire"))
    .andReturn().getResponse().getContentAsString();
  // Ni résultat futur ni prédiction privée ajoutés par l'explication.
  for(String cache:List.of("Cercle","Carré","Petite","Grande","resultatPrive","predictions")) assertFalse(apres.contains(cache));
  mvc.perform(get(url).with(httpBasic("demo","mindcrime-demo"))).andExpect(content().json(apres));
  var finalEtat=json.readTree(mvc.perform(post(url+"/indices/I-02/examens").with(httpBasic("demo","mindcrime-demo")).with(csrf()))
    .andExpect(jsonPath("$.eliminations.length()").value(3)).andReturn().getResponse().getContentAsString());
  var bruno=finalEtat.get("eliminations").get(0);
  assertEquals("Bruno",bruno.get("candidat").asText());assertEquals("I-02",bruno.get("indiceId").asText());
  assertTrue(bruno.get("explication").asText().contains("Bruno est écarté"));
 }
 @Test void catalogueModifieOuPredictionManquanteNeProduitPasDeCertitude() throws Exception {
  var e=service.creer(identite.acteurId());
  jdbc.update("UPDATE d5_investigation SET catalogue=? WHERE id=?","AUTRE_VERSION",e.id().toString());
  mvc.perform(post(BASE+"/"+e.id()+"/recommandations").with(httpBasic("demo","mindcrime-demo")).with(csrf()))
    .andExpect(status().isConflict());
  var incomplet = new CatalogueInvestigation() {
   public String version() { return "INCOMPLET"; }
   public List<String> candidats() { return List.of("Alice","Bruno"); }
   public List<fr.miage.mindcrime.moteur.deduction.investigation.IndiceInvestigation> indices() {
    return List.of(new fr.miage.mindcrime.moteur.deduction.investigation.IndiceInvestigation("I","Trace",Map.of("Alice","Claire")));
   }
  };
  var autreService=new ServiceInvestigation(depot,incomplet);
  var autre=autreService.creer(identite.acteurId());
  jdbc.update("UPDATE d5_investigation SET observations=? WHERE id=?","{\"I\":\"Claire\"}",autre.id().toString());
  assertThrows(ServiceInvestigation.ContexteInvalide.class,()->autreService.recommander(autre.id(),identite.acteurId()));
 }
 @Test void examenConcurrentNeDoublePasLaRevision() throws Exception {
  var e=service.creer(identite.acteurId());
  try(var executor=Executors.newFixedThreadPool(2)) {
   var a=executor.submit(()->service.examiner(e.id(),identite.acteurId(),"I-01"));
   var b=executor.submit(()->service.examiner(e.id(),identite.acteurId(),"I-01"));
   assertEquals(1,a.get(10,TimeUnit.SECONDS).revision());assertEquals(1,b.get(10,TimeUnit.SECONDS).revision());
  }
  assertEquals(1,service.consulter(e.id(),identite.acteurId()).observations().size());
 }
}
