package ust.servicetool.service.root.domain.user.service.impl;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.services.exception.EntityNotFoundException;
import ust.servicetool.common.services.testutils.GenerationUtils;
import ust.servicetool.service.root.configuration.AbstractIntegrationTest;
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
import ust.servicetool.service.root.domain.user.dto.ContactPersonDto;
import ust.servicetool.service.root.domain.user.dto.CreateContactPersonDto;
import ust.servicetool.service.root.domain.user.dto.UpdateContactPersonDto;
import ust.servicetool.service.root.domain.user.filter.ContactPersonFilter;
import ust.servicetool.service.root.domain.user.repository.ContactPersonRepository;
import ust.servicetool.service.root.domain.user.repository.UserRepository;
import ust.servicetool.service.root.domain.user.service.UserService;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static ust.servicetool.service.root.domain.company.datafactory.CompanyTestData.createTestCompany;
import static ust.servicetool.service.root.domain.location.datafactory.LocationTestData.createTestLocation;
import static ust.servicetool.service.root.domain.location.datafactory.RegionTestData.createTestRegion;
import static ust.servicetool.service.root.domain.user.datafactory.ContactPersonTestData.createTestContactPerson;

class ContactPersonServiceImplTest extends AbstractIntegrationTest {

    @Autowired
    private ContactPersonServiceImpl contactPersonService;

    @Autowired
    private ContactPersonRepository contactPersonRepository;

    @Autowired
    private CompanyRepository companyRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private LocationRepository locationRepository;
    @Autowired
    private RegionRepository regionRepository;
    @Autowired
    private ContractRepository contractRepository;
    @Autowired
    private ServiceRequestRepository serviceRequestRepository;

    @MockitoBean
    private UserService userService;

    private Company firstCompany;
    private Company secondCompany;

    private Location firstLocation;
    private Location secondLocation;
    private Location thirdLocation;

    private ContactPerson firstContactPerson;
    private ContactPerson secondContactPerson;

    @BeforeEach
    void setUp() {
        contactPersonRepository.deleteAll();
        companyRepository.deleteAll();
        locationRepository.deleteAll();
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
        contactPersonRepository.deleteAll();
        locationRepository.deleteAll();
        companyRepository.deleteAll();
        regionRepository.deleteAll();
    }

    @Test
    void findById_shouldReturnContactPerson_whenContactPersonExists() {
        var result = contactPersonService.findById(firstContactPerson.getId());

        assertThat(result)
                .isPresent()
                .get()
                .extracting(ContactPerson::getId)
                .isEqualTo(firstContactPerson.getId());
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
                .containsExactlyInAnyOrder(firstContactPerson.getId(), secondContactPerson.getId());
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
                .hasSize(1)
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
                .hasSize(1)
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
                .hasSize(1)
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
                .hasSize(1)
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
                .hasSize(1)
                .extracting(ContactPersonDto::getId)
                .containsExactly(secondContactPerson.getId());
    }

    @Test
    void create_shouldCreateContactPersonAndCredentials_whenAuthEnabled() {
        var dto = CreateContactPersonDto.builder()
                .firstName("Created")
                .lastName("Person")
                .middleName("C")
                .email("created.person@example.com")
                .phone("333333333")
                .sex(Sex.MALE)
                .company(CompanyDto.builder().id(firstCompany.getId()).build())
                .locations(List.of(
                        LocationDto.builder().id(firstLocation.getId()).build(),
                        LocationDto.builder().id(secondLocation.getId()).build()
                ))
                .authEnabled(true)
                .sendMail(true)
                .login("created.person")
                .password("secret")
                .generatePassword(false)
                .build();

        var created = contactPersonService.create(dto);

        assertThat(created.getId()).isNotNull();
        assertThat(created.getFirstName()).isEqualTo(dto.getFirstName());
        assertThat(created.getLastName()).isEqualTo(dto.getLastName());
        assertThat(created.getMiddleName()).isEqualTo(dto.getMiddleName());
        assertThat(created.getEmail()).isEqualTo(dto.getEmail());
        assertThat(created.getPhone()).isEqualTo(dto.getPhone());
        assertThat(created.getSex()).isEqualTo(dto.getSex());
        assertThat(created.getCompany()).isNotNull();
        assertThat(created.getCompany().getId()).isEqualTo(firstCompany.getId());
        assertThat(created.getLocations())
                .extracting(Location::getId)
                .containsExactlyInAnyOrder(firstLocation.getId(), secondLocation.getId());
        assertThat(created.getRoles()).containsExactly(Role.ROLE_COMPANY_CONTACT_PERSON);
        assertThat(created.getCurrentRole()).isEqualTo(Role.ROLE_COMPANY_CONTACT_PERSON);

        verify(userService).createCredentials(
                created,
                true,
                dto.getLogin(),
                dto.getPassword(),
                dto.getSendMail(),
                dto.getGeneratePassword()
        );
    }

