alter table chats.message
    add column if not exists processed boolean;

update chats.message
set processed = processed_at is not null;

alter table chats.message
    alter column processed
        set not null;
