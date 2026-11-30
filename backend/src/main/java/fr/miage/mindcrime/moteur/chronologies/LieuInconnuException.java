package fr.miage.mindcrime.moteur.chronologies;

/**
 * Le lieu demandé n'appartient pas au réseau : c'est une erreur de saisie, pas un résultat
 * « non vérifiable ». Hérite d'{@link IllegalArgumentException} pour être traduite en 400 par l'API.
 */
public class LieuInconnuException extends IllegalArgumentException {

    public LieuInconnuException(String reseauId, String lieuId) {
        super("Lieu inconnu dans le reseau " + reseauId + " : " + lieuId);
    }
}
