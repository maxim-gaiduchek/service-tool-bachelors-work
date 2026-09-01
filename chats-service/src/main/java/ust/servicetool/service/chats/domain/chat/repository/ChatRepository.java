package ust.servicetool.service.chats.domain.chat.repository;

import ust.servicetool.service.chats.domain.chat.Chat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ChatRepository extends JpaRepository<Chat, UUID> {

    Optional<Chat> findByServiceRequestId(Long serviceRequestId);

    @Query("""
            select c
            from Chat c
                    join c.members cm
            where cm.userId = :userId
            """)
    List<Chat> findAllByMemberUserId(Long userId);

    @Query("""
            select 1
            from Chat c
            where c.id not in (select c1.id
                               from Chat c1
                                        join c1.members c1m
                               where c1m.userId not in (:chatMemberUserIds))
            """)
    boolean existsByMembers(Collection<Long> chatMemberUserIds);

    boolean existsByServiceRequestId(Long serviceRequestId);

    @Modifying
    @Transactional
    @Query(value = """
            update chats.chat c
            set last_message_id = (select m.id
                                   from chats.message m
                                   where m.chat_id = :chatId
                                     and m.processed
                                     and m.processed_at < (select m2.processed_at
                                                           from chats.message m2
                                                           where m2.id = :messageId
                                                             and m2.processed)
                                   order by m.processed_at desc, m.id desc
                                   limit 1)
            where c.id = :chatId
              and c.last_message_id = :messageId
            """, nativeQuery = true)
    void setLastReadMessageToPreLastRead(UUID chatId, UUID messageId);
}
