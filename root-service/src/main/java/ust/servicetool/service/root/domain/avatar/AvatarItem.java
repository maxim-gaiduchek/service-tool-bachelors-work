package ust.servicetool.service.root.domain.avatar;

import ust.servicetool.common.services.document.domain.document.Document;
import ust.servicetool.common.services.domain.BaseEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Getter
@Setter
@Entity
@Table(name = "avatar_item")
public class AvatarItem extends BaseEntity {

    @Column(name = "avatar_size")
    @Enumerated(EnumType.STRING)
    private AvatarSize avatarSize;
    @ManyToOne
    @JoinColumn(name = "avatar_id")
    private Avatar avatar;
    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "document_id")
    private Document document;
}
