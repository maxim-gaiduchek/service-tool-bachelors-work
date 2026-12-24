package ust.servicetool.service.root.domain.user.filter;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.springframework.data.jpa.domain.Specification;
import ust.servicetool.common.services.domain.search.filter.GeneralFilter;
import ust.servicetool.common.services.utils.specification.EntityFieldPath;
import ust.servicetool.common.services.utils.specification.SpecificationBuilder;
import ust.servicetool.service.root.domain.user.Sex;
import ust.servicetool.service.root.domain.user.User;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@SuperBuilder
public class UserFilter<T extends User> extends GeneralFilter<T> {

    protected List<Sex> sexes;
    protected String email;
    protected String phone;
    protected Boolean deleted;

    {
        sortSpecification
                .on("fullName", List.of(
                        EntityFieldPath.buildJoinAndGet(User.Fields.lastName),
                        EntityFieldPath.buildJoinAndGet(User.Fields.firstName),
                        EntityFieldPath.buildJoinAndGet(User.Fields.middleName)
                ))
                .on("sex", User.Fields.sex)
                .on("email", User.Fields.email)
                .on("phone", User.Fields.phone)
                .on("deleted", User.Fields.deleted);
    }

    @Override
    public Specification<T> buildSpecification() {
        var generalSpecification = super.buildSpecification();
        // TODO add name pattern search
        return SpecificationBuilder.<T>where()
                .in(User.Fields.sex, sexes)
                .likeIgnoreCase(User.Fields.email, email)
                .likeIgnoreCase(User.Fields.phone, phone)
                .eq(User.Fields.deleted, deleted)
                .build()
                .and(generalSpecification);
    }
}
