package ust.servicetool.service.root.domain.user.service.impl;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.transaction.annotation.Transactional;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.security.domain.user.dto.UserCredentialsDto;
import ust.servicetool.common.services.exception.EntityNotFoundException;
import ust.servicetool.common.services.exception.StateConflictException;
import ust.servicetool.common.services.exception.ValidationException;
import ust.servicetool.common.services.testutils.GenerationUtils;
import ust.servicetool.service.root.configuration.AbstractIntegrationTest;
import ust.servicetool.service.root.domain.history.dto.BaseEntityHistoryDto;
import ust.servicetool.service.root.domain.company.Company;
import ust.servicetool.service.root.domain.company.dto.CompanyDto;
import ust.servicetool.service.root.domain.company.repository.CompanyRepository;
import ust.servicetool.service.root.domain.contract.repository.ContractRepository;
import ust.servicetool.service.root.domain.location.Location;
import ust.servicetool.service.root.domain.location.dto.LocationDto;
import ust.servicetool.service.root.domain.location.repository.LocationRepository;
import ust.servicetool.service.root.domain.location.repository.RegionRepository;
import ust.servicetool.service.root.domain.request.repository.ServiceRequestRepository;
import ust.servicetool.service.root.domain.user.ContactPerson;
import ust.servicetool.service.root.domain.user.Sex;
import ust.servicetool.service.root.domain.user.User;
import ust.servicetool.service.root.domain.user.dto.ContactPersonDto;
import ust.servicetool.service.root.domain.user.dto.ContactPersonHistoryDto;
import ust.servicetool.service.root.domain.user.dto.CreateContactPersonDto;
import ust.servicetool.service.root.domain.user.dto.UpdateContactPersonDto;
import ust.servicetool.service.root.domain.user.exception.code.UserExceptionCode;
import ust.servicetool.service.root.domain.user.filter.ContactPersonFilter;
import ust.servicetool.service.root.domain.user.mapper.ContactPersonMapper;
import ust.servicetool.service.root.domain.user.repository.ContactPersonRepository;
import ust.servicetool.service.root.domain.user.service.UserHistoryService;
import ust.servicetool.service.root.domain.user.service.UserService;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static ust.servicetool.service.root.domain.company.datafactory.CompanyTestData.createTestCompany;
import static ust.servicetool.service.root.domain.location.datafactory.LocationTestData.createTestLocation;
import static ust.servicetool.service.root.domain.location.datafactory.RegionTestData.createTestRegion;
import static ust.servicetool.service.root.domain.user.datafactory.ContactPersonTestData.createTestContactPerson;

class ContactPersonServiceImplIT extends AbstractIntegrationTest {

    @Autowired
    private ContactPersonServiceImpl contactPersonService;

    @MockitoSpyBean
    private ContactPersonRepository contactPersonRepository;

    @Autowired
    private CompanyRepository companyRepository;
    @Autowired
    private LocationRepository locationRepository;
    @Autowired
    private RegionRepository regionRepository;
    @Autowired
    private ContractRepository contractRepository;
    @Autowired
    private ServiceRequestRepository serviceRequestRepository;

    @Autowired
    private ContactPersonMapper contactPersonMapper;
    @Autowired
    private EntityManager entityManager;

    @MockitoBean
    private UserService userService;
    @MockitoBean
    private UserHistoryService userHistoryService;

    private Company firstCompany;
    private Company secondCompany;

    private Location firstLocation;
    private Location secondLocation;
    private Location thirdLocation;

    private ContactPerson firstContactPerson;
    private ContactPerson secondContactPerson;

