package ust.servicetool.service.root.domain.user.service.impl;

import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.security.domain.user.dto.UserCredentialsDto;
import ust.servicetool.common.services.exception.EntityNotFoundException;
import ust.servicetool.common.services.exception.ValidationException;
import ust.servicetool.service.root.domain.company.Company;
import ust.servicetool.service.root.domain.company.dto.CompanyDto;
import ust.servicetool.service.root.domain.company.service.CompanyService;
import ust.servicetool.service.root.domain.customfield.CustomFieldEntityType;
import ust.servicetool.service.root.domain.customfield.service.CustomFieldUpdateService;
import ust.servicetool.service.root.domain.exception.mapper.ErrorParamMapper;
import ust.servicetool.service.root.domain.location.Location;
import ust.servicetool.service.root.domain.location.dto.LocationDto;
import ust.servicetool.service.root.domain.location.exception.code.LocationExceptionCode;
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
import ust.servicetool.service.root.domain.user.service.UserHistoryService;
import ust.servicetool.service.root.domain.user.service.UserService;

import java.util.List;
import java.util.Objects;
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
    private final UserHistoryService userHistoryService;
    private final CustomFieldUpdateService customFieldUpdateService;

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
        var specification = filter.buildSpecificationWithSort();
        var pageable = filter.buildPageable();
        var page = contactPersonRepository.findAll(specification, pageable);
        return contactPersonMapper.toSearchResultDto(page, pageable.getPageNumber() + 1, page.getTotalPages(),
                page.getTotalElements());
    }

    @Override
    @Transactional
    public ContactPerson create(CreateContactPersonDto contactPersonDto) {
        var credentialsDto = contactPersonDto.getCredentials();
        var authEnabled = fetchAuthEnabled(credentialsDto);
        var contactPerson = contactPersonMapper.toEntity(contactPersonDto, authEnabled); // TODO save auth enabled there?
        enrichWithModels(contactPerson, contactPersonDto);
        contactPerson.setRoles(Set.of(Role.ROLE_COMPANY_CONTACT_PERSON));
        contactPerson.setCurrentRole(Role.ROLE_COMPANY_CONTACT_PERSON);
        var savedContactPerson = contactPersonRepository.save(contactPerson);
        userHistoryService.createHistoryForNewUser(savedContactPerson);
        customFieldUpdateService.updateIfSpecified(CustomFieldEntityType.USER, savedContactPerson,
                contactPersonDto.getCustomFields());
        contactPersonRepository.flush();
        userService.createCredentials(contactPerson, credentialsDto);
        return savedContactPerson;
    }

    @Override
    @Transactional
    public ContactPerson update(Long id, UpdateContactPersonDto contactPersonDto) {
        var contactPerson = getByIdOrThrow(id);
        userService.checkIsNotDeleted(contactPerson);
        userService.checkEmailCanBeChanged(contactPerson, contactPersonDto.getEmail());
        var credentialsDto = contactPersonDto.getCredentials();
        var oldAuthEnabled = contactPerson.getAuthEnabled();
        var authEnabled = fetchAuthEnabled(credentialsDto, oldAuthEnabled);
        var oldContactPersonHistoryDto = userHistoryService.toHistoryDto(contactPerson);
        customFieldUpdateService.updateIfSpecified(CustomFieldEntityType.USER, contactPerson,
                contactPersonDto.getCustomFields());
        contactPersonMapper.update(contactPerson, contactPersonDto, authEnabled); // TODO save auth enabled there?
        enrichWithModels(contactPerson, contactPersonDto);
        var savedContactPerson = contactPersonRepository.save(contactPerson);
        userHistoryService.createHistoryForUpdatedUser(oldContactPersonHistoryDto, savedContactPerson);
        contactPersonRepository.flush();
        userService.updateCredentials(savedContactPerson, credentialsDto, oldAuthEnabled);
        userService.publishUserUpdate(savedContactPerson);
        return savedContactPerson;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        var contactPerson = getByIdOrThrow(id);
        var oldContactPersonHistoryDto = userHistoryService.toHistoryDto(contactPerson);
        userService.delete(contactPerson);
        userHistoryService.createHistoryForDeletedUser(oldContactPersonHistoryDto, contactPerson);
    }

    private void checkLocationsAreInCompany(Company company, List<Location> locations) {
        locations.stream()
                .filter(location -> !Objects.equals(company.getId(), location.getCompany().getId()))
                .findAny()
                .ifPresent(location -> {
                    throw new ValidationException(LocationExceptionCode.LOCATION_IS_NOT_IN_COMPANY,
                            errorParamMapper.mapToParamDto(location),
                            errorParamMapper.mapToParamDto(company));
                });
    }

    private boolean fetchAuthEnabled(UserCredentialsDto credentialsDto) {
        return fetchAuthEnabled(credentialsDto, false);
    }

    private boolean fetchAuthEnabled(UserCredentialsDto credentialsDto, Boolean currentAuthEnabled) {
        return Optional.ofNullable(credentialsDto)
                .map(UserCredentialsDto::getAuthEnabled)
                .orElse(Boolean.TRUE.equals(currentAuthEnabled));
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
        checkLocationsAreInCompany(company, locations);
        contactPerson.setCompany(company);
        contactPerson.getLocations().clear();
        contactPerson.getLocations().addAll(locations);
    }
}
