package fr.miage.mindcrime.moteur.interrogatoire;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Tout ce qu'il faut pour interroger : le plan, le crime (lieu, instant et fenêtre de temps autour),
 * les instants possibles, le pas entre deux instants, les suspects et les preuves.
 */
public record ScenarioInterrogatoire(
        Plan plan,
        String lieuCrime,
        int instantCrime,
        int fenetreCrimeMinutes,
        List<Integer> instants,
        int pasMinutes,
        List<SuspectInterroge> suspects,
        List<Preuve> preuves
) {
    public ScenarioInterrogatoire {
        Objects.requireNonNull(plan, "plan ne peut pas etre null");
        Objects.requireNonNull(lieuCrime, "lieuCrime ne peut pas etre null");
        if (!plan.contient(lieuCrime)) {
            throw new IllegalArgumentException("lieu du crime absent du plan");
        }
        if (fenetreCrimeMinutes < 0) {
            throw new IllegalArgumentException("la fenetre du crime doit etre positive ou nulle");
        }
        if (pasMinutes <= 0) {
            throw new IllegalArgumentException("le pas entre deux instants doit etre positif");
        }
        instants = List.copyOf(Objects.requireNonNull(instants, "instants ne peut pas etre null"));
        suspects = List.copyOf(Objects.requireNonNull(suspects, "suspects ne peut pas etre null"));
        preuves = List.copyOf(Objects.requireNonNull(preuves, "preuves ne peut pas etre null"));
    }

    public Optional<SuspectInterroge> suspect(String id) {
        return suspects.stream().filter(s -> s.id().equals(id)).findFirst();
    }

    public boolean instantValide(int instant) {
        return instants.contains(instant);
    }

    public List<Preuve> preuvesSur(String suspectId) {
        return preuves.stream().filter(p -> p.suspectId().equals(suspectId)).toList();
    }

    /** Affichage d'un instant : 1260 devient « 21h00 ». */
    public static String libelle(int instant) {
        return String.format("%02dh%02d", instant / 60, instant % 60);
    }
}
