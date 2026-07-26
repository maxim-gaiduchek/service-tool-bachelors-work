package ust.servicetool.service.root.domain.general.datafactory;

import ust.servicetool.common.services.domain.lang.LanguageCode;
import ust.servicetool.service.root.domain.general.ServiceRequestStatus;
import ust.servicetool.service.root.domain.general.ServiceRequestStatusGroup;

import java.util.EnumMap;
import java.util.Map;

public final class ServiceRequestStatusTestData {

    private ServiceRequestStatusTestData() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static ServiceRequestStatus createTestServiceRequestStatus(int index, ServiceRequestStatusGroup statusGroup,
                                                                      boolean deleted, boolean defaultFlag,
                                                                      boolean emergencyFlag) {
        return ServiceRequestStatus.builder()
                .names(new EnumMap<>(Map.of(
                        LanguageCode.EN, "TEST STATUS " + index,
                        LanguageCode.CZ, "TESTOVACI STAV " + index
                )))
                .statusGroup(statusGroup)
                .descriptions(new EnumMap<>(Map.of(
                        LanguageCode.EN, "Test status description " + index,
                        LanguageCode.CZ, "Testovaci popis stavu " + index
                )))
                .deleted(deleted)
                .defaultFlag(defaultFlag)
                .emergencyFlag(emergencyFlag)
                .build();
    }
}
