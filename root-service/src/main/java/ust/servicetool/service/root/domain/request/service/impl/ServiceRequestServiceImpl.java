package ust.servicetool.service.root.domain.request.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.security.service.SecurityProvider;
import ust.servicetool.common.services.domain.BaseEntity;
import ust.servicetool.common.services.domain.request.dto.ServiceRequestUsersDto;
import ust.servicetool.common.services.exception.EntityNotFoundException;
import ust.servicetool.common.services.exception.ValidationException;
import ust.servicetool.service.root.domain.customfield.CustomFieldEntityType;
import ust.servicetool.service.root.domain.customfield.service.CustomFieldUpdateService;
import ust.servicetool.service.root.domain.exception.mapper.ErrorParamMapper;
import ust.servicetool.service.root.domain.general.ServiceRequestStatus;
import ust.servicetool.service.root.domain.general.ServiceRequestStatusGroup;
import ust.servicetool.service.root.domain.general.dto.ServiceRequestStatusDto;
import ust.servicetool.service.root.domain.general.service.ServiceRequestStatusService;
import ust.servicetool.service.root.domain.general.service.ServiceRequestTypeService;
import ust.servicetool.service.root.domain.history.HistoryAction;
import ust.servicetool.service.root.domain.history.HistoryEntityType;
import ust.servicetool.service.root.domain.history.service.HistoryService;
import ust.servicetool.service.root.domain.location.Location;
import ust.servicetool.service.root.domain.request.ServiceRequest;
import ust.servicetool.service.root.domain.request.dto.ServiceRequestDto;
import ust.servicetool.service.root.domain.request.dto.ServiceRequestHistoryDto;
import ust.servicetool.service.root.domain.request.exception.code.ServiceRequestExceptionCode;
import ust.servicetool.service.root.domain.request.filter.ServiceRequestFilter;
import ust.servicetool.service.root.domain.request.mapper.ServiceRequestMapper;
import ust.servicetool.service.root.domain.request.repository.ServiceRequestRepository;
import ust.servicetool.service.root.domain.request.service.ServiceRequestService;
import ust.servicetool.service.root.domain.unit.Unit;
import ust.servicetool.service.root.domain.unit.UnitType;
import ust.servicetool.service.root.domain.unit.dto.UnitBaseInfoDto;
import ust.servicetool.service.root.domain.unit.service.UnitService;
import ust.servicetool.service.root.domain.user.Worker;
import ust.servicetool.service.root.domain.user.service.AuthorizedUserService;
import ust.servicetool.service.root.domain.user.service.ContactPersonService;
import ust.servicetool.service.root.domain.user.service.WorkerService;
import ust.servicetool.service.root.service.ChatsService;
import ust.servicetool.service.root.service.NotificationService;

import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ServiceRequestServiceImpl implements ServiceRequestService {

    private static final Set<UnitType> SERVICEABLE_UNIT_TYPES = EnumSet.of(UnitType.TRUCK,
            UnitType.ATTACHMENT);

    private final ServiceRequestRepository serviceRequestRepository;
    private final ServiceRequestMapper serviceRequestMapper;
    private final ServiceRequestTypeService serviceRequestTypeService;
    private final ServiceRequestStatusService serviceRequestStatusService;
    private final ErrorParamMapper errorParamMapper;
    private final UnitService unitService;
    private final SecurityProvider securityProvider;
    private final ContactPersonService contactPersonService;
    private final HistoryService historyService;
    private final AuthorizedUserService authorizedUserService;
    private final WorkerService workerService;
    private final ChatsService chatsService;
    private final NotificationService notificationService;
    private final CustomFieldUpdateService customFieldUpdateService;

    @Override
    public Optional<ServiceRequest> findById(Long id) {
        return serviceRequestRepository.findById(id);
    }

    @Override
    public ServiceRequest getByIdOrThrow(Long id) {
        return findById(id)
                .orElseThrow(() -> new EntityNotFoundException(ServiceRequestExceptionCode.REQUEST_DOES_NOT_EXIST,
                        errorParamMapper.mapToParamDto(id)));
    }

    @Override
    public Page<ServiceRequest> findAll(ServiceRequestFilter filter) {
        var user = authorizedUserService.getAuthorizedUser();
        var specification = filter.buildSpecificationWithSort(user.getId(), user.getCurrentRole());
        var pageable = filter.buildPageable();
        return serviceRequestRepository.findAll(specification, pageable);
    }

    @Override
    public List<ServiceRequest> findAllByIds(Iterable<Long> ids) {
        return serviceRequestRepository.findAllById(ids);
    }

    @Override
    public List<ServiceRequest> getAllByIdsOrThrow(Iterable<Long> ids) {
        var entities = findAllByIds(ids);
        var entityIds = entities.stream()
                .map(BaseEntity::getId)
                .collect(Collectors.toSet());
        ids.forEach(id -> {
            if (!entityIds.contains(id)) {
                throw new EntityNotFoundException(ServiceRequestExceptionCode.REQUEST_DOES_NOT_EXIST,
                        errorParamMapper.mapToParamDto(id));
            }
        });
        return entities;
    }

    @Override
    @Transactional
    public ServiceRequest create(ServiceRequestDto serviceRequestDto) {
        var serviceRequest = serviceRequestMapper.toEntity(serviceRequestDto);
        enrichWithUnits(serviceRequest, serviceRequestDto);
        checkUnitsAreServiceable(serviceRequest.getUnits());
        enrichWithNewRequestModels(serviceRequest, serviceRequestDto);
        enrichWithCreatedByContactPerson(serviceRequest);
        var savedServiceRequest = serviceRequestRepository.save(serviceRequest);
        var newServiceRequestHistoryDto = serviceRequestMapper.toHistoryDto(savedServiceRequest);
        historyService.createHistoryForNewEntity(newServiceRequestHistoryDto, savedServiceRequest.getId(),
                HistoryEntityType.SERVICE_REQUEST, HistoryAction.CREATE_SERVICE_REQUEST);
        createNewServiceRequestHistoryForUnits(newServiceRequestHistoryDto, savedServiceRequest);
        customFieldUpdateService.updateIfSpecified(CustomFieldEntityType.SERVICE_REQUEST, savedServiceRequest,
                serviceRequestDto.getCustomFields());
        notificationService.sendNewServiceRequest(savedServiceRequest, findServiceCoordinators(savedServiceRequest));
        return savedServiceRequest;
    }

    @Override
    @Transactional
    public ServiceRequest createEmergency(ServiceRequestDto serviceRequestDto) {
        var serviceRequest = serviceRequestMapper.toEntity(serviceRequestDto);
        enrichWithUnits(serviceRequest, serviceRequestDto);
        checkUnitsAreServiceable(serviceRequest.getUnits());
        enrichWithEmergencyModels(serviceRequest);
        enrichWithCreatedByContactPerson(serviceRequest);
        var savedServiceRequest = serviceRequestRepository.save(serviceRequest);
        var newServiceRequestHistoryDto = serviceRequestMapper.toHistoryDto(savedServiceRequest);
        historyService.createHistoryForNewEntity(newServiceRequestHistoryDto, savedServiceRequest.getId(),
                HistoryEntityType.SERVICE_REQUEST, HistoryAction.CREATE_EMERGENCE_SERVICE_REQUEST);
        createNewEmergenceServiceRequestHistoryForUnits(newServiceRequestHistoryDto, savedServiceRequest);
        customFieldUpdateService.updateIfSpecified(CustomFieldEntityType.SERVICE_REQUEST, savedServiceRequest,
                serviceRequestDto.getCustomFields());
        notificationService.sendNewServiceRequest(savedServiceRequest, findServiceCoordinators(savedServiceRequest));
        return savedServiceRequest;
    }

    @Override
    @Transactional
    public ServiceRequest update(Long id, ServiceRequestDto serviceRequestDto) {
        var serviceRequest = getByIdOrThrow(id);
        var oldServiceRequestHistoryDto = serviceRequestMapper.toHistoryDto(serviceRequest);
        var wasClosed = isClosed(serviceRequest);
        serviceRequestMapper.update(serviceRequest, serviceRequestDto);
        enrichWithModels(serviceRequest, serviceRequestDto);
        var savedServiceRequest = serviceRequestRepository.save(serviceRequest);
        syncChatClosed(savedServiceRequest, wasClosed);
        var newServiceRequestHistoryDto = serviceRequestMapper.toHistoryDto(savedServiceRequest);
        historyService.createHistoryForUpdatedEntity(oldServiceRequestHistoryDto, newServiceRequestHistoryDto,
                savedServiceRequest.getId(), HistoryEntityType.SERVICE_REQUEST, HistoryAction.UPDATE_SERVICE_REQUEST);
        createUpdateServiceRequestHistoryForUnits(oldServiceRequestHistoryDto, newServiceRequestHistoryDto,
                savedServiceRequest);
        customFieldUpdateService.updateIfSpecified(CustomFieldEntityType.SERVICE_REQUEST, savedServiceRequest,
                serviceRequestDto.getCustomFields());
        return savedServiceRequest;
    }

    @Override
    @Transactional
    public ServiceRequest updateStatus(Long id, ServiceRequestDto serviceRequestDto) {
        var serviceRequest = getByIdOrThrow(id);
        var oldServiceRequestHistoryDto = serviceRequestMapper.toHistoryDto(serviceRequest);
        var wasClosed = isClosed(serviceRequest);
        var requestStatus = serviceRequestStatusService.getByIdOrThrow(serviceRequestDto.getRequestStatus().getId());
        serviceRequest.setRequestStatus(requestStatus);
        var savedServiceRequest = serviceRequestRepository.save(serviceRequest);
        syncChatClosed(savedServiceRequest, wasClosed);
        var newServiceRequestHistoryDto = serviceRequestMapper.toHistoryDto(savedServiceRequest);
        historyService.createHistoryForUpdatedEntity(oldServiceRequestHistoryDto, newServiceRequestHistoryDto,
                savedServiceRequest.getId(), HistoryEntityType.SERVICE_REQUEST, HistoryAction.UPDATE_SERVICE_REQUEST);
        createUpdateServiceRequestHistoryForUnits(oldServiceRequestHistoryDto, newServiceRequestHistoryDto,
                savedServiceRequest);
        return savedServiceRequest;
    }

    @Override
    @Transactional
    public ServiceRequest close(Long id, ServiceRequestDto serviceRequestDto) {
        var serviceRequest = getByIdOrThrow(id);
        var oldServiceRequestHistoryDto = serviceRequestMapper.toHistoryDto(serviceRequest);
        var requestStatus = serviceRequestStatusService.getByIdOrThrow(serviceRequestDto.getRequestStatus().getId());
        checkStatusGroupIsClosing(serviceRequest, requestStatus);
        var wasClosed = isClosed(serviceRequest);
        serviceRequest.setRequestStatus(requestStatus);
        serviceRequest.setResultComment(serviceRequestDto.getResultComment());
        var savedServiceRequest = serviceRequestRepository.save(serviceRequest);
        syncChatClosed(savedServiceRequest, wasClosed);
        var newServiceRequestHistoryDto = serviceRequestMapper.toHistoryDto(savedServiceRequest);
        historyService.createHistoryForUpdatedEntity(oldServiceRequestHistoryDto, newServiceRequestHistoryDto,
                savedServiceRequest.getId(), HistoryEntityType.SERVICE_REQUEST, HistoryAction.CLOSE_SERVICE_REQUEST);
        createCloseServiceRequestHistoryForUnits(oldServiceRequestHistoryDto, newServiceRequestHistoryDto,
                savedServiceRequest);
        return savedServiceRequest;
    }

    @Override
    public ServiceRequestUsersDto findAllUsersRelatedToServiceRequest(Long id) {
        var serviceRequest = getByIdOrThrow(id);
        var serviceCoordinators = findServiceCoordinators(serviceRequest);
        var usersDto = serviceRequestMapper.toUsersDto(serviceRequest, serviceCoordinators);
        usersDto.setClosed(isClosed(serviceRequest));
        return usersDto;
    }

    private List<Worker> findServiceCoordinators(ServiceRequest serviceRequest) {
        var regionIds = serviceRequest.getUnits().stream()
                .map(Unit::getLocation)
                .map(Location::getRegion)
                .map(BaseEntity::getId)
                .collect(Collectors.toSet());
        return workerService.findAllByRoleAndRegionIds(Role.ROLE_SERVICE_COORDINATOR, regionIds);
    }

    private void syncChatClosed(ServiceRequest serviceRequest, boolean wasClosed) {
        var closed = isClosed(serviceRequest);
        if (closed != wasClosed) {
            chatsService.sendServiceRequestClosed(serviceRequest.getId(), closed);
        }
    }

    private boolean isClosed(ServiceRequest serviceRequest) {
        return Optional.ofNullable(serviceRequest.getRequestStatus())
                .map(ServiceRequestStatus::getStatusGroup)
                .map(ServiceRequestStatusGroup.CLOSE_STATUS_GROUPS::contains)
                .orElse(false);
    }

    private void checkStatusGroupIsClosing(ServiceRequest serviceRequest, ServiceRequestStatus requestStatus) {
        if (!ServiceRequestStatusGroup.CLOSE_STATUS_GROUPS.contains(requestStatus.getStatusGroup())) {
            throw new ValidationException(ServiceRequestExceptionCode.REQUEST_MUST_BE_CLOSED_BY_CLOSING_STATUS,
                    errorParamMapper.mapToParamDto(serviceRequest),
                    errorParamMapper.mapToParamDto(requestStatus.getStatusGroup()),
                    errorParamMapper.mapToParamDto(requestStatus));
        }
    }

    private void checkUnitsAreServiceable(List<Unit> units) {
        units.stream()
                .filter(unit -> !SERVICEABLE_UNIT_TYPES.contains(unit.getType()))
                .findFirst()
                .ifPresent(unit -> {
                    throw new ValidationException(ServiceRequestExceptionCode.REQUEST_CANNOT_BE_CREATED_FOR_UNIT_TYPE,
                            errorParamMapper.mapToParamDto(unit),
                            errorParamMapper.mapToParamDto(unit.getType()));
                });
    }

    private void enrichWithModels(ServiceRequest serviceRequest, ServiceRequestDto serviceRequestDto) {
        var requestType = serviceRequestTypeService.getByIdOrThrow(serviceRequestDto.getRequestType().getId());
        var requestStatus = Optional.ofNullable(serviceRequestDto.getRequestStatus())
                .map(ServiceRequestStatusDto::getId)
                .map(serviceRequestStatusService::getByIdOrThrow)
                .orElse(serviceRequest.getRequestStatus());
        serviceRequest.setRequestType(requestType);
        serviceRequest.setRequestStatus(requestStatus);
    }

    private void enrichWithNewRequestModels(ServiceRequest serviceRequest, ServiceRequestDto serviceRequestDto) {
        var requestType = serviceRequestTypeService.getByIdOrThrow(serviceRequestDto.getRequestType().getId());
        serviceRequest.setRequestType(requestType);
        serviceRequest.setRequestStatus(serviceRequestStatusService.getDefaultStatus());
    }

    private void enrichWithEmergencyModels(ServiceRequest serviceRequest) {
        var requestType = serviceRequestTypeService.getEmergencyType();
        var requestStatus = serviceRequestStatusService.getEmergencyStatus();
        serviceRequest.setRequestType(requestType);
        serviceRequest.setRequestStatus(requestStatus);
    }

    private void enrichWithUnits(ServiceRequest serviceRequest, ServiceRequestDto serviceRequestDto) {
        var unitIds = serviceRequestDto.getUnits().stream()
                .map(UnitBaseInfoDto::getId)
                .collect(Collectors.toSet());
        var units = unitService.getAllByIdsOrThrow(unitIds);
        serviceRequest.getUnits().addAll(units);
    }

    private void enrichWithCreatedByContactPerson(ServiceRequest serviceRequest) {
        var userId = securityProvider.fetchUserId();
        var contactPerson = contactPersonService.getByIdOrThrow(userId);
        serviceRequest.setCreatedByContactPerson(contactPerson);
    }

    private void createNewServiceRequestHistoryForUnits(ServiceRequestHistoryDto newServiceRequestHistoryDto,
                                                        ServiceRequest serviceRequest) {
        serviceRequest.getUnits().forEach(unit -> {
            if (UnitType.TRUCK.equals(unit.getType())) {
                createNewServiceRequestHistoryForUnit(newServiceRequestHistoryDto, unit.getId(),
                        HistoryEntityType.TRUCK, serviceRequest.getId(),
                        HistoryAction.CREATE_SERVICE_REQUEST_FOR_TRUCK);
            }
            if (UnitType.ATTACHMENT.equals(unit.getType())) {
                createNewServiceRequestHistoryForUnit(newServiceRequestHistoryDto, unit.getId(),
                        HistoryEntityType.ATTACHMENT, serviceRequest.getId(),
                        HistoryAction.CREATE_SERVICE_REQUEST_FOR_ATTACHMENT);
            }
        });
    }

    private void createNewEmergenceServiceRequestHistoryForUnits(ServiceRequestHistoryDto newServiceRequestHistoryDto,
                                                                 ServiceRequest serviceRequest) {
        serviceRequest.getUnits().forEach(unit -> {
            if (UnitType.TRUCK.equals(unit.getType())) {
                createNewServiceRequestHistoryForUnit(newServiceRequestHistoryDto, unit.getId(),
                        HistoryEntityType.TRUCK, serviceRequest.getId(),
                        HistoryAction.CREATE_EMERGENCE_SERVICE_REQUEST_FOR_TRUCK);
            }
            if (UnitType.ATTACHMENT.equals(unit.getType())) {
                createNewServiceRequestHistoryForUnit(newServiceRequestHistoryDto, unit.getId(),
                        HistoryEntityType.ATTACHMENT, serviceRequest.getId(),
                        HistoryAction.CREATE_EMERGENCE_SERVICE_REQUEST_FOR_ATTACHMENT);
            }
        });
    }

    private void createUpdateServiceRequestHistoryForUnits(ServiceRequestHistoryDto oldServiceRequestHistoryDto,
                                                           ServiceRequestHistoryDto newServiceRequestHistoryDto,
                                                           ServiceRequest serviceRequest) {
        serviceRequest.getUnits().forEach(unit -> {
            if (UnitType.TRUCK.equals(unit.getType())) {
                createUpdateServiceRequestHistoryForUnit(oldServiceRequestHistoryDto, newServiceRequestHistoryDto,
                        unit.getId(), HistoryEntityType.TRUCK, serviceRequest.getId(),
                        HistoryAction.UPDATE_SERVICE_REQUEST_FOR_TRUCK);
            }
            if (UnitType.ATTACHMENT.equals(unit.getType())) {
                createUpdateServiceRequestHistoryForUnit(oldServiceRequestHistoryDto, newServiceRequestHistoryDto,
                        unit.getId(), HistoryEntityType.ATTACHMENT, serviceRequest.getId(),
                        HistoryAction.UPDATE_SERVICE_REQUEST_FOR_ATTACHMENT);
            }
        });
    }

    private void createCloseServiceRequestHistoryForUnits(ServiceRequestHistoryDto oldServiceRequestHistoryDto,
                                                          ServiceRequestHistoryDto newServiceRequestHistoryDto,
                                                          ServiceRequest serviceRequest) {
        serviceRequest.getUnits().forEach(unit -> {
            if (UnitType.TRUCK.equals(unit.getType())) {
                createUpdateServiceRequestHistoryForUnit(oldServiceRequestHistoryDto, newServiceRequestHistoryDto,
                        unit.getId(), HistoryEntityType.TRUCK, serviceRequest.getId(),
                        HistoryAction.CLOSE_SERVICE_REQUEST_FOR_TRUCK);
            }
            if (UnitType.ATTACHMENT.equals(unit.getType())) {
                createUpdateServiceRequestHistoryForUnit(oldServiceRequestHistoryDto, newServiceRequestHistoryDto,
                        unit.getId(), HistoryEntityType.ATTACHMENT, serviceRequest.getId(),
                        HistoryAction.CLOSE_SERVICE_REQUEST_FOR_ATTACHMENT);
            }
        });
    }

    private void createNewServiceRequestHistoryForUnit(ServiceRequestHistoryDto newServiceRequestHistoryDto, Long unitId,
                                                       HistoryEntityType unitEntityType, Long serviceRequestId,
                                                       HistoryAction action) {
        historyService.createHistoryForNewLinkedEntity(newServiceRequestHistoryDto, unitId, unitEntityType,
                serviceRequestId, HistoryEntityType.SERVICE_REQUEST, action);
    }

    private void createUpdateServiceRequestHistoryForUnit(ServiceRequestHistoryDto oldServiceRequestHistoryDto,
                                                          ServiceRequestHistoryDto newServiceRequestHistoryDto,
                                                          Long unitId,
                                                          HistoryEntityType unitEntityType, Long serviceRequestId,
                                                          HistoryAction action) {
        historyService.createHistoryForUpdatedLinkedEntity(oldServiceRequestHistoryDto, newServiceRequestHistoryDto,
                unitId, unitEntityType, serviceRequestId, HistoryEntityType.SERVICE_REQUEST, action);
    }
}
