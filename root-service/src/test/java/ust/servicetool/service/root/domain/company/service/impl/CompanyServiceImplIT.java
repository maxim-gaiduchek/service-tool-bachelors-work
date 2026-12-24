package ust.servicetool.service.root.domain.company.service.impl;

import jakarta.persistence.EntityManager;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.services.exception.EntityNotFoundException;
import ust.servicetool.common.services.exception.ValidationException;
import ust.servicetool.common.services.exception.code.ValidationExceptionCode;
import ust.servicetool.common.services.testutils.GenerationUtils;
import ust.servicetool.service.root.configuration.AbstractIntegrationTest;
import ust.servicetool.service.root.domain.company.Company;
import ust.servicetool.service.root.domain.company.dto.CompanyDto;
import ust.servicetool.service.root.domain.company.exception.code.CompanyExceptionCode;
import ust.servicetool.service.root.domain.company.filter.CompanyFilter;
import ust.servicetool.service.root.domain.company.repository.CompanyRepository;
import ust.servicetool.service.root.domain.history.History;
import ust.servicetool.service.root.domain.history.HistoryAction;
import ust.servicetool.service.root.domain.history.HistoryChangeItem;
import ust.servicetool.service.root.domain.history.HistoryEntityType;
import ust.servicetool.service.root.domain.history.repository.HistoryRepository;
import ust.servicetool.service.root.domain.user.User;
import ust.servicetool.service.root.domain.user.service.AuthorizedUserService;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;
import static ust.servicetool.service.root.domain.company.datafactory.CompanyTestData.createTestCompany;

@Slf4j
class CompanyServiceImplIT extends AbstractIntegrationTest {

    @Autowired
    private CompanyServiceImpl companyService;

    @Autowired
    private CompanyRepository companyRepository;
    @Autowired
    private EntityManager entityManager;
    @Autowired
    private HistoryRepository historyRepository;

    @MockitoBean
    private AuthorizedUserService authorizedUserService;

    private Company firstCompany;
    private Company secondCompany;
    private Company deletedCompany;

    @BeforeEach
    void setUp() {
        companyRepository.deleteAll();

        firstCompany = companyRepository.save(createTestCompany(1, false));
        secondCompany = companyRepository.save(createTestCompany(2, false));
        deletedCompany = companyRepository.save(createTestCompany(3, true));

        var authorizedUser = User.builder()
                .id(1L)
                .currentRole(Role.ROLE_ADMIN)
                .build();
        when(authorizedUserService.getAuthorizedUser()).thenReturn(authorizedUser);
    }

    @AfterEach
    void tearDown() {
        companyRepository.deleteAll();
    }

    @Test
    void findById_shouldReturnCompany_whenCompanyExists() {
        var result = companyService.findById(firstCompany.getId());

        assertThat(result)
                .isPresent()
                .get()
                .extracting(Company::getId)
                .isEqualTo(firstCompany.getId());
    }

    @Test
    void getByIdOrThrow_shouldThrowException_whenCompanyDoesNotExist() {
        var nonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstCompany.getId(),
                secondCompany.getId(),
                deletedCompany.getId()
        );

        assertThatThrownBy(() -> companyService.getByIdOrThrow(nonExistingId))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void findAll_shouldReturnAllCompanies_whenFilterIsEmpty() {
        var filter = CompanyFilter.builder()
                .page(1)
                .pageSize(20)
                .build();

        var result = companyService.findAll(filter);

        assertThat(result.getCurrentPage()).isEqualTo(1);
        assertThat(result.getTotalPages()).isEqualTo(1);
        assertThat(result.getTotalMatches()).isEqualTo(3L);
        assertThat(result.getCompanies())
                .hasSize(3)
                .extracting(CompanyDto::getId)
                .containsExactlyInAnyOrder(firstCompany.getId(), secondCompany.getId(), deletedCompany.getId());
    }

    @Test
    void findAll_shouldReturnNothing_whenUserHasNoCurrentRole() {
        when(authorizedUserService.getAuthorizedUser()).thenReturn(User.builder().id(1L).build());
        var filter = CompanyFilter.builder().page(1).pageSize(20).build();

        var result = companyService.findAll(filter);

        assertThat(result.getTotalMatches()).isZero();
        assertThat(result.getCompanies()).isEmpty();
    }

