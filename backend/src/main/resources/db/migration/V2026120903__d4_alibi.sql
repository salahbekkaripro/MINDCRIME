-- D4-B (mode Alibi) : parties où le joueur incarne le coupable et le détective l'interroge.
-- Indépendant de la table partie : le mode Alibi se joue seul.
CREATE TABLE alibi_partie (
    id VARCHAR(64) PRIMARY KEY,
    suspect_id VARCHAR(32) NOT NULL,
    questions_restantes INT NOT NULL,
    question_courante INT,
    probabilite_demasquer DOUBLE PRECISION NOT NULL,
    statut VARCHAR(16) NOT NULL,
    verdict VARCHAR(300)
);

CREATE TABLE alibi_reponse (
    partie_id VARCHAR(64) NOT NULL REFERENCES alibi_partie(id),
    ordre INT NOT NULL,
    instant_minutes INT NOT NULL,
    lieu VARCHAR(32) NOT NULL,
    PRIMARY KEY (partie_id, ordre)
);
