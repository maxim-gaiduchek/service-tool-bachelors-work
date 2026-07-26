-- create new connections

create table if not exists unit_to_location
(
    unit_id     bigint not null,
    location_id bigint not null,
    primary key (unit_id, location_id)
);

create table if not exists unit_to_contract
(
    unit_id     bigint not null,
    contract_id bigint not null,
    primary key (unit_id, contract_id)
);

alter table unit_to_location
    drop constraint if exists fk_unit_to_location_unit;
alter table unit_to_location
    add constraint fk_unit_to_location_unit
        foreign key (unit_id)
            references unit;

alter table unit_to_location
    drop constraint if exists fk_unit_to_location_location;
alter table unit_to_location
    add constraint fk_unit_to_location_location
        foreign key (location_id)
            references location;

alter table unit_to_contract
    drop constraint if exists fk_unit_to_contract_unit;
alter table unit_to_contract
    add constraint fk_unit_to_contract_unit
        foreign key (unit_id)
            references unit;

alter table unit_to_contract
    drop constraint if exists fk_unit_to_contract_contract;
alter table unit_to_contract
    add constraint fk_unit_to_contract_contract
        foreign key (contract_id)
            references contract;

alter table contract
    add column if not exists description text;

alter table location
    add column if not exists company_id bigint;

alter table location
    drop constraint if exists fk_location_company;
alter table location
    add constraint fk_location_company
        foreign key (company_id)
            references company;

-- migrate

insert into unit_to_location (unit_id, location_id)
select u.id, coalesce(c.location_id, 1)
from unit u
         left join lateral (
    select c.location_id
    from public.contract c
    where c.unit_id = u.id
      and c.contract_start_date <= current_date
      and (c.contract_end_date is null or current_date <= c.contract_end_date)
    order by c.contract_start_date desc, c.id desc
    limit 1
    ) c on true
         left join unit_to_location utl on u.id = utl.unit_id
where utl.unit_id is null;

insert into unit_to_contract (unit_id, contract_id)
select u.id, c.id
from unit u
         join lateral (
    select c.id
    from public.contract c
    where c.unit_id = u.id
      and c.contract_start_date <= current_date
      and (c.contract_end_date is null or current_date <= c.contract_end_date)
    order by c.contract_start_date desc, c.id desc
    limit 1
    ) c on true
         left join unit_to_contract utc on u.id = utc.unit_id
where utc.unit_id is null;

-- drop

alter table contract
    drop constraint if exists fk_contract_location;

alter table contract
    drop constraint if exists fk_contract_unit;

alter table contract
    drop column if exists location_id;

alter table contract
    drop column if exists unit_id;