    @BeforeEach
    void setUp() {
        serviceRequestRepository.deleteAll();
        contractRepository.deleteAll();
        contactPersonRepository.deleteAll();
        locationRepository.deleteAll();
        companyRepository.deleteAll();
        regionRepository.deleteAll();

        var firstRegion = regionRepository.save(createTestRegion(1, false));
        var secondRegion = regionRepository.save(createTestRegion(2, false));

        firstCompany = companyRepository.save(createTestCompany(1, false));
        secondCompany = companyRepository.save(createTestCompany(2, false));

        firstLocation = locationRepository.save(
                createTestLocation(1, false, firstRegion, firstCompany)
        );
        secondLocation = locationRepository.save(
                createTestLocation(2, false, firstRegion, firstCompany)
        );
        thirdLocation = locationRepository.save(
                createTestLocation(3, false, secondRegion, secondCompany)
        );

        firstContactPerson = createTestContactPerson(
                1,
                firstCompany,
                new ArrayList<>(List.of(firstLocation, secondLocation))
        );
        firstContactPerson.setFirstName("John");
        firstContactPerson.setLastName("Doe");
        firstContactPerson.setMiddleName("A");
        firstContactPerson.setEmail("john.doe@example.com");
        firstContactPerson.setPhone("111111111");
        firstContactPerson.setSex(Sex.MALE);
        firstContactPerson.setAuthEnabled(true);
        firstContactPerson = contactPersonRepository.save(firstContactPerson);

        secondContactPerson = createTestContactPerson(
                2,
                secondCompany,
                new ArrayList<>(List.of(thirdLocation))
        );
        secondContactPerson.setFirstName("Jane");
        secondContactPerson.setLastName("Smith");
        secondContactPerson.setMiddleName("B");
        secondContactPerson.setEmail("jane.smith@example.com");
        secondContactPerson.setPhone("222222222");
        secondContactPerson.setSex(Sex.FEMALE);
        secondContactPerson.setAuthEnabled(false);
        secondContactPerson = contactPersonRepository.save(secondContactPerson);
    }

    @AfterEach
    void tearDown() {
        serviceRequestRepository.deleteAll();
        contractRepository.deleteAll();
        contactPersonRepository.deleteAll();
        locationRepository.deleteAll();
        companyRepository.deleteAll();
        regionRepository.deleteAll();
    }

    @Test
    void findById_shouldReturnContactPerson_whenContactPersonExists() {
        var id = firstContactPerson.getId();

        var result = contactPersonService.findById(id);

        assertThat(result)
                .isPresent()
                .get()
                .extracting(ContactPerson::getId)
                .isEqualTo(id);
    }

    @Test
    void findById_shouldReturnEmpty_whenContactPersonDoesNotExist() {
        var nonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstContactPerson.getId(),
                secondContactPerson.getId()
        );

        var result = contactPersonService.findById(nonExistingId);

