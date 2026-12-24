package ust.servicetool.service.root.domain.company.service.impl;

import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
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
import ust.servicetool.service.root.domain.customfield.CustomFieldEntityType;
import ust.servicetool.service.root.domain.customfield.service.CustomFieldUpdateService;
import ust.servicetool.service.root.domain.exception.mapper.ErrorParamMapper;
import ust.servicetool.service.root.domain.history.HistoryAction;
import ust.servicetool.service.root.domain.history.HistoryEntityType;
import ust.servicetool.service.root.domain.history.service.HistoryService;
import ust.servicetool.service.root.domain.user.service.AuthorizedUserService;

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
    private final HistoryService historyService;
    private final CustomFieldUpdateService customFieldUpdateService;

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
        var specification = filter.buildSpecificationWithSort(user.getId(), user.getCurrentRole());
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
    @Transactional
    public Company create(CompanyDto companyDto) {
        var registrationNumber = StringUtils.trimToNull(companyDto.getRegistrationNumber());
        checkCreationPossibility(companyDto.getName(), registrationNumber);
        var company = companyMapper.toEntity(companyDto);
        company.setRegistrationNumber(registrationNumber);
        company.setDeleted(false);
        var savedCompany = companyRepository.save(company);
        historyService.createHistoryForNewEntity(companyMapper.toHistoryDto(savedCompany), savedCompany.getId(),
                HistoryEntityType.COMPANY, HistoryAction.CREATE_COMPANY);
        customFieldUpdateService.updateIfSpecified(CustomFieldEntityType.COMPANY, savedCompany,
                companyDto.getCustomFields());
        return savedCompany;
    }

    @Override
    @Transactional
    public Company update(Long id, CompanyDto companyDto) {
        var registrationNumber = StringUtils.trimToNull(companyDto.getRegistrationNumber());
        checkUpdatePossibility(companyDto.getName(), registrationNumber, id);
        var company = getByIdOrThrow(id);
        var oldCompanyHistoryDto = companyMapper.toHistoryDto(company);
        companyMapper.update(company, companyDto);
        company.setRegistrationNumber(registrationNumber);
        var savedCompany = companyRepository.save(company);
        historyService.createHistoryForUpdatedEntity(oldCompanyHistoryDto, companyMapper.toHistoryDto(savedCompany),
                savedCompany.getId(), HistoryEntityType.COMPANY, HistoryAction.UPDATE_COMPANY);
        customFieldUpdateService.updateIfSpecified(CustomFieldEntityType.COMPANY, savedCompany,
                companyDto.getCustomFields());
        return savedCompany;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        var company = getByIdOrThrow(id);
        var oldCompanyHistoryDto = companyMapper.toHistoryDto(company);
        company.setDeleted(true);
        var savedCompany = companyRepository.save(company);
        historyService.createHistoryForDeletedEntity(oldCompanyHistoryDto, companyMapper.toHistoryDto(savedCompany),
                savedCompany.getId(), HistoryEntityType.COMPANY, HistoryAction.DELETE_COMPANY);
    }

    private void checkCreationPossibility(String name, String registrationNumber) {
        if (companyRepository.existsByName(name)) {
            throw new ValidationException(CompanyExceptionCode.COMPANY_WITH_NAME_ALREADY_EXISTS,
                    errorParamMapper.mapToParamDto(name));
        }
        if (registrationNumber != null
            && companyRepository.existsByRegistrationNumber(registrationNumber)) {
            throw new ValidationException(CompanyExceptionCode.COMPANY_WITH_REGISTRATION_NUMBER_ALREADY_EXISTS,
                    errorParamMapper.mapToParamDto(registrationNumber));
        }
    }

    private void checkUpdatePossibility(String name, String registrationNumber, Long id) {
        if (companyRepository.existsByNameAndIdNot(name, id)) {
            throw new ValidationException(CompanyExceptionCode.COMPANY_WITH_NAME_ALREADY_EXISTS,
                    errorParamMapper.mapToParamDto(name));
        }
        if (registrationNumber != null
            && companyRepository.existsByRegistrationNumberAndIdNot(registrationNumber, id)) {
            throw new ValidationException(CompanyExceptionCode.COMPANY_WITH_REGISTRATION_NUMBER_ALREADY_EXISTS,
                    errorParamMapper.mapToParamDto(registrationNumber));
        }
    }
}