    @Test
    void findAll_shouldFilterByName() {
        var filter = CompanyFilter.builder()
                .name("1")
                .page(1)
                .pageSize(20)
                .build();

        var result = companyService.findAll(filter);

        assertThat(result.getTotalMatches()).isEqualTo(1L);
        assertThat(result.getCompanies())
                .hasSize(1)
                .extracting(CompanyDto::getId)
                .containsExactly(firstCompany.getId());
    }

    @Test
    void findAll_shouldMatchPercentAndUnderscoreLiterally() {
        var wildcardCompany = createTestCompany(4, false);
        wildcardCompany.setName("100% Service_Co");
        wildcardCompany = companyRepository.save(wildcardCompany);

        var percentResult = companyService.findAll(CompanyFilter.builder().name("%").page(1).pageSize(20).build());
        var underscoreResult = companyService.findAll(CompanyFilter.builder().name("_").page(1).pageSize(20).build());

        assertThat(percentResult.getCompanies())
                .extracting(CompanyDto::getId)
                .containsExactly(wildcardCompany.getId());
        assertThat(underscoreResult.getCompanies())
                .extracting(CompanyDto::getId)
                .containsExactly(wildcardCompany.getId());
    }

    @Test
    void findAll_shouldThrowValidationException_whenPageIsZero() {
        var filter = CompanyFilter.builder().page(0).pageSize(20).build();

        assertThatThrownBy(() -> companyService.findAll(filter))
                .isInstanceOf(ValidationException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", ValidationExceptionCode.INVALID_PARAMETER);
    }

    @Test
    void findAll_shouldThrowValidationException_whenPageSizeIsAboveLimit() {
        var filter = CompanyFilter.builder().page(1).pageSize(101).build();

        assertThatThrownBy(() -> companyService.findAll(filter))
                .isInstanceOf(ValidationException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", ValidationExceptionCode.INVALID_PARAMETER);
    }

    @Test
    void findAll_shouldReturnAllCompanies_whenPageSizeIsZero() {
        var result = companyService.findAll(CompanyFilter.builder().page(1).pageSize(0).build());

        assertThat(result.getTotalMatches()).isEqualTo((long) result.getCompanies().size());
    }

    @Test
    void findAll_shouldThrowValidationException_whenPageSizeIsNegative() {
        var filter = CompanyFilter.builder().page(1).pageSize(-1).build();

        assertThatThrownBy(() -> companyService.findAll(filter))
                .isInstanceOf(ValidationException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", ValidationExceptionCode.INVALID_PARAMETER);
    }

    @Test
    void findAll_shouldFilterByAddress() {
        var filter = CompanyFilter.builder()
                .address("1")
                .page(1)
                .pageSize(20)
                .build();

        var result = companyService.findAll(filter);

        assertThat(result.getTotalMatches()).isEqualTo(1L);
        assertThat(result.getCompanies())
                .hasSize(1)
                .extracting(CompanyDto::getId)
                .containsExactly(firstCompany.getId());
    }

    @Test
    void findAll_shouldFilterByDeleted() {
        var filter = CompanyFilter.builder()
                .deleted(true)
                .page(1)
                .pageSize(20)
                .build();

        var result = companyService.findAll(filter);

        assertThat(result.getTotalMatches()).isEqualTo(1L);
        assertThat(result.getCompanies())
                .hasSize(1)
                .extracting(CompanyDto::getId)
                .containsExactly(deletedCompany.getId());
    }

    @Test
    void findAll_shouldReturnPagedResult() {
        var filter = CompanyFilter.builder()
                .page(1)
                .pageSize(2)
                .build();

        var result = companyService.findAll(filter);

        assertThat(result.getCurrentPage()).isEqualTo(1);
        assertThat(result.getTotalPages()).isEqualTo(2);
        assertThat(result.getTotalMatches()).isEqualTo(3L);
        assertThat(result.getCompanies()).hasSize(2);
    }

    @Test
    void findAll_shouldReturnSecondPage() {
        var filter = CompanyFilter.builder()
                .page(2)
                .pageSize(2)
                .build();

        var result = companyService.findAll(filter);

        assertThat(result.getCurrentPage()).isEqualTo(2);
        assertThat(result.getTotalPages()).isEqualTo(2);
        assertThat(result.getTotalMatches()).isEqualTo(3L);
        assertThat(result.getCompanies()).hasSize(1);
    }

    @Test
    void findAll_shouldSortByNameAsc() {
        var filter = CompanyFilter.builder()
                .page(1)
                .pageSize(20)
                .sortBy("name")
                .sortDirection("ASC")
                .build();

        var result = companyService.findAll(filter);

        assertThat(result.getCompanies())
                .extracting(CompanyDto::getName)
                .containsExactly(firstCompany.getName(), secondCompany.getName(), deletedCompany.getName());
    }

    @Test
    void findAll_shouldCombineFilters() {
        var filter = CompanyFilter.builder()
                .name("3")
                .deleted(true)
                .page(1)
                .pageSize(20)
                .build();

        var result = companyService.findAll(filter);

        assertThat(result.getTotalMatches()).isEqualTo(1L);
        assertThat(result.getCompanies())
                .hasSize(1)
                .extracting(CompanyDto::getId)
                .containsExactly(deletedCompany.getId());
    }

    @Test
    void findAllByIds_shouldReturnAllFoundCompanies() {
        var result = companyService.findAllByIds(List.of(firstCompany.getId(), secondCompany.getId()));

        assertThat(result)
                .hasSize(2)
                .extracting(Company::getId)
                .containsExactlyInAnyOrder(firstCompany.getId(), secondCompany.getId());
    }

    @Test
    void findAllByIds_shouldReturnEmptyList_whenNoCompaniesExist() {
        var firstNonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstCompany.getId(),
                secondCompany.getId(),
                deletedCompany.getId()
        );
        var secondNonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstCompany.getId(),
                secondCompany.getId(),
                deletedCompany.getId(),
                firstNonExistingId
        );
        var ids = List.of(firstNonExistingId, secondNonExistingId);

        var result = companyService.findAllByIds(ids);

        assertThat(result).isEmpty();
    }

    @Test
    void getAllByIdsOrThrow_shouldReturnAllCompanies_whenAllCompaniesExist() {
        var ids = List.of(firstCompany.getId(), secondCompany.getId());

        var result = companyService.getAllByIdsOrThrow(ids);

        assertThat(result)
                .hasSize(2)
                .extracting(Company::getId)
                .containsExactlyInAnyOrder(firstCompany.getId(), secondCompany.getId());
    }

    @Test
    void getAllByIdsOrThrow_shouldThrowException_whenAnyCompanyDoesNotExist() {
        var nonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstCompany.getId(),
                secondCompany.getId(),
                deletedCompany.getId()
        );
        var ids = List.of(firstCompany.getId(), nonExistingId);

        assertThatThrownBy(() -> companyService.getAllByIdsOrThrow(ids))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void create_shouldCreateCompany_whenNameIsUnique() {
        var companyDto = CompanyDto.builder()
                .name("New company")
                .description("New description")
                .address("New address")
                .deleted(true)
                .build();

        var created = companyService.create(companyDto);

        assertThat(created.getId()).isNotNull();
        assertThat(created.getName()).isEqualTo(companyDto.getName());
        assertThat(created.getDescription()).isEqualTo(companyDto.getDescription());
        assertThat(created.getAddress()).isEqualTo(companyDto.getAddress());
        assertThat(created.getDeleted()).isFalse();

        var persisted = companyRepository.findById(created.getId());

        assertThat(persisted)
                .isPresent()
                .get()
                .satisfies(company -> {
                    assertThat(company.getName()).isEqualTo(companyDto.getName());
                    assertThat(company.getDescription()).isEqualTo(companyDto.getDescription());
                    assertThat(company.getAddress()).isEqualTo(companyDto.getAddress());
                    assertThat(company.getDeleted()).isFalse();
                });
    }

    @Test
    void create_shouldThrowValidationException_whenNameAlreadyExists() {
        var companyDto = CompanyDto.builder()
                .name(firstCompany.getName())
                .description("Another description")
                .address("Another address")
                .build();

        assertThatThrownBy(() -> companyService.create(companyDto))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void update_shouldUpdateCompany_whenDataIsValid() {
        var companyDto = CompanyDto.builder()
                .id(firstCompany.getId())
                .name("Updated company name")
                .description("Updated company description")
                .address("Updated company address")
                .deleted(true)
                .build();

        var updated = companyService.update(firstCompany.getId(), companyDto);

        assertThat(updated.getId()).isEqualTo(firstCompany.getId());
        assertThat(updated.getName()).isEqualTo(companyDto.getName());
        assertThat(updated.getDescription()).isEqualTo(companyDto.getDescription());
        assertThat(updated.getAddress()).isEqualTo(companyDto.getAddress());
        assertThat(updated.getDeleted()).isEqualTo(firstCompany.getDeleted());

        var persisted = companyRepository.findById(firstCompany.getId());

        assertThat(persisted)
                .isPresent()
                .get()
                .satisfies(company -> {
                    assertThat(company.getId()).isEqualTo(firstCompany.getId());
                    assertThat(company.getName()).isEqualTo(companyDto.getName());
                    assertThat(company.getDescription()).isEqualTo(companyDto.getDescription());
                    assertThat(company.getAddress()).isEqualTo(companyDto.getAddress());
                    assertThat(company.getDeleted()).isEqualTo(firstCompany.getDeleted());
                });
    }

    @Test
    void update_shouldThrowEntityNotFoundException_whenCompanyDoesNotExist() {
        var nonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstCompany.getId(),
                secondCompany.getId(),
                deletedCompany.getId()
        );

        var companyDto = CompanyDto.builder()
                .id(nonExistingId)
                .name("Updated company name")
                .description("Updated company description")
                .address("Updated company address")
                .build();

        assertThatThrownBy(() -> companyService.update(nonExistingId, companyDto))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void update_shouldThrowValidationException_whenNameAlreadyExistsForAnotherCompany() {
        var id = firstCompany.getId();
        var companyDto = CompanyDto.builder()
                .id(firstCompany.getId())
                .name(secondCompany.getName())
                .description("Updated company description")
                .address("Updated company address")
                .build();

        assertThatThrownBy(() -> companyService.update(id, companyDto))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void delete_shouldMarkCompanyAsDeleted() {
        companyService.delete(firstCompany.getId());

        var updated = companyRepository.findById(firstCompany.getId());

        assertThat(updated)
                .isPresent()
                .get()
                .extracting(Company::getDeleted)
                .isEqualTo(true);
    }

    @Test
    void createUpdateDelete_shouldWriteCompanyHistory() {
        historyRepository.deleteAll();
        var created = companyService.create(buildCompanyDto("12345678"));
        companyService.update(created.getId(), buildCompanyDto("87654321"));
        companyService.delete(created.getId());
        flushAndClear();

        assertThat(historyRepository.findAll())
                .allSatisfy(history -> {
                    assertThat(history.getEntityId()).isEqualTo(created.getId());
                    assertThat(history.getEntityType()).isEqualTo(HistoryEntityType.COMPANY);
                })
                .extracting(History::getAction)
                .containsExactlyInAnyOrder(HistoryAction.CREATE_COMPANY, HistoryAction.UPDATE_COMPANY,
                        HistoryAction.DELETE_COMPANY);
        assertThat(historyRepository.findAll())
                .filteredOn(history -> history.getAction() == HistoryAction.UPDATE_COMPANY)
                .singleElement()
                .satisfies(history -> assertThat(history.getChanges())
                        .extracting(HistoryChangeItem::getFieldName)
                        .containsExactly("registrationNumber"));
    }

    @Test
    void findAll_shouldFilterByRegistrationNumberIgnoringCase() {
        saveRegistrationNumber(firstCompany, "EDRPOU-123");
        saveRegistrationNumber(secondCompany, "EDRPOU-456");
        var filter = CompanyFilter.builder()
                .registrationNumber("edrpou-1")
                .page(1)
                .pageSize(20)
                .build();

        var result = companyService.findAll(filter);

        assertThat(result.getCompanies())
                .extracting(CompanyDto::getId)
                .containsExactly(firstCompany.getId());
    }

    @Test
    void findAll_shouldSortByRegistrationNumberAsc() {
        saveRegistrationNumber(firstCompany, "3");
        saveRegistrationNumber(secondCompany, "1");
        saveRegistrationNumber(deletedCompany, "2");
        var filter = CompanyFilter.builder()
                .page(1)
                .pageSize(20)
                .sortBy("registrationNumber")
                .sortDirection("ASC")
                .build();

        var result = companyService.findAll(filter);

        assertThat(result.getCompanies())
                .extracting(CompanyDto::getRegistrationNumber)
                .containsExactly("1", "2", "3");
    }

    @Test
    void create_shouldTrimRegistrationNumber() {
        var created = companyService.create(buildCompanyDto("  12345678  "));
        flushAndClear();

        assertThat(companyRepository.findById(created.getId()).orElseThrow().getRegistrationNumber())
                .isEqualTo("12345678");
    }

    @Test
    void create_shouldSaveNullRegistrationNumbers_whenTheyAreBlank() {
        var firstCreated = companyService.create(buildCompanyDto(""));
        var secondDto = buildCompanyDto("   ");
        secondDto.setName("Another new company");
        var secondCreated = companyService.create(secondDto);
        flushAndClear();

        assertThat(companyRepository.findById(firstCreated.getId()).orElseThrow().getRegistrationNumber()).isNull();
        assertThat(companyRepository.findById(secondCreated.getId()).orElseThrow().getRegistrationNumber()).isNull();
    }

    @Test
    void create_shouldThrowValidationException_whenRegistrationNumberAlreadyExists() {
        saveRegistrationNumber(firstCompany, "12345678");
        var dto = buildCompanyDto(" 12345678 ");

        assertThatThrownBy(() -> companyService.create(dto))
                .isInstanceOf(ValidationException.class)
                .hasFieldOrPropertyWithValue("exceptionCode",
                        CompanyExceptionCode.COMPANY_WITH_REGISTRATION_NUMBER_ALREADY_EXISTS);
    }

    @Test
    void create_shouldThrowValidationException_whenRegistrationNumberBelongsToDeletedCompany() {
        saveRegistrationNumber(deletedCompany, "12345678");
        var dto = buildCompanyDto("12345678");

        assertThatThrownBy(() -> companyService.create(dto))
                .isInstanceOf(ValidationException.class)
                .hasFieldOrPropertyWithValue("exceptionCode",
                        CompanyExceptionCode.COMPANY_WITH_REGISTRATION_NUMBER_ALREADY_EXISTS);
    }

    @Test
    void update_shouldTrimRegistrationNumber() {
        companyService.update(firstCompany.getId(), buildCompanyDto("  12345678  "));
        flushAndClear();

        assertThat(companyRepository.findById(firstCompany.getId()).orElseThrow().getRegistrationNumber())
                .isEqualTo("12345678");
    }

    @Test
    void update_shouldClearRegistrationNumber_whenItIsBlank() {
        saveRegistrationNumber(firstCompany, "12345678");

        companyService.update(firstCompany.getId(), buildCompanyDto("   "));
        flushAndClear();

        assertThat(companyRepository.findById(firstCompany.getId()).orElseThrow().getRegistrationNumber()).isNull();
    }

    @Test
    void update_shouldUpdateCompany_whenRegistrationNumberIsNotChanged() {
        saveRegistrationNumber(firstCompany, "12345678");

        companyService.update(firstCompany.getId(), buildCompanyDto("12345678"));
        flushAndClear();

        var persisted = companyRepository.findById(firstCompany.getId()).orElseThrow();
        assertThat(persisted.getRegistrationNumber()).isEqualTo("12345678");
        assertThat(persisted.getName()).isEqualTo("New company");
    }

    @Test
    void update_shouldThrowValidationException_whenRegistrationNumberBelongsToAnotherCompany() {
        saveRegistrationNumber(secondCompany, "12345678");
        var id = firstCompany.getId();
        var dto = buildCompanyDto(" 12345678 ");

        assertThatThrownBy(() -> companyService.update(id, dto))
                .isInstanceOf(ValidationException.class)
                .hasFieldOrPropertyWithValue("exceptionCode",
                        CompanyExceptionCode.COMPANY_WITH_REGISTRATION_NUMBER_ALREADY_EXISTS);
    }

    private CompanyDto buildCompanyDto(String registrationNumber) {
        return CompanyDto.builder()
                .name("New company")
                .address("New address")
                .registrationNumber(registrationNumber)
                .build();
    }

    private void saveRegistrationNumber(Company company, String registrationNumber) {
        company.setRegistrationNumber(registrationNumber);
        companyRepository.save(company);
        flushAndClear();
    }

    private void flushAndClear() {
        entityManager.flush();
        entityManager.clear();
    }
}
