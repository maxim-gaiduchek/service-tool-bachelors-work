-- units

create table if not exists service_request_to_unit
(
    service_request_id bigint not null,
    unit_id            bigint not null,
    primary key (service_request_id, unit_id)
);

alter table service_request_to_unit
    drop constraint if exists fk_service_request_to_unit_service_request;
alter table service_request_to_unit
    add constraint fk_service_request_to_unit_service_request
        foreign key (service_request_id)
            references service_request;

alter table service_request_to_unit
    drop constraint if exists fk_service_request_to_unit_unit;
alter table service_request_to_unit
    add constraint fk_service_request_to_unit_unit
        foreign key (unit_id)
            references unit;

insert into service_request_to_unit (service_request_id, unit_id)
select sr.id, f.unit_id
from service_request sr
         join forklift f on sr.forklift_id = f.unit_id;

alter table service_request
    drop constraint if exists fk_service_request_forklift;

alter table service_request
    drop column if exists forklift_id;

-- service request

alter table service_request
    add column if not exists created_by_contact_person_id bigint not null default 1;

alter table service_request
    drop constraint if exists fk_service_request_created_by_contact_person;
alter table service_request
    add constraint fk_service_request_created_by_contact_person
        foreign key (created_by_contact_person_id)
            references contact_person;

alter table service_request
    alter column created_by_contact_person_id
        drop default;

alter table service_request
    rename column description to issue_description;

alter table service_request
    add column preferred_execution_date date;

alter table service_request
    add column result_comment text;
