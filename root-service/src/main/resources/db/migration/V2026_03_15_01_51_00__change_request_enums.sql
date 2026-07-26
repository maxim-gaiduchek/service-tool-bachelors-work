alter table service_request_type
    add column if not exists is_emergency boolean not null default false;

alter table service_request_type
    alter column is_emergency
        drop default;

alter table service_request_status
    add column if not exists is_default boolean not null default false;

alter table service_request_status
    alter column is_default
        drop default;

alter table service_request_status
    add column if not exists is_emergency boolean not null default false;

alter table service_request_status
    alter column is_emergency
        drop default;

update service_request_status srs
set is_default   = true,
    is_emergency = true
where srs.id = (select max(srs2.id)
                from service_request_status srs2
                where srs2.status_group = 'PENDING');
