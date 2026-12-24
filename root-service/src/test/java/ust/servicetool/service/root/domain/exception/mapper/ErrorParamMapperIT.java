package ust.servicetool.service.root.domain.exception.mapper;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.services.domain.error.ErrorParamEntityType;
import ust.servicetool.common.services.domain.error.dto.param.NamedBaseEntityErrorParamDto;
import ust.servicetool.common.services.domain.error.dto.param.ObjectErrorParamDto;
import ust.servicetool.service.root.configuration.AbstractIntegrationTest;
import ust.servicetool.service.root.domain.company.Company;
import ust.servicetool.service.root.domain.company.repository.CompanyRepository;
import ust.servicetool.service.root.domain.contract.UnitOwnershipType;
import ust.servicetool.service.root.domain.contract.exception.dto.param.ContractErrorParamDto;
import ust.servicetool.service.root.domain.contract.repository.ContractRepository;
import ust.servicetool.service.root.domain.general.EquipmentType;
import ust.servicetool.service.root.domain.general.Manufacturer;
import ust.servicetool.service.root.domain.general.Model;
import ust.servicetool.service.root.domain.general.ServiceRequestStatus;
import ust.servicetool.service.root.domain.general.ServiceRequestStatusGroup;
import ust.servicetool.service.root.domain.general.ServiceRequestType;
import ust.servicetool.service.root.domain.general.exception.dto.param.EquipmentTypeErrorParamDto;
import ust.servicetool.service.root.domain.general.exception.dto.param.ManufacturerErrorParamDto;
import ust.servicetool.service.root.domain.general.exception.dto.param.ModelErrorParamDto;
import ust.servicetool.service.root.domain.general.exception.dto.param.ServiceRequestStatusErrorParamDto;
import ust.servicetool.service.root.domain.general.exception.dto.param.ServiceRequestTypeErrorParamDto;
import ust.servicetool.service.root.domain.general.repository.EquipmentTypeRepository;
import ust.servicetool.service.root.domain.general.repository.ManufacturerRepository;
import ust.servicetool.service.root.domain.general.repository.ModelRepository;
import ust.servicetool.service.root.domain.general.repository.ServiceRequestStatusRepository;
import ust.servicetool.service.root.domain.general.repository.ServiceRequestTypeRepository;
import ust.servicetool.service.root.domain.location.Location;
import ust.servicetool.service.root.domain.location.Region;
import ust.servicetool.service.root.domain.location.exception.dto.param.LocationErrorParamDto;
import ust.servicetool.service.root.domain.location.repository.LocationRepository;
import ust.servicetool.service.root.domain.location.repository.RegionRepository;
import ust.servicetool.service.root.domain.request.exception.dto.param.ServiceRequestErrorParamDto;
import ust.servicetool.service.root.domain.unit.Unit;
import ust.servicetool.service.root.domain.unit.UnitType;
import ust.servicetool.service.root.domain.unit.attachment.repository.AttachmentRepository;
import ust.servicetool.service.root.domain.unit.exception.dto.param.UnitErrorParamDto;
import ust.servicetool.service.root.domain.unit.truck.repository.TruckRepository;
import ust.servicetool.service.root.domain.user.User;
import ust.servicetool.service.root.domain.user.exception.dto.param.UserErrorParamDto;
import ust.servicetool.service.root.domain.user.repository.WorkerRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static ust.servicetool.service.root.domain.company.datafactory.CompanyTestData.createTestCompany;
import static ust.servicetool.service.root.domain.contract.datafactory.ContractTestData.createTestContract;
import static ust.servicetool.service.root.domain.general.datafactory.EquipmentTypeTestData.createTestEquipmentType;
import static ust.servicetool.service.root.domain.general.datafactory.ManufacturerTestData.createTestManufacturer;
import static ust.servicetool.service.root.domain.general.datafactory.ModelTestData.createTestModel;
import static ust.servicetool.service.root.domain.general.datafactory.ServiceRequestStatusTestData.createTestServiceRequestStatus;
import static ust.servicetool.service.root.domain.general.datafactory.ServiceRequestTypeTestData.createTestServiceRequestType;
import static ust.servicetool.service.root.domain.location.datafactory.LocationTestData.createTestLocation;
import static ust.servicetool.service.root.domain.location.datafactory.RegionTestData.createTestRegion;
import static ust.servicetool.service.root.domain.request.datafactory.ServiceRequestTestData.createTestServiceRequest;
import static ust.servicetool.service.root.domain.unit.attachment.datafactory.AttachmentTestData.createTestAttachment;
import static ust.servicetool.service.root.domain.unit.truck.datafactory.TruckTestData.createTestTruck;
import static ust.servicetool.service.root.domain.user.datafactory.WorkerTestData.createTestWorker;

