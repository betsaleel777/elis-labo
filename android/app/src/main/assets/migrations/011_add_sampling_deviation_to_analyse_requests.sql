-- Colonne nullable : ADD COLUMN n'exige alors aucune valeur par défaut,
-- les lignes existantes prennent NULL.
ALTER TABLE analyse_requests ADD COLUMN sampling_deviation_uid text;
