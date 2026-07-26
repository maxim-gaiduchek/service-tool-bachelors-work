create table history
(
    id                 bigserial    not null primary key,
    created_at         timestamp,
    updated_at         timestamp,

    entity_id          bigint       not null,
    entity_type        varchar(255) not null,

    linked_entity_id   bigint,
    linked_entity_type varchar(255),

    created_by         bigint not null,

    operation_type     varchar(255) not null,
    action             varchar(255) not null,

    changes            jsonb
);

alter table history
    drop constraint if exists fk_history_created_by_user;
alter table history
    add constraint fk_history_created_by_user
        foreign key (created_by)
            references public.ust_user;
