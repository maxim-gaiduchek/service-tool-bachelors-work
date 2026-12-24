-- refresh session

create table if not exists refresh_session
(
    id            bigserial not null primary key,
    created_at    timestamp,
    updated_at    timestamp,

    user_id       bigint    not null,
    expires_at    timestamp not null,
    revoked_at    timestamp,
    revoke_reason varchar(50),

    version       bigint    not null
);

create index if not exists idx_refresh_session_user_id
    on refresh_session (user_id);

-- refresh token

create table if not exists refresh_token
(
    id                           bigserial   not null primary key,
    created_at                   timestamp,
    updated_at                   timestamp,

    session_id                   bigint      not null,
    token_hash                   varchar(64) not null unique,
    expires_at                   timestamp   not null,
    used_at                      timestamp,
    revoked_at                   timestamp,
    replaced_by_refresh_token_id bigint unique,

    version                      bigint      not null

    /*constraint uq_refresh_token_hash
        unique (token_hash),

    constraint uq_refresh_token_replaced_by
        unique (replaced_by_id)*/
);

alter table refresh_token
    drop constraint if exists fk_refresh_token_session;
alter table refresh_token
    add constraint fk_refresh_token_session
        foreign key (session_id)
            references refresh_session;

alter table refresh_token
    drop constraint if exists fk_refresh_token_replaced_by;
alter table refresh_token
    add constraint fk_refresh_token_replaced_by
        foreign key (replaced_by_refresh_token_id)
            references refresh_token;

create index if not exists idx_refresh_token_session_id
    on refresh_token (session_id);
