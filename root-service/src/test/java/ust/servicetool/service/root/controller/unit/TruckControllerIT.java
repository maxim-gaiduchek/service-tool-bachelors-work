package ust.servicetool.service.root.controller.unit;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import ust.servicetool.common.security.authentication.JwtAuthentication;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.service.root.configuration.AbstractIntegrationTest;
import ust.servicetool.service.root.domain.company.repository.CompanyRepository;
import ust.servicetool.service.root.domain.general.EquipmentType;
import ust.servicetool.service.root.domain.general.Manufacturer;
import ust.servicetool.service.root.domain.general.Model;
import ust.servicetool.service.root.domain.general.repository.EquipmentTypeRepository;
import ust.servicetool.service.root.domain.general.repository.ManufacturerRepository;
import ust.servicetool.service.root.domain.general.repository.ModelRepository;
import ust.servicetool.service.root.domain.location.Location;
import ust.servicetool.service.root.domain.location.Region;
import ust.servicetool.service.root.domain.location.repository.LocationRepository;
import ust.servicetool.service.root.domain.location.repository.RegionRepository;
import ust.servicetool.service.root.domain.unit.UnitType;
import ust.servicetool.service.root.domain.unit.truck.Truck;
import ust.servicetool.service.root.domain.unit.truck.repository.TruckRepository;
import ust.servicetool.service.root.domain.user.Worker;
import ust.servicetool.service.root.domain.user.repository.WorkerRepository;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static ust.servicetool.service.root.domain.company.datafactory.CompanyTestData.createTestCompany;
import static ust.servicetool.service.root.domain.general.datafactory.EquipmentTypeTestData.createTestEquipmentType;
import static ust.servicetool.service.root.domain.general.datafactory.ManufacturerTestData.createTestManufacturer;
import static ust.servicetool.service.root.domain.general.datafactory.ModelTestData.createTestModel;
import static ust.servicetool.service.root.domain.location.datafactory.LocationTestData.createTestLocation;
import static ust.servicetool.service.root.domain.location.datafactory.RegionTestData.createTestRegion;
import static ust.servicetool.service.root.domain.unit.truck.datafactory.TruckTestData.createTestTruck;
import static ust.servicetool.service.root.domain.user.datafactory.WorkerTestData.createTestWorker;

class TruckControllerIT extends AbstractIntegrationTest {

    private static final String CONTEXT_PATH = "/root";
    private static final String TRUCKS_URL = CONTEXT_PATH + "/trucks";
    private static final String NEW_MODEL_NAME = "NEW MODEL";

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private RegionRepository regionRepository;
    @Autowired
    private CompanyRepository companyRepository;
    @Autowired
    private LocationRepository locationRepository;
    @Autowired
    private ManufacturerRepository manufacturerRepository;
    @Autowired
    private ModelRepository modelRepository;
    @Autowired
    private EquipmentTypeRepository equipmentTypeRepository;
    @Autowired
    private TruckRepository truckRepository;
    @Autowired
    private WorkerRepository workerRepository;
    @Autowired
    private EntityManager entityManager;

    private Location ownLocation;
    private Location foreignLocation;
    private Model model;
    private EquipmentType equipmentType;
    private Truck ownTruck;
    private Truck foreignTruck;
    private Worker coordinator;
    private Worker manager;
    private Worker admin;
    private Manufacturer manufacturer;

