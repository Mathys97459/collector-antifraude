-- US11 : une analyse (table analyse_prix : « analyse » est un mot réservé de PostgreSQL) par changement de prix reçu. La contrainte d'unicité rend le rejeu sans effet.
CREATE TABLE analyse_prix (
    id            UUID           PRIMARY KEY,
    article_id    UUID           NOT NULL,
    vendeur_id    VARCHAR(64)    NOT NULL,
    ancien_prix   NUMERIC(10, 2) NOT NULL,
    nouveau_prix  NUMERIC(10, 2) NOT NULL,
    variation     NUMERIC(10, 2) NOT NULL,
    suspect       BOOLEAN        NOT NULL,
    motif         VARCHAR(300),
    modifie_le    TIMESTAMP WITH TIME ZONE NOT NULL,
    analyse_le    TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT analyse_prix_unique UNIQUE (article_id, modifie_le)
);
CREATE INDEX analyse_suspect ON analyse_prix (suspect, analyse_le DESC);
CREATE INDEX analyse_article ON analyse_prix (article_id, modifie_le);
