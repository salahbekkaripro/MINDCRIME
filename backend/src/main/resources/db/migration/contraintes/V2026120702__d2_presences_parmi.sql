-- Extension additive D2-B : les témoignages R2 et leurs migrations restent inchangés.
CREATE TABLE d2_presence_parmi (
    id UUID PRIMARY KEY,
    partie_id UUID NOT NULL REFERENCES d2_dossier(id),
    auteur_id UUID NOT NULL,
    suspect_id UUID NOT NULL,
    instant TIMESTAMP(0) WITH TIME ZONE NOT NULL,
    visibilite VARCHAR(12) NOT NULL DEFAULT 'PUBLIC' CHECK (visibilite IN ('PUBLIC', 'PRIVE')),
    UNIQUE (partie_id, id),
    FOREIGN KEY (partie_id, auteur_id) REFERENCES d2_acteur(partie_id, id),
    FOREIGN KEY (partie_id, suspect_id) REFERENCES d2_acteur(partie_id, id)
);
CREATE TABLE d2_presence_parmi_lieu (
    declaration_id UUID NOT NULL,
    partie_id UUID NOT NULL,
    lieu_id UUID NOT NULL,
    PRIMARY KEY (declaration_id, lieu_id),
    FOREIGN KEY (partie_id, declaration_id) REFERENCES d2_presence_parmi(partie_id, id),
    FOREIGN KEY (partie_id, lieu_id) REFERENCES d2_lieu(partie_id, id)
);
CREATE INDEX d2_presence_parmi_variable ON d2_presence_parmi(partie_id, suspect_id, instant);
