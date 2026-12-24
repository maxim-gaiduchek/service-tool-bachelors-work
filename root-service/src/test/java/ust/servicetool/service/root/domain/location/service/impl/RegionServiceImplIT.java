package ust.servicetool.service.root.domain.location.service.impl;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.services.exception.EntityNotFoundException;
import ust.servicetool.common.services.exception.ValidationException;
import ust.servicetool.common.services.testutils.GenerationUtils;
import ust.servicetool.service.root.configuration.AbstractIntegrationTest;
import ust.servicetool.service.root.domain.history.History;
import ust.servicetool.service.root.domain.history.HistoryAction;
import ust.servicetool.service.root.domain.history.HistoryEntityType;
import ust.servicetool.service.root.domain.history.repository.HistoryRepository;
import ust.servicetool.service.root.domain.location.Region;
import ust.servicetool.service.root.domain.location.dto.RegionDto;
import ust.servicetool.service.root.domain.location.repository.LocationRepository;
import ust.servicetool.service.root.domain.location.repository.RegionRepository;
import ust.servicetool.service.root.domain.user.User;
import ust.servicetool.service.root.domain.user.service.AuthorizedUserService;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;
import static ust.servicetool.service.root.domain.location.datafactory.RegionTestData.createTestRegion;

class RegionServiceImplIT extends AbstractIntegrationTest {

    @Autowired
    private RegionServiceImpl regionService;

    @Autowired
    private LocationRepository locationRepository;
    @Autowired
    private RegionRepository regionRepository;
    @Autowired
    private HistoryRepository historyRepository;

    @MockitoBean
    private AuthorizedUserService authorizedUserService;

    private Region firstRegion;
    private Region secondRegion;
    private Region deletedRegion;

    @BeforeEach
    void setUp() {
        locationRepository.deleteAll();
        regionRepository.deleteAll();

        firstRegion = regionRepository.save(createTestRegion(1, false));
        secondRegion = regionRepository.save(createTestRegion(2, false));
        deletedRegion = regionRepository.save(createTestRegion(3, true));

        var authorizedUser = User.builder()
                .id(1L)
                .currentRole(Role.ROLE_ADMIN)
                .build();
        when(authorizedUserService.getAuthorizedUser()).thenReturn(authorizedUser);
    }

    @AfterEach
    void tearDown() {
        locationRepository.deleteAll();
        regionRepository.deleteAll();
    }

    @Test
    void createUpdateDelete_shouldWriteRegionHistory() {
        historyRepository.deleteAll();
        var created = regionService.create(RegionDto.builder().name("History region").build());
        regionService.update(created.getId(), RegionDto.builder()
                .name("History region")
                .description("Updated description")
                .build());
        regionService.delete(created.getId());

        assertThat(historyRepository.findAll())
                .allSatisfy(history -> {
                    assertThat(history.getEntityId()).isEqualTo(created.getId());
                    assertThat(history.getEntityType()).isEqualTo(HistoryEntityType.REGION);
                })
                .extracting(History::getAction)
                .containsExactlyInAnyOrder(HistoryAction.CREATE_REGION, HistoryAction.UPDATE_REGION,
                        HistoryAction.DELETE_REGION);
    }

    @Test
    void findById_shouldReturnRegion_whenRegionExists() {
        var result = regionService.findById(firstRegion.getId());

        assertThat(result)
                .isPresent()
                .get()
                .extracting(Region::getId)
                .isEqualTo(firstRegion.getId());
    }

    @Test
    void getByIdOrThrow_shouldThrowException_whenRegionDoesNotExist() {
        var nonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstRegion.getId(),
                secondRegion.getId(),
                deletedRegion.getId()
        );

        assertThatThrownBy(() -> regionService.getByIdOrThrow(nonExistingId))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void findAll_shouldReturnOnlyNonDeletedRegions() {
        var result = regionService.findAll();

        assertThat(result)
                .hasSize(2)
                .extracting(Region::getId)
                .containsExactlyInAnyOrder(firstRegion.getId(), secondRegion.getId());

        assertThat(result)
                .extracting(Region::getDeleted)
                .containsOnly(false);
    }

    @Test
    void findAllByIds_shouldReturnAllFoundRegions() {
        var result = regionService.findAllByIds(List.of(firstRegion.getId(), secondRegion.getId()));

        assertThat(result)
                .hasSize(2)
                .extracting(Region::getId)
                .containsExactlyInAnyOrder(firstRegion.getId(), secondRegion.getId());
    }

