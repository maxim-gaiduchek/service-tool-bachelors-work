create index if not exists idx_message_chat_id_processed_at_processed_not_deleted
    on chats.message (chat_id, processed_at desc, id desc)
    where processed = true and deleted = false;
