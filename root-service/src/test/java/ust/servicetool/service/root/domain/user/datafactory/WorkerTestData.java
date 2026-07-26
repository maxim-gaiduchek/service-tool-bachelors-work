package ust.servicetool.service.root.domain.user.datafactory;

import ust.servicetool.common.security.domain.Role;
import ust.servicetool.service.root.domain.location.Region;
import ust.servicetool.service.root.domain.user.Sex;
import ust.servicetool.service.root.domain.user.Worker;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class WorkerTestData {

    private WorkerTestData() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static Worker createTestWorker(int index, List<Region> regions) {
        return Worker.builder()
                .firstName("WorkerFirstName" + index)
                .lastName("WorkerLastName" + index)
                .middleName("WorkerMiddleName" + index)
                .email("worker" + index + "@example.com")
                .phone("77700000" + index)
                .sex(index % 2 == 0 ? Sex.FEMALE : Sex.MALE)
                .regions(regions)
                .roles(new HashSet<>(Set.of(Role.ROLE_SERVICE_COORDINATOR)))
                .currentRole(Role.ROLE_SERVICE_COORDINATOR)
                .authEnabled(index % 2 == 0)
                .build();
    }
}
