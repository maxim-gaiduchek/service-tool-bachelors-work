alter table unit
    add column if not exists contract_id bigint;

update unit u
set contract_id = utc.contract_id
from unit_to_contract utc
where u.id = utc.unit_id;

alter table unit
    drop constraint if exists fk_unit_contract;
alter table unit
    add constraint fk_unit_contract
        foreign key (contract_id)
            references contract;

drop table if exists unit_to_contract;
