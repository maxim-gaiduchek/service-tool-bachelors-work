alter table company
    add column if not exists registration_number varchar(255) unique;

alter table contract
    add column if not exists contract_number varchar(255) unique;

update contract
set contract_number = id;

alter table contract
    alter column contract_number
        set not null;

update company
set registration_number = null
where trim(registration_number) = '';

create table if not exists custom_field
(
    id          bigserial     not null primary key,
    created_at  timestamp,
    updated_at  timestamp,

    entity_type varchar(50)   not null,
    entity_id   bigint        not null,

    key         varchar(255)  not null,
    value       varchar(1023) not null,
    sort_order  integer       not null
);

create index if not exists idx_custom_field_entity_type_entity_id
    on custom_field (entity_type, entity_id);

create table if not exists custom_field_visible_role
(
    custom_field_id bigint       not null,
    role            varchar(255) not null,
    primary key (custom_field_id, role)
);

alter table custom_field_visible_role
    drop constraint if exists fk_custom_field_visible_role_custom_field;
alter table custom_field_visible_role
    add constraint fk_custom_field_visible_role_custom_field
        foreign key (custom_field_id)
            references custom_field;
