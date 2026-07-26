package ust.servicetool.service.chats.domain.chat.repository;

import ust.servicetool.service.chats.domain.chat.ChatMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public interface ChatMemberRepository extends JpaRepository<ChatMember, Long> {

    @Modifying
    @Transactional
    @Query(value = """
            update chats.chat_member cm
            set last_seen_message_id = (select m.id
                                        from chats.message m
                                        where m.chat_id = :chatId
                                          and m.created_at < (select m2.created_at
                                                              from chats.message m2
                                                              where m2.id = cm.last_seen_message_id)
                                        order by m.created_at desc
                                        limit 1)
            where cm.chat_id = :chatId
              and cm.last_seen_message_id = :messageId
            """, nativeQuery = true)
    void setLastReadMessageToPreLastRead(UUID chatId, UUID messageId);
}
