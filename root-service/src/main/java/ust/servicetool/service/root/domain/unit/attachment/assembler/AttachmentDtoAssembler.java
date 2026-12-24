package ust.servicetool.service.root.domain.unit.attachment.assembler;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;
import ust.servicetool.common.services.assembler.AbstractDtoAssemblerBuilder;
import ust.servicetool.common.services.domain.BaseEntity;
import ust.servicetool.service.root.domain.customfield.CustomFieldEntityType;
import ust.servicetool.service.root.domain.customfield.dto.CustomFieldDto;
import ust.servicetool.service.root.domain.customfield.service.CustomFieldService;
import ust.servicetool.service.root.domain.unit.attachment.Attachment;
import ust.servicetool.service.root.domain.unit.attachment.dto.AttachmentDto;
import ust.servicetool.service.root.domain.unit.attachment.dto.AttachmentSearchResultDto;
import ust.servicetool.service.root.domain.unit.attachment.mapper.AttachmentMapper;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

@Component
@RequiredArgsConstructor
public class AttachmentDtoAssembler {

    private final AttachmentMapper attachmentMapper;
    private final CustomFieldService customFieldService;

    public AttachmentSearchResultDto toSearchResultDto(Page<Attachment> page) {
        return attachmentSearchResultAssembler(page)
                .withCustomFields()
                .assemble();
    }

    public AttachmentDtoAssemblerBuilder<AttachmentSearchResultDto> attachmentSearchResultAssembler(Page<Attachment> page) {
        return new AttachmentDtoAssemblerBuilder<>(page.getContent(), attachmentDtos -> attachmentMapper.toSearchResultDto(
                attachmentDtos, page.getNumber() + 1, page.getTotalPages(), page.getTotalElements()));
    }

    public class AttachmentDtoAssemblerBuilder<R> extends AbstractDtoAssemblerBuilder<Attachment, AttachmentDto, R> {

        private Map<Long, List<CustomFieldDto>> customFieldsByAttachmentId;

        private AttachmentDtoAssemblerBuilder(Collection<Attachment> attachments, Function<List<AttachmentDto>, R> resultMapper) {
            super(attachments, resultMapper);
        }

        public AttachmentDtoAssemblerBuilder<R> withCustomFields() {
            var attachmentIds = entities.stream()
                    .map(BaseEntity::getId)
                    .toList();
            customFieldsByAttachmentId = customFieldService.findAllByEntityIds(CustomFieldEntityType.UNIT, attachmentIds);
            return this;
        }

        @Override
        protected AttachmentDto assembleDto(Attachment attachment) {
            var attachmentDto = attachmentMapper.toDto(attachment);
            attachmentDto.setCustomFields(getIfLoaded(customFieldsByAttachmentId, attachment.getId(), List.of()));
            return attachmentDto;
        }
    }
}
