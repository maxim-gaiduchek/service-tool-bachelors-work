create table if not exists public.model
(
    id              bigserial    not null primary key,
    created_at      timestamp,
    updated_at      timestamp,

    name            varchar(255) not null,
    description     text,
    deleted         boolean      not null,
    manufacturer_id bigint       not null
);

alter table public.model
    drop constraint if exists fk_model_manufacturer;
alter table public.model
    add constraint fk_model_manufacturer
        foreign key (manufacturer_id)
            references public.manufacturer;

create unique index if not exists uq_model_manufacturer_id_name
    on public.model (manufacturer_id, lower(name));

alter table public.unit
    add column if not exists model_id bigint;

create temporary table unit_model_source on commit drop as
select u.id                                                         as unit_id,
       u.type                                                       as unit_type,
       u.manufacturer_id                                            as manufacturer_id,
       coalesce(nullif(trim(u.model), ''), 'Model not identified')  as name,
       lower(coalesce(nullif(trim(u.model), ''), 'Model not identified')) as model_key
from public.unit u;

create temporary table unit_model_group on commit drop as
with spellings as (select unit_type,
                          model_key,
                          name,
                          row_number() over (partition by unit_type, model_key
                              order by count(*) desc, min(unit_id)) as position
                   from unit_model_source
                   group by unit_type, model_key, name),
     manufacturers as (select unit_type,
                              model_key,
                              manufacturer_id,
                              row_number() over (partition by unit_type, model_key
                                  order by count(*) desc, manufacturer_id) as position
                       from unit_model_source
                       group by unit_type, model_key, manufacturer_id)
select s.unit_type,
       s.model_key,
       s.name,
       m.manufacturer_id
from spellings s
         join manufacturers m
              on m.unit_type = s.unit_type
                  and m.model_key = s.model_key
                  and m.position = 1
where s.position = 1;

insert into public.model (created_at, updated_at, name, description, deleted, manufacturer_id)
select distinct on (g.manufacturer_id, g.model_key) now(), now(), g.name, null, false, g.manufacturer_id
from unit_model_group g
order by g.manufacturer_id, g.model_key, g.unit_type;

update public.unit u
set model_id = m.id
from unit_model_source s
         join unit_model_group g
              on g.unit_type = s.unit_type
                  and g.model_key = s.model_key
         join public.model m
              on m.manufacturer_id = g.manufacturer_id
                  and lower(m.name) = g.model_key
where u.id = s.unit_id;

drop table if exists unit_model_group;
drop table if exists unit_model_source;

alter table public.unit
    alter column model_id
        set not null;

alter table public.unit
    drop constraint if exists fk_unit_model;
alter table public.unit
    add constraint fk_unit_model
        foreign key (model_id)
            references public.model;

create index if not exists idx_unit_model_id
    on public.unit (model_id);

alter table public.unit
    drop constraint if exists fk_unit_manufacturer;

drop index if exists public.idx_unit_manufacturer_id;

alter table public.unit
    drop column if exists manufacturer_id;

alter table public.unit
    drop column if exists model;