class ErrorParamMapperIT extends AbstractIntegrationTest {

    private static final LocalDate CONTRACT_START_DATE = LocalDate.of(2025, 1, 1);
    private static final LocalDate CONTRACT_END_DATE = LocalDate.of(2025, 12, 31);

    @Autowired
    private ErrorParamMapper errorParamMapper;
    @Autowired
    private CompanyRepository companyRepository;
    @Autowired
    private RegionRepository regionRepository;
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
    private AttachmentRepository attachmentRepository;
    @Autowired
    private ContractRepository contractRepository;
    @Autowired
    private ServiceRequestStatusRepository serviceRequestStatusRepository;
    @Autowired
    private ServiceRequestTypeRepository serviceRequestTypeRepository;
    @Autowired
    private WorkerRepository workerRepository;
    @Autowired
    private EntityManager entityManager;

    private Company company;
    private Region region;
    private Location location;
    private Manufacturer manufacturer;
    private Model model;
    private EquipmentType equipmentType;
    private Long truckId;
    private Long attachmentId;
    private Long contractId;
    private ServiceRequestStatus serviceRequestStatus;
    private ServiceRequestType serviceRequestType;
    private Long workerId;

    @BeforeEach
    void setUp() {
        company = companyRepository.save(createTestCompany(1, true));
        region = regionRepository.save(createTestRegion(1, false));
        location = locationRepository.save(createTestLocation(1, false, region, company));
        manufacturer = manufacturerRepository.save(createTestManufacturer(1, UnitType.TRUCK, false));
        equipmentType = equipmentTypeRepository.save(createTestEquipmentType(1, UnitType.TRUCK, false));
        model = modelRepository.save(createTestModel(1, manufacturer, false));
        truckId = truckRepository.save(createTestTruck(1, model, equipmentType, location, false)).getId();
        attachmentId = attachmentRepository.save(
                createTestAttachment(2, model, equipmentType, location, true)).getId();
        contractId = contractRepository.save(createTestContract(1, UnitOwnershipType.SALE, CONTRACT_START_DATE,
                CONTRACT_END_DATE, company)).getId();
        serviceRequestStatus = serviceRequestStatusRepository.save(
                createTestServiceRequestStatus(1, ServiceRequestStatusGroup.PENDING, false, true, false));
        serviceRequestType = serviceRequestTypeRepository.save(createTestServiceRequestType(1, false, true));
        workerId = workerRepository.save(createTestWorker(1, List.of(region))).getId();

        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void mapToParamDto_shouldReturnEmptyValueParam_whenParamIsNull() {
        var paramDto = errorParamMapper.mapToParamDto(null);

        assertThat(paramDto).isInstanceOf(ObjectErrorParamDto.class);
        assertThat(paramDto.getEntityType()).isEqualTo(ErrorParamEntityType.VALUE);
        assertThat(paramDto.getEntityClass()).isNull();
        assertThat(((ObjectErrorParamDto) paramDto).getValue()).isNull();
    }

    @Test
    void mapToParamDto_shouldReturnValueParamWithClass_whenParamIsValue() {
        var stringParam = (ObjectErrorParamDto) errorParamMapper.mapToParamDto("name");
        var enumParam = (ObjectErrorParamDto) errorParamMapper.mapToParamDto(UnitType.ATTACHMENT);
        var dateParam = (ObjectErrorParamDto) errorParamMapper.mapToParamDto(CONTRACT_END_DATE);

        assertThat(stringParam.getEntityType()).isEqualTo(ErrorParamEntityType.VALUE);
        assertThat(stringParam.getEntityClass()).isEqualTo("STRING");
        assertThat(stringParam.getValue()).isEqualTo("name");
        assertThat(enumParam.getEntityClass()).isEqualTo("UNIT_TYPE");
        assertThat(enumParam.getValue()).isEqualTo("ATTACHMENT");
        assertThat(dateParam.getEntityClass()).isEqualTo("LOCAL_DATE");
        assertThat(dateParam.getValue()).isEqualTo("2025-12-31");
    }

    @Test
    void mapToParamDto_shouldReturnTruckParamWithRealClass_whenEntityIsProxy() {
        var truckProxy = entityManager.getReference(Unit.class, truckId);

        var paramDto = errorParamMapper.mapToParamDto(truckProxy);

        assertThat(paramDto).isInstanceOf(UnitErrorParamDto.class);
        var unitParam = (UnitErrorParamDto) paramDto;
        assertThat(unitParam.getEntityType()).isEqualTo(ErrorParamEntityType.ENTITY);
        assertThat(unitParam.getEntityClass()).isEqualTo("TRUCK");
        assertThat(unitParam.getId()).isEqualTo(truckId);
        assertThat(unitParam.getUnitType()).isEqualTo(UnitType.TRUCK);
        assertThat(unitParam.getDeleted()).isFalse();
        assertThat(unitParam.getManufacturer())
                .isInstanceOf(ManufacturerErrorParamDto.class)
                .extracting(NamedBaseEntityErrorParamDto::getName)
                .isEqualTo(manufacturer.getName());
        assertThat(unitParam.getEquipmentType()).isInstanceOf(EquipmentTypeErrorParamDto.class);
        assertThat(unitParam.getEquipmentType().getNames()).isEqualTo(equipmentType.getNames());
        assertThat(unitParam.getManufacturer().getEntityType()).isNull();
        assertThat(unitParam.getModel())
                .isInstanceOf(ModelErrorParamDto.class)
                .extracting(NamedBaseEntityErrorParamDto::getName)
                .isEqualTo(model.getName());
        assertThat(((ModelErrorParamDto) unitParam.getModel()).getManufacturer().getId())
                .isEqualTo(manufacturer.getId());
    }

    @Test
    void mapToParamDto_shouldReturnAttachmentClassAndDeletedFlag_whenUnitIsAttachment() {
        var attachment = attachmentRepository.findById(attachmentId).orElseThrow();

        var unitParam = (UnitErrorParamDto) errorParamMapper.mapToParamDto(attachment);

        assertThat(unitParam.getEntityClass()).isEqualTo("ATTACHMENT");
        assertThat(unitParam.getUnitType()).isEqualTo(UnitType.ATTACHMENT);
        assertThat(unitParam.getDeleted()).isTrue();
    }

    @Test
    void mapToParamDto_shouldReturnLocationWithRegionAndCompany() {
        var savedLocation = locationRepository.findById(location.getId()).orElseThrow();

        var locationParam = (LocationErrorParamDto) errorParamMapper.mapToParamDto(savedLocation);

        assertThat(locationParam.getEntityClass()).isEqualTo("LOCATION");
        assertThat(locationParam.getName()).isEqualTo(location.getName());
        assertThat(locationParam.getDeleted()).isFalse();
        assertThat(locationParam.getRegion().getId()).isEqualTo(region.getId());
        assertThat(locationParam.getRegion().getName()).isEqualTo(region.getName());
        assertThat(locationParam.getRegion().getDeleted()).isFalse();
        assertThat(locationParam.getCompany().getId()).isEqualTo(company.getId());
        assertThat(locationParam.getCompany().getDeleted()).isTrue();
    }

    @Test
    void mapToParamDto_shouldReturnContractWithCompany() {
        var contract = contractRepository.findById(contractId).orElseThrow();

        var contractParam = (ContractErrorParamDto) errorParamMapper.mapToParamDto(contract);

        assertThat(contractParam.getEntityClass()).isEqualTo("CONTRACT");
        assertThat(contractParam.getContractNumber()).isEqualTo("TEST-CONTRACT-1");
        assertThat(contractParam.getOwnershipType()).isEqualTo(UnitOwnershipType.SALE);
        assertThat(contractParam.getContractEndDate()).isEqualTo(CONTRACT_END_DATE);
        assertThat(contractParam.getCompany().getName()).isEqualTo(company.getName());
        assertThat(contractParam.getCompany().getDeleted()).isTrue();
    }

    @Test
    void mapToParamDto_shouldReturnServiceRequestStatusWithGroupAndFlags() {
        var status = serviceRequestStatusRepository.findById(serviceRequestStatus.getId()).orElseThrow();

        var statusParam = (ServiceRequestStatusErrorParamDto) errorParamMapper.mapToParamDto(status);

        assertThat(statusParam.getNames()).isEqualTo(serviceRequestStatus.getNames());
        assertThat(statusParam.getStatusGroup()).isEqualTo(ServiceRequestStatusGroup.PENDING);
        assertThat(statusParam.getDefaultFlag()).isTrue();
        assertThat(statusParam.getEmergencyFlag()).isFalse();
    }

    @Test
    void mapToParamDto_shouldReturnServiceRequestWithTypeAndStatus() {
        var status = serviceRequestStatusRepository.findById(serviceRequestStatus.getId()).orElseThrow();
        var type = serviceRequestTypeRepository.findById(serviceRequestType.getId()).orElseThrow();
        var serviceRequest = createTestServiceRequest(1, "Issue", LocalDate.now(), LocalTime.NOON, null, type,
                status, List.of(), null);

        var requestParam = (ServiceRequestErrorParamDto) errorParamMapper.mapToParamDto(serviceRequest);

        assertThat(requestParam.getEntityClass()).isEqualTo("SERVICE_REQUEST");
        assertThat(requestParam.getRequestType())
                .isInstanceOf(ServiceRequestTypeErrorParamDto.class)
                .extracting(ServiceRequestTypeErrorParamDto::getEmergencyFlag)
                .isEqualTo(true);
        assertThat(requestParam.getRequestStatus().getStatusGroup()).isEqualTo(ServiceRequestStatusGroup.PENDING);
    }

    @Test
    void mapToParamDto_shouldReturnManufacturerAndEquipmentTypeWithUnitType() {
        var savedManufacturer = manufacturerRepository.findById(manufacturer.getId()).orElseThrow();
        var savedEquipmentType = equipmentTypeRepository.findById(equipmentType.getId()).orElseThrow();

        var manufacturerParam = (ManufacturerErrorParamDto) errorParamMapper.mapToParamDto(savedManufacturer);
        var equipmentTypeParam = (EquipmentTypeErrorParamDto) errorParamMapper.mapToParamDto(savedEquipmentType);

        assertThat(manufacturerParam.getUnitType()).isEqualTo(UnitType.TRUCK);
        assertThat(manufacturerParam.getDeleted()).isFalse();
        assertThat(equipmentTypeParam.getUnitType()).isEqualTo(UnitType.TRUCK);
        assertThat(equipmentTypeParam.getEntityClass()).isEqualTo("EQUIPMENT_TYPE");
    }

    @Test
    void mapToParamDto_shouldReturnWorkerWithRoles() {
        var worker = entityManager.find(User.class, workerId);

        var userParam = (UserErrorParamDto) errorParamMapper.mapToParamDto(worker);

        assertThat(userParam.getEntityClass()).isEqualTo("WORKER");
        assertThat(userParam.getFirstName()).isEqualTo(worker.getFirstName());
        assertThat(userParam.getRoles()).containsExactly(Role.ROLE_SERVICE_COORDINATOR);
        assertThat(userParam.getDeleted()).isFalse();
    }

    @Test
    void mapToParamDto_shouldReturnDeletedFlag_whenUserIsDeleted() {
        var worker = entityManager.find(User.class, workerId);
        worker.setDeleted(true);
        entityManager.flush();
        entityManager.clear();

        var userParam = (UserErrorParamDto) errorParamMapper.mapToParamDto(entityManager.find(User.class, workerId));

        assertThat(userParam.getDeleted()).isTrue();
    }
}
