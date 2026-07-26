create table if not exists unit_document
(
    id          bigserial    not null primary key,
    created_at  timestamp,
    updated_at  timestamp,

    name        varchar(255) not null,
    description text,
    type        varchar(50)  not null,
    link        varchar(1023),

    unit_id     bigint       not null,
    document_id bigint
);

alter table unit_document
    drop constraint if exists fk_unit_document_unit;
alter table unit_document
    add constraint fk_unit_document_unit
        foreign key (unit_id)
            references unit;

alter table unit_document
    drop constraint if exists fk_unit_document_document;
alter table unit_document
    add constraint fk_unit_document_document
        foreign key (document_id)
            references document;
