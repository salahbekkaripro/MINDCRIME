package fr.miage.mindcrime.infrastructure.persistence.chronologies;

import fr.miage.mindcrime.application.chronologies.VerificationEnregistree;
import fr.miage.mindcrime.application.port.chronologies.ReseauLieuxPort;
import fr.miage.mindcrime.application.port.chronologies.VerificationDeplacementPort;
import fr.miage.mindcrime.infrastructure.persistence.SpringDataPartieRepository;
import fr.miage.mindcrime.moteur.chronologies.DeplacementDeclare;
import fr.miage.mindcrime.moteur.chronologies.Liaison;
import fr.miage.mindcrime.moteur.chronologies.ReseauLieux;
import fr.miage.mindcrime.moteur.chronologies.StatutDeplacement;
import fr.miage.mindcrime.moteur.chronologies.Trajet;
import fr.miage.mindcrime.moteur.chronologies.VerificationDeplacement;
import fr.miage.mindcrime.moteur.modele.Lieu;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * Adaptateur JPA des ports D3. Utilise la table commune {@code partie} uniquement pour vérifier
 * l'existence d'une partie ; les tables D3 sont propres au domaine Chronologies.
 */
@Repository
public class ChronologiesPersistanceAdapter implements ReseauLieuxPort, VerificationDeplacementPort {

    private static final String SEPARATEUR_ETAPES = ",";

    private final SpringDataReseauLieuxRepository reseauRepository;
    private final SpringDataVerificationDeplacementRepository verificationRepository;
    private final SpringDataPartieRepository partieRepository;

    public ChronologiesPersistanceAdapter(
            SpringDataReseauLieuxRepository reseauRepository,
            SpringDataVerificationDeplacementRepository verificationRepository,
            SpringDataPartieRepository partieRepository
    ) {
        this.reseauRepository = reseauRepository;
        this.verificationRepository = verificationRepository;
        this.partieRepository = partieRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ReseauLieux> trouver(String reseauId) {
        return reseauRepository.findById(reseauId).map(ChronologiesPersistanceAdapter::versDomaine);
    }

    private static ReseauLieux versDomaine(ReseauLieuxEntity entity) {
        List<Lieu> lieux = entity.getLieux().stream()
                .map(l -> new Lieu(l.getLieuCode(), l.getNom()))
                .toList();
        List<Liaison> liaisons = entity.getLiaisons().stream()
                .map(l -> new Liaison(l.getLieuA(), l.getLieuB(), l.getDureeMinutes()))
                .toList();
        return new ReseauLieux(entity.getId(), entity.getNom(), entity.isComplet(), lieux, liaisons);
    }

    @Override
    public boolean partieExiste(String partieId) {
        return partieRepository.existsById(partieId);
    }

    @Override
    @Transactional
    public VerificationEnregistree enregistrer(
            String partieId,
            String reseauId,
            String suspect,
            DeplacementDeclare deplacement,
            VerificationDeplacement resultat
    ) {
        Trajet trajet = resultat.trajetConnu();
        VerificationDeplacementEntity entity = new VerificationDeplacementEntity(
                partieId,
                reseauId,
                suspect,
                deplacement.lieuDepart(),
                deplacement.heureDepart(),
                deplacement.lieuArrivee(),
                deplacement.heureArrivee(),
                resultat.statut().name(),
                resultat.tempsDisponibleMinutes(),
                trajet == null ? null : String.join(SEPARATEUR_ETAPES, trajet.etapes()),
                trajet == null ? null : trajet.dureeMinutes(),
                resultat.borneInferieureMinutes(),
                resultat.motif(),
                LocalDateTime.now()
        );
        return versDomaine(verificationRepository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VerificationEnregistree> listerParPartie(String partieId) {
        return verificationRepository.findByPartieIdOrderByIdAsc(partieId).stream()
                .map(ChronologiesPersistanceAdapter::versDomaine)
                .toList();
    }

    private static VerificationEnregistree versDomaine(VerificationDeplacementEntity e) {
        Trajet trajet = e.getTrajetConnu() == null ? null : new Trajet(
                Arrays.asList(e.getTrajetConnu().split(SEPARATEUR_ETAPES)),
                e.getDureeTrajetConnu(),
                false
        );
        VerificationDeplacement resultat = new VerificationDeplacement(
                StatutDeplacement.valueOf(e.getStatut()),
                e.getTempsDisponibleMinutes(),
                trajet,
                e.getBorneInferieureMinutes(),
                e.getMotif()
        );
        DeplacementDeclare deplacement = new DeplacementDeclare(
                e.getLieuDepart(), e.getHeureDepart(), e.getLieuArrivee(), e.getHeureArrivee());
        return new VerificationEnregistree(
                e.getId(), e.getPartieId(), e.getReseauId(), e.getSuspect(), deplacement, resultat, e.getCreeLe());
    }
}
