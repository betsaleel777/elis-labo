CREATE TABLE IF NOT EXISTS analyse_requests (
    id                      integer primary key,

    -- Étape 1 : Client et échantillon
    client_uid              text    not null,
    client_label            text,
    contact_uid             text    not null,
    contact_label           text,
    cc_contact_uids         text    not null default('[]'),   -- JSON
    cc_emails               text,
    number_of_samples       integer not null default(1),
    client_sample_id        text,
    primary_sample_uid      text,                    -- non null => sous-échantillon
    composed                integer not null default(0),

    -- Étape 2 : Prélèvement et conservation
    date_sampled            text    not null,        -- ISO-8601 'YYYY-MM-DD'
    sample_point_uid        text,
    sample_point_label      text,
    environmental_conditions text,
    sample_condition_uid    text,
    container_uid           text,
    preservation_uid        text,
    preservation_date       text,
    stored_by_uid           text,
    storage_location_uid    text,

    -- Étape 3 : Analyses
    analysis_service_uids   text    not null default('[]'),   -- JSON
    sample_template_uid     text,
    analysis_profile_uids   text    not null default('[]'),   -- JSON
    analysis_specification_uid text,
    publication_specification_uid text,

    -- Étape 4 : Références et finalisation
    client_order_number     text,
    client_reference        text,
    priority                integer not null default(3),  -- 1=max … 5=min
    exclude_from_invoice    integer not null default(0),
    batch_sub_group_uid     text,
    remarks                 text,
    internal_use            integer not null default(0),

    -- Métadonnées locales
    status                  text    not null default('pending'),  -- pending|synced|error
    remote_uid              text,
    sync_error              text,
    created_at              text    not null default(current_timestamp),
    updated_at              text    not null default(current_timestamp)
);