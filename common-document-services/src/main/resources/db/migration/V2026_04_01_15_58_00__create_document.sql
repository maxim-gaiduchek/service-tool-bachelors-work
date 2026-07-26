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
