package fr.miage.mindcrime.moteur.deduction.investigation;

import java.util.*;

/** Modèle contrefactuel public : aucun coupable réel ni position réelle en entrée. */
public final class ModeleTrajets {
    public record Reseau(List<String> lieux, java.util.function.ToIntBiFunction<String,String> minutes) {
        public Reseau { lieux=List.copyOf(lieux); Objects.requireNonNull(minutes); }
        public int trajet(String a,String b) { return minutes.applyAsInt(a,b); }
    }
    public record Condition(String suspect, int instant, Set<String> lieux, boolean presence) {
        public Condition { lieux = Set.copyOf(lieux); }
    }
    public record Question(String id, String suspect, int instant, double gainBits,
                           Map<String, Double> probabilites) { }
    public record Resultat(boolean exhaustive, List<String> candidats, List<Question> questions, long noeuds) { }
    private static final class Limite extends RuntimeException { }
    private long visites;
    private final long budget;
    public ModeleTrajets(long budget) { this.budget = budget; }

    public Resultat calculer(List<String> suspects, Reseau plan, List<Integer> horaires,
                             String lieuCrime, int instantCrime, List<Condition> conditions) {
        visites = 0;
        if (conditions.stream().anyMatch(c -> !suspects.contains(c.suspect()) || !horaires.contains(c.instant())
                || !plan.lieux().containsAll(c.lieux()))) return new Resultat(false,List.of(),List.of(),0);
        var mondes = new LinkedHashMap<String, Map<String,List<List<String>>>>();
        try {
            for (String coupableSuppose : suspects) {
                var personnes = new LinkedHashMap<String,List<List<String>>>();
                for (String personne : suspects) {
                    var trajets = new ArrayList<List<String>>();
                    enumerer(0, new ArrayList<>(), trajets, personne, coupableSuppose, plan, horaires,
                            lieuCrime, instantCrime, conditions);
                    if (trajets.isEmpty()) break;
                    personnes.put(personne, trajets);
                }
                if (personnes.size() == suspects.size()) mondes.put(coupableSuppose, personnes);
            }
        } catch (Limite ex) { return new Resultat(false,List.of(),List.of(),visites); }
        var questions = new ArrayList<Question>();
        if (mondes.size() > 1) for (String personne : suspects) for (int t = 0; t < horaires.size(); t++) {
            var moyenne = new TreeMap<String,Double>();
            double conditionnelle = 0;
            for (var monde : mondes.values()) {
                var routes = monde.get(personne);
                var distribution = new TreeMap<String,Double>();
                for (var route : routes) distribution.merge(route.get(t), 1.0 / routes.size(), Double::sum);
                conditionnelle += entropie(distribution) / mondes.size();
                distribution.forEach((lieu, proba) -> moyenne.merge(lieu, proba / mondes.size(), Double::sum));
            }
            double gain = Math.max(0, entropie(moyenne) - conditionnelle);
            questions.add(new Question(id(personne,horaires.get(t)),personne,horaires.get(t),gain,
                    Collections.unmodifiableMap(moyenne)));
        }
        questions.sort(Comparator.comparingDouble(Question::gainBits).reversed().thenComparing(Question::id));
        return new Resultat(true,List.copyOf(mondes.keySet()),List.copyOf(questions),visites);
    }
    public static String id(String suspect, int instant) { return "VERIF-" + suspect + "-" + instant; }
    private void enumerer(int t, List<String> chemin, List<List<String>> routes, String personne,
                          String hypothese, Reseau plan, List<Integer> horaires, String crime, int instantCrime,
                          List<Condition> conditions) {
        if (++visites > budget || Thread.currentThread().isInterrupted()) throw new Limite();
        if (t == horaires.size()) { routes.add(List.copyOf(chemin)); return; }
        int instant = horaires.get(t);
        for (String lieu : plan.lieux()) {
            if (instant == instantCrime && (personne.equals(hypothese) != lieu.equals(crime))) continue;
            if (t > 0 && plan.trajet(chemin.getLast(),lieu) > instant - horaires.get(t-1)) continue;
            boolean accepte = true;
            for (var c : conditions) if (c.suspect().equals(personne) && c.instant() == instant
                    && c.presence() != c.lieux().contains(lieu)) { accepte=false; break; }
            if (!accepte) continue;
            chemin.add(lieu);
            enumerer(t+1,chemin,routes,personne,hypothese,plan,horaires,crime,instantCrime,conditions);
            chemin.removeLast();
        }
    }
    private static double entropie(Map<String,Double> distribution) {
        return distribution.values().stream().filter(p -> p > 0).mapToDouble(p -> -p * Math.log(p) / Math.log(2)).sum();
    }
}
