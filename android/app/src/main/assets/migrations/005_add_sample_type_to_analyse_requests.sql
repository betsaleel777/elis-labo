-- SQLite n'accepte qu'une seule colonne par ALTER TABLE, d'où les deux instructions.
--
-- `not null default('')` : ALTER TABLE ADD COLUMN exige une valeur par défaut pour
-- une colonne non nulle, puisqu'il faut bien remplir les lignes existantes.
ALTER TABLE analyse_requests ADD COLUMN sample_type_uid text not null default('');
ALTER TABLE analyse_requests ADD COLUMN sample_type_label text;
