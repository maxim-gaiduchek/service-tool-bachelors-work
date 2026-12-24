package ust.servicetool.service.root.controller.contract;

import jakarta.annotation.security.RolesAllowed;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ust.servicetool.common.services.validation.group.CreateGroup;
import ust.servicetool.common.services.validation.group.UpdateGroup;
import ust.servicetool.service.root.domain.contract.dto.ContractDto;
import ust.servicetool.service.root.domain.contract.dto.ContractSearchRequestDto;
import ust.servicetool.service.root.domain.contract.dto.ContractSearchResultDto;
import ust.servicetool.service.root.domain.contract.mapper.ContractMapper;
import ust.servicetool.service.root.domain.contract.service.ContractService;
import ust.servicetool.service.root.domain.contract.validation.group.ContractUpdateUnitsGroup;

@RestController
@RequestMapping("/companies/contracts")
@RequiredArgsConstructor
public class ContractController {

    private final ContractService contractService;
    private final ContractMapper contractMapper;

    @GetMapping("/{id}")
    @PreAuthorize("@accessService.hasAccessToContract(#id)")
    public ContractDto get(@PathVariable Long id) {
        var contract = contractService.getByIdOrThrow(id);
        return contractMapper.toDto(contract);
    }

    @GetMapping
    public ContractSearchResultDto search(@ModelAttribute ContractSearchRequestDto searchRequestDto) {
        var filter = contractMapper.requestToFilter(searchRequestDto);
        return contractService.findAll(filter);
    }

    @PostMapping
    @RolesAllowed({"ADMIN", "SERVICE_MANAGER"})
    public ContractDto create(@RequestBody @Validated(CreateGroup.class) ContractDto contractDto) {
        var contract = contractService.create(contractDto);
        return contractMapper.toDto(contract);
    }

    @PutMapping("/{id}")
    @RolesAllowed({"ADMIN", "SERVICE_MANAGER"})
    public ContractDto update(@PathVariable Long id,
                              @RequestBody @Validated(UpdateGroup.class) ContractDto contractDto) {
        var contract = contractService.update(id, contractDto);
        return contractMapper.toDto(contract);
    }

    @PutMapping("/{id}/units")
    @RolesAllowed({"ADMIN", "SERVICE_MANAGER"})
    public ContractDto updateUnits(@PathVariable Long id,
                                   @RequestBody @Validated(ContractUpdateUnitsGroup.class) ContractDto contractDto) {
        var contract = contractService.updateUnits(id, contractDto);
        return contractMapper.toDto(contract);
    }

    @PutMapping("/{id}/end")
    @RolesAllowed({"ADMIN", "SERVICE_MANAGER"})
    public ContractDto endContract(@PathVariable Long id) {
        var contract = contractService.endContract(id);
        return contractMapper.toDto(contract);
    }
}
