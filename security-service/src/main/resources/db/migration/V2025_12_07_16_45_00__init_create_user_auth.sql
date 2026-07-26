create schema if not exists security;

create table if not exists security.user_auth
(
    id         bigserial    not null primary key,
    created_at timestamp,
    updated_at timestamp,

    user_id    bigint       not null,

    login      varchar(255) not null,
    password   varchar(255)
);
