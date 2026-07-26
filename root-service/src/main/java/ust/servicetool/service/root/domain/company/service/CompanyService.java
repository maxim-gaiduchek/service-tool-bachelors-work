package ust.servicetool.service.root.domain.company.service;

import ust.servicetool.service.root.domain.company.Company;
import ust.servicetool.service.root.domain.company.dto.CompanyDto;
import ust.servicetool.service.root.domain.company.dto.CompanySearchResultDto;
import ust.servicetool.service.root.domain.company.filter.CompanyFilter;

import java.util.List;
import java.util.Optional;

public interface CompanyService {

    Optional<Company> findById(Long id);

    Company getByIdOrThrow(Long id);

    CompanySearchResultDto findAll(CompanyFilter filter);

    List<Company> findAllByIds(Iterable<Long> ids);

    List<Company> getAllByIdsOrThrow(Iterable<Long> ids);

    Company create(CompanyDto companyDto);

    Company update(Long id, CompanyDto companyDto);

    void delete(Long id);
}
