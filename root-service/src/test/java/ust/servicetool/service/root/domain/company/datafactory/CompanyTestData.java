package ust.servicetool.service.root.domain.company.datafactory;

import ust.servicetool.service.root.domain.company.Company;

public final class CompanyTestData {

    private CompanyTestData() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static Company createTestCompany(int index, boolean deleted) {
        return Company.builder()
                .name("TEST COMPANY " + index)
                .description("Test company " + index)
                .address("Test address " + index)
                .deleted(deleted)
                .build();
    }

    public static Company createTestCompany(int index, String registrationNumber, boolean deleted) {
        var company = createTestCompany(index, deleted);
        company.setRegistrationNumber(registrationNumber);
        return company;
    }
}
