-- general data

create table if not exists public.manufacturer
(
    id          bigserial    not null primary key,
    created_at  timestamp,
    updated_at  timestamp,

    name        varchar(255) not null,
    description text,
    deleted     boolean      not null
);

create table if not exists public.forklift_class
(
    id              bigserial    not null primary key,
    created_at      timestamp,
    updated_at      timestamp,

    manufacturer_id bigint       not null,

    name            varchar(255) not null,
    class_group     varchar(255) not null,
    description     text,
    deleted         boolean      not null
);

alter table public.forklift_class
    drop constraint if exists fk_forklift_class_manufacturer;
alter table public.forklift_class
    add constraint fk_forklift_class_manufacturer
        foreign key (manufacturer_id)
            references public.manufacturer;

create table if not exists public.service_request_type
(
    id          bigserial    not null primary key,
    created_at  timestamp,
    updated_at  timestamp,

    name        varchar(255) not null,
    description text,
    deleted     boolean      not null
);

create table if not exists public.service_request_status
(
    id           bigserial    not null primary key,
    created_at   timestamp,
    updated_at   timestamp,

    name         varchar(255) not null,
    status_group varchar(255) not null,
    description  text,
    deleted      boolean      not null
);

-- location

create table if not exists public.region
(
    id          bigserial    not null primary key,
    created_at  timestamp,
    updated_at  timestamp,

    name        varchar(255) not null,
    description text,
    deleted     boolean      not null
);

create table if not exists public.location
(
    id          bigserial     not null primary key,
    created_at  timestamp,
    updated_at  timestamp,

    region_id   bigint        not null,

    name        varchar(255)  not null,
    description text,
    address     varchar(1023) not null,
    deleted     boolean       not null
);

create table if not exists public.company
(
    id          bigserial    not null primary key,
    created_at  timestamp,
    updated_at  timestamp,

    location_id bigint       not null,

    name        varchar(255) not null,
    description text,
    deleted     boolean      not null
);

alter table public.location
    drop constraint if exists fk_location_region;
alter table public.location
    add constraint fk_location_region
        foreign key (region_id)
            references public.region;

alter table public.company
    drop constraint if exists fk_company_location;
alter table public.company
    add constraint fk_company_location
        foreign key (location_id)
            references public.location;

-- forklift

create table if not exists public.forklift
(
    id                bigserial     not null primary key,
    created_at        timestamp,
    updated_at        timestamp,

    manufacturer_id   bigint        not null,
    forklift_class_id bigint        not null,
    company_id        bigint,
    location_id       bigint,

    serial_number     varchar(1023) not null,
    name              varchar(255)  not null,
    description       text,
    deleted           boolean       not null
);

alter table public.forklift
    drop constraint if exists fk_forklift_manufacturer;
alter table public.forklift
    add constraint fk_forklift_manufacturer
        foreign key (manufacturer_id)
            references public.manufacturer;

alter table public.forklift
    drop constraint if exists fk_forklift_forklift_class;
alter table public.forklift
    add constraint fk_forklift_forklift_class
        foreign key (forklift_class_id)
            references public.forklift_class;

alter table public.forklift
    drop constraint if exists fk_forklift_company;
alter table public.forklift
    add constraint fk_forklift_company
        foreign key (company_id)
            references public.company;

alter table public.forklift
    drop constraint if exists fk_forklift_location;
alter table public.forklift
    add constraint fk_forklift_location
        foreign key (location_id)
            references public.location;

-- service request

create table if not exists public.service_request
(
    id                        bigserial     not null primary key,
    created_at                timestamp,
    updated_at                timestamp,

    forklift_id               bigint        not null,
    service_request_type_id   bigint        not null,
    service_request_status_id bigint        not null,

    description               text
);

alter table public.service_request
    drop constraint if exists fk_service_request_forklift;
alter table public.service_request
    add constraint fk_service_request_forklift
        foreign key (forklift_id)
            references public.forklift;

alter table public.service_request
    drop constraint if exists fk_service_request_service_request_type;
alter table public.service_request
    add constraint fk_service_request_service_request_type
        foreign key (service_request_type_id)
            references public.service_request_type;

alter table public.service_request
    drop constraint if exists fk_service_request_service_request_status;
alter table public.service_request
    add constraint fk_service_request_service_request_status
        foreign key (service_request_status_id)
            references public.service_request_status;
