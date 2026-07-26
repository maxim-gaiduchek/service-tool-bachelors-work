create table if not exists contract
(
    id                  bigserial   not null primary key,
    created_at          timestamp,
    updated_at          timestamp,

    ownership_type      varchar(50) not null,
    contract_start_date date        not null,
    contract_end_date   date,

    unit_id             bigint      not null,
    company_id          bigint      not null,
    location_id         bigint      not null
);

alter table contract
    drop constraint if exists fk_contract_unit;
alter table contract
    add constraint fk_contract_unit
        foreign key (unit_id)
            references unit;

alter table contract
    drop constraint if exists fk_contract_company;
alter table contract
    add constraint fk_contract_company
        foreign key (company_id)
            references company;

alter table contract
    drop constraint if exists fk_contract_location;
alter table contract
    add constraint fk_contract_location
        foreign key (location_id)
            references location;
