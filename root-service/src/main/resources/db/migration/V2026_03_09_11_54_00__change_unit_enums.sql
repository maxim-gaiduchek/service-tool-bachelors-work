alter table manufacturer
    add column if not exists unit_type varchar(50) not null default 'FORKLIFT';

alter table manufacturer
    alter column unit_type
        drop default;

create table if not exists public.equipment_type
(
    id          bigserial    not null primary key,
    created_at  timestamp,
    updated_at  timestamp,

    name        varchar(255) not null,
    unit_type   varchar(50)  not null,
    description text,
    deleted     boolean      not null
);

insert into public.equipment_type (created_at, updated_at, name, unit_type, description, deleted)
values (now(), now(), 'Default Forklift', 'FORKLIFT',
        'Default equipment type for forklift', false);

insert into public.equipment_type (created_at, updated_at, name, unit_type, description, deleted)
values (now(), now(), 'Default Forklift Component', 'FORKLIFT_COMPONENT',
        'Default equipment type for forklift component', false);

alter table unit
    add column if not exists manufacturer_new_id bigint;

alter table unit
    add column if not exists equipment_type_id bigint;

update unit u
set manufacturer_new_id = (select f.manufacturer_id
                           from forklift f
                           where f.unit_id = u.id),
    equipment_type_id   = (select max(e.id)
                           from equipment_type e
                           where e.unit_type = 'FORKLIFT')
where u.type = 'FORKLIFT';

alter table public.forklift
    drop constraint if exists fk_forklift_manufacturer;

alter table forklift
    drop column if exists manufacturer_id;

alter table unit
    rename column manufacturer_new_id to manufacturer_id;

alter table public.unit
    drop constraint if exists fk_unit_manufacturer;
alter table public.unit
    add constraint fk_unit_manufacturer
        foreign key (manufacturer_id)
            references public.manufacturer;

alter table public.unit
    drop constraint if exists fk_unit_equipment_type;
alter table public.unit
    add constraint fk_unit_equipment_type
        foreign key (equipment_type_id)
            references public.equipment_type;

alter table unit
    alter column manufacturer_id
        set not null;

alter table unit
    alter column equipment_type_id
        set not null;

alter table public.forklift
    drop constraint if exists fk_forklift_forklift_class;

drop table if exists forklift_class;

-- unit and forklift updates

alter table unit
    add column if not exists model varchar(255) not null default 'Model not identified';

alter table unit
    alter column model
        drop default;

alter table unit
    add column if not exists year_of_production integer not null default 1000;

alter table unit
    alter column year_of_production
        drop default;

alter table forklift
    add column if not exists operating_hours numeric(10, 3) not null default 0;

alter table forklift
    alter column operating_hours
        drop default;
