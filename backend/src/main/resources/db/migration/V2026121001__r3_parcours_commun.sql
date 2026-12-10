CREATE TABLE jeu_r3 (
    partie_id VARCHAR(64) PRIMARY KEY REFERENCES jeu_partie(partie_id),
    mode_jeu VARCHAR(16) NOT NULL CHECK (mode_jeu IN ('ENQUETE', 'ALIBI'))
);
CREATE TABLE jeu_indice_revele (
    partie_id VARCHAR(64) NOT NULL REFERENCES jeu_r3(partie_id),
    indice_id VARCHAR(64) NOT NULL,
    PRIMARY KEY (partie_id, indice_id)
);
CREATE TABLE jeu_examen (
    partie_id VARCHAR(64) NOT NULL REFERENCES jeu_r3(partie_id),
    suspect_id VARCHAR(32) NOT NULL,
    instant_minutes INT NOT NULL,
    lieu_id VARCHAR(32) NOT NULL,
    declaration_id UUID NOT NULL,
    PRIMARY KEY (partie_id, suspect_id, instant_minutes)
);
CREATE TABLE jeu_conseil (
    partie_id VARCHAR(64) PRIMARY KEY REFERENCES jeu_r3(partie_id),
    revision VARCHAR(128) NOT NULL,
    contenu TEXT NOT NULL
);
