package ust.servicetool.service.root.domain.general.datafactory;

import ust.servicetool.service.root.domain.general.Manufacturer;
import ust.servicetool.service.root.domain.unit.UnitType;

public final class ManufacturerTestData {

    private ManufacturerTestData() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static Manufacturer createTestManufacturer(int index, UnitType unitType, boolean deleted) {
        return Manufacturer.builder()
                .name("TEST MANUFACTURER " + index)
                .unitType(unitType)
                .description("Test manufacturer " + index)
                .deleted(deleted)
                .build();
    }
}
