package fr.miage.mindcrime.application.alibi;

/** Le client doit recharger les données visibles avant de demander une nouvelle explication. */
public final class RevisionContraintesDepassee extends IllegalStateException {
    public RevisionContraintesDepassee() {
        super("Les déclarations visibles ont changé ; actualisez-les avant de demander l'explication.");
    }
}
