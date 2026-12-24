package ust.servicetool.service.root.domain.history.service.impl;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.persistence.EntityManager;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.services.exception.EntityNotFoundException;
import ust.servicetool.common.services.testutils.GenerationUtils;
import ust.servicetool.service.root.configuration.AbstractIntegrationTest;
import ust.servicetool.service.root.domain.company.repository.CompanyRepository;
import ust.servicetool.service.root.domain.contract.UnitOwnershipType;
import ust.servicetool.service.root.domain.contract.repository.ContractRepository;
import ust.servicetool.service.root.domain.history.History;
import ust.servicetool.service.root.domain.history.HistoryAction;
import ust.servicetool.service.root.domain.history.HistoryChangeItem;
import ust.servicetool.service.root.domain.history.HistoryEntityType;
import ust.servicetool.service.root.domain.history.HistoryOperationType;
import ust.servicetool.service.root.domain.history.dto.BaseEntityHistoryDto;
import ust.servicetool.service.root.domain.history.dto.HistoryDto;
import ust.servicetool.service.root.domain.history.dto.HistorySearchResultDto;
import ust.servicetool.service.root.domain.history.exception.HistoryException;
import ust.servicetool.service.root.domain.history.exception.code.HistoryExceptionCode;
import ust.servicetool.service.root.domain.history.filter.HistoryFilter;
import ust.servicetool.service.root.domain.history.repository.HistoryRepository;
import ust.servicetool.service.root.domain.user.Worker;
import ust.servicetool.service.root.domain.user.repository.UserRepository;
import ust.servicetool.service.root.domain.user.repository.WorkerRepository;
import ust.servicetool.service.root.domain.user.service.AuthorizedUserService;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.when;
import static ust.servicetool.service.root.domain.company.datafactory.CompanyTestData.createTestCompany;
import static ust.servicetool.service.root.domain.contract.datafactory.ContractTestData.createTestContract;
import static ust.servicetool.service.root.domain.user.datafactory.WorkerTestData.createTestWorker;

class HistoryServiceImplIT extends AbstractIntegrationTest {

    @Autowired
    private HistoryServiceImpl historyService;

    @Autowired
    private HistoryRepository historyRepository;

    @Autowired
    private WorkerRepository workerRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private ContractRepository contractRepository;

    @MockitoBean
    private AuthorizedUserService authorizedUserService;

    private Worker adminWorker;
    private History firstHistory;
    private History secondHistory;

    @BeforeEach
    void setUp() {
        historyRepository.deleteAll();
        workerRepository.deleteAll();
        userRepository.deleteAll();

        adminWorker = createTestWorker(1, new ArrayList<>());
        adminWorker.setRoles(Set.of(Role.ROLE_ADMIN));
        adminWorker.setCurrentRole(Role.ROLE_ADMIN);
        adminWorker = workerRepository.save(adminWorker);

        firstHistory = historyRepository.save(
                History.builder()
                        .entityId(101L)
                        .entityType(HistoryEntityType.TRUCK)
                        .linkedEntityId(null)
                        .linkedEntityType(null)
                        .createdByUser(adminWorker)
                        .operationType(HistoryOperationType.CREATE)
                        .action(HistoryAction.CREATE_TRUCK)
                        .changes(List.of(
                                HistoryChangeItem.builder()
                                        .fieldName("serialNumber")
                                        .newValue(objectMapper.valueToTree("ABC"))
                                        .build()
                        ))
                        .build()
        );

        secondHistory = historyRepository.save(
                History.builder()
                        .entityId(202L)
                        .entityType(HistoryEntityType.ATTACHMENT)
                        .linkedEntityId(101L)
                        .linkedEntityType(HistoryEntityType.TRUCK)
                        .createdByUser(adminWorker)
                        .operationType(HistoryOperationType.UPDATE_LINKED_ENTITY)
                        .action(HistoryAction.ATTACH_ATTACHMENT_TO_TRUCK)
                        .changes(List.of(
                                HistoryChangeItem.builder()
                                        .fieldName("truck")
                                        .newValue(objectMapper.valueToTree("F-1"))
                                        .build()
                        ))
                        .build()
        );

        reset(authorizedUserService);
        when(authorizedUserService.findAuthorizedUser()).thenReturn(Optional.of(adminWorker));
    }