    @BeforeEach
    void setUp() {
        var ownRegion = regionRepository.save(createTestRegion(1, false));
        var foreignRegion = regionRepository.save(createTestRegion(2, false));
        var company = companyRepository.save(createTestCompany(1, false));
        ownLocation = locationRepository.save(createTestLocation(1, false, ownRegion, company));
        foreignLocation = locationRepository.save(createTestLocation(2, false, foreignRegion, company));
        manufacturer = manufacturerRepository.save(createTestManufacturer(1, UnitType.TRUCK, false));
        model = modelRepository.save(createTestModel(1, manufacturer, false));
        equipmentType = equipmentTypeRepository.save(createTestEquipmentType(1, UnitType.TRUCK, false));
        ownTruck = truckRepository.save(createTestTruck(1, model, equipmentType, ownLocation, false));
        foreignTruck = truckRepository.save(createTestTruck(2, model, equipmentType, foreignLocation, false));
        coordinator = saveWorker(1, Role.ROLE_SERVICE_COORDINATOR, ownRegion);
        manager = saveWorker(2, Role.ROLE_SERVICE_MANAGER, ownRegion);
        admin = saveWorker(3, Role.ROLE_ADMIN, ownRegion);
        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void create_shouldReturnForbidden_whenCoordinatorCreatesTruckInForeignRegion() throws Exception {
        mockMvc.perform(as(coordinator, post(TRUCKS_URL))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(truckBody("FOREIGN-NEW", foreignLocation)))
                .andExpect(status().isForbidden());

        assertThat(truckRepository.count()).isEqualTo(2);
    }

    @Test
    void create_shouldCreateTruck_whenCoordinatorCreatesTruckInOwnRegion() throws Exception {
        mockMvc.perform(as(coordinator, post(TRUCKS_URL))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(truckBody("OWN-NEW", ownLocation)))
                .andExpect(status().isOk());

        assertThat(truckRepository.count()).isEqualTo(3);
    }

    @Test
    void create_shouldReturnForbidden_whenManagerCreatesTruck() throws Exception {
        mockMvc.perform(as(manager, post(TRUCKS_URL))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(truckBody("MANAGER-NEW", ownLocation)))
                .andExpect(status().isForbidden());
    }

    @Test
    void create_shouldCreateTruckAndModel_whenAdminSendsNewModel() throws Exception {
        mockMvc.perform(as(admin, post(TRUCKS_URL))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(truckBody("ADMIN-NEW", ownLocation, newModelBody(NEW_MODEL_NAME))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.model.id").isNumber())
                .andExpect(jsonPath("$.model.name").value(NEW_MODEL_NAME))
                .andExpect(jsonPath("$.manufacturer.id").value(manufacturer.getId()));

        assertThat(truckRepository.count()).isEqualTo(3);
        assertThat(modelRepository.count()).isEqualTo(2);
    }

    @Test
    void create_shouldReturnForbidden_whenCoordinatorSendsNewModel() throws Exception {
        mockMvc.perform(as(coordinator, post(TRUCKS_URL))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(truckBody("OWN-NEW", ownLocation, newModelBody(NEW_MODEL_NAME))))
                .andExpect(status().isForbidden());

        assertThat(modelRepository.count()).isEqualTo(1);
    }

    @Test
    void create_shouldReturnBadRequest_whenModelHasNoIdNameAndManufacturer() throws Exception {
        mockMvc.perform(as(admin, post(TRUCKS_URL))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(truckBody("ADMIN-NEW", ownLocation, "{}")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors['model.name']").exists())
                .andExpect(jsonPath("$.errors['model.manufacturer']").exists());
    }

    @Test
    void create_shouldReturnBadRequest_whenNewModelNameIsTooLong() throws Exception {
        mockMvc.perform(as(admin, post(TRUCKS_URL))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(truckBody("ADMIN-NEW", ownLocation, newModelBody("a".repeat(256)))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors['model.name']").exists());
    }

    @Test
    void update_shouldCreateAndSetModel_whenAdminSendsNewModel() throws Exception {
        mockMvc.perform(as(admin, put(TRUCKS_URL + "/" + ownTruck.getId()))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(truckBody(ownTruck.getSerialNumber(), ownLocation, newModelBody(NEW_MODEL_NAME))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.model.name").value(NEW_MODEL_NAME));
        entityManager.flush();
        entityManager.clear();

        assertThat(truckRepository.findById(ownTruck.getId()).orElseThrow().getModel().getName())
                .isEqualTo(NEW_MODEL_NAME);
        assertThat(modelRepository.count()).isEqualTo(2);
    }

    @Test
    void update_shouldReturnForbidden_whenCoordinatorUpdatesForeignTruck() throws Exception {
        mockMvc.perform(as(coordinator, put(TRUCKS_URL + "/" + foreignTruck.getId()))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(truckBody(foreignTruck.getSerialNumber(), foreignLocation)))
                .andExpect(status().isForbidden());
    }

    @Test
    void update_shouldReturnForbidden_whenCoordinatorMovesOwnTruckToForeignRegion() throws Exception {
        mockMvc.perform(as(coordinator, put(TRUCKS_URL + "/" + ownTruck.getId()))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(truckBody(ownTruck.getSerialNumber(), foreignLocation)))
                .andExpect(status().isForbidden());

        assertThat(truckRepository.findById(ownTruck.getId()).orElseThrow().getLocation().getId())
                .isEqualTo(ownLocation.getId());
    }

    @Test
    void delete_shouldReturnForbidden_whenCoordinatorDeletesForeignTruck() throws Exception {
        mockMvc.perform(as(coordinator, delete(TRUCKS_URL + "/" + foreignTruck.getId()))
                        .with(csrf()))
                .andExpect(status().isForbidden());

        assertThat(truckRepository.findById(foreignTruck.getId()).orElseThrow().getDeleted()).isFalse();
    }

    @Test
    void connectAttachments_shouldReturnForbidden_whenCoordinatorChangesForeignTruck() throws Exception {
        mockMvc.perform(as(coordinator, put(TRUCKS_URL + "/" + foreignTruck.getId() + "/attachments"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"attachments\": []}"))
                .andExpect(status().isForbidden());
    }

    private Worker saveWorker(int index, Role role, Region region) {
        var worker = createTestWorker(index, new ArrayList<>(List.of(region)));
        worker.setRoles(new HashSet<>(Set.of(role)));
        worker.setCurrentRole(role);
        return workerRepository.save(worker);
    }

    private String newModelBody(String name) {
        return """
                {"name": "%s", "description": "Description", "manufacturer": {"id": %d}}
                """.formatted(name, manufacturer.getId());
    }

    private String truckBody(String serialNumber, Location location) {
        return truckBody(serialNumber, location, "{\"id\": %d}".formatted(model.getId()));
    }

    private String truckBody(String serialNumber, Location location, String modelBody) {
        return """
                {
                  "serialNumber": "%s",
                  "yearOfProduction": 2020,
                  "operatingHours": 10,
                  "model": %s,
                  "equipmentType": {"id": %d},
                  "location": {"id": %d}
                }
                """.formatted(serialNumber, modelBody, equipmentType.getId(), location.getId());
    }

    private MockHttpServletRequestBuilder as(Worker worker, MockHttpServletRequestBuilder requestBuilder) {
        var jwtAuthentication = JwtAuthentication.builder()
                .authenticated(true)
                .userId(worker.getId())
                .login("test-login")
                .roles(Set.copyOf(worker.getRoles()))
                .build();
        return requestBuilder
                .contextPath(CONTEXT_PATH)
                .with(authentication(jwtAuthentication));
    }
}
