package ust.servicetool.service.root.domain.location.datafactory;

import ust.servicetool.service.root.domain.company.Company;
import ust.servicetool.service.root.domain.location.Location;
import ust.servicetool.service.root.domain.location.Region;

public final class LocationTestData {

    private LocationTestData() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static Location createTestLocation(int index, boolean deleted, Region region, Company company) {
        return Location.builder()
                .name("TEST LOCATION " + index)
                .description("Test location " + index)
                .address("Test address " + index)
                .deleted(deleted)
                .region(region)
                .company(company)
                .build();
    }
}
