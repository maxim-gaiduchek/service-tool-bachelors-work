package ust.servicetool.service.root.domain.user;

import ust.servicetool.service.root.domain.location.Region;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import lombok.experimental.SuperBuilder;

import java.util.ArrayList;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
@Entity
@Table(name = "worker")
@PrimaryKeyJoinColumn(name = "user_id")
@FieldNameConstants
public class Worker extends User {

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "worker_to_region",
            joinColumns = @JoinColumn(name = "worker_id"),
            inverseJoinColumns = @JoinColumn(name = "region_id")
    )
    private List<Region> regions;

    public List<Region> getRegions() {
        if (regions == null) {
            regions = new ArrayList<>();
        }
        return regions;
    }
}
