package fr.miage.mindcrime.application.enqueteur;

import fr.miage.mindcrime.application.port.EnqueteRepositoryPort;
import fr.miage.mindcrime.moteur.modele.Enquete;
import fr.miage.mindcrime.moteur.modele.Suspect;

public class AccuserSuspectUseCase {

    private final EnqueteRepositoryPort repository;

    public AccuserSuspectUseCase(EnqueteRepositoryPort repository) {
        this.repository = repository;
    }

    public ResultatAccusation executer(String partieId, String enqueteId, String suspectId) {
        if (!repository.partieExiste(partieId)) {
            throw new PartieIntrouvableException(partieId);
        }
        Enquete enquete = repository.trouverParIdEtPartie(partieId, enqueteId)
                .orElseThrow(() -> new EnqueteIntrouvableException(enqueteId));

        Suspect suspectAccuse = enquete.suspects().stream()
                .filter(s -> s.id().equals(suspectId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Suspect inconnu dans cette enquete : " + suspectId));

        boolean correct = suspectAccuse.id().equals(enquete.veriteTerrain().coupableId());
        String message = correct
                ? "Accusation exacte : " + suspectAccuse.nom() + " est bien le coupable."
                : "Accusation incorrecte : " + suspectAccuse.nom() + " n'est pas le coupable. Reexaminez les indices visibles.";

        return new ResultatAccusation(
                enquete.id(),
                suspectAccuse.id(),
                suspectAccuse.nom(),
                correct,
                message
        );
    }
}