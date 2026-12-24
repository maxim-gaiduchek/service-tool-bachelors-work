package ust.servicetool.service.root.domain.user;

import ust.servicetool.service.root.domain.company.Company;
import ust.servicetool.service.root.domain.location.Location;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.BatchSize;

import java.util.ArrayList;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
@Entity
@Table(name = "contact_person")
@PrimaryKeyJoinColumn(name = "user_id")
@FieldNameConstants
public class ContactPerson extends User {

    @ManyToOne
    @JoinColumn(name = "company_id")
    private Company company;
    @ManyToMany
    @BatchSize(size = 100)
    @JoinTable(
            name = "contact_person_to_location",
            joinColumns = @JoinColumn(name = "contact_person_id"),
            inverseJoinColumns = @JoinColumn(name = "location_id")
    )
    private List<Location> locations;

    public List<Location> getLocations() {
        if (locations == null) {
            locations = new ArrayList<>();
        }
        return locations;
    }
}
