create table if not exists public.ust_user
(
    id          bigserial     not null primary key,
    created_at  timestamp,
    updated_at  timestamp,

    first_name  varchar(1023) not null,
    last_name   varchar(1023) not null,
    middle_name varchar(1023),
    email       varchar(1023) not null,
    phone       varchar(1023) not null
);

create table if not exists public.user_role
(
    user_id bigserial    not null,
    role    varchar(255) not null,
    primary key (user_id, role)
);

alter table user_role
    drop constraint if exists fk_user_role_user;
alter table user_role
    add constraint fk_user_role_user
        foreign key (user_id)
            references ust_user;
