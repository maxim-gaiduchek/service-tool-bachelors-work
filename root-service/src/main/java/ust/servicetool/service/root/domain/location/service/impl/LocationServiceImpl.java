package ust.servicetool.service.root.domain.location.service.impl;

import ust.servicetool.common.services.domain.BaseEntity;
import ust.servicetool.common.services.exception.EntityNotFoundException;
import ust.servicetool.common.services.exception.ValidationException;
import ust.servicetool.service.root.domain.company.service.CompanyService;
import ust.servicetool.service.root.domain.exception.mapper.ErrorParamMapper;
import ust.servicetool.service.root.domain.location.Location;
import ust.servicetool.service.root.domain.location.dto.LocationDto;
import ust.servicetool.service.root.domain.location.dto.LocationSearchResultDto;
import ust.servicetool.service.root.domain.location.exception.code.LocationExceptionCode;
import ust.servicetool.service.root.domain.location.filter.LocationFilter;
import ust.servicetool.service.root.domain.location.mapper.LocationMapper;
import ust.servicetool.service.root.domain.location.repository.LocationRepository;
import ust.servicetool.service.root.domain.location.service.LocationService;
import ust.servicetool.service.root.domain.location.service.RegionService;
import ust.servicetool.service.root.domain.user.service.AuthorizedUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LocationServiceImpl implements LocationService {

    private final LocationRepository locationRepository;
    private final LocationMapper locationMapper;
    private final RegionService regionService;
    private final ErrorParamMapper errorParamMapper;
    private final AuthorizedUserService authorizedUserService;
    private final CompanyService companyService;

    @Override
    public Optional<Location> findById(Long id) {
        return locationRepository.findById(id);
    }

    @Override
    public Location getByIdOrThrow(Long id) {
        return findById(id)
                .orElseThrow(() -> new EntityNotFoundException(LocationExceptionCode.LOCATION_DOES_NOT_EXIST,
                        errorParamMapper.mapToParamDto(id)));
    }

    @Override
    public LocationSearchResultDto findAll(LocationFilter filter) {
        var user = authorizedUserService.getAuthorizedUser();
        var specification = filter.buildSpecification(user.getId(), user.getCurrentRole());
        var pageable = filter.buildPageable();
        var page = locationRepository.findAll(specification, pageable);
        return locationMapper.toSearchResultDto(page, pageable.getPageNumber() + 1, page.getTotalPages(),
                page.getTotalElements());
    }

    @Override
    public List<Location> findAllByIds(Iterable<Long> ids) {
        return locationRepository.findAllById(ids);
    }

    @Override
    public List<Location> getAllByIdsOrThrow(Iterable<Long> ids) {
        var entities = findAllByIds(ids);
        var entityIds = entities.stream()
                .map(BaseEntity::getId)
                .collect(Collectors.toSet());
        ids.forEach(id -> {
            if (!entityIds.contains(id)) {
                throw new EntityNotFoundException(LocationExceptionCode.LOCATION_DOES_NOT_EXIST,
                        errorParamMapper.mapToParamDto(id));
            }
        });
        return entities;
    }

    @Override
    public Location create(LocationDto locationDto) {
        checkCreationPossibility(locationDto.getName(), locationDto.getRegion().getId(),
                locationDto.getCompany().getId());
        var location = locationMapper.toEntity(locationDto);
        enrichWithModels(location, locationDto);
        location.setDeleted(false);
        return locationRepository.save(location);
    }

    @Override
    public Location update(Long id, LocationDto locationDto) {
        checkUpdatePossibility(locationDto.getName(), locationDto.getRegion().getId(),
                locationDto.getCompany().getId(), id);
        var location = getByIdOrThrow(id);
        locationMapper.update(location, locationDto);
        enrichWithModels(location, locationDto);
        return locationRepository.save(location);
    }

    @Override
    public void delete(Long id) {
        var location = getByIdOrThrow(id);
        location.setDeleted(true);
        locationRepository.save(location);
    }

    private void checkCreationPossibility(String name, Long regionId, Long companyId) {
        locationRepository.findByNameAndRegionIdAndCompanyId(name, regionId, companyId)
                .ifPresent(location -> {
                    var region = location.getRegion();
                    var company = location.getCompany();
                    throw new ValidationException(LocationExceptionCode.LOCATION_WITH_NAME_ALREADY_EXISTS,
                            errorParamMapper.mapToParamDto(name),
                            errorParamMapper.mapToParamDto(region),
                            errorParamMapper.mapToParamDto(company));
                });
    }

    private void checkUpdatePossibility(String name, Long regionId, Long companyId, Long id) {
        locationRepository.findByNameAndRegionIdAndCompanyIdAndIdNot(name, regionId, companyId, id)
                .ifPresent(location -> {
                    var region = location.getRegion();
                    var company = location.getCompany();
                    throw new ValidationException(LocationExceptionCode.LOCATION_WITH_NAME_ALREADY_EXISTS,
                            errorParamMapper.mapToParamDto(name),
                            errorParamMapper.mapToParamDto(region),
                            errorParamMapper.mapToParamDto(company));
                });
    }

    private void enrichWithModels(Location location, LocationDto locationDto) {
        var region = regionService.getByIdOrThrow(locationDto.getRegion().getId());
        var company = companyService.getByIdOrThrow(locationDto.getCompany().getId());
        location.setRegion(region);
        location.setCompany(company);
    }
}
