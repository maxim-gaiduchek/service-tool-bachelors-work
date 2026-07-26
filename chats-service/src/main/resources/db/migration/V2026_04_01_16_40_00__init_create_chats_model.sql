create schema if not exists chats;

create table if not exists chat
(
    id                 uuid         not null primary key default gen_random_uuid(),
    created_at         timestamp,
    updated_at         timestamp,

    title              varchar(255),
    type               varchar(255) not null,
    service_request_id bigint,
    closed             boolean      not null,
    last_message_id    uuid
);

create table if not exists chat_member
(
    id                   bigserial not null primary key,
    created_at           timestamp,
    updated_at           timestamp,

    user_id              bigint    not null,
    chat_id              uuid      not null,
    last_seen_message_id uuid,
    last_seen_message_at timestamp
);

create table if not exists message
(
    id               uuid         not null primary key default gen_random_uuid(),
    created_at       timestamp,
    updated_at       timestamp,

    sender_member_id bigint,
    chat_id          uuid         not null,
    type             varchar(255) not null,
    content          text,
    edited_at        timestamp,
    processed        boolean      not null,
    deleted          boolean      not null
);

create table if not exists message_document
(
    id          bigserial not null primary key,
    created_at  timestamp,
    updated_at  timestamp,

    message_id  uuid      not null,
    document_id bigint    not null
);

alter table chat_member
    drop constraint if exists fk_chat_member_chat;
alter table chat_member
    add constraint fk_chat_member_chat
        foreign key (chat_id)
            references chat;

alter table message
    drop constraint if exists fk_message_sender_member;
alter table message
    add constraint fk_message_sender_member
        foreign key (sender_member_id)
            references chat_member;

alter table message
    drop constraint if exists fk_message_chat;
alter table message
    add constraint fk_message_chat
        foreign key (chat_id)
            references chat;

alter table message_document
    drop constraint if exists fk_message_document_message;
alter table message_document
    add constraint fk_message_document_message
        foreign key (message_id)
            references message;

alter table message_document
    drop constraint if exists fk_message_document_document;
alter table message_document
    add constraint fk_message_document_document
        foreign key (document_id)
            references document;

alter table chat_member
    drop constraint if exists uk_chat_member_chat_user;
alter table chat_member
    add constraint uk_chat_member_chat_user
        unique (chat_id, user_id);

alter table message_document
    drop constraint if exists uk_message_document_document;
alter table message_document
    add constraint uk_message_document_document
        unique (document_id);

create index if not exists idx_chat_member_user_id
    on chat_member (user_id);

create index if not exists idx_chat_member_chat_id
    on chat_member (chat_id);

create index if not exists idx_chat_member_user_id_chat_id
    on chat_member (user_id, chat_id);

create index if not exists idx_message_document_message_id
    on message_document (message_id);

create index if not exists idx_message_chat_id_created_at_desc
    on message (chat_id, created_at desc);

create index if not exists idx_message_chat_id_sender_member_id_created_at_desc
    on message (chat_id, sender_member_id, created_at desc);

create index if not exists idx_message_chat_id_created_at_processed_not_deleted
    on message (chat_id, created_at desc)
    where processed = true and deleted = false;
