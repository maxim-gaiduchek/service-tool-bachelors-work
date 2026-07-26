package ust.servicetool.service.root.domain.company.service.impl;

import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.services.exception.EntityNotFoundException;
import ust.servicetool.common.services.exception.ValidationException;
import ust.servicetool.common.services.testutils.GenerationUtils;
import ust.servicetool.service.root.configuration.AbstractIntegrationTest;
import ust.servicetool.service.root.domain.company.Company;
import ust.servicetool.service.root.domain.company.dto.CompanyDto;
import ust.servicetool.service.root.domain.company.filter.CompanyFilter;
import ust.servicetool.service.root.domain.company.repository.CompanyRepository;
import ust.servicetool.service.root.domain.user.User;
import ust.servicetool.service.root.domain.user.service.AuthorizedUserService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.List;

import static ust.servicetool.service.root.domain.company.datafactory.CompanyTestData.createTestCompany;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@Slf4j
class CompanyServiceImplTest extends AbstractIntegrationTest {

    @Autowired
    private CompanyServiceImpl companyService;

    @Autowired
    private CompanyRepository companyRepository;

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
}
