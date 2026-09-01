package ust.servicetool.service.root.domain.unit.forklift.datafactory;

import ust.servicetool.service.root.domain.general.EquipmentType;
import ust.servicetool.service.root.domain.general.Manufacturer;
import ust.servicetool.service.root.domain.location.Location;
import ust.servicetool.service.root.domain.unit.UnitType;
import ust.servicetool.service.root.domain.unit.forklift.Forklift;

import java.math.BigDecimal;
import java.util.Date;

public final class ForkliftTestData {

    private ForkliftTestData() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static Forklift createTestForklift(int index, Manufacturer manufacturer, EquipmentType equipmentType,
                                              Location location, boolean deleted) {
        return Forklift.builder()
                .serialNumber("FORKLIFT-SERIAL-%d-%d".formatted(new Date().getTime(), index))
                .model("FORKLIFT-MODEL-" + index)
                .yearOfProduction(2020 + index)
                .type(UnitType.FORKLIFT)
                .description("Test forklift " + index)
                .deleted(deleted)
                .manufacturer(manufacturer)
                .equipmentType(equipmentType)
                .location(location)
                .operatingHours(BigDecimal.valueOf(index).multiply(BigDecimal.valueOf(1000L)))
                .build();
    }
}