    @Test
    void create_shouldCreateContactPersonWithoutCredentials_whenAuthDisabled() {
        var dto = CreateContactPersonDto.builder()
                .firstName("Created")
                .lastName("Person")
                .middleName("C")
                .email("created.person@example.com")
                .phone("333333333")
                .sex(Sex.MALE)
                .company(CompanyDto.builder().id(firstCompany.getId()).build())
                .locations(List.of(LocationDto.builder().id(firstLocation.getId()).build()))
                .authEnabled(false)
                .sendMail(false)
                .login(null)
                .password(null)
                .generatePassword(false)
                .build();

        var created = contactPersonService.create(dto);

        assertThat(created.getId()).isNotNull();
        assertThat(created.getRoles()).containsExactly(Role.ROLE_COMPANY_CONTACT_PERSON);
        assertThat(created.getCurrentRole()).isEqualTo(Role.ROLE_COMPANY_CONTACT_PERSON);

        verify(userService, never()).createCredentials(any(), anyBoolean(), any(), any(), any(), any());
    }

    @Test
    void create_shouldThrowException_whenCompanyDoesNotExist() {
        var nonExistingCompanyId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstCompany.getId(),
                secondCompany.getId()
        );

        var dto = CreateContactPersonDto.builder()
                .firstName("Created")
                .lastName("Person")
                .middleName("C")
                .email("created.person@example.com")
                .phone("333333333")
                .sex(Sex.MALE)
                .company(CompanyDto.builder().id(nonExistingCompanyId).build())
                .locations(List.of(LocationDto.builder().id(firstLocation.getId()).build()))
                .authEnabled(false)
                .sendMail(false)
                .generatePassword(false)
                .build();

        assertThatThrownBy(() -> contactPersonService.create(dto))
                .isInstanceOf(EntityNotFoundException.class);