        assertThat(result).isEmpty();
    }

    @Test
    void getByIdOrThrow_shouldReturnContactPerson_whenContactPersonExists() {
        var id = firstContactPerson.getId();

        var result = contactPersonService.getByIdOrThrow(id);

        assertThat(result.getId()).isEqualTo(id);
    }

    @Test
    void getByIdOrThrow_shouldThrowException_whenContactPersonDoesNotExist() {
        var nonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstContactPerson.getId(),
                secondContactPerson.getId()
        );

        assertThatThrownBy(() -> contactPersonService.getByIdOrThrow(nonExistingId))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    @Transactional
    void findAll_shouldReturnAllContactPersons_whenFilterIsEmpty() {
        var filter = ContactPersonFilter.builder()
                .page(1)
                .pageSize(20)
                .build();

        var result = contactPersonService.findAll(filter);

        assertThat(result.getCurrentPage()).isEqualTo(1);
        assertThat(result.getTotalPages()).isEqualTo(1);
        assertThat(result.getTotalMatches()).isEqualTo(2L);
        assertThat(result.getContactPeople())
                .hasSize(2)
                .extracting(ContactPersonDto::getId)
                .containsExactlyInAnyOrder(
                        firstContactPerson.getId(),
                        secondContactPerson.getId()
                );
    }

    @Test
    @Transactional
    void findAll_shouldFilterByCompanyIds() {
        var filter = ContactPersonFilter.builder()
                .companyIds(List.of(firstCompany.getId()))
                .page(1)
                .pageSize(20)
                .build();

        var result = contactPersonService.findAll(filter);

        assertThat(result.getTotalMatches()).isEqualTo(1L);
        assertThat(result.getContactPeople())
                .extracting(ContactPersonDto::getId)
                .containsExactly(firstContactPerson.getId());
    }

    @Test
    @Transactional
    void findAll_shouldFilterByLocationIds() {
        var filter = ContactPersonFilter.builder()
                .locationIds(List.of(thirdLocation.getId()))
                .page(1)
                .pageSize(20)
                .build();

        var result = contactPersonService.findAll(filter);

        assertThat(result.getTotalMatches()).isEqualTo(1L);
        assertThat(result.getContactPeople())
                .extracting(ContactPersonDto::getId)
                .containsExactly(secondContactPerson.getId());
    }

    @Test
    @Transactional
    void findAll_shouldFilterByEmail() {
        var filter = ContactPersonFilter.builder()
                .email("john")
                .page(1)
                .pageSize(20)
                .build();

        var result = contactPersonService.findAll(filter);

        assertThat(result.getTotalMatches()).isEqualTo(1L);
        assertThat(result.getContactPeople())
                .extracting(ContactPersonDto::getId)
                .containsExactly(firstContactPerson.getId());
    }

    @Test
    @Transactional
    void findAll_shouldFilterByPhone() {
        var filter = ContactPersonFilter.builder()
                .phone("222")
                .page(1)
                .pageSize(20)
                .build();

        var result = contactPersonService.findAll(filter);

        assertThat(result.getTotalMatches()).isEqualTo(1L);
        assertThat(result.getContactPeople())
                .extracting(ContactPersonDto::getId)
                .containsExactly(secondContactPerson.getId());
    }

    @Test
    @Transactional
    void findAll_shouldFilterBySexes() {
        var filter = ContactPersonFilter.builder()
                .sexes(List.of(Sex.FEMALE))
                .page(1)
                .pageSize(20)
                .build();

        var result = contactPersonService.findAll(filter);

        assertThat(result.getTotalMatches()).isEqualTo(1L);
        assertThat(result.getContactPeople())
                .extracting(ContactPersonDto::getId)
                .containsExactly(secondContactPerson.getId());
    }

    @Test
    @Transactional
    void findAll_shouldReturnRequestedPage_whenPageSizeIsOne() {
        var filter = ContactPersonFilter.builder()
                .page(1)
                .pageSize(1)
                .build();

        var result = contactPersonService.findAll(filter);

        assertThat(result.getCurrentPage()).isEqualTo(1);
        assertThat(result.getTotalPages()).isEqualTo(2);
        assertThat(result.getTotalMatches()).isEqualTo(2L);
        assertThat(result.getContactPeople()).hasSize(1);
    }

    @Test
    void create_shouldCreateContactPersonAndCredentials_whenAuthEnabled() {
        var credentials = UserCredentialsDto.builder()
                .authEnabled(true)
                .sendMail(true)
                .login("created.person")
                .password("secret")
                .generatePassword(false)
                .build();

        var dto = createContactPersonDto(
                firstCompany,
                List.of(firstLocation, secondLocation),
                credentials
        );

        var created = contactPersonService.create(dto);

        assertThat(created.getId()).isNotNull();
        assertThat(created.getFirstName()).isEqualTo(dto.getFirstName());
        assertThat(created.getLastName()).isEqualTo(dto.getLastName());
        assertThat(created.getMiddleName()).isEqualTo(dto.getMiddleName());
        assertThat(created.getEmail()).isEqualTo(dto.getEmail());
        assertThat(created.getPhone()).isEqualTo(dto.getPhone());
        assertThat(created.getSex()).isEqualTo(dto.getSex());
        assertThat(created.getAuthEnabled()).isTrue();
        assertThat(created.getCompany().getId()).isEqualTo(firstCompany.getId());
        assertThat(created.getLocations())
                .extracting(Location::getId)
                .containsExactlyInAnyOrder(firstLocation.getId(), secondLocation.getId());
        assertThat(created.getRoles()).containsExactlyInAnyOrder(
                Role.ROLE_COMPANY_CONTACT_PERSON
        );
        assertThat(created.getCurrentRole()).isEqualTo(Role.ROLE_COMPANY_CONTACT_PERSON);

        verify(userService).createCredentials(created, credentials);
        verify(userHistoryService).createHistoryForNewUser(created);
    }

    @Test
    void create_shouldCreateContactPersonWithoutCredentials_whenCredentialsAreNull() {
        var dto = createContactPersonDto(firstCompany, List.of(firstLocation), null);

        var created = contactPersonService.create(dto);

        assertThat(created.getId()).isNotNull();
        assertThat(created.getAuthEnabled()).isFalse();
        assertThat(created.getRoles()).containsExactlyInAnyOrder(
                Role.ROLE_COMPANY_CONTACT_PERSON
        );
        assertThat(created.getCurrentRole()).isEqualTo(Role.ROLE_COMPANY_CONTACT_PERSON);

        verify(userService).createCredentials(created, null);
    }

    @Test
    void create_shouldThrowException_whenCompanyDoesNotExist() {
        var nonExistingCompanyId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstCompany.getId(),
                secondCompany.getId()
        );

        var dto = createContactPersonDto(nonExistingCompanyId, List.of(firstLocation.getId()), null);

        assertThatThrownBy(() -> contactPersonService.create(dto))
                .isInstanceOf(EntityNotFoundException.class);

        assertThat(contactPersonRepository.findAll()).hasSize(2);
        verify(userService, never()).createCredentials(any(), any());
    }

    @Test
    void create_shouldThrowException_whenLocationDoesNotExist() {
        var nonExistingLocationId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstLocation.getId(),
                secondLocation.getId(),
                thirdLocation.getId()
        );

        var dto = createContactPersonDto(firstCompany.getId(), List.of(nonExistingLocationId), null);

        assertThatThrownBy(() -> contactPersonService.create(dto))
                .isInstanceOf(EntityNotFoundException.class);

        assertThat(contactPersonRepository.findAll()).hasSize(2);
        verify(userService, never()).createCredentials(any(), any());
    }

    @Test
    void create_shouldThrowException_whenLocationBelongsToAnotherCompany() {
        var dto = createContactPersonDto(
                firstCompany,
                List.of(thirdLocation),
                null
        );

        assertThatThrownBy(() -> contactPersonService.create(dto))
                .isInstanceOf(ValidationException.class);

        assertThat(contactPersonRepository.findAll()).hasSize(2);
        verify(userService, never()).createCredentials(any(), any());
    }

    @Test
    void update_shouldUpdateContactPerson() {
        var id = firstContactPerson.getId();

        var dto = UpdateContactPersonDto.builder()
                .firstName("Updated")
                .lastName("UpdatedLast")
                .middleName("UpdatedMiddle")
                .email("updated@example.com")
                .phone("444444444")
                .sex(Sex.FEMALE)
                .company(CompanyDto.builder().id(secondCompany.getId()).build())
                .locations(new ArrayList<>(List.of(
                        LocationDto.builder().id(thirdLocation.getId()).build()
                )))
                .build();

        var updated = contactPersonService.update(id, dto);

        assertThat(updated.getId()).isEqualTo(id);
        assertThat(updated.getFirstName()).isEqualTo(dto.getFirstName());
        assertThat(updated.getLastName()).isEqualTo(dto.getLastName());
        assertThat(updated.getMiddleName()).isEqualTo(dto.getMiddleName());
        assertThat(updated.getEmail()).isEqualTo(dto.getEmail());
        assertThat(updated.getPhone()).isEqualTo(dto.getPhone());
        assertThat(updated.getSex()).isEqualTo(dto.getSex());
        assertThat(updated.getCompany().getId()).isEqualTo(secondCompany.getId());
        assertThat(updated.getLocations())
                .extracting(Location::getId)
                .containsExactly(thirdLocation.getId());

        var persisted = contactPersonRepository.findById(id);

        assertThat(persisted)
                .isPresent()
                .get()
                .satisfies(contactPerson -> {
                    assertThat(contactPerson.getFirstName()).isEqualTo(dto.getFirstName());
                    assertThat(contactPerson.getLastName()).isEqualTo(dto.getLastName());
                    assertThat(contactPerson.getMiddleName()).isEqualTo(dto.getMiddleName());
                    assertThat(contactPerson.getEmail()).isEqualTo(dto.getEmail());
                    assertThat(contactPerson.getPhone()).isEqualTo(dto.getPhone());
                    assertThat(contactPerson.getSex()).isEqualTo(dto.getSex());
                    assertThat(contactPerson.getCompany().getId()).isEqualTo(secondCompany.getId());
                    assertThat(contactPerson.getLocations())
                            .extracting(Location::getId)
                            .containsExactly(thirdLocation.getId());
                });

        verify(userService).updateCredentials(updated, null, true);
        verify(userService).publishUserUpdate(updated);
        verify(userHistoryService).createHistoryForUpdatedUser(any(), eq(updated));
    }

    @Test
    @Transactional
    void update_shouldWriteHistoryWithStateBeforeUpdate() {
        when(userHistoryService.toHistoryDto(any()))
                .thenAnswer(invocation -> contactPersonMapper.toHistoryDto(invocation.getArgument(0)));
        var dto = updateContactPersonDto(secondCompany, List.of(thirdLocation), null);

        var updated = contactPersonService.update(firstContactPerson.getId(), dto);

        var captor = ArgumentCaptor.forClass(BaseEntityHistoryDto.class);
        verify(userHistoryService).createHistoryForUpdatedUser(captor.capture(), eq(updated));
        assertThat(captor.getValue())
                .isInstanceOfSatisfying(ContactPersonHistoryDto.class, oldContactPersonHistoryDto -> {
                    assertThat(oldContactPersonHistoryDto.getFirstName()).isEqualTo("John");
                    assertThat(oldContactPersonHistoryDto.getCompany().getId()).isEqualTo(firstCompany.getId());
                    assertThat(oldContactPersonHistoryDto.getLocations())
                            .extracting("id")
                            .containsExactly(firstLocation.getId(), secondLocation.getId());
                });
    }

    @Test
    void update_shouldUpdateCredentials_whenCredentialsAreProvided() {
        var id = firstContactPerson.getId();

        var credentials = UserCredentialsDto.builder()
                .authEnabled(true)
                .sendMail(false)
                .login("updated.login")
                .password("new-secret")
                .generatePassword(false)
                .build();

        var dto = updateContactPersonDto(
                firstCompany,
                List.of(firstLocation, secondLocation),
                credentials
        );

        var updated = contactPersonService.update(id, dto);

        assertThat(updated.getAuthEnabled()).isTrue();

        verify(userService).updateCredentials(updated, credentials, true);
        verify(userService).publishUserUpdate(updated);
    }

    @Test
    void update_shouldKeepAuthentication_whenCredentialsAreNull() {
        var id = firstContactPerson.getId();
        var dto = updateContactPersonDto(
                firstCompany,
                List.of(firstLocation),
                null
        );

        var updated = contactPersonService.update(id, dto);

        assertThat(updated.getAuthEnabled()).isTrue();
        verify(userService).checkEmailCanBeChanged(argThat(user -> id.equals(user.getId())), eq(dto.getEmail()));

        verify(userService).updateCredentials(updated, null, true);
        verify(userService).publishUserUpdate(updated);
    }

    @Test
    void update_shouldThrowException_whenContactPersonDoesNotExist() {
        var nonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstContactPerson.getId(),
                secondContactPerson.getId()
        );
        var dto = updateContactPersonDto(firstCompany, List.of(firstLocation), null);

        assertThatThrownBy(() -> contactPersonService.update(nonExistingId, dto))
                .isInstanceOf(EntityNotFoundException.class);

        verify(userService, never()).updateCredentials(any(), any(), anyBoolean());
        verify(userService, never()).publishUserUpdate(any(User.class));
    }

    @Test
    void update_shouldThrowException_whenCompanyDoesNotExist() {
        var nonExistingCompanyId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstCompany.getId(),
                secondCompany.getId()
        );
        var id = firstContactPerson.getId();
        var dto = updateContactPersonDto(nonExistingCompanyId, List.of(thirdLocation.getId()), null);

        assertThatThrownBy(() -> contactPersonService.update(id, dto))
                .isInstanceOf(EntityNotFoundException.class);

        verify(contactPersonRepository, times(2)).save(any());
        verify(userService, never()).updateCredentials(any(), any(), anyBoolean());
        verify(userService, never()).publishUserUpdate(any(User.class));
    }

    @Test
    void update_shouldThrowException_whenLocationDoesNotExist() {
        var nonExistingLocationId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstLocation.getId(),
                secondLocation.getId(),
                thirdLocation.getId()
        );
        var id = firstContactPerson.getId();
        var dto = updateContactPersonDto(secondCompany.getId(), List.of(nonExistingLocationId), null);

        assertThatThrownBy(() -> contactPersonService.update(id, dto))
                .isInstanceOf(EntityNotFoundException.class);

        verify(contactPersonRepository, times(2)).save(any());
        verify(userService, never()).updateCredentials(any(), any(), anyBoolean());
        verify(userService, never()).publishUserUpdate(any(User.class));
    }

    @Test
    void update_shouldThrowException_whenLocationBelongsToAnotherCompany() {
        var id = firstContactPerson.getId();
        var dto = updateContactPersonDto(firstCompany, List.of(thirdLocation), null);

        assertThatThrownBy(() -> contactPersonService.update(id, dto))
                .isInstanceOf(ValidationException.class);

        verify(contactPersonRepository, times(2)).save(any());
        verify(userService, never()).updateCredentials(any(), any(), anyBoolean());
        verify(userService, never()).publishUserUpdate(any(User.class));
    }

    @Test
    @Transactional
    void findAll_shouldFilterByDeleted() {
        var savedContactPerson = contactPersonRepository.findById(secondContactPerson.getId()).orElseThrow();
        savedContactPerson.setDeleted(true);
        contactPersonRepository.save(savedContactPerson);
        entityManager.flush();
        entityManager.clear();
        var filter = ContactPersonFilter.builder()
                .deleted(false)
                .page(1)
                .pageSize(20)
                .build();

        var result = contactPersonService.findAll(filter);

        assertThat(result.getContactPeople())
                .extracting(ContactPersonDto::getId)
                .containsExactly(firstContactPerson.getId());
    }

    @Test
    void update_shouldThrowStateConflictException_whenContactPersonIsDeleted() {
        doThrow(new StateConflictException(UserExceptionCode.USER_IS_DELETED))
                .when(userService).checkIsNotDeleted(any());
        var dto = updateContactPersonDto(firstCompany, List.of(firstLocation), null);

        assertThatThrownBy(() -> contactPersonService.update(firstContactPerson.getId(), dto))
                .isInstanceOf(StateConflictException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", UserExceptionCode.USER_IS_DELETED);

        verify(userService, never()).updateCredentials(any(), any(), anyBoolean());
        verify(userService, never()).publishUserUpdate(any(User.class));
        verify(userHistoryService, never()).createHistoryForUpdatedUser(any(), any());
    }

    @Test
    void delete_shouldDeleteContactPersonThroughUserService() {
        contactPersonService.delete(firstContactPerson.getId());

        verify(userService).delete(argThat(user -> firstContactPerson.getId().equals(user.getId())));
        verify(userHistoryService).createHistoryForDeletedUser(any(),
                argThat(user -> firstContactPerson.getId().equals(user.getId())));
    }

    @Test
    void delete_shouldThrowException_whenContactPersonDoesNotExist() {
        var nonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstContactPerson.getId(),
                secondContactPerson.getId()
        );

        assertThatThrownBy(() -> contactPersonService.delete(nonExistingId))
                .isInstanceOf(EntityNotFoundException.class);
        verify(userService, never()).delete(any());
        verify(userHistoryService, never()).createHistoryForDeletedUser(any(), any());
    }

    private CreateContactPersonDto createContactPersonDto(Company company, List<Location> locations,
                                                          UserCredentialsDto credentials) {
        return createContactPersonDto(company.getId(), locations.stream().map(Location::getId).toList(),
                credentials);
    }

    private CreateContactPersonDto createContactPersonDto(Long companyId, List<Long> locationIds,
                                                          UserCredentialsDto credentials) {
        return CreateContactPersonDto.builder()
                .firstName("Created")
                .lastName("Person")
                .middleName("C")
                .email("created.person@example.com")
                .phone("333333333")
                .sex(Sex.MALE)
                .company(CompanyDto.builder().id(companyId).build())
                .locations(locationIds.stream()
                        .map(id -> LocationDto.builder().id(id).build())
                        .toList())
                .credentials(credentials)
                .build();
    }

    private UpdateContactPersonDto updateContactPersonDto(Company company, List<Location> locations,
                                                          UserCredentialsDto credentials) {
        return updateContactPersonDto(company.getId(), locations.stream().map(Location::getId).toList(),
                credentials);
    }

    private UpdateContactPersonDto updateContactPersonDto(Long companyId, List<Long> locationIds,
                                                          UserCredentialsDto credentials) {
        return UpdateContactPersonDto.builder()
                .firstName("Updated")
                .lastName("UpdatedLast")
                .middleName("UpdatedMiddle")
                .email("updated@example.com")
                .phone("444444444")
                .sex(Sex.FEMALE)
                .company(CompanyDto.builder().id(companyId).build())
                .locations(locationIds.stream()
                        .map(id -> LocationDto.builder().id(id).build())
                        .toList())
                .credentials(credentials)
                .build();
    }
}
