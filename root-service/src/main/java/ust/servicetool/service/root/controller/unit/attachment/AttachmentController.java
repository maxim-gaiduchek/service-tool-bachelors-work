package ust.servicetool.service.root.controller.unit.attachment;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RestController;
import ust.servicetool.service.root.controller.unit.attachment.api.AttachmentApi;
import ust.servicetool.service.root.domain.unit.attachment.assembler.AttachmentDtoAssembler;
import ust.servicetool.service.root.domain.unit.attachment.dto.AttachmentDto;
import ust.servicetool.service.root.domain.unit.attachment.dto.AttachmentSearchRequestDto;
import ust.servicetool.service.root.domain.unit.attachment.dto.AttachmentSearchResultDto;
import ust.servicetool.service.root.domain.unit.attachment.mapper.AttachmentMapper;
import ust.servicetool.service.root.domain.unit.attachment.service.AttachmentService;

@RestController
@RequiredArgsConstructor
public class AttachmentController implements AttachmentApi {

    private final AttachmentService attachmentService;
    private final AttachmentMapper attachmentMapper;
    private final AttachmentDtoAssembler attachmentDtoAssembler;

    @Override
    public AttachmentDto get(Long id) {
        var attachment = attachmentService.getByIdOrThrow(id);
        return attachmentMapper.toDto(attachment);
    }

    @Override
    public AttachmentSearchResultDto search(AttachmentSearchRequestDto searchRequestDto) {
        var filter = attachmentMapper.requestToFilter(searchRequestDto);
        var attachments = attachmentService.findAll(filter);
        return attachmentDtoAssembler.toSearchResultDto(attachments);
    }

    @Override
    public AttachmentDto create(AttachmentDto attachmentDto) {
        var attachment = attachmentService.create(attachmentDto);
        return attachmentMapper.toDto(attachment);
    }

    @Override
    public AttachmentDto update(Long id, AttachmentDto attachmentDto) {
        var attachment = attachmentService.update(id, attachmentDto);
        return attachmentMapper.toDto(attachment);
    }

    @Override
    public void delete(Long id) {
        attachmentService.delete(id);
    }
}
