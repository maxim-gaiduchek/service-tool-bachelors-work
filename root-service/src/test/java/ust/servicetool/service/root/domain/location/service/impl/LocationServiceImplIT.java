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
import ust.servicetool.service.root.domain.company.Company;
import ust.servicetool.service.root.domain.company.dto.CompanyDto;
import ust.servicetool.service.root.domain.company.repository.CompanyRepository;
import ust.servicetool.service.root.domain.history.History;
import ust.servicetool.service.root.domain.history.HistoryAction;
import ust.servicetool.service.root.domain.history.HistoryEntityType;
import ust.servicetool.service.root.domain.history.repository.HistoryRepository;
import ust.servicetool.service.root.domain.location.Location;
import ust.servicetool.service.root.domain.location.Region;
import ust.servicetool.service.root.domain.location.dto.LocationDto;
import ust.servicetool.service.root.domain.location.dto.RegionDto;
import ust.servicetool.service.root.domain.location.filter.LocationFilter;
import ust.servicetool.service.root.domain.location.repository.LocationRepository;
import ust.servicetool.service.root.domain.location.repository.RegionRepository;
import ust.servicetool.service.root.domain.user.User;
import ust.servicetool.service.root.domain.user.service.AuthorizedUserService;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;
import static ust.servicetool.service.root.domain.company.datafactory.CompanyTestData.createTestCompany;
import static ust.servicetool.service.root.domain.location.datafactory.LocationTestData.createTestLocation;
import static ust.servicetool.service.root.domain.location.datafactory.RegionTestData.createTestRegion;

class LocationServiceImplIT extends AbstractIntegrationTest {

    @Autowired
    private LocationServiceImpl locationService;

    @Autowired
    private LocationRepository locationRepository;
    @Autowired
    private RegionRepository regionRepository;
    @Autowired
    private CompanyRepository companyRepository;
    @Autowired
    private HistoryRepository historyRepository;
    @MockitoBean
    private AuthorizedUserService authorizedUserService;

    private Region firstRegion;
    private Region secondRegion;

    private Company firstCompany;
    private Company secondCompany;

    private Location firstLocation;
    private Location secondLocation;
    private Location deletedLocation;

    @BeforeEach
    void setUp() {
        locationRepository.deleteAll();
        regionRepository.deleteAll();
        companyRepository.deleteAll();

        firstRegion = regionRepository.save(createTestRegion(1, false));
        secondRegion = regionRepository.save(createTestRegion(2, false));

        firstCompany = companyRepository.save(createTestCompany(1, false));
        secondCompany = companyRepository.save(createTestCompany(2, false));

        firstLocation = locationRepository.save(
                createTestLocation(1, false, firstRegion, firstCompany)
        );
        secondLocation = locationRepository.save(
                createTestLocation(2, false, secondRegion, secondCompany)
        );
        deletedLocation = locationRepository.save(
                createTestLocation(3, true, secondRegion, secondCompany)
        );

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
        companyRepository.deleteAll();
    }

    private LocationDto buildLocationDto(Region region) {
        return LocationDto.builder()
                .name("History location")
                .address("History address")
                .region(RegionDto.builder().id(region.getId()).build())
                .company(CompanyDto.builder().id(firstCompany.getId()).build())
                .build();
    }

    @Test
    void findById_shouldReturnLocation_whenLocationExists() {
        var result = locationService.findById(firstLocation.getId());

        assertThat(result)
                .isPresent()
                .get()
                .extracting(Location::getId)
                .isEqualTo(firstLocation.getId());
    }

    @Test
    void getByIdOrThrow_shouldThrowException_whenLocationDoesNotExist() {
        var nonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstLocation.getId(),
                secondLocation.getId(),
                deletedLocation.getId()
        );

        assertThatThrownBy(() -> locationService.getByIdOrThrow(nonExistingId))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void findAll_shouldReturnAllLocations_whenFilterIsEmpty() {
        var filter = LocationFilter.builder()
                .page(1)
                .pageSize(20)
                .build();

        var result = locationService.findAll(filter);

        assertThat(result.getCurrentPage()).isEqualTo(1);
        assertThat(result.getTotalPages()).isEqualTo(1);
        assertThat(result.getTotalMatches()).isEqualTo(3L);
        assertThat(result.getLocations())
                .hasSize(3)
                .extracting(LocationDto::getId)
                .containsExactlyInAnyOrder(
                        firstLocation.getId(),
                        secondLocation.getId(),
                        deletedLocation.getId()
                );
    }

    @Test
    void findAll_shouldFilterByName() {
        var filter = LocationFilter.builder()
                .name("1")
                .page(1)
                .pageSize(20)
                .build();

        var result = locationService.findAll(filter);

        assertThat(result.getTotalMatches()).isEqualTo(1L);
        assertThat(result.getLocations())
                .hasSize(1)
                .extracting(LocationDto::getId)
                .containsExactly(firstLocation.getId());
    }

