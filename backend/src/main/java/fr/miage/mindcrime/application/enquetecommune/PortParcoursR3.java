package fr.miage.mindcrime.application.enquetecommune;
import java.util.*;
public interface PortParcoursR3 {
    enum Mode { ENQUETE, ALIBI }
    void initialiser(UUID id, Mode mode);
    Mode mode(UUID id);
    boolean estLiee(UUID id);
    Set<String> indices(UUID id);
    void reveler(UUID id, String indice);
    List<Examen> examens(UUID id);
    void examiner(UUID id, Examen examen);
    void conseiller(UUID id, ConseilR3 conseil);
    Optional<ConseilR3> conseil(UUID id, String revision);
    record Examen(String suspect, int instant, String lieu, UUID declaration) { }
}
