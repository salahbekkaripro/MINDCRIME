package fr.miage.mindcrime.infrastructure.persistence.chronologies;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SpringDataVerificationDeplacementRepository
        extends JpaRepository<VerificationDeplacementEntity, Long> {

    List<VerificationDeplacementEntity> findByPartieIdOrderByIdAsc(String partieId);
}
