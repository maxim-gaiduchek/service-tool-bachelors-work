package ust.servicetool.service.root.domain.user.service.impl;

import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.services.exception.EntityNotFoundException;
import ust.servicetool.service.root.domain.company.dto.CompanyDto;
import ust.servicetool.service.root.domain.company.service.CompanyService;
import ust.servicetool.service.root.domain.exception.mapper.ErrorParamMapper;
import ust.servicetool.service.root.domain.location.dto.LocationDto;
import ust.servicetool.service.root.domain.location.service.LocationService;
import ust.servicetool.service.root.domain.user.ContactPerson;
import ust.servicetool.service.root.domain.user.dto.ContactPersonSearchResultDto;
import ust.servicetool.service.root.domain.user.dto.CreateContactPersonDto;
import ust.servicetool.service.root.domain.user.dto.UpdateContactPersonDto;
import ust.servicetool.service.root.domain.user.exception.code.ContactPersonExceptionCode;
import ust.servicetool.service.root.domain.user.filter.ContactPersonFilter;
import ust.servicetool.service.root.domain.user.mapper.ContactPersonMapper;
import ust.servicetool.service.root.domain.user.repository.ContactPersonRepository;
import ust.servicetool.service.root.domain.user.service.ContactPersonService;
import ust.servicetool.service.root.domain.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ContactPersonServiceImpl implements ContactPersonService {

    private final ContactPersonRepository contactPersonRepository;
    private final ContactPersonMapper contactPersonMapper;
    private final CompanyService companyService;
    private final ErrorParamMapper errorParamMapper;
    private final LocationService locationService;
    private final UserService userService;

    @Override
    public Optional<ContactPerson> findById(Long id) {
        return contactPersonRepository.findById(id);
    }

    @Override
    public ContactPerson getByIdOrThrow(Long id) {
        return findById(id)
                .orElseThrow(() -> new EntityNotFoundException(ContactPersonExceptionCode.CONTACT_PERSON_DOES_NOT_EXIST,
                        errorParamMapper.mapToParamDto(id)));
    }

    @Override
    public ContactPersonSearchResultDto findAll(ContactPersonFilter filter) {
        var specification = filter.buildSpecification();
        var pageable = filter.buildPageable();
        var page = contactPersonRepository.findAll(specification, pageable);
        return contactPersonMapper.toSearchResultDto(page, pageable.getPageNumber() + 1, page.getTotalPages(),
                page.getTotalElements());
    }

    @Override
    @Transactional
    public ContactPerson create(CreateContactPersonDto contactPersonDto) {
        var contactPerson = contactPersonMapper.toEntity(contactPersonDto);
        enrichWithModels(contactPerson, contactPersonDto);
        contactPerson.setRoles(Set.of(Role.ROLE_COMPANY_CONTACT_PERSON));
        contactPerson.setCurrentRole(Role.ROLE_COMPANY_CONTACT_PERSON);
        var savedContactPerson = contactPersonRepository.save(contactPerson);
        createAuthCredentials(savedContactPerson, contactPersonDto);
        return savedContactPerson;
    }

    @Override
    @Transactional
    public ContactPerson update(Long id, UpdateContactPersonDto contactPersonDto) {
        var contactPerson = getByIdOrThrow(id);
        var oldAuthEnabled = contactPerson.getAuthEnabled();
        contactPersonMapper.update(contactPerson, contactPersonDto);
        enrichWithModels(contactPerson, contactPersonDto);
        var savedContactPerson = contactPersonRepository.save(contactPerson);
        updateAuthCredentials(savedContactPerson, contactPersonDto, oldAuthEnabled);
        return savedContactPerson;
    }

    private void enrichWithModels(ContactPerson contactPerson, CreateContactPersonDto contactPersonDto) {
        enrichWithModels(contactPerson, contactPersonDto.getCompany(), contactPersonDto.getLocations());
    }

    private void enrichWithModels(ContactPerson contactPerson, UpdateContactPersonDto contactPersonDto) {
        enrichWithModels(contactPerson, contactPersonDto.getCompany(), contactPersonDto.getLocations());
    }

    private void enrichWithModels(ContactPerson contactPerson, CompanyDto companyDto, List<LocationDto> locationDtos) {
        var company = companyService.getByIdOrThrow(companyDto.getId());
        var locationIds = CollectionUtils.emptyIfNull(locationDtos).stream()
                .map(LocationDto::getId)
                .collect(Collectors.toSet());
        var locations = locationService.getAllByIdsOrThrow(locationIds);
        contactPerson.setCompany(company);
        contactPerson.getLocations().clear();
        contactPerson.getLocations().addAll(locations);
    }

    private void createAuthCredentials(ContactPerson contactPerson, CreateContactPersonDto contactPersonDto) {
        if (!contactPersonDto.isAuthEnabled()) {
            return;
        }
        userService.createCredentials(contactPerson, true, contactPersonDto.getLogin(),
                contactPersonDto.getPassword(), contactPersonDto.getSendMail(), contactPersonDto.getGeneratePassword());
    }

    private void updateAuthCredentials(ContactPerson contactPerson, UpdateContactPersonDto contactPersonDto,
                                       Boolean oldAuthEnabled) {
        userService.updateCredentials(contactPerson, oldAuthEnabled, contactPersonDto.isAuthEnabled(), contactPersonDto.getLogin(),
                contactPersonDto.getPassword(), contactPersonDto.getGeneratePassword());
    }
}
