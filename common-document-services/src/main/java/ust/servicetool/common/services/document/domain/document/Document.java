package ust.servicetool.common.services.document.domain.document;

import ust.servicetool.common.services.domain.BaseEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
@Entity
@Table(name = "document")
public class Document extends BaseEntity {

    @Column(name = "name")
    private String name;
    @Column(name = "file_name")
    private String fileName;
    @Column(name = "size")
    private Long size;
    @Column(name = "document_type")
    @Enumerated(EnumType.STRING)
    private DocumentType documentType;
    @Column(name = "description")
    private String description;
    @Column(name = "access_type")
    @Enumerated(EnumType.STRING)
    private DocumentAccessType accessType;
    @Column(name = "s3_object_name")
    private String s3ObjectName;
    @Column(name = "width")
    private Integer width;
    @Column(name = "height")
    private Integer height;
    @Column(name = "content_type")
    private String contentType;
    @Column(name = "duration")
    private Double duration;
    @Column(name = "s3_upload_id")
    private String s3UploadId;
    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "poster_document_id")
    private Document poster;
}
