package fr.miage.mindcrime.infrastructure.persistence.deduction;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

interface DepotAnalyses extends JpaRepository<AnalyseEnregistree, Long> {
    Optional<AnalyseEnregistree> findFirstByPartieIdAndRevisionAndVisibiliteOrderByIdDesc(
            String partieId, long revision, String visibilite);
}
