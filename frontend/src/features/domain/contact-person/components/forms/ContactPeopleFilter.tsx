import React from 'react';

import { ContactPeopleSearchParams } from 'features/domain/contact-person';

import { EntityFilter, EntityFilterProps } from 'components/forms';

import { useContactPersonFilterFormItems } from './useContactPersonFilterFormItems';

export const ContactPeopleFilter: React.FC<
    Omit<EntityFilterProps<ContactPeopleSearchParams>, 'formItemsProps' | 'ns'>
> = ({ filteringConfig }) => {
    const ns = 'contactPerson:filter';
    const contactPersonFilterFormItems = useContactPersonFilterFormItems({
        ns,
    });
    return (
        <EntityFilter
            ns={ns}
            filteringConfig={filteringConfig}
            formItemsProps={contactPersonFilterFormItems}
        />
    );
};