        assertThat(contactPersonRepository.findAll()).hasSize(2);
        verify(userService, never()).createCredentials(any(), anyBoolean(), any(), any(), any(), any());
    }

    @Test
    void create_shouldThrowException_whenLocationDoesNotExist() {
        var nonExistingLocationId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstLocation.getId(),
                secondLocation.getId(),
                thirdLocation.getId()
        );

        var dto = CreateContactPersonDto.builder()
                .firstName("Created")
                .lastName("Person")
                .middleName("C")
                .email("created.person@example.com")
                .phone("333333333")
                .sex(Sex.MALE)
                .company(CompanyDto.builder().id(firstCompany.getId()).build())
                .locations(List.of(LocationDto.builder().id(nonExistingLocationId).build()))
                .authEnabled(false)
                .sendMail(false)
                .generatePassword(false)
                .build();

        assertThatThrownBy(() -> contactPersonService.create(dto))
                .isInstanceOf(EntityNotFoundException.class);

        assertThat(contactPersonRepository.findAll()).hasSize(2);
        verify(userService, never()).createCredentials(any(), anyBoolean(), any(), any(), any(), any());
    }

    @Test
    @Transactional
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
                .locations(new ArrayList<>(List.of(LocationDto.builder().id(thirdLocation.getId()).build())))
                .build();

        var updated = contactPersonService.update(id, dto);

        assertThat(updated.getId()).isEqualTo(id);
        assertThat(updated.getFirstName()).isEqualTo(dto.getFirstName());
        assertThat(updated.getLastName()).isEqualTo(dto.getLastName());
        assertThat(updated.getMiddleName()).isEqualTo(dto.getMiddleName());
        assertThat(updated.getEmail()).isEqualTo(dto.getEmail());
        assertThat(updated.getPhone()).isEqualTo(dto.getPhone());
        assertThat(updated.getSex()).isEqualTo(dto.getSex());
        assertThat(updated.getCompany()).isNotNull();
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
    }

    @Test
    @Transactional
    void update_shouldThrowException_whenCompanyDoesNotExist() {
        var nonExistingCompanyId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstCompany.getId(),
                secondCompany.getId()
        );

        var id = firstContactPerson.getId();

        var dto = UpdateContactPersonDto.builder()
                .firstName("Updated")
                .lastName("UpdatedLast")
                .middleName("UpdatedMiddle")
                .email("updated@example.com")
                .phone("444444444")
                .sex(Sex.FEMALE)
                .company(CompanyDto.builder().id(nonExistingCompanyId).build())
                .locations(List.of(LocationDto.builder().id(thirdLocation.getId()).build()))
                .build();

        assertThatThrownBy(() -> contactPersonService.update(id, dto))
                .isInstanceOf(EntityNotFoundException.class);

        var persisted = contactPersonRepository.findById(id);
        assertThat(persisted)
                .isPresent()
                .get()
                .satisfies(contactPerson -> {
                    assertThat(contactPerson.getFirstName()).isEqualTo(firstContactPerson.getFirstName());
                    assertThat(contactPerson.getLastName()).isEqualTo(firstContactPerson.getLastName());
                    assertThat(contactPerson.getMiddleName()).isEqualTo(firstContactPerson.getMiddleName());
                    assertThat(contactPerson.getEmail()).isEqualTo(firstContactPerson.getEmail());
                    assertThat(contactPerson.getPhone()).isEqualTo(firstContactPerson.getPhone());
                    assertThat(contactPerson.getSex()).isEqualTo(firstContactPerson.getSex());
                    assertThat(contactPerson.getCompany().getId()).isEqualTo(firstCompany.getId());
                    assertThat(contactPerson.getLocations())
                            .extracting(Location::getId)
                            .containsExactlyInAnyOrder(firstLocation.getId(), secondLocation.getId());
                });
    }

    @Test
    @Transactional
    void update_shouldThrowException_whenLocationDoesNotExist() {
        var nonExistingLocationId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstLocation.getId(),
                secondLocation.getId(),
                thirdLocation.getId()
        );

        var id = firstContactPerson.getId();

        var dto = UpdateContactPersonDto.builder()
                .firstName("Updated")
                .lastName("UpdatedLast")
                .middleName("UpdatedMiddle")
                .email("updated@example.com")
                .phone("444444444")
                .sex(Sex.FEMALE)
                .company(CompanyDto.builder().id(secondCompany.getId()).build())
                .locations(List.of(LocationDto.builder().id(nonExistingLocationId).build()))
                .build();

        assertThatThrownBy(() -> contactPersonService.update(id, dto))
                .isInstanceOf(EntityNotFoundException.class);

        var persisted = contactPersonRepository.findById(id);
        assertThat(persisted)
                .isPresent()
                .get()
                .satisfies(contactPerson -> {
                    assertThat(contactPerson.getFirstName()).isEqualTo(firstContactPerson.getFirstName());
                    assertThat(contactPerson.getLastName()).isEqualTo(firstContactPerson.getLastName());
                    assertThat(contactPerson.getMiddleName()).isEqualTo(firstContactPerson.getMiddleName());
                    assertThat(contactPerson.getEmail()).isEqualTo(firstContactPerson.getEmail());
                    assertThat(contactPerson.getPhone()).isEqualTo(firstContactPerson.getPhone());
                    assertThat(contactPerson.getSex()).isEqualTo(firstContactPerson.getSex());
                    assertThat(contactPerson.getCompany().getId()).isEqualTo(firstCompany.getId());
                    assertThat(contactPerson.getLocations())
                            .extracting(Location::getId)
                            .containsExactlyInAnyOrder(firstLocation.getId(), secondLocation.getId());
                });
    }
}
