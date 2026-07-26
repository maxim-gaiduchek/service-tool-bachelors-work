alter table equipment_type
    add column if not exists names jsonb;

alter table equipment_type
    add column if not exists descriptions jsonb;

alter table service_request_status
    add column if not exists names jsonb;

alter table service_request_status
    add column if not exists descriptions jsonb;

alter table service_request_type
    add column if not exists names jsonb;

alter table service_request_type
    add column if not exists descriptions jsonb;

update equipment_type
set names        = jsonb_build_object('EN', name),
    descriptions = case
                       when description is not null
                           then jsonb_build_object('EN', description)
        end;

update service_request_status
set names        = jsonb_build_object('EN', name),
    descriptions = case
                       when description is not null
                           then jsonb_build_object('EN', description)
        end;

update service_request_type
set names        = jsonb_build_object('EN', name),
    descriptions = case
                       when description is not null
                           then jsonb_build_object('EN', description)
        end;

alter table equipment_type
    alter column names
        set not null;

alter table service_request_status
    alter column names
        set not null;

alter table service_request_type
    alter column names
        set not null;

alter table equipment_type
    drop column if exists name;

alter table equipment_type
    drop column if exists description;

alter table service_request_status
    drop column if exists name;

alter table service_request_status
    drop column if exists description;

alter table service_request_type
    drop column if exists name;

alter table service_request_type
    drop column if exists description;
