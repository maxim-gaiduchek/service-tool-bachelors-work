package ust.servicetool.service.chats.domain.chat;

import ust.servicetool.common.services.domain.UuidBaseEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import lombok.experimental.SuperBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
@Entity
@Table(name = "chat")
@FieldNameConstants
public class Chat extends UuidBaseEntity {

    @Column(name = "title")
    private String title;
    @Column(name = "type")
    @Enumerated(EnumType.STRING)
    private ChatType type;
    @Column(name = "service_request_id")
    private Long serviceRequestId;
    @OneToMany(mappedBy = "chat", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ChatMember> members;
    @Column(name = "closed")
    private Boolean closed;
    @Column(name = "last_message_id")
    private UUID lastMessageId;

    public List<ChatMember> getMembers() {
        if (members == null) {
            members = new ArrayList<>();
        }
        return members;
    }
}
