package ust.servicetool.service.root.domain.company.mapper;

import ust.servicetool.common.services.domain.dto.BaseInfoDto;
import ust.servicetool.service.root.domain.company.Company;
import ust.servicetool.service.root.domain.company.dto.CompanyDto;
import ust.servicetool.service.root.domain.company.dto.CompanyHistoryDto;
import ust.servicetool.service.root.domain.company.dto.CompanySearchRequestDto;
import ust.servicetool.service.root.domain.company.dto.CompanySearchResultDto;
import ust.servicetool.service.root.domain.company.filter.CompanyFilter;
import ust.servicetool.common.services.configuration.DefaultMapperConfiguration;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(config = DefaultMapperConfiguration.class)
public interface CompanyMapper {

    CompanyDto toDto(Company company);

    BaseInfoDto toBaseInfoDto(Company company);

    CompanyHistoryDto toHistoryDto(Company company);

    List<CompanyDto> toDtos(List<Company> companies);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    @Mapping(target = "registrationNumber", ignore = true)
    Company toEntity(CompanyDto companyDto);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "name", source = "name")
    @Mapping(target = "description", source = "description")
    @Mapping(target = "address", source = "address")
    void update(@MappingTarget Company companyToUpdate, CompanyDto companyUpdateFrom);

    CompanyFilter requestToFilter(CompanySearchRequestDto searchRequestDto);

    CompanySearchResultDto toSearchResultDto(Iterable<Company> companies, Integer currentPage,
                                             Integer totalPages, Long totalMatches);
}
