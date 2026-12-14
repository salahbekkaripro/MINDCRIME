package fr.miage.mindcrime;
import fr.miage.mindcrime.application.deduction.investigation.*;
import fr.miage.mindcrime.infrastructure.persistence.deduction.InvestigationsJdbc;
import fr.miage.mindcrime.moteur.deduction.investigation.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.*;
import org.springframework.transaction.support.TransactionTemplate;
import java.nio.file.Path;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
class D5InvestigationPersistenceTest {
 @TempDir Path dossier;
 private InvestigationsJdbc ouvrir(String url) {
  var ds=new DriverManagerDataSource(url,"sa","");
  return new InvestigationsJdbc(new JdbcTemplate(ds),new TransactionTemplate(new DataSourceTransactionManager(ds)),new ObjectMapper());
 }
 @Test void repriseSurDisqueEtRollback() {
  String url="jdbc:h2:file:"+dossier.resolve("investigation")+";MODE=PostgreSQL";
  Flyway.configure().dataSource(url,"sa","").locations("classpath:db/migration").outOfOrder(true).load().migrate();
  var depot=ouvrir(url);var e=new Investigation(UUID.randomUUID(),UUID.randomUUID(),"v1","A",0,Map.of());
  depot.creer(e);
  assertThrows(IllegalStateException.class,()->depot.transaction(e.id(),e.proprietaire(),x->{depot.sauver(x.observer("I","oui"));throw new IllegalStateException();}));
  assertEquals(0,ouvrir(url).transaction(e.id(),e.proprietaire(),Investigation::revision));
  var c=new ClasseurIndices().classer(List.of("A","B"),List.of(new IndiceInvestigation("I","Indice",Map.of("A","oui","B","non"))),true);
  depot.transaction(e.id(),e.proprietaire(),x->{depot.enregistrer(x,c);return null;});
  var rouvert=ouvrir(url);
  assertEquals(c,rouvert.transaction(e.id(),e.proprietaire(),x->rouvert.derniere(x).orElseThrow()));
  rouvert.transaction(e.id(),e.proprietaire(),x->{rouvert.sauver(x.observer("I","oui"));return null;});
  assertTrue(ouvrir(url).transaction(e.id(),e.proprietaire(),x->ouvrir(url).derniere(x)).isEmpty());
 }
}