    @Test
    void findAll_shouldFilterByAddress() {
        var filter = LocationFilter.builder()
                .address("1")
                .page(1)
                .pageSize(20)
                .build();

        var result = locationService.findAll(filter);

        assertThat(result.getTotalMatches()).isEqualTo(1L);
        assertThat(result.getLocations())
                .hasSize(1)
                .extracting(LocationDto::getId)
                .containsExactly(firstLocation.getId());
    }

    @Test
    void findAll_shouldFilterByDeleted() {
        var filter = LocationFilter.builder()
                .deleted(true)
                .page(1)
                .pageSize(20)
                .build();

        var result = locationService.findAll(filter);

        assertThat(result.getTotalMatches()).isEqualTo(1L);
        assertThat(result.getLocations())
                .hasSize(1)
                .extracting(LocationDto::getId)
                .containsExactly(deletedLocation.getId());
    }

    @Test
    void findAll_shouldFilterByRegionIds() {
        var filter = LocationFilter.builder()
                .regionIds(List.of(firstRegion.getId()))
                .page(1)
                .pageSize(20)
                .build();

        var result = locationService.findAll(filter);

        assertThat(result.getTotalMatches()).isEqualTo(1L);
        assertThat(result.getLocations())
                .hasSize(1)
                .extracting(LocationDto::getId)
                .containsExactly(firstLocation.getId());
    }

    @Test
    void findAll_shouldReturnPagedResult() {
        var filter = LocationFilter.builder()
                .page(1)
                .pageSize(2)
                .build();

        var result = locationService.findAll(filter);

        assertThat(result.getCurrentPage()).isEqualTo(1);
        assertThat(result.getTotalPages()).isEqualTo(2);
        assertThat(result.getTotalMatches()).isEqualTo(3L);
        assertThat(result.getLocations()).hasSize(2);
    }

    @Test
    void findAll_shouldReturnSecondPage() {
        var filter = LocationFilter.builder()
                .page(2)
                .pageSize(2)
                .build();

        var result = locationService.findAll(filter);

        assertThat(result.getCurrentPage()).isEqualTo(2);
        assertThat(result.getTotalPages()).isEqualTo(2);
        assertThat(result.getTotalMatches()).isEqualTo(3L);
        assertThat(result.getLocations()).hasSize(1);
    }

    @Test
    void findAll_shouldSortByNameAsc() {
        var filter = LocationFilter.builder()
                .page(1)
                .pageSize(20)
                .sortBy("name")
                .sortDirection("ASC")
                .build();

        var result = locationService.findAll(filter);

        assertThat(result.getLocations())
                .extracting(LocationDto::getName)
                .isSorted();
    }

    @Test
    void findAll_shouldSortByRegionAsc() {
        var filter = LocationFilter.builder()
                .page(1)
                .pageSize(20)
                .sortBy("region")
                .sortDirection("ASC")
                .build();

        var result = locationService.findAll(filter);

        assertThat(result.getLocations())
                .extracting(location -> location.getRegion().getName())
                .isSorted();
    }

    @Test
    void findAll_shouldCombineFilters() {
        var filter = LocationFilter.builder()
                .name("3")
                .deleted(true)
                .regionIds(List.of(secondRegion.getId()))
                .page(1)
                .pageSize(20)
                .build();

        var result = locationService.findAll(filter);

        assertThat(result.getTotalMatches()).isEqualTo(1L);
        assertThat(result.getLocations())
                .hasSize(1)
                .extracting(LocationDto::getId)
                .containsExactly(deletedLocation.getId());
    }

    @Test
    void findAllByIds_shouldReturnAllFoundLocations() {
        var result = locationService.findAllByIds(
                List.of(firstLocation.getId(), secondLocation.getId())
        );

        assertThat(result)
                .hasSize(2)
                .extracting(Location::getId)
                .containsExactlyInAnyOrder(
                        firstLocation.getId(),
                        secondLocation.getId()
                );
    }

    @Test
    void findAllByIds_shouldReturnEmptyList_whenNoLocationsExist() {
        var firstNonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstLocation.getId(),
                secondLocation.getId(),
                deletedLocation.getId()
        );

