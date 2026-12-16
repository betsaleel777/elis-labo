CREATE TABLE IF NOT EXISTS analysis_specifications(
   id integer primary key,
   uid text not null unique,
   title text not null,
   description text,
   syncedAt text not null default (current_timestamp)
)
