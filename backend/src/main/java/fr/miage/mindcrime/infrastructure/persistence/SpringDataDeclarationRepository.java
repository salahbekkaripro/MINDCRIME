package fr.miage.mindcrime.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SpringDataDeclarationRepository extends JpaRepository<DeclarationEntity, Long> {

    List<DeclarationEntity> findByPartieIdOrderByIdAsc(String partieId);
}
