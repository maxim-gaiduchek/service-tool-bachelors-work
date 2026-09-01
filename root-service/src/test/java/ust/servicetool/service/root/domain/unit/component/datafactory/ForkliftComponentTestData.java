package ust.servicetool.service.root.domain.unit.component.datafactory;

import ust.servicetool.service.root.domain.general.EquipmentType;
import ust.servicetool.service.root.domain.general.Manufacturer;
import ust.servicetool.service.root.domain.location.Location;
import ust.servicetool.service.root.domain.unit.UnitType;
import ust.servicetool.service.root.domain.unit.component.ForkliftComponent;

import java.util.Date;

public final class ForkliftComponentTestData {

    private ForkliftComponentTestData() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static ForkliftComponent createTestForkliftComponent(int index, Manufacturer manufacturer,
                                                                EquipmentType equipmentType, Location location,
                                                                boolean deleted) {
        return ForkliftComponent.builder()
                .serialNumber("COMPONENT-SERIAL-%d-%d".formatted(new Date().getTime(), index))
                .model("COMPONENT-MODEL-" + index)
                .yearOfProduction(2020 + index)
                .type(UnitType.FORKLIFT_COMPONENT)
                .description("Test forklift component " + index)
                .deleted(deleted)
                .manufacturer(manufacturer)
                .equipmentType(equipmentType)
                .location(location)
                .build();
    }
}
