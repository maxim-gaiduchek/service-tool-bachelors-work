package ust.servicetool.service.root.domain.general.filter;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.springframework.data.jpa.domain.Specification;
import ust.servicetool.common.services.domain.BaseEntity;
import ust.servicetool.common.services.domain.search.filter.GeneralFilter;
import ust.servicetool.common.services.utils.specification.EntityFieldPath;
import ust.servicetool.common.services.utils.specification.SpecificationBuilder;
import ust.servicetool.service.root.domain.general.Manufacturer;
import ust.servicetool.service.root.domain.general.Model;
import ust.servicetool.service.root.domain.unit.UnitType;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
public class ModelFilter extends GeneralFilter<Model> {

    private String name;
    private List<Long> manufacturerIds;
    private List<UnitType> unitTypes;
    private Boolean deleted;

    {
        sortSpecification
                .on("name", Model.Fields.name)
                .on("manufacturer", List.of(
                        EntityFieldPath.buildJoinAndGet(Model.Fields.manufacturer, Manufacturer.Fields.name),
                        EntityFieldPath.buildJoinAndGet(Model.Fields.manufacturer, Manufacturer.Fields.unitType)
                ))
                .on("unitType", Model.Fields.manufacturer, Manufacturer.Fields.unitType)
                .on("deleted", Model.Fields.deleted);
    }

    @Override
    public Specification<Model> buildSpecification() {
        var generalSpecification = super.buildSpecification();
        return SpecificationBuilder.<Model>where()
                .likeIgnoreCase(Model.Fields.name, name)
                .in(BaseEntity.Fields.id, manufacturerIds, Model.Fields.manufacturer)
                .in(Manufacturer.Fields.unitType, unitTypes, Model.Fields.manufacturer)
                .eq(Model.Fields.deleted, deleted)
                .build()
                .and(generalSpecification);
    }
}
