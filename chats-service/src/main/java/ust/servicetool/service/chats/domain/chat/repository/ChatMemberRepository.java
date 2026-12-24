package ust.servicetool.service.chats.domain.chat.repository;

import ust.servicetool.service.chats.domain.chat.ChatMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface ChatMemberRepository extends JpaRepository<ChatMember, Long> {

    @Query("""
            select cm
            from ChatMember cm
            where cm.chat.id in :chatIds
            """)
    List<ChatMember> findAllByChatIds(Collection<UUID> chatIds);

    @Modifying
    @Transactional
    @Query(value = """
            update chats.chat_member cm
            set last_seen_message_id = (select m.id
                                        from chats.message m
                                        where m.chat_id = :chatId
                                          and m.processed
                                          and m.deleted = false
                                          and m.id <> :messageId
                                          and m.processed_at <= cm.last_seen_message_at
                                        order by m.processed_at desc, m.id desc
                                        limit 1)
            where cm.chat_id = :chatId
              and cm.last_seen_message_id = :messageId
            """, nativeQuery = true)
    void setLastSeenMessageToPreviousMessage(UUID chatId, UUID messageId);
}
