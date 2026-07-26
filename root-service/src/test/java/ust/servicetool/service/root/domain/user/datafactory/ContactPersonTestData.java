package ust.servicetool.service.root.domain.user.datafactory;

import ust.servicetool.common.security.domain.Role;
import ust.servicetool.service.root.domain.company.Company;
import ust.servicetool.service.root.domain.location.Location;
import ust.servicetool.service.root.domain.user.ContactPerson;
import ust.servicetool.service.root.domain.user.Sex;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class ContactPersonTestData {

    private ContactPersonTestData() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static ContactPerson createTestContactPerson(int index, Company company, List<Location> locations) {
        return ContactPerson.builder()
                .firstName("ContactFirstName" + index)
                .lastName("ContactLastName" + index)
                .middleName("ContactMiddleName" + index)
                .email("contact" + index + "@example.com")
                .phone("55500000" + index)
                .sex(index % 2 == 0 ? Sex.FEMALE : Sex.MALE)
                .company(company)
                .locations(locations)
                .roles(new HashSet<>(Set.of(Role.ROLE_COMPANY_CONTACT_PERSON)))
                .currentRole(Role.ROLE_COMPANY_CONTACT_PERSON)
                .authEnabled(index % 2 == 0)
                .build();
    }
}
