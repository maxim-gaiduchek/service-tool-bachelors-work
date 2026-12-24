package ust.servicetool.service.chats.domain.message;

import ust.servicetool.common.services.domain.UuidBaseEntity;
import ust.servicetool.service.chats.domain.chat.Chat;
import ust.servicetool.service.chats.domain.chat.ChatMember;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import lombok.experimental.SuperBuilder;
import ust.servicetool.service.chats.domain.document.MessageDocument;

import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
@Entity
@Table(name = "message")
@FieldNameConstants
public class Message extends UuidBaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sender_member_id")
    private ChatMember sender;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chat_id")
    private Chat chat;
    @Column(name = "type")
    @Enumerated(EnumType.STRING)
    private MessageType type;
    @Column(name = "content")
    private String content;
    @OneToMany(mappedBy = "message", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MessageDocument> documents;
    @Column(name = "edited_at")
    private ZonedDateTime editedAt;
    @Column(name = "processed_at")
    private ZonedDateTime processedAt;
    @Column(name = "processed")
    private Boolean processed;
    @Column(name = "deleted")
    private Boolean deleted;

    public List<MessageDocument> getDocuments() {
        if (documents == null) {
            documents = new ArrayList<>();
        }
        return documents;
    }
}
