package ust.servicetool.service.root.domain.location.datafactory;

import ust.servicetool.service.root.domain.location.Region;

public final class RegionTestData {

    private RegionTestData() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static Region createTestRegion(int index, boolean deleted) {
        return Region.builder()
                .name("TEST REGION " + index)
                .description("Test region " + index)
                .deleted(deleted)
                .build();
    }
}
