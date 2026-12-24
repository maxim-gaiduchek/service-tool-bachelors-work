package ust.servicetool.service.root.domain.user.service;

import ust.servicetool.service.root.domain.user.ContactPerson;
import ust.servicetool.service.root.domain.user.dto.ContactPersonSearchResultDto;
import ust.servicetool.service.root.domain.user.dto.CreateContactPersonDto;
import ust.servicetool.service.root.domain.user.dto.UpdateContactPersonDto;
import ust.servicetool.service.root.domain.user.filter.ContactPersonFilter;

import java.util.Optional;

public interface ContactPersonService {

    Optional<ContactPerson> findById(Long id);

    ContactPerson getByIdOrThrow(Long id);

    ContactPersonSearchResultDto findAll(ContactPersonFilter filter);

    ContactPerson create(CreateContactPersonDto contactPersonDto);

    ContactPerson update(Long id, UpdateContactPersonDto contactPersonDto);

    void delete(Long id);
}
