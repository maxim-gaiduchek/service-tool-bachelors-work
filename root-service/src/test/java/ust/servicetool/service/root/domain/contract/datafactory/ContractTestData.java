package ust.servicetool.service.root.domain.contract.datafactory;

import ust.servicetool.service.root.domain.company.Company;
import ust.servicetool.service.root.domain.contract.Contract;
import ust.servicetool.service.root.domain.contract.UnitOwnershipType;

import java.time.LocalDate;

public final class ContractTestData {

    private ContractTestData() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static Contract createTestContract(int index, UnitOwnershipType ownershipType,
                                              LocalDate contractStartDate, LocalDate contractEndDate,
                                              Company company) {
        return Contract.builder()
                .contractNumber("TEST-CONTRACT-" + index)
                .ownershipType(ownershipType)
                .contractStartDate(contractStartDate)
                .contractEndDate(contractEndDate)
                .company(company)
                .build();
    }
}
