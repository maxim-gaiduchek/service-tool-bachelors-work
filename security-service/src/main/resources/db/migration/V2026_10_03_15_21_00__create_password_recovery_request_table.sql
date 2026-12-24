create table if not exists password_recovery_token
(
    id           bigserial    not null primary key,
    created_at   timestamp,
    updated_at   timestamp,

    token_hash   varchar(255) not null,
    expires_at   timestamp    not null,
    used         boolean      not null,
    user_auth_id bigint       not null,

    version      bigint       not null
);

alter table password_recovery_token
    drop constraint if exists fk_password_recovery_token_user_auth;
alter table password_recovery_token
    add constraint fk_password_recovery_token_user_auth
        foreign key (user_auth_id)
            references user_auth;

alter table user_auth
    add column if not exists email text unique;

update user_auth
set email = login
where email is null;

alter table user_auth
    alter column email set not null;

alter table user_auth
    add constraint uk_user_auth_login
        unique (login);