        var secondNonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstLocation.getId(),
                secondLocation.getId(),
                deletedLocation.getId(),
                firstNonExistingId
        );

        var ids = List.of(firstNonExistingId, secondNonExistingId);

        var result = locationService.findAllByIds(ids);

        assertThat(result).isEmpty();
    }

    @Test
    void getAllByIdsOrThrow_shouldReturnAllLocations_whenAllLocationsExist() {
        var ids = List.of(firstLocation.getId(), secondLocation.getId());

        var result = locationService.getAllByIdsOrThrow(ids);

        assertThat(result)
                .hasSize(2)
                .extracting(Location::getId)
                .containsExactlyInAnyOrder(
                        firstLocation.getId(),
                        secondLocation.getId()
                );
    }

    @Test
    void getAllByIdsOrThrow_shouldThrowException_whenAnyLocationDoesNotExist() {
        var nonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstLocation.getId(),
                secondLocation.getId(),
                deletedLocation.getId()
        );

        var ids = List.of(firstLocation.getId(), nonExistingId);

        assertThatThrownBy(() -> locationService.getAllByIdsOrThrow(ids))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void create_shouldCreateLocation_whenDataIsValid() {
        var regionDto = RegionDto.builder()
                .id(firstRegion.getId())
                .build();

        var companyDto = CompanyDto.builder()
                .id(firstCompany.getId())
                .build();

        var locationDto = LocationDto.builder()
                .name("New location")
                .description("New description")
                .address("New address")
                .deleted(true)
                .region(regionDto)
                .company(companyDto)
                .build();

        var created = locationService.create(locationDto);

        assertThat(created.getId()).isNotNull();
        assertThat(created.getName()).isEqualTo(locationDto.getName());
        assertThat(created.getDescription()).isEqualTo(locationDto.getDescription());
        assertThat(created.getAddress()).isEqualTo(locationDto.getAddress());
        assertThat(created.getDeleted()).isFalse();

        assertThat(created.getRegion()).isNotNull();
        assertThat(created.getRegion().getId()).isEqualTo(firstRegion.getId());

        assertThat(created.getCompany()).isNotNull();
        assertThat(created.getCompany().getId()).isEqualTo(firstCompany.getId());

        var persisted = locationRepository.findById(created.getId());

        assertThat(persisted)
                .isPresent()
                .get()
                .satisfies(location -> {
                    assertThat(location.getName()).isEqualTo(locationDto.getName());
                    assertThat(location.getDescription()).isEqualTo(locationDto.getDescription());
                    assertThat(location.getAddress()).isEqualTo(locationDto.getAddress());
                    assertThat(location.getDeleted()).isFalse();

                    assertThat(location.getRegion()).isNotNull();
                    assertThat(location.getRegion().getId()).isEqualTo(firstRegion.getId());

                    assertThat(location.getCompany()).isNotNull();
                    assertThat(location.getCompany().getId()).isEqualTo(firstCompany.getId());
                });
    }

    @Test
    void createUpdateDelete_shouldWriteLocationHistory() {
        historyRepository.deleteAll();
        var created = locationService.create(buildLocationDto(firstRegion));
        locationService.update(created.getId(), buildLocationDto(secondRegion));
        locationService.delete(created.getId());

        assertThat(historyRepository.findAll())
                .allSatisfy(history -> {
                    assertThat(history.getEntityId()).isEqualTo(created.getId());
                    assertThat(history.getEntityType()).isEqualTo(HistoryEntityType.LOCATION);
                })
                .extracting(History::getAction)
                .containsExactlyInAnyOrder(HistoryAction.CREATE_LOCATION, HistoryAction.UPDATE_LOCATION,
                        HistoryAction.DELETE_LOCATION);
        assertThat(historyRepository.findAll())
                .filteredOn(history -> history.getAction() == HistoryAction.UPDATE_LOCATION)
                .singleElement()
                .satisfies(history -> assertThat(history.getChanges())
                        .singleElement()
                        .satisfies(change -> {
                            assertThat(change.getFieldName()).isEqualTo("region");
                            assertThat(change.getNewValue().get("id").asLong()).isEqualTo(secondRegion.getId());
                            assertThat(change.getNewValue().get("name").asText()).isEqualTo(secondRegion.getName());
                        }));
    }

    @Test
    void create_shouldThrowValidationException_whenNameAlreadyExistsInSameRegion() {
        var regionDto = RegionDto.builder()
                .id(firstRegion.getId())
                .build();

        var companyDto = CompanyDto.builder()
                .id(firstCompany.getId())
                .build();

        var locationDto = LocationDto.builder()
                .name(firstLocation.getName())
                .description("Another description")
                .address("Another address")
                .region(regionDto)
                .company(companyDto)
                .build();

        assertThatThrownBy(() -> locationService.create(locationDto))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void create_shouldThrowEntityNotFoundException_whenRegionDoesNotExist() {
        var nonExistingRegionId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstRegion.getId(),
                secondRegion.getId()
        );

        var regionDto = RegionDto.builder()
                .id(nonExistingRegionId)
                .build();

        var companyDto = CompanyDto.builder()
                .id(firstCompany.getId())
                .build();

        var locationDto = LocationDto.builder()
                .name("New location")
                .description("New description")
                .address("New address")
                .region(regionDto)
                .company(companyDto)
                .build();

        assertThatThrownBy(() -> locationService.create(locationDto))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void update_shouldUpdateLocation_whenDataIsValid() {
        var thirdRegion = regionRepository.save(createTestRegion(4, false));

        var regionDto = RegionDto.builder()
                .id(thirdRegion.getId())
                .build();

        var companyDto = CompanyDto.builder()
                .id(secondCompany.getId())
                .build();

        var locationDto = LocationDto.builder()
                .id(firstLocation.getId())
                .name("Updated location name")
                .description("Updated location description")
                .address("Updated location address")
                .deleted(true)
                .region(regionDto)
                .company(companyDto)
                .build();

        var updated = locationService.update(firstLocation.getId(), locationDto);

        assertThat(updated.getId()).isEqualTo(firstLocation.getId());
        assertThat(updated.getName()).isEqualTo(locationDto.getName());
        assertThat(updated.getDescription()).isEqualTo(locationDto.getDescription());
        assertThat(updated.getAddress()).isEqualTo(locationDto.getAddress());
        assertThat(updated.getDeleted()).isEqualTo(firstLocation.getDeleted());

        assertThat(updated.getRegion()).isNotNull();
        assertThat(updated.getRegion().getId()).isEqualTo(thirdRegion.getId());

        assertThat(updated.getCompany()).isNotNull();
        assertThat(updated.getCompany().getId()).isEqualTo(secondCompany.getId());

        var persisted = locationRepository.findById(firstLocation.getId());

        assertThat(persisted)
                .isPresent()
                .get()
                .satisfies(location -> {
                    assertThat(location.getId()).isEqualTo(firstLocation.getId());
                    assertThat(location.getName()).isEqualTo(locationDto.getName());
                    assertThat(location.getDescription()).isEqualTo(locationDto.getDescription());
                    assertThat(location.getAddress()).isEqualTo(locationDto.getAddress());
                    assertThat(location.getDeleted()).isEqualTo(firstLocation.getDeleted());

                    assertThat(location.getRegion()).isNotNull();
                    assertThat(location.getRegion().getId()).isEqualTo(thirdRegion.getId());

                    assertThat(location.getCompany()).isNotNull();
                    assertThat(location.getCompany().getId()).isEqualTo(secondCompany.getId());
                });
    }

    @Test
    void update_shouldThrowEntityNotFoundException_whenLocationDoesNotExist() {
        var nonExistingLocationId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstLocation.getId(),
                secondLocation.getId(),
                deletedLocation.getId()
        );

        var regionDto = RegionDto.builder()
                .id(firstRegion.getId())
                .build();

        var companyDto = CompanyDto.builder()
                .id(firstCompany.getId())
                .build();

        var locationDto = LocationDto.builder()
                .id(nonExistingLocationId)
                .name("Updated location name")
                .description("Updated location description")
                .address("Updated location address")
                .region(regionDto)
                .company(companyDto)
                .build();

        assertThatThrownBy(() -> locationService.update(nonExistingLocationId, locationDto))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void update_shouldThrowValidationException_whenNameAlreadyExistsInSameRegionForAnotherLocation() {
        var regionDto = RegionDto.builder()
                .id(secondRegion.getId())
                .build();

        var companyDto = CompanyDto.builder()
                .id(secondCompany.getId())
                .build();

        var locationDto = LocationDto.builder()
                .id(firstLocation.getId())
                .name(secondLocation.getName())
                .description("Updated location description")
                .address("Updated location address")
                .region(regionDto)
                .company(companyDto)
                .build();

        var id = firstLocation.getId();

        assertThatThrownBy(() -> locationService.update(id, locationDto))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void update_shouldThrowEntityNotFoundException_whenRegionDoesNotExist() {
        var nonExistingRegionId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstRegion.getId(),
                secondRegion.getId()
        );

        var regionDto = RegionDto.builder()
                .id(nonExistingRegionId)
                .build();

        var companyDto = CompanyDto.builder()
                .id(firstCompany.getId())
                .build();

        var locationDto = LocationDto.builder()
                .id(firstLocation.getId())
                .name("Updated location name")
                .description("Updated location description")
                .address("Updated location address")
                .region(regionDto)
                .company(companyDto)
                .build();

        var id = firstLocation.getId();

        assertThatThrownBy(() -> locationService.update(id, locationDto))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void delete_shouldMarkLocationAsDeleted() {
        locationService.delete(firstLocation.getId());

        var updated = locationRepository.findById(firstLocation.getId());

        assertThat(updated)
                .isPresent()
                .get()
                .extracting(Location::getDeleted)
                .isEqualTo(true);
    }
}
