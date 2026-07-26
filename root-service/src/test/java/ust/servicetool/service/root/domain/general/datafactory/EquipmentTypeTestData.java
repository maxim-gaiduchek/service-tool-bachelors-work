package ust.servicetool.service.root.domain.general.datafactory;

import ust.servicetool.common.services.domain.lang.LanguageCode;
import ust.servicetool.service.root.domain.general.EquipmentType;
import ust.servicetool.service.root.domain.unit.UnitType;

import java.util.EnumMap;
import java.util.Map;

public final class EquipmentTypeTestData {

    private EquipmentTypeTestData() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static EquipmentType createTestEquipmentType(int index, UnitType unitType, boolean deleted) {
        return EquipmentType.builder()
                .names(new EnumMap<>(Map.of(
                        LanguageCode.EN, "TEST EQUIPMENT TYPE " + index,
                        LanguageCode.CZ, "TESTOVACI TYP ZARIZENI " + index
                )))
                .unitType(unitType)
                .descriptions(new EnumMap<>(Map.of(
                        LanguageCode.EN, "Test equipment type description " + index,
                        LanguageCode.CZ, "Testovaci popis typu zarizeni " + index
                )))
                .deleted(deleted)
                .build();
    }

    public static EquipmentType createTestEquipmentType(Map<LanguageCode, String> names, UnitType unitType,
                                                        Map<LanguageCode, String> descriptions, boolean deleted) {
        return EquipmentType.builder()
                .names(names)
                .unitType(unitType)
                .descriptions(descriptions)
                .deleted(deleted)
                .build();
    }
}
