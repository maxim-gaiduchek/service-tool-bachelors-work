alter table security.user_auth
    alter column login
        drop not null;

alter table security.user_auth
    add column if not exists auth_enabled boolean not null default true;

alter table security.user_auth
    alter column auth_enabled
        drop default;
