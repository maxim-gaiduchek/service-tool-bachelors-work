package ust.servicetool.service.root.domain.general.datafactory;

import ust.servicetool.common.services.domain.lang.LanguageCode;
import ust.servicetool.service.root.domain.general.ServiceRequestType;

import java.util.EnumMap;
import java.util.Map;

public final class ServiceRequestTypeTestData {

    private ServiceRequestTypeTestData() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static ServiceRequestType createTestServiceRequestType(int index, boolean deleted, boolean emergencyFlag) {
        return ServiceRequestType.builder()
                .names(new EnumMap<>(Map.of(
                        LanguageCode.EN, "TEST TYPE " + index,
                        LanguageCode.CZ, "TESTOVACI TYP " + index
                )))
                .descriptions(new EnumMap<>(Map.of(
                        LanguageCode.EN, "Test type description " + index,
                        LanguageCode.CZ, "Testovaci popis typu " + index
                )))
                .deleted(deleted)
                .emergencyFlag(emergencyFlag)
                .build();
    }
}
