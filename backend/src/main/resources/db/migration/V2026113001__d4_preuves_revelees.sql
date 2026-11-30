-- Correction d'intégration D4 : une preuve révélée reste connue pour toute la partie.
-- Migration additive : conserver les versions et checksums déjà publiés.
CREATE TABLE interrogatoire_preuve_revelee (
    partie_id VARCHAR(64) NOT NULL REFERENCES partie(id),
    preuve_id VARCHAR(32) NOT NULL,
    PRIMARY KEY (partie_id, preuve_id)
);
