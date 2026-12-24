package ust.servicetool.service.chats.domain.document.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ust.servicetool.service.chats.domain.document.MessageDocument;
import ust.servicetool.service.chats.domain.document.projection.MessageDocumentsCountProjection;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface MessageDocumentRepository extends JpaRepository<MessageDocument, Long> {

    @Query("""
            select md
            from MessageDocument md
                    left join fetch md.document d
                    left join fetch d.poster
            where md.message.id in :messageIds
            """)
    List<MessageDocument> findAllByMessageIds(Collection<UUID> messageIds);

    @Query("""
            select
                md.message.id as messageId,
                count(md.id) as documentsCount
            from MessageDocument md
            where md.message.id in :messageIds
            group by md.message.id
            """)
    List<MessageDocumentsCountProjection> countByMessageIds(Collection<UUID> messageIds);
}
