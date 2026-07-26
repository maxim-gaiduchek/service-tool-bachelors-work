package ust.servicetool.service.root.domain.user.filter;

import ust.servicetool.service.root.domain.user.Sex;
import ust.servicetool.service.root.domain.user.User;
import ust.servicetool.common.services.domain.search.filter.GeneralFilter;
import ust.servicetool.common.services.utils.specification.SpecificationBuilder;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.springframework.data.jpa.domain.Specification;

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

    {
        sortVariants.put("fullName", List.of(User.Fields.lastName, User.Fields.firstName, User.Fields.middleName));
        sortVariants.put("sex", List.of(User.Fields.sex));
        sortVariants.put("email", List.of(User.Fields.email));
        sortVariants.put("phone", List.of(User.Fields.phone));
    }

    @Override
    public Specification<T> buildSpecification() {
        var generalSpecification = super.buildSpecification();
        // TODO add name pattern search
        return SpecificationBuilder.<T>where()
                .in(User.Fields.sex, sexes)
                .likeIgnoreCase(User.Fields.email, email)
                .likeIgnoreCase(User.Fields.phone, phone)
                .build()
                .and(generalSpecification);
    }
}
