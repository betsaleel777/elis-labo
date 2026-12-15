CREATE TABLE IF NOT EXISTS sampling_deviations(
   id integer primary key,
   uid text not null unique,
   title text not null,
   description text,
   syncedAt text not null default (current_timestamp)
)
