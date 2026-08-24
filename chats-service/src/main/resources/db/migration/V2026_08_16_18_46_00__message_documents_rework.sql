alter table chats.message
    add column if not exists processed_at timestamp;

alter table chats.message_document
    add column if not exists processed boolean not null default true;

alter table chats.message_document
    alter column processed
        drop default;

alter table chats.message_document
    alter column document_id
        drop not null;

update chats.message
set processed_at = created_at
where processed;

alter table chats.message
    drop column if exists processed;
