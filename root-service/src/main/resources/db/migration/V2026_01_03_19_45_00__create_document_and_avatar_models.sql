create table if not exists document
(
    id             bigserial     not null primary key,
    created_at     timestamp,
    updated_at     timestamp,

    name           varchar(255)  not null,
    file_name      varchar(1023) not null,
    size           bigint        not null,
    document_type  varchar(255)  not null,
    description    varchar(1023),
    access_type    varchar(255)  not null,
    s3_object_name varchar(1023) not null,
    width          integer,
    height         integer
);

create table if not exists avatar
(
    id         bigserial not null primary key,
    created_at timestamp,
    updated_at timestamp,

    user_id    bigint    not null
);

create table if not exists avatar_item
(
    id          bigserial    not null primary key,
    created_at  timestamp,
    updated_at  timestamp,

    avatar_size varchar(255) not null,

    avatar_id   bigint       not null,
    document_id bigint       not null
);

alter table avatar
    drop constraint if exists fk_avatar_user;
alter table avatar
    add constraint fk_avatar_user
        foreign key (user_id)
            references ust_user;

alter table avatar_item
    drop constraint if exists fk_avatar_item_avatar;
alter table avatar_item
    add constraint fk_avatar_item_avatar
        foreign key (avatar_id)
            references avatar;

alter table avatar_item
    drop constraint if exists fk_avatar_item_document;
alter table avatar_item
    add constraint fk_avatar_item_document
        foreign key (document_id)
            references document;
