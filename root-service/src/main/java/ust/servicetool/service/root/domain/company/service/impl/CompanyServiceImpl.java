package ust.servicetool.service.root.domain.company.service.impl;

import ust.servicetool.common.services.domain.BaseEntity;
import ust.servicetool.common.services.exception.EntityNotFoundException;
import ust.servicetool.common.services.exception.ValidationException;
import ust.servicetool.service.root.domain.company.Company;
import ust.servicetool.service.root.domain.company.dto.CompanyDto;
import ust.servicetool.service.root.domain.company.dto.CompanySearchResultDto;
import ust.servicetool.service.root.domain.company.exception.code.CompanyExceptionCode;
import ust.servicetool.service.root.domain.company.filter.CompanyFilter;
import ust.servicetool.service.root.domain.company.mapper.CompanyMapper;
import ust.servicetool.service.root.domain.company.repository.CompanyRepository;
import ust.servicetool.service.root.domain.company.service.CompanyService;
import ust.servicetool.service.root.domain.exception.mapper.ErrorParamMapper;
import ust.servicetool.service.root.domain.user.service.AuthorizedUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CompanyServiceImpl implements CompanyService {

    private final CompanyRepository companyRepository;
    private final CompanyMapper companyMapper;
    private final ErrorParamMapper errorParamMapper;
    private final AuthorizedUserService authorizedUserService;

    @Override
    public Optional<Company> findById(Long id) {
        return companyRepository.findById(id);
    }

    @Override
    public Company getByIdOrThrow(Long id) {
        return findById(id)
                .orElseThrow(() -> new EntityNotFoundException(CompanyExceptionCode.COMPANY_DOES_NOT_EXIST,
                        errorParamMapper.mapToParamDto(id)));
    }

    @Override
    public CompanySearchResultDto findAll(CompanyFilter filter) {
        var user = authorizedUserService.getAuthorizedUser();
        var specification = filter.buildSpecification(user.getId(), user.getCurrentRole());
        var pageable = filter.buildPageable();
        var page = companyRepository.findAll(specification, pageable);
        return companyMapper.toSearchResultDto(page, pageable.getPageNumber() + 1, page.getTotalPages(),
                page.getTotalElements());
    }

    @Override
    public List<Company> findAllByIds(Iterable<Long> ids) {
        return companyRepository.findAllById(ids);
    }

    @Override
    public List<Company> getAllByIdsOrThrow(Iterable<Long> ids) {
        var entities = findAllByIds(ids);
        var entityIds = entities.stream()
                .map(BaseEntity::getId)
                .collect(Collectors.toSet());
        ids.forEach(id -> {
            if (!entityIds.contains(id)) {
                throw new EntityNotFoundException(CompanyExceptionCode.COMPANY_DOES_NOT_EXIST,
                        errorParamMapper.mapToParamDto(id));
            }
        });
        return entities;
    }

    @Override
    public Company create(CompanyDto companyDto) {
        checkCreationPossibility(companyDto.getName());
        var company = companyMapper.toEntity(companyDto);
        company.setDeleted(false);
        return companyRepository.save(company);
    }

    @Override
    public Company update(Long id, CompanyDto companyDto) {
        checkUpdatePossibility(companyDto.getName(), id);
        var company = getByIdOrThrow(id);
        companyMapper.update(company, companyDto);
        return companyRepository.save(company);
    }

    @Override
    public void delete(Long id) {
        var company = getByIdOrThrow(id);
        company.setDeleted(true);
        companyRepository.save(company);
    }

    private void checkCreationPossibility(String name) {
        if (companyRepository.existsByName(name)) {
            throw new ValidationException(CompanyExceptionCode.COMPANY_WITH_NAME_ALREADY_EXISTS,
                    errorParamMapper.mapToParamDto(name));
        }
    }

    private void checkUpdatePossibility(String name, Long id) {
        if (companyRepository.existsByNameAndIdNot(name, id)) {
            throw new ValidationException(CompanyExceptionCode.COMPANY_WITH_NAME_ALREADY_EXISTS,
                    errorParamMapper.mapToParamDto(name));
        }
    }
}
