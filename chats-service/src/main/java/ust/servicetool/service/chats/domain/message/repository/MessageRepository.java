package ust.servicetool.service.chats.domain.message.repository;

import ust.servicetool.service.chats.domain.message.Message;
import ust.servicetool.service.chats.domain.message.projection.ChatUnreadCountProjection;
import ust.servicetool.service.chats.domain.message.projection.MessageSeenByProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.ZonedDateTime;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface MessageRepository extends JpaRepository<Message, UUID> {

    @Query(value = """
        select
            m.id as messageId,
            cm.user_id as userId
        from chats.message m
        join chats.chat_member cm
            on cm.chat_id = m.chat_id
        where m.id in (:messageIds)
          and cm.last_seen_message_at is not null
          and cm.last_seen_message_at >= m.created_at
        """, nativeQuery = true)
    List<MessageSeenByProjection> findSeenByUsers(Collection<UUID> messageIds);

    @Query(value = """
            select history.*
            from (
                     (
                         select m.*
                         from chats.message m
                                  join chats.chat_member cm
                                       on cm.chat_id = m.chat_id
                         where m.processed
                           and m.deleted = false
                           and m.chat_id = :chatId
                           and cm.user_id = :userId
                           and m.created_at <= coalesce(cm.last_seen_message_at, m.created_at)
                         order by m.created_at desc
                         limit :olderMessagesToLoad
                     )
                     union all
                     (
                         select m.*
                         from chats.message m
                                  join chats.chat_member cm
                                       on cm.chat_id = m.chat_id
                         where m.processed
                           and m.deleted = false
                           and m.chat_id = :chatId
                           and cm.user_id = :userId
                           and m.created_at > coalesce(cm.last_seen_message_at, m.created_at)
                         order by m.created_at
                         limit :newerMessagesToLoad
                     )
                 ) as history
            order by history.created_at
            """, nativeQuery = true)
    List<Message> findAllLastReadAndFirstUnread(UUID chatId, Long userId, Long olderMessagesToLoad,
                                                Long newerMessagesToLoad);

    @Query(value = """
            select history.*
            from (
                     select m.*
                     from chats.message m
                              join chats.chat_member cm
                                   on cm.chat_id = m.chat_id
                                  and cm.user_id = :userId
                     where m.processed
                       and m.deleted = false
                       and m.chat_id = :chatId
                       and m.created_at < :offset
                     order by m.created_at desc, m.id desc
                     limit :messagesToLoad
                 ) as history
            order by history.created_at
            """, nativeQuery = true)
    List<Message> findAllOlderMessages(UUID chatId, ZonedDateTime offset, Long userId, Long messagesToLoad);


    @Query(value = """
            select m.*
            from chats.message m
                     join chats.chat_member cm
                          on cm.chat_id = m.chat_id
                         and cm.user_id = :userId
            where m.processed
              and m.deleted = false
              and m.chat_id = :chatId
              and m.created_at > :offset
            order by m.created_at
            limit :messagesToLoad
            """, nativeQuery = true)
    List<Message> findAllNewerMessages(UUID chatId, ZonedDateTime offset, Long userId, Long messagesToLoad);

    @Query("""
            select count(m.id)
            from Message m
                join ChatMember cm on cm.chat = m.chat
            where cm.userId = :userId
              and (m.sender is null or m.sender.userId <> :userId)
              and m.processed = true
              and m.deleted = false
              and (
                  cm.lastSeenMessageAt is null
                  or m.createdAt > cm.lastSeenMessageAt
              )
            """)
    Long countUnreadByUserId(Long userId);

    @Query("""
            select
                m.chat.id as chatId,
                count(m.id) as unreadCount
            from Message m
                join ChatMember cm on cm.chat = m.chat
            where m.chat.id in :chatIds
              and cm.userId = :userId
              and (m.sender is null or m.sender.userId <> :userId)
              and m.processed = true
              and m.deleted = false
              and (
                  cm.lastSeenMessageAt is null
                  or m.createdAt > cm.lastSeenMessageAt
              )
            group by m.chat.id
            """)
    List<ChatUnreadCountProjection> countUnreadByChatIdsAndUserId(Collection<UUID> chatIds, Long userId);
}
