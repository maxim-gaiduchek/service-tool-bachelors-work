package ust.servicetool.service.root.controller.company;

import ust.servicetool.common.services.validation.group.CreateGroup;
import ust.servicetool.common.services.validation.group.UpdateGroup;
import ust.servicetool.service.root.domain.company.dto.CompanyDto;
import ust.servicetool.service.root.domain.company.dto.CompanySearchRequestDto;
import ust.servicetool.service.root.domain.company.dto.CompanySearchResultDto;
import ust.servicetool.service.root.domain.company.mapper.CompanyMapper;
import ust.servicetool.service.root.domain.company.service.CompanyService;
import jakarta.annotation.security.RolesAllowed;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/companies")
@RequiredArgsConstructor
public class CompanyController {

    private final CompanyService companyService;
    private final CompanyMapper companyMapper;

    @GetMapping("/{id}")
    @PreAuthorize("@accessService.hasAccessToCompany(#id)")
    public CompanyDto get(@PathVariable Long id) {
        var company = companyService.getByIdOrThrow(id);
        return companyMapper.toDto(company);
    }

    @GetMapping
    public CompanySearchResultDto search(@ModelAttribute CompanySearchRequestDto searchRequestDto) {
        var filter = companyMapper.requestToFilter(searchRequestDto);
        return companyService.findAll(filter);
    }

    @PostMapping
    @RolesAllowed({"ADMIN", "SERVICE_MANAGER"})
    public CompanyDto create(@RequestBody @Validated(CreateGroup.class) CompanyDto companyDto) {
        var company = companyService.create(companyDto);
        return companyMapper.toDto(company);
    }

    @PutMapping("/{id}")
    @RolesAllowed({"ADMIN", "SERVICE_MANAGER"})
    public CompanyDto update(@PathVariable Long id,
                             @RequestBody @Validated(UpdateGroup.class) CompanyDto companyDto) {
        var company = companyService.update(id, companyDto);
        return companyMapper.toDto(company);
    }

    @DeleteMapping("/{id}")
    @RolesAllowed({"ADMIN", "SERVICE_MANAGER"})
    public void delete(@PathVariable Long id) {
        companyService.delete(id);
    }
}