    @AfterEach
    void tearDown() {
        historyRepository.deleteAll();
        workerRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void findById_shouldReturnHistory_whenHistoryExists() {
        var result = historyService.findById(firstHistory.getId());

        assertThat(result)
                .isPresent()
                .get()
                .extracting(History::getId)
                .isEqualTo(firstHistory.getId());
    }

    @Test
    void getByIdOrThrow_shouldThrowException_whenHistoryDoesNotExist() {
        var nonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstHistory.getId(),
                secondHistory.getId()
        );

        assertThatThrownBy(() -> historyService.getByIdOrThrow(nonExistingId))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void findAll_shouldReturnAllHistory_whenFilterIsEmpty() {
        var filter = HistoryFilter.builder()
                .page(1)
                .pageSize(20)
                .build();

        HistorySearchResultDto result = historyService.findAll(filter);

        assertThat(result.getCurrentPage()).isEqualTo(1);
        assertThat(result.getTotalPages()).isEqualTo(1);
        assertThat(result.getTotalMatches()).isEqualTo(2L);
        assertThat(result.getHistories()).hasSize(2);
    }

    @Test
    void findAll_shouldFilterByEntityIds() {
        var filter = HistoryFilter.builder()
                .entityIds(List.of(101L))
                .page(1)
                .pageSize(20)
                .build();

        var result = historyService.findAll(filter);

        assertThat(result.getTotalMatches()).isEqualTo(1L);
        assertThat(result.getHistories())
                .hasSize(1)
                .extracting(HistoryDto::getId)
                .containsExactly(firstHistory.getId());
    }

    @Test
    void findAll_shouldFilterByEntityTypes() {
        var filter = HistoryFilter.builder()
                .entityTypes(List.of(HistoryEntityType.ATTACHMENT))
                .page(1)
                .pageSize(20)
                .build();

        var result = historyService.findAll(filter);

        assertThat(result.getTotalMatches()).isEqualTo(1L);
        assertThat(result.getHistories())
                .hasSize(1)
                .extracting(HistoryDto::getId)
                .containsExactly(secondHistory.getId());
    }

    @Test
    void findAll_shouldFilterByLinkedEntityIds() {
        var filter = HistoryFilter.builder()
                .linkedEntityIds(List.of(101L))
                .page(1)
                .pageSize(20)
                .build();

        var result = historyService.findAll(filter);

        assertThat(result.getTotalMatches()).isEqualTo(1L);
        assertThat(result.getHistories())
                .hasSize(1)
                .extracting(HistoryDto::getId)
                .containsExactly(secondHistory.getId());
    }

    @Test
    void findAll_shouldFilterByOperationTypes() {
        var filter = HistoryFilter.builder()
                .operationTypes(List.of(HistoryOperationType.UPDATE_LINKED_ENTITY))
                .page(1)
                .pageSize(20)
                .build();

        var result = historyService.findAll(filter);

        assertThat(result.getTotalMatches()).isEqualTo(1L);
        assertThat(result.getHistories())
                .hasSize(1)
                .extracting(HistoryDto::getId)
                .containsExactly(secondHistory.getId());
    }

    @Test
    void findAll_shouldFilterByActions() {
        var filter = HistoryFilter.builder()
                .actions(List.of(HistoryAction.CREATE_TRUCK))
                .page(1)
                .pageSize(20)
                .build();

        var result = historyService.findAll(filter);

        assertThat(result.getTotalMatches()).isEqualTo(1L);
        assertThat(result.getHistories())
                .hasSize(1)
                .extracting(HistoryDto::getId)
                .containsExactly(firstHistory.getId());
    }

    @Test
    void createHistoryForNewEntity_shouldCreateHistoryWithCreateOperation() {
        var newEntity = TestHistoryDto.builder()
                .id(10L)
                .name("Truck A")
                .count(1)
                .build();

        var result = historyService.createHistoryForNewEntity(
                newEntity,
                10L,
                HistoryEntityType.TRUCK,
                HistoryAction.CREATE_TRUCK
        );

        assertThat(result).isNotNull();
        assertThat(result.getEntityId()).isEqualTo(10L);
        assertThat(result.getEntityType()).isEqualTo(HistoryEntityType.TRUCK);
        assertThat(result.getOperationType()).isEqualTo(HistoryOperationType.CREATE);
        assertThat(result.getAction()).isEqualTo(HistoryAction.CREATE_TRUCK);
        assertThat(result.getCreatedByUser().getId()).isEqualTo(adminWorker.getId());
        assertThat(result.getChanges()).isNotEmpty();
    }

    @Test
    void createHistoryForNewEntity_shouldCreateHistoryWithoutAuthor_whenThereIsNoAuthentication() {
        when(authorizedUserService.findAuthorizedUser()).thenReturn(Optional.empty());
        var newEntity = TestHistoryDto.builder()
                .id(10L)
                .name("Truck A")
                .build();

        var created = historyService.createHistoryForNewEntity(newEntity, 10L, HistoryEntityType.TRUCK,
                HistoryAction.CREATE_TRUCK);
        entityManager.flush();
        entityManager.clear();

        assertThat(historyRepository.findById(created.getId()))
                .isPresent()
                .get()
                .extracting(History::getCreatedByUser)
                .isNull();
        var result = historyService.findAll(HistoryFilter.builder()
                .entityIds(List.of(10L))
                .page(1)
                .pageSize(20)
                .build());
        assertThat(result.getHistories())
                .singleElement()
                .extracting(HistoryDto::getCreatedByUser)
                .isNull();
    }

    @Test
    void findAll_shouldReturnNumberOfLinkedContract() {
        var company = companyRepository.save(createTestCompany(1, false));
        var contract = contractRepository.save(
                createTestContract(1, UnitOwnershipType.SALE, LocalDate.now(), null, company));
        var linkedHistory = historyRepository.save(History.builder()
                .entityId(101L)
                .entityType(HistoryEntityType.TRUCK)
                .linkedEntityId(contract.getId())
                .linkedEntityType(HistoryEntityType.CONTRACT)
                .createdByUser(adminWorker)
                .operationType(HistoryOperationType.UPDATE_LINKED_ENTITY)
                .action(HistoryAction.ATTACH_TRUCK_TO_CONTRACT)
                .changes(firstHistory.getChanges())
                .build());

        var result = historyService.findAll(HistoryFilter.builder()
                .entityIds(List.of(101L))
                .page(1)
                .pageSize(20)
                .build());

        assertThat(result.getHistories())
                .extracting(HistoryDto::getId, HistoryDto::getLinkedContractNumber)
                .containsExactlyInAnyOrder(
                        tuple(firstHistory.getId(), null),
                        tuple(linkedHistory.getId(), contract.getContractNumber()));
    }

    @Test
    void createHistoryForNewEntity_shouldThrowHistoryException_whenEntityCannotBeSerialized() {
        var newEntity = new NotSerializableHistoryDto();

        assertThatThrownBy(() -> historyService.createHistoryForNewEntity(newEntity, 10L, HistoryEntityType.TRUCK,
                HistoryAction.CREATE_TRUCK))
                .isInstanceOf(HistoryException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", HistoryExceptionCode.HISTORY_CANNOT_BE_SAVED)
                .hasCauseInstanceOf(JacksonException.class);
    }

    @Test
    void createHistoryForNewLinkedEntity_shouldCreateHistoryWithLinkedInfo() {
        var newEntity = TestHistoryDto.builder()
                .id(20L)
                .name("Attachment A")
                .count(2)
                .build();

        var result = historyService.createHistoryForNewLinkedEntity(
                newEntity,
                20L,
                HistoryEntityType.ATTACHMENT,
                10L,
                HistoryEntityType.TRUCK,
                HistoryAction.ATTACH_ATTACHMENT_TO_TRUCK
        );

        assertThat(result).isNotNull();
        assertThat(result.getEntityId()).isEqualTo(20L);
        assertThat(result.getEntityType()).isEqualTo(HistoryEntityType.ATTACHMENT);
        assertThat(result.getLinkedEntityId()).isEqualTo(10L);
        assertThat(result.getLinkedEntityType()).isEqualTo(HistoryEntityType.TRUCK);
        assertThat(result.getOperationType()).isEqualTo(HistoryOperationType.CREATE_LINKED_ENTITY);
        assertThat(result.getAction()).isEqualTo(HistoryAction.ATTACH_ATTACHMENT_TO_TRUCK);
    }

    @Test
    void createHistoryForUpdatedEntity_shouldReturnNull_whenNoChangesDetected() {
        var oldEntity = TestHistoryDto.builder()
                .id(1L)
                .name("Same")
                .count(10)
                .tags(List.of("A", "B"))
                .build();

        var newEntity = TestHistoryDto.builder()
                .id(1L)
                .name("Same")
                .count(10)
                .tags(List.of("A", "B"))
                .build();

        var result = historyService.createHistoryForUpdatedEntity(
                oldEntity,
                newEntity,
                1L,
                HistoryEntityType.TRUCK,
                HistoryAction.UPDATE_TRUCK
        );

        assertThat(result).isNull();
    }

    @Test
    void createHistoryForUpdatedEntity_shouldCreateChangeForSimpleField() {
        var oldEntity = TestHistoryDto.builder()
                .id(1L)
                .name("Old")
                .count(10)
                .build();

        var newEntity = TestHistoryDto.builder()
                .id(1L)
                .name("New")
                .count(10)
                .build();

        var result = historyService.createHistoryForUpdatedEntity(
                oldEntity,
                newEntity,
                1L,
                HistoryEntityType.TRUCK,
                HistoryAction.UPDATE_TRUCK
        );

        assertThat(result).isNotNull();
        assertThat(result.getChanges())
                .anySatisfy(change -> {
                    assertThat(change.getFieldName()).isEqualTo("name");
                    assertThat(change.getOldValue()).isEqualTo(objectMapper.valueToTree("Old"));
                    assertThat(change.getNewValue()).isEqualTo(objectMapper.valueToTree("New"));
                });
    }

    @Test
    void createHistoryForUpdatedEntity_shouldCreateChangeForRemovedField() {
        var oldEntity = TestHistoryDto.builder()
                .id(1L)
                .name("Truck")
                .count(10)
                .build();

        var newEntity = TestHistoryNullableDto.builder()
                .id(1L)
                .name("Truck")
                .build();

        var result = historyService.createHistory(
                oldEntity,
                newEntity,
                1L,
                HistoryEntityType.TRUCK,
                null,
                null,
                HistoryOperationType.UPDATE,
                HistoryAction.UPDATE_TRUCK
        );

        assertThat(result).isNotNull();
        assertThat(result.getChanges())
                .anySatisfy(change -> {
                    assertThat(change.getFieldName()).isEqualTo("count");
                    assertThat(change.getOldValue()).isEqualTo(objectMapper.valueToTree(10));
                    assertThat(change.getNewValue()).isNull();
                });
    }

    @Test
    void createHistory_shouldCreateChangeForAddedField() {
        var oldEntity = TestHistoryNullableDto.builder()
                .id(1L)
                .name("Truck")
                .build();

        var newEntity = TestHistoryDto.builder()
                .id(1L)
                .name("Truck")
                .count(10)
                .build();

        var result = historyService.createHistory(
                oldEntity,
                newEntity,
                1L,
                HistoryEntityType.TRUCK,
                null,
                null,
                HistoryOperationType.UPDATE,
                HistoryAction.UPDATE_TRUCK
        );

        assertThat(result).isNotNull();
        assertThat(result.getChanges())
                .anySatisfy(change -> {
                    assertThat(change.getFieldName()).isEqualTo("count");
                    assertThat(change.getOldValue()).isNull();
                    assertThat(change.getNewValue()).isEqualTo(objectMapper.valueToTree(10));
                });
    }

    @Test
    void createHistoryForUpdatedEntity_shouldCreateChangeForAddedArrayElements() {
        var oldEntity = TestHistoryDto.builder()
                .id(1L)
                .name("Truck")
                .tags(List.of("A"))
                .build();

        var newEntity = TestHistoryDto.builder()
                .id(1L)
                .name("Truck")
                .tags(List.of("A", "B", "C"))
                .build();

        var result = historyService.createHistoryForUpdatedEntity(
                oldEntity,
                newEntity,
                1L,
                HistoryEntityType.TRUCK,
                HistoryAction.UPDATE_TRUCK
        );

        assertThat(result).isNotNull();
        assertThat(result.getChanges())
                .anySatisfy(change -> {
                    assertThat(change.getFieldName()).isEqualTo("tags");
                    assertThat(change.getOldValue()).isEqualTo(objectMapper.valueToTree(List.of("A")));
                    assertThat(change.getNewValue()).isEqualTo(objectMapper.valueToTree(List.of("A", "B", "C")));
                });
    }

    @Test
    void createHistoryForUpdatedEntity_shouldCreateChangeForRemovedArrayElements() {
        var oldEntity = TestHistoryDto.builder()
                .id(1L)
                .name("Truck")
                .tags(List.of("A", "B", "C"))
                .build();

        var newEntity = TestHistoryDto.builder()
                .id(1L)
                .name("Truck")
                .tags(List.of("A"))
                .build();

        var result = historyService.createHistoryForUpdatedEntity(
                oldEntity,
                newEntity,
                1L,
                HistoryEntityType.TRUCK,
                HistoryAction.UPDATE_TRUCK
        );

        assertThat(result).isNotNull();
        assertThat(result.getChanges())
                .anySatisfy(change -> {
                    assertThat(change.getFieldName()).isEqualTo("tags");
                    assertThat(change.getOldValue()).isEqualTo(objectMapper.valueToTree(List.of("A", "B", "C")));
                    assertThat(change.getNewValue()).isEqualTo(objectMapper.valueToTree(List.of("A")));
                });
    }

    @Test
    void createHistoryForUpdatedEntity_shouldCreateChangeForModifiedArrayItem() {
        var oldEntity = TestHistoryDto.builder()
                .id(1L)
                .name("Truck")
                .tags(List.of("A", "B"))
                .build();

        var newEntity = TestHistoryDto.builder()
                .id(1L)
                .name("Truck")
                .tags(List.of("A", "X"))
                .build();

        var result = historyService.createHistoryForUpdatedEntity(
                oldEntity,
                newEntity,
                1L,
                HistoryEntityType.TRUCK,
                HistoryAction.UPDATE_TRUCK
        );

        assertThat(result).isNotNull();
        assertThat(result.getChanges())
                .anySatisfy(change -> {
                    assertThat(change.getFieldName()).isEqualTo("tags");
                    assertThat(change.getOldValue()).isEqualTo(objectMapper.valueToTree(List.of("A", "B")));
                    assertThat(change.getNewValue()).isEqualTo(objectMapper.valueToTree(List.of("A", "X")));
                });
    }

    @Test
    void createHistoryForDeletedEntity_shouldCreateDeleteHistory_whenNewEntityIsNull() {
        var oldEntity = TestHistoryDto.builder()
                .id(1L)
                .name("Truck")
                .count(10)
                .build();

        var result = historyService.createHistoryForDeletedEntity(
                oldEntity,
                1L,
                HistoryEntityType.TRUCK,
                HistoryAction.DELETE_TRUCK
        );

        assertThat(result).isNotNull();
        assertThat(result.getOperationType()).isEqualTo(HistoryOperationType.DELETE);
        assertThat(result.getAction()).isEqualTo(HistoryAction.DELETE_TRUCK);
        assertThat(result.getChanges()).isNotEmpty();
    }

    @Test
    void createHistoryForDeletedLinkedEntity_shouldCreateDeleteLinkedHistory_whenNewEntityIsNull() {
        var oldEntity = TestHistoryDto.builder()
                .id(20L)
                .name("Attachment")
                .count(5)
                .build();

        var result = historyService.createHistoryForDeletedLinkedEntity(
                oldEntity,
                20L,
                HistoryEntityType.ATTACHMENT,
                10L,
                HistoryEntityType.TRUCK,
                HistoryAction.DETACH_ATTACHMENT_FROM_TRUCK
        );

        assertThat(result).isNotNull();
        assertThat(result.getOperationType()).isEqualTo(HistoryOperationType.DELETE_LINKED_ENTITY);
        assertThat(result.getLinkedEntityId()).isEqualTo(10L);
        assertThat(result.getLinkedEntityType()).isEqualTo(HistoryEntityType.TRUCK);
        assertThat(result.getAction()).isEqualTo(HistoryAction.DETACH_ATTACHMENT_FROM_TRUCK);
    }

    @Test
    void createHistoryForUpdatedLinkedEntity_shouldCreateUpdateLinkedHistory() {
        var oldEntity = TestHistoryDto.builder()
                .id(20L)
                .name("Old attachment")
                .count(1)
                .build();

        var newEntity = TestHistoryDto.builder()
                .id(20L)
                .name("New attachment")
                .count(1)
                .build();

        var result = historyService.createHistoryForUpdatedLinkedEntity(
                oldEntity,
                newEntity,
                20L,
                HistoryEntityType.ATTACHMENT,
                10L,
                HistoryEntityType.TRUCK,
                HistoryAction.ATTACH_ATTACHMENT_TO_TRUCK
        );

        assertThat(result).isNotNull();
        assertThat(result.getEntityId()).isEqualTo(20L);
        assertThat(result.getEntityType()).isEqualTo(HistoryEntityType.ATTACHMENT);
        assertThat(result.getLinkedEntityId()).isEqualTo(10L);
        assertThat(result.getLinkedEntityType()).isEqualTo(HistoryEntityType.TRUCK);
        assertThat(result.getOperationType()).isEqualTo(HistoryOperationType.UPDATE_LINKED_ENTITY);
        assertThat(result.getAction()).isEqualTo(HistoryAction.ATTACH_ATTACHMENT_TO_TRUCK);
        assertThat(result.getChanges())
                .anySatisfy(change -> {
                    assertThat(change.getFieldName()).isEqualTo("name");
                    assertThat(change.getOldValue()).isEqualTo(objectMapper.valueToTree("Old attachment"));
                    assertThat(change.getNewValue()).isEqualTo(objectMapper.valueToTree("New attachment"));
                });
    }

    @Test
    void createHistoryForDeletedEntity_shouldCreateDeleteHistory_whenOldAndNewEntitiesProvided() {
        var oldEntity = TestHistoryDto.builder()
                .id(1L)
                .name("Truck")
                .count(10)
                .build();

        var newEntity = TestHistoryDto.builder()
                .id(1L)
                .name("Truck")
                .count(11)
                .build();

        var result = historyService.createHistoryForDeletedEntity(
                oldEntity,
                newEntity,
                1L,
                HistoryEntityType.TRUCK,
                HistoryAction.DELETE_TRUCK
        );

        assertThat(result).isNotNull();
        assertThat(result.getOperationType()).isEqualTo(HistoryOperationType.DELETE);
        assertThat(result.getAction()).isEqualTo(HistoryAction.DELETE_TRUCK);
        assertThat(result.getChanges())
                .anySatisfy(change -> {
                    assertThat(change.getFieldName()).isEqualTo("count");
                    assertThat(change.getOldValue()).isEqualTo(objectMapper.valueToTree(10));
                    assertThat(change.getNewValue()).isEqualTo(objectMapper.valueToTree(11));
                });
    }

    @Test
    void createHistoryForDeletedLinkedEntity_shouldCreateDeleteLinkedHistory_whenOldAndNewEntitiesProvided() {
        var oldEntity = TestHistoryDto.builder()
                .id(20L)
                .name("Attachment")
                .count(5)
                .build();

        var newEntity = TestHistoryDto.builder()
                .id(20L)
                .name("Attachment updated")
                .count(5)
                .build();

        var result = historyService.createHistoryForDeletedLinkedEntity(
                oldEntity,
                newEntity,
                20L,
                HistoryEntityType.ATTACHMENT,
                10L,
                HistoryEntityType.TRUCK,
                HistoryAction.DETACH_ATTACHMENT_FROM_TRUCK
        );

        assertThat(result).isNotNull();
        assertThat(result.getOperationType()).isEqualTo(HistoryOperationType.DELETE_LINKED_ENTITY);
        assertThat(result.getLinkedEntityId()).isEqualTo(10L);
        assertThat(result.getLinkedEntityType()).isEqualTo(HistoryEntityType.TRUCK);
        assertThat(result.getAction()).isEqualTo(HistoryAction.DETACH_ATTACHMENT_FROM_TRUCK);
        assertThat(result.getChanges())
                .anySatisfy(change -> {
                    assertThat(change.getFieldName()).isEqualTo("name");
                    assertThat(change.getOldValue()).isEqualTo(objectMapper.valueToTree("Attachment"));
                    assertThat(change.getNewValue()).isEqualTo(objectMapper.valueToTree("Attachment updated"));
                });
    }

    @Test
    void createHistoryForUpdatedEntity_shouldCreateChangeForAddedObjectsInList() {
        var oldObjs = List.of(
                TestHistoryNullableDto.builder().id(1L).name("A").count(10).build()
        );
        var newObjs = List.of(
                TestHistoryNullableDto.builder().id(1L).name("A").count(10).build(),
                TestHistoryNullableDto.builder().id(2L).name("B").count(20).build(),
                TestHistoryNullableDto.builder().id(3L).name("C").count(30).build()
        );

        var oldEntity = TestHistoryListDto.builder()
                .id(1L)
                .name("Truck")
                .objs(oldObjs)
                .build();

        var newEntity = TestHistoryListDto.builder()
                .id(1L)
                .name("Truck")
                .objs(newObjs)
                .build();

        var result = historyService.createHistoryForUpdatedEntity(
                oldEntity,
                newEntity,
                1L,
                HistoryEntityType.TRUCK,
                HistoryAction.UPDATE_TRUCK
        );

        assertThat(result).isNotNull();
        assertThat(result.getChanges())
                .anySatisfy(change -> {
                    assertThat(change.getFieldName()).isEqualTo("objs");
                    assertThat(change.getOldValue().toString())
                            .isEqualTo(objectMapper.valueToTree(oldObjs).toString());
                    assertThat(change.getNewValue().toString())
                            .isEqualTo(objectMapper.valueToTree(newObjs).toString());
                });
    }

    @Test
    void createHistoryForUpdatedEntity_shouldCreateChangeForRemovedObjectsFromList() {
        var oldEntity = TestHistoryListDto.builder()
                .id(1L)
                .name("Truck")
                .objs(List.of(
                        TestHistoryNullableDto.builder().id(1L).name("A").count(10).build(),
                        TestHistoryNullableDto.builder().id(2L).name("B").count(20).build(),
                        TestHistoryNullableDto.builder().id(3L).name("C").count(30).build()
                ))
                .build();

        var newEntity = TestHistoryListDto.builder()
                .id(1L)
                .name("Truck")
                .objs(List.of(
                        TestHistoryNullableDto.builder().id(1L).name("A").count(10).build()
                ))
                .build();

        var result = historyService.createHistoryForUpdatedEntity(
                oldEntity,
                newEntity,
                1L,
                HistoryEntityType.TRUCK,
                HistoryAction.UPDATE_TRUCK
        );

        assertThat(result).isNotNull();
        assertThat(result.getChanges())
                .anySatisfy(change -> {
                    assertThat(change.getFieldName()).isEqualTo("objs");
                    assertThat(change.getOldValue().toString())
                            .isEqualTo(objectMapper.valueToTree(List.of(
                                    TestHistoryNullableDto.builder().id(1L).name("A").count(10).build(),
                                    TestHistoryNullableDto.builder().id(2L).name("B").count(20).build(),
                                    TestHistoryNullableDto.builder().id(3L).name("C").count(30).build()
                            )).toString());
                    assertThat(change.getNewValue().toString())
                            .isEqualTo(objectMapper.valueToTree(List.of(
                                    TestHistoryNullableDto.builder().id(1L).name("A").count(10).build()
                            )).toString());
                });
    }

    @Test
    void createHistoryForUpdatedEntity_shouldCreateChangeForModifiedObjectInList() {
        var oldObjs = List.of(
                TestHistoryNullableDto.builder().id(1L).name("A").count(10).build(),
                TestHistoryNullableDto.builder().id(2L).name("B").count(20).build()
        );
        var newObjs = List.of(
                TestHistoryNullableDto.builder().id(1L).name("A").count(10).build(),
                TestHistoryNullableDto.builder().id(2L).name("X").count(99).build()
        );

        var oldEntity = TestHistoryListDto.builder()
                .id(1L)
                .name("Truck")
                .objs(oldObjs)
                .build();

        var newEntity = TestHistoryListDto.builder()
                .id(1L)
                .name("Truck")
                .objs(newObjs)
                .build();

        var result = historyService.createHistoryForUpdatedEntity(
                oldEntity,
                newEntity,
                1L,
                HistoryEntityType.TRUCK,
                HistoryAction.UPDATE_TRUCK
        );

        assertThat(result).isNotNull();
        assertThat(result.getChanges())
                .anySatisfy(change -> {
                    assertThat(change.getFieldName()).isEqualTo("objs");
                    assertThat(change.getOldValue().toString())
                            .isEqualTo(objectMapper.valueToTree(oldObjs).toString());
                    assertThat(change.getNewValue().toString())
                            .isEqualTo(objectMapper.valueToTree(newObjs).toString());
                });
    }

    @Test
    void createHistoryForUpdatedEntity_shouldReturnNull_whenObjectListIsEqual() {
        var oldEntity = TestHistoryListDto.builder()
                .id(1L)
                .name("Truck")
                .objs(List.of(
                        TestHistoryNullableDto.builder().id(1L).name("A").count(10).build(),
                        TestHistoryNullableDto.builder().id(2L).name("B").count(20).build()
                ))
                .build();

        var newEntity = TestHistoryListDto.builder()
                .id(1L)
                .name("Truck")
                .objs(List.of(
                        TestHistoryNullableDto.builder().id(1L).name("A").count(10).build(),
                        TestHistoryNullableDto.builder().id(2L).name("B").count(20).build()
                ))
                .build();

        var result = historyService.createHistoryForUpdatedEntity(
                oldEntity,
                newEntity,
                1L,
                HistoryEntityType.TRUCK,
                HistoryAction.UPDATE_TRUCK
        );

        assertThat(result).isNull();
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @NoArgsConstructor
    @AllArgsConstructor
    @Getter
    @Setter
    @SuperBuilder
    private static class TestHistoryDto implements BaseEntityHistoryDto {

        private Long id;
        private String name;
        private Integer count;
        private List<String> tags;
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @NoArgsConstructor
    @AllArgsConstructor
    @Getter
    @Setter
    @Builder
    private static class TestHistoryNullableDto implements BaseEntityHistoryDto {

        private Long id;
        private String name;
        private Integer count;
    }

    private static class NotSerializableHistoryDto implements BaseEntityHistoryDto {

        @Override
        public Long getId() {
            throw new UnsupportedOperationException();
        }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @NoArgsConstructor
    @AllArgsConstructor
    @Getter
    @Setter
    @SuperBuilder
    private static class TestHistoryListDto implements BaseEntityHistoryDto {

        private Long id;
        private String name;
        private Integer count;
        private List<TestHistoryNullableDto> objs;
    }
}
