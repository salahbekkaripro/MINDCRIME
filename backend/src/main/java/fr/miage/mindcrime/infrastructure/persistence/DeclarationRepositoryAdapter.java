package fr.miage.mindcrime.infrastructure.persistence;

import fr.miage.mindcrime.application.interrogatoire.DeclarationEnregistree;
import fr.miage.mindcrime.application.port.DeclarationRepositoryPort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public class DeclarationRepositoryAdapter implements DeclarationRepositoryPort {

    private final SpringDataDeclarationRepository repository;

    public DeclarationRepositoryAdapter(SpringDataDeclarationRepository repository) {
        this.repository = repository;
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