    @Test
    void findAllByIds_shouldReturnEmptyList_whenNoRegionsExist() {
        var firstNonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstRegion.getId(),
                secondRegion.getId(),
                deletedRegion.getId()
        );
        var secondNonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstRegion.getId(),
                secondRegion.getId(),
                deletedRegion.getId(),
                firstNonExistingId
        );
        var ids = List.of(firstNonExistingId, secondNonExistingId);

        var result = regionService.findAllByIds(ids);

        assertThat(result).isEmpty();
    }

    @Test
    void getAllByIdsOrThrow_shouldReturnAllRegions_whenAllRegionsExist() {
        var ids = List.of(firstRegion.getId(), secondRegion.getId());

        var result = regionService.getAllByIdsOrThrow(ids);

        assertThat(result)
                .hasSize(2)
                .extracting(Region::getId)
                .containsExactlyInAnyOrder(firstRegion.getId(), secondRegion.getId());
    }

    @Test
    void getAllByIdsOrThrow_shouldThrowException_whenAnyRegionDoesNotExist() {
        var nonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstRegion.getId(),
                secondRegion.getId(),
                deletedRegion.getId()
        );
        var ids = List.of(firstRegion.getId(), nonExistingId);

        assertThatThrownBy(() -> regionService.getAllByIdsOrThrow(ids))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void create_shouldCreateRegion_whenNameIsUnique() {
        var regionDto = RegionDto.builder()
                .name("New region")
                .description("New description")
                .deleted(true)
                .build();

        var created = regionService.create(regionDto);

        assertThat(created.getId()).isNotNull();
        assertThat(created.getName()).isEqualTo(regionDto.getName());
        assertThat(created.getDescription()).isEqualTo(regionDto.getDescription());
        assertThat(created.getDeleted()).isFalse();

        var persisted = regionRepository.findById(created.getId());

        assertThat(persisted)
                .isPresent()
                .get()
                .satisfies(region -> {
                    assertThat(region.getName()).isEqualTo(regionDto.getName());
                    assertThat(region.getDescription()).isEqualTo(regionDto.getDescription());
                    assertThat(region.getDeleted()).isFalse();
                });
    }

    @Test
    void create_shouldThrowValidationException_whenNameAlreadyExists() {
        var regionDto = RegionDto.builder()
                .name(firstRegion.getName())
                .description("Another description")
                .build();

        assertThatThrownBy(() -> regionService.create(regionDto))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void update_shouldUpdateRegion_whenDataIsValid() {
        var regionDto = RegionDto.builder()
                .id(firstRegion.getId())
                .name("Updated region name")
                .description("Updated region description")
                .deleted(true)
                .build();

        var updated = regionService.update(firstRegion.getId(), regionDto);

        assertThat(updated.getId()).isEqualTo(firstRegion.getId());
        assertThat(updated.getName()).isEqualTo(regionDto.getName());
        assertThat(updated.getDescription()).isEqualTo(regionDto.getDescription());
        assertThat(updated.getDeleted()).isEqualTo(firstRegion.getDeleted());

        var persisted = regionRepository.findById(firstRegion.getId());

        assertThat(persisted)
                .isPresent()
                .get()
                .satisfies(region -> {
                    assertThat(region.getId()).isEqualTo(firstRegion.getId());
                    assertThat(region.getName()).isEqualTo(regionDto.getName());
                    assertThat(region.getDescription()).isEqualTo(regionDto.getDescription());
                    assertThat(region.getDeleted()).isEqualTo(firstRegion.getDeleted());
                });
    }

    @Test
    void update_shouldThrowEntityNotFoundException_whenRegionDoesNotExist() {
        var nonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstRegion.getId(),
                secondRegion.getId(),
                deletedRegion.getId()
        );
        var regionDto = RegionDto.builder()
                .id(nonExistingId)
                .name("Updated region name")
                .description("Updated region description")
                .build();

        assertThatThrownBy(() -> regionService.update(nonExistingId, regionDto))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void update_shouldThrowValidationException_whenNameAlreadyExistsForAnotherRegion() {
        var id = firstRegion.getId();
        var regionDto = RegionDto.builder()
                .id(id)
                .name(secondRegion.getName())
                .description("Updated description")
                .build();

        assertThatThrownBy(() -> regionService.update(id, regionDto))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void delete_shouldMarkRegionAsDeleted() {
        regionService.delete(firstRegion.getId());

        var updated = regionRepository.findById(firstRegion.getId());

        assertThat(updated)
                .isPresent()
                .get()
                .extracting(Region::getDeleted)
                .isEqualTo(true);
    }
}
