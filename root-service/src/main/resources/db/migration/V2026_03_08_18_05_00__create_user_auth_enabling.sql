alter table ust_user
    add column if not exists auth_enabled boolean not null default true;

alter table ust_user
    alter column auth_enabled
        drop default;
