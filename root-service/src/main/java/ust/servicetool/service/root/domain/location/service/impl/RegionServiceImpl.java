package ust.servicetool.service.root.domain.location.service.impl;

import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.services.domain.BaseEntity;
import ust.servicetool.common.services.exception.EntityNotFoundException;
import ust.servicetool.common.services.exception.ValidationException;
import ust.servicetool.service.root.domain.exception.mapper.ErrorParamMapper;
import ust.servicetool.service.root.domain.location.Location;
import ust.servicetool.service.root.domain.location.Region;
import ust.servicetool.service.root.domain.location.dto.RegionDto;
import ust.servicetool.service.root.domain.location.exception.code.RegionExceptionCode;
import ust.servicetool.service.root.domain.location.mapper.RegionMapper;
import ust.servicetool.service.root.domain.location.repository.RegionRepository;
import ust.servicetool.service.root.domain.location.service.RegionService;
import ust.servicetool.service.root.domain.user.ContactPerson;
import ust.servicetool.service.root.domain.user.Worker;
import ust.servicetool.service.root.domain.user.service.AuthorizedUserService;
import ust.servicetool.service.root.utils.specification.RootSpecificationBuilder;
import ust.servicetool.service.root.utils.specification.RootSpecificationUserCondition;
import jakarta.persistence.criteria.Expression;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RegionServiceImpl implements RegionService {

    private final RegionRepository regionRepository;
    private final RegionMapper regionMapper;
    private final ErrorParamMapper errorParamMapper;
    private final AuthorizedUserService authorizedUserService;

    @Override
    public Optional<Region> findById(Long id) {
        return regionRepository.findById(id);
    }

    @Override
    public Region getByIdOrThrow(Long id) {
        return findById(id)
                .orElseThrow(() -> new EntityNotFoundException(RegionExceptionCode.REGION_DOES_NOT_EXIST,
                        errorParamMapper.mapToParamDto(id)));
    }

    @Override
    public List<Region> findAll() {
        var user = authorizedUserService.getAuthorizedUser();
        var specification = RootSpecificationBuilder.<Region>where()
                .applyUserFilters(user.getId(), user.getCurrentRole(), List.of(
                        RootSpecificationUserCondition.unrestrictedOnRoles(Role.ROLE_ADMIN, Role.ROLE_SERVICE_MANAGER),
                        RootSpecificationUserCondition.onHasRole(
                                Role.ROLE_SERVICE_COORDINATOR,
                                (workerRoot, regionRoot, query, builder) -> {
                                    Expression<Collection<Region>> workerRegions = workerRoot.get(Worker.Fields.regions);
                                    return builder.isMember(regionRoot, workerRegions);
                                }
                        ),
                        RootSpecificationUserCondition.onHasRole(
                                Role.ROLE_COMPANY_CONTACT_PERSON,
                                (contactPersonRoot, regionRoot, query, builder) -> {
                                    var locationJoin = contactPersonRoot.join(ContactPerson.Fields.locations);
                                    return builder.equal(locationJoin.get(Location.Fields.region), regionRoot);
                                }
                        )
                ))
                .eq(Region.Fields.deleted, false)
                .build();
        return regionRepository.findAll(specification);
    }

    @Override
    public List<Region> findAllByIds(Iterable<Long> ids) {
        return regionRepository.findAllById(ids);
    }

    @Override
    public List<Region> getAllByIdsOrThrow(Iterable<Long> ids) {
        var entities = findAllByIds(ids);
        var entityIds = entities.stream()
                .map(BaseEntity::getId)
                .collect(Collectors.toSet());
        ids.forEach(id -> {
            if (!entityIds.contains(id)) {
                throw new EntityNotFoundException(RegionExceptionCode.REGION_DOES_NOT_EXIST,
                        errorParamMapper.mapToParamDto(id));
            }
        });
        return entities;
    }

    @Override
    public Region create(RegionDto regionDto) {
        checkCreationPossibility(regionDto.getName());
        var region = regionMapper.toEntity(regionDto);
        region.setDeleted(false);
        return regionRepository.save(region);
    }

    private void checkCreationPossibility(String name) {
        if (regionRepository.existsByName(name)) {
            throw new ValidationException(RegionExceptionCode.REGION_WITH_NAME_ALREADY_EXISTS,
                    errorParamMapper.mapToParamDto(name));
        }
    }

    @Override
    public Region update(Long id, RegionDto regionDto) {
        checkUpdatePossibility(regionDto.getName(), id);
        var region = getByIdOrThrow(id);
        regionMapper.update(region, regionDto);
        return regionRepository.save(region);
    }

    private void checkUpdatePossibility(String name, Long id) {
        if (regionRepository.existsByNameAndIdNot(name, id)) {
            throw new ValidationException(RegionExceptionCode.REGION_WITH_NAME_ALREADY_EXISTS,
                    errorParamMapper.mapToParamDto(name));
        }
    }

    @Override
    public void delete(Long id) {
        var region = getByIdOrThrow(id);
        region.setDeleted(true);
        regionRepository.save(region);
    }
}
