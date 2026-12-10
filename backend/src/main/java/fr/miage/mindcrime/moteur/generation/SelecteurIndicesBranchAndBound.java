package fr.miage.mindcrime.moteur.generation;

import fr.miage.mindcrime.moteur.modele.Crime;
import fr.miage.mindcrime.moteur.modele.Indice;
import fr.miage.mindcrime.moteur.modele.NiveauDifficulte;
import fr.miage.mindcrime.moteur.modele.Suspect;
import fr.miage.mindcrime.moteur.modele.TypeIndice;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class SelecteurIndicesBranchAndBound {

    private static final int INF = 1_000_000;

    private final VerificateurUnicite verificateur;

    public SelecteurIndicesBranchAndBound(VerificateurUnicite verificateur) {
        this.verificateur = verificateur;
    }

    public int coutCognitif(Indice indice, Crime crime, Map<String, Set<String>> graphe) {
        int ecart = Math.abs(indice.creneau().ordre() - crime.creneau().ordre());
        if (indice.type() == TypeIndice.ALIBI_CONFIRME && ecart == 0) {
            return 1;
        }
        if (indice.type() == TypeIndice.ABSENCE_LIEU && ecart == 0) {
            return 2;
        }
        if (indice.type() == TypeIndice.PRESENCE_LIEU
                && ecart == 1
                && verificateur.elimineSuspect(indice, crime, graphe)) {
            return 4;
        }
        if (indice.type() == TypeIndice.INDICE_MATERIEL) {
            return 0;
        }
        return 1;
    }

    public ResultatSelection selectionner(
            List<Suspect> suspects,
            Crime crime,
            List<Indice> pool,
            Map<String, Set<String>> graphe,
            String coupableId,
            NiveauDifficulte difficulte,
            int budgetIndicesMax
    ) {
        List<String> innocents = new ArrayList<>();
        Map<String, Integer> indexInnocent = new HashMap<>();
        for (Suspect s : suspects) {
            if (!s.id().equals(coupableId)) {
                indexInnocent.put(s.id(), innocents.size());
                innocents.add(s.id());
            }
        }

        int k = innocents.size();
        int masqueComplet = (1 << k) - 1;

        List<Candidat> candidats = new ArrayList<>();
        for (int i = 0; i < pool.size(); i++) {
            Indice ind = pool.get(i);
            boolean elimine = verificateur.elimineSuspect(ind, crime, graphe);
            if (ind.suspectId().equals(coupableId) && elimine) {
                continue;
            }
            boolean estEliminant = !ind.suspectId().equals(coupableId) && elimine;
            boolean estMateriel = ind.type() == TypeIndice.INDICE_MATERIEL;
            boolean estBruit = !estEliminant && !estMateriel;

            if ((difficulte == NiveauDifficulte.FACILE || difficulte == NiveauDifficulte.MOYEN) && estBruit) {
                continue;
            }
            if (difficulte == NiveauDifficulte.DIFFICILE && estMateriel) {
                continue;
            }

            int masque = estEliminant ? (1 << indexInnocent.get(ind.suspectId())) : 0;
            int masqueType = estEliminant ? bitType(ind.type()) : 0;
            int cout = coutCognitif(ind, crime, graphe);
            candidats.add(new Candidat(i, masque, masqueType, cout, estMateriel, estBruit));
        }

        trierCandidats(candidats, difficulte);

        int m = candidats.size();
        int[] couvertureRestante = new int[m + 1];
        int[] typesRestants = new int[m + 1];
        boolean[] materielRestant = new boolean[m + 1];
        int[] bruitRestant = new int[m + 1];
        int[][] minCout = new int[m + 1][k];
        int[][] maxCout = new int[m + 1][k];

        Arrays.fill(minCout[m], INF);

        for (int i = m - 1; i >= 0; i--) {
            Candidat c = candidats.get(i);
            couvertureRestante[i] = couvertureRestante[i + 1] | c.masqueInnocents();
            typesRestants[i] = typesRestants[i + 1] | c.masqueType();
            materielRestant[i] = materielRestant[i + 1] || c.estMateriel();
            bruitRestant[i] = bruitRestant[i + 1] + (c.estBruit() ? 1 : 0);
            for (int u = 0; u < k; u++) {
                minCout[i][u] = minCout[i + 1][u];
                maxCout[i][u] = maxCout[i + 1][u];
                if (c.masqueInnocents() == (1 << u)) {
                    if (c.cout() < minCout[i][u]) {
                        minCout[i][u] = c.cout();
                    }
                    if (c.cout() > maxCout[i][u]) {
                        maxCout[i][u] = c.cout();
                    }
                }
            }
        }

        int scoreCible = difficulte.scoreCible(k);
        EtatRecherche etat = new EtatRecherche(
                candidats,
                k,
                masqueComplet,
                budgetIndicesMax,
                difficulte,
                scoreCible,
                couvertureRestante,
                typesRestants,
                materielRestant,
                bruitRestant,
                minCout,
                maxCout
        );

        explorer(0, 0, 0, 0, 0, false, new ArrayList<>(), etat);

        if (etat.meilleureSelection == null) {
            return new ResultatSelection(false, List.of(), 0, etat.noeudsExplores, etat.branchesElaguees);
        }

        Set<Integer> choisis = new HashSet<>(etat.meilleureSelection);
        List<Indice> resultat = new ArrayList<>(pool.size());
        for (int i = 0; i < pool.size(); i++) {
            resultat.add(pool.get(i).avecVisibilite(choisis.contains(i)));
        }

        return new ResultatSelection(
                true,
                resultat,
                etat.meilleurScore,
                etat.noeudsExplores,
                etat.branchesElaguees
        );
    }

    private int bitType(TypeIndice type) {
        return switch (type) {
            case ALIBI_CONFIRME -> 1;
            case ABSENCE_LIEU -> 2;
            case PRESENCE_LIEU -> 4;
            case INDICE_MATERIEL -> 0;
        };
    }

    private void trierCandidats(List<Candidat> candidats, NiveauDifficulte difficulte) {
        if (difficulte == NiveauDifficulte.FACILE) {
            candidats.sort((a, b) -> {
                int c = Boolean.compare(b.estMateriel(), a.estMateriel());
                if (c != 0) {
                    return c;
                }
                c = Integer.compare(a.cout(), b.cout());
                return c != 0 ? c : Integer.compare(a.indexOriginal(), b.indexOriginal());
            });
        } else {
            candidats.sort((a, b) -> {
                int c = Boolean.compare(b.masqueInnocents() != 0, a.masqueInnocents() != 0);
                if (c != 0) {
                    return c;
                }
                c = Integer.compare(b.cout(), a.cout());
                return c != 0 ? c : Integer.compare(a.indexOriginal(), b.indexOriginal());
            });
        }
    }

    private void explorer(
            int idx,
            int masque,
            int masqueTypes,
            int nbChoisis,
            int scoreCourant,
            boolean aMateriel,
            List<Integer> courant,
            EtatRecherche etat
    ) {
        etat.noeudsExplores++;

        int manquants = etat.k - Integer.bitCount(masque);
        int resteBudget = etat.budgetIndicesMax - nbChoisis;

        if (manquants > resteBudget) {
            etat.branchesElaguees++;
            return;
        }
        if ((masque | etat.couvertureRestante[idx]) != etat.masqueComplet) {
            etat.branchesElaguees++;
            return;
        }

        if (idx == etat.candidats.size()) {
            if (masque == etat.masqueComplet) {
                int penalite = evaluerPenalite(scoreCourant, aMateriel, masqueTypes, etat.difficulte, etat.scoreCible);
                if (penalite < etat.meilleurePenalite) {
                    etat.meilleurePenalite = penalite;
                    etat.meilleurScore = scoreCourant;
                    etat.meilleureSelection = new ArrayList<>(courant);
                }
            }
            return;
        }

        int borneInfScore = scoreCourant;
        int borneSupScore = scoreCourant;
        for (int u = 0; u < etat.k; u++) {
            if ((masque & (1 << u)) == 0) {
                borneInfScore += etat.minCout[idx][u];
                borneSupScore += etat.maxCout[idx][u];
            }
        }
        if (etat.difficulte == NiveauDifficulte.DIFFICILE) {
            borneSupScore += Math.min(resteBudget - manquants, etat.bruitRestant[idx]);
        }

        boolean peutAvoirMateriel = aMateriel || (etat.materielRestant[idx] && (resteBudget - manquants) >= 1);
        int borneInfPenalite = calculerBorneInferieure(
                borneInfScore,
                borneSupScore,
                peutAvoirMateriel,
                masqueTypes,
                etat.typesRestants[idx],
                manquants,
                etat.difficulte,
                etat.scoreCible
        );

        if (borneInfPenalite >= etat.meilleurePenalite) {
            etat.branchesElaguees++;
            return;
        }

        Candidat c = etat.candidats.get(idx);
        boolean peutPrendre = nbChoisis < etat.budgetIndicesMax;
        if (c.masqueInnocents() != 0 && (masque & c.masqueInnocents()) != 0) {
            peutPrendre = false;
        }
        if (c.estMateriel() && aMateriel) {
            peutPrendre = false;
        }
        if (c.masqueInnocents() == 0 && manquants == resteBudget) {
            peutPrendre = false;
        }

        if (peutPrendre) {
            courant.add(c.indexOriginal());
            explorer(
                    idx + 1,
                    masque | c.masqueInnocents(),
                    masqueTypes | c.masqueType(),
                    nbChoisis + 1,
                    scoreCourant + c.cout(),
                    aMateriel || c.estMateriel(),
                    courant,
                    etat
            );
            courant.remove(courant.size() - 1);
        }

        explorer(idx + 1, masque, masqueTypes, nbChoisis, scoreCourant, aMateriel, courant, etat);
    }

    private int evaluerPenalite(
            int score,
            boolean aMateriel,
            int masqueTypes,
            NiveauDifficulte difficulte,
            int scoreCible
    ) {
        return switch (difficulte) {
            case FACILE -> score * 10 - (aMateriel ? 5 : 0);
            case MOYEN -> Math.abs(score - scoreCible) * 10
                    - Integer.bitCount(masqueTypes) * 3
                    + (aMateriel ? 0 : 2);
            case DIFFICILE -> -score * 10;
        };
    }

    private int calculerBorneInferieure(
            int borneInfScore,
            int borneSupScore,
            boolean peutAvoirMateriel,
            int masqueTypes,
            int typesRestants,
            int manquants,
            NiveauDifficulte difficulte,
            int scoreCible
    ) {
        return switch (difficulte) {
            case FACILE -> borneInfScore * 10 - (peutAvoirMateriel ? 5 : 0);
            case MOYEN -> {
                int distMin = 0;
                if (scoreCible < borneInfScore) {
                    distMin = borneInfScore - scoreCible;
                } else if (scoreCible > borneSupScore) {
                    distMin = scoreCible - borneSupScore;
                }
                int maxTypes = Math.min(
                        Integer.bitCount(masqueTypes | typesRestants),
                        Integer.bitCount(masqueTypes) + manquants
                );
                yield distMin * 10 - maxTypes * 3 + (peutAvoirMateriel ? 0 : 2);
            }
            case DIFFICILE -> -borneSupScore * 10;
        };
    }

    private record Candidat(
            int indexOriginal,
            int masqueInnocents,
            int masqueType,
            int cout,
            boolean estMateriel,
            boolean estBruit
    ) {
    }

    private static final class EtatRecherche {
        final List<Candidat> candidats;
        final int k;
        final int masqueComplet;
        final int budgetIndicesMax;
        final NiveauDifficulte difficulte;
        final int scoreCible;
        final int[] couvertureRestante;
        final int[] typesRestants;
        final boolean[] materielRestant;
        final int[] bruitRestant;
        final int[][] minCout;
        final int[][] maxCout;

        int noeudsExplores = 0;
        int branchesElaguees = 0;
        int meilleurePenalite = Integer.MAX_VALUE;
        int meilleurScore = 0;
        List<Integer> meilleureSelection = null;

        EtatRecherche(
                List<Candidat> candidats,
                int k,
                int masqueComplet,
                int budgetIndicesMax,
                NiveauDifficulte difficulte,
                int scoreCible,
                int[] couvertureRestante,
                int[] typesRestants,
                boolean[] materielRestant,
                int[] bruitRestant,
                int[][] minCout,
                int[][] maxCout
        ) {
            this.candidats = candidats;
            this.k = k;
            this.masqueComplet = masqueComplet;
            this.budgetIndicesMax = budgetIndicesMax;
            this.difficulte = difficulte;
            this.scoreCible = scoreCible;
            this.couvertureRestante = couvertureRestante;
            this.typesRestants = typesRestants;
            this.materielRestant = materielRestant;
            this.bruitRestant = bruitRestant;
            this.minCout = minCout;
            this.maxCout = maxCout;
        }
    }
}