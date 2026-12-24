create table if not exists user_registration_token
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

alter table user_registration_token
    drop constraint if exists fk_user_registration_token_user_auth;
alter table user_registration_token
    add constraint fk_user_registration_token_user_auth
        foreign key (user_auth_id)
            references user_auth;
