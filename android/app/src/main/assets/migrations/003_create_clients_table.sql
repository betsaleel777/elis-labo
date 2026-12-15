CREATE TABLE IF NOT EXISTS clients(
    id integer primary key,
    uid text not null unique,
    title text not null,
    email text,
    syncedAt text not null default (current_timestamp)
)