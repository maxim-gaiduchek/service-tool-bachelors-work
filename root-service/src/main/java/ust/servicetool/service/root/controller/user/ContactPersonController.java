package ust.servicetool.service.root.controller.user;

import ust.servicetool.service.root.controller.user.api.ContactPersonApi;
import ust.servicetool.service.root.domain.user.dto.ContactPersonDto;
import ust.servicetool.service.root.domain.user.dto.ContactPersonSearchRequestDto;
import ust.servicetool.service.root.domain.user.dto.ContactPersonSearchResultDto;
import ust.servicetool.service.root.domain.user.dto.CreateContactPersonDto;
import ust.servicetool.service.root.domain.user.dto.UpdateContactPersonDto;
import ust.servicetool.service.root.domain.user.mapper.ContactPersonMapper;
import ust.servicetool.service.root.domain.user.service.ContactPersonService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class ContactPersonController implements ContactPersonApi {

    private final ContactPersonService contactPersonService;
    private final ContactPersonMapper contactPersonMapper;

    @Override
    public ContactPersonDto get(Long id) {
        var contactPerson = contactPersonService.getByIdOrThrow(id);
        return contactPersonMapper.toDtoWithAuthEnabled(contactPerson); // TODO toDto
    }

    @Override
    public ContactPersonSearchResultDto search(ContactPersonSearchRequestDto searchRequestDto) {
        var filter = contactPersonMapper.requestToFilter(searchRequestDto);
        return contactPersonService.findAll(filter);
    }

    @Override
    public ContactPersonDto create(CreateContactPersonDto contactPersonDto) {
        var contactPerson = contactPersonService.create(contactPersonDto);
        return contactPersonMapper.toDtoWithAuthEnabled(contactPerson);
    }

    @Override
    public ContactPersonDto update(Long id, UpdateContactPersonDto contactPersonDto) {
        var contactPerson = contactPersonService.update(id, contactPersonDto);
        return contactPersonMapper.toDtoWithAuthEnabled(contactPerson);
    }

    @Override
    public void delete(Long id) {
        contactPersonService.delete(id);
    }
}
