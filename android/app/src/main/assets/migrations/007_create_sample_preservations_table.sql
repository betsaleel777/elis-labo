CREATE TABLE IF NOT EXISTS sample_preservations(
   id integer primary key,
   uid text not null unique,
   title text not null,
   description text,
   syncedAt text not null default (current_timestamp)
)
