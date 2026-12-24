package ust.servicetool.service.root.domain.unit.datafactory;

import ust.servicetool.service.root.domain.general.EquipmentType;
import ust.servicetool.service.root.domain.general.Model;
import ust.servicetool.service.root.domain.unit.Unit;
import ust.servicetool.service.root.domain.unit.UnitType;

public final class UnitTestData {

    private UnitTestData() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static Unit createTestUnit(int index, UnitType type, Model model, EquipmentType equipmentType,
                                      boolean deleted) {
        return Unit.builder()
                .serialNumber("SERIAL-" + index)
                .yearOfProduction(2020 + index)
                .type(type)
                .description("Test unit " + index)
                .deleted(deleted)
                .model(model)
                .equipmentType(equipmentType)
                .build();
    }
}
