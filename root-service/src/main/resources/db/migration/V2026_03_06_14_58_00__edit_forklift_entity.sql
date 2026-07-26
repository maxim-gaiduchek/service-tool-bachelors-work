-- unit

create table if not exists unit
(
    id            bigserial    not null primary key,
    created_at    timestamp,
    updated_at    timestamp,

    type          varchar(50)  not null,
    serial_number varchar(255) not null unique,
    description   text,
    deleted       boolean      not null
);

-- migrate forklift

insert into unit (id,
                  type,
                  serial_number,
                  description,
                  deleted)
select id,
       'FORKLIFT',
       serial_number,
       description,
       deleted
from forklift;

alter table forklift
    add column unit_id bigint;

update forklift
set unit_id = id;

alter table forklift
    alter column unit_id
        set not null;

alter table forklift
    drop constraint if exists fk_forklift_unit;
alter table forklift
    add constraint fk_forklift_unit
        foreign key (unit_id)
            references unit;

alter table service_request
    drop constraint if exists fk_service_request_forklift;

alter table forklift
    drop constraint if exists forklift_pkey;

alter table forklift
    add constraint forklift_pkey
        primary key (unit_id);

alter table service_request
    add constraint fk_service_request_forklift
        foreign key (forklift_id)
            references forklift;

alter table forklift
    drop column serial_number;

alter table forklift
    drop column description;

alter table forklift
    drop column deleted;

alter table forklift
    drop column name;

alter table forklift
    drop column id;

-- forklift component

create table if not exists forklift_component
(
    unit_id bigint not null primary key
);

alter table forklift_component
    drop constraint if exists fk_forklift_component_unit;
alter table forklift_component
    add constraint fk_forklift_component_unit
        foreign key (unit_id)
            references unit;

create table if not exists forklift_to_forklift_component
(
    forklift_id           bigint not null,
    forklift_component_id bigint not null,
    primary key (forklift_id, forklift_component_id)
);

alter table forklift_to_forklift_component
    drop constraint if exists fk_forklift_to_forklift_component_forklift;
alter table forklift_to_forklift_component
    add constraint fk_forklift_to_forklift_component_forklift
        foreign key (forklift_id)
            references forklift;

alter table forklift_to_forklift_component
    drop constraint if exists fk_forklift_to_forklift_component_forklift_component;
alter table forklift_to_forklift_component
    add constraint fk_forklift_to_forklift_component_forklift_component
        foreign key (forklift_component_id)
            references forklift_component;
