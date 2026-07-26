package ust.servicetool.service.root.domain.request.datafactory;

import ust.servicetool.service.root.domain.general.ServiceRequestStatus;
import ust.servicetool.service.root.domain.general.ServiceRequestType;
import ust.servicetool.service.root.domain.request.ServiceRequest;
import ust.servicetool.service.root.domain.unit.Unit;
import ust.servicetool.service.root.domain.user.ContactPerson;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public final class ServiceRequestTestData {

    private ServiceRequestTestData() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static ServiceRequest createTestServiceRequest(int index, String issueDescription,
                                                          LocalDate preferredExecutionDate,
                                                          LocalTime preferredExecutionTime,
                                                          String resultComment, ServiceRequestType requestType,
                                                          ServiceRequestStatus requestStatus,
                                                          List<? extends Unit> units,
                                                          ContactPerson createdByContactPerson) {
        return ServiceRequest.builder()
                .issueDescription(issueDescription)
                .preferredExecutionDate(preferredExecutionDate)
                .preferredExecutionTime(preferredExecutionTime)
                .resultComment(resultComment)
                .requestType(requestType)
                .requestStatus(requestStatus)
                .units(new ArrayList<>(units))
                .createdByContactPerson(createdByContactPerson)
                .build();
    }
}
