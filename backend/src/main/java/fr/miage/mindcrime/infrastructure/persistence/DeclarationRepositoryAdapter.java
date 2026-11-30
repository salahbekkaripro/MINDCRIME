package fr.miage.mindcrime.infrastructure.persistence;

import fr.miage.mindcrime.application.interrogatoire.DeclarationEnregistree;
import fr.miage.mindcrime.application.port.DeclarationRepositoryPort;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.HashSet;
import java.util.function.Supplier;

@Repository
public class DeclarationRepositoryAdapter implements DeclarationRepositoryPort {

    private final SpringDataDeclarationRepository repository;
    private final JdbcTemplate jdbc;

    public DeclarationRepositoryAdapter(SpringDataDeclarationRepository repository, JdbcTemplate jdbc) {
        this.repository = repository;
        this.jdbc = jdbc;
    }

    @Override
    @Transactional
    public <T> T dansTransaction(String partieId, Supplier<T> operation) {
        // La même transaction Spring coordonne JPA et JDBC sur la même source de données.
        jdbc.queryForObject("SELECT id FROM partie WHERE id=? FOR UPDATE", String.class, partieId);
        return operation.get();
    }

    @Override
    public Set<String> preuvesRevelees(String partieId) {
        return new HashSet<>(jdbc.queryForList(
                "SELECT preuve_id FROM interrogatoire_preuve_revelee WHERE partie_id=?", String.class, partieId));
    }

    @Override
    public void revelerPreuves(String partieId, Set<String> preuves) {
        Set<String> connues = preuvesRevelees(partieId);
        for (String preuve : preuves) {
            if (!connues.contains(preuve)) {
                jdbc.update("INSERT INTO interrogatoire_preuve_revelee(partie_id,preuve_id) VALUES (?,?)", partieId, preuve);
            }
        }
    }

    @Override
    @Transactional
    public DeclarationEnregistree enregistrer(String partieId, DeclarationEnregistree declaration) {
        repository.save(new DeclarationEntity(partieId, declaration.suspectId(), declaration.instant(),
                declaration.lieu(), declaration.mensonge(), LocalDateTime.now()));
        return declaration;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeclarationEnregistree> listerParPartie(String partieId) {
        return repository.findByPartieIdOrderByIdAsc(partieId).stream()
                .map(e -> new DeclarationEnregistree(e.getSuspectId(), e.getInstantMinutes(), e.getLieu(), e.isMensonge()))
                .toList();
    }
}
