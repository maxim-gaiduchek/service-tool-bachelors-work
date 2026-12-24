import React from 'react';

import { PATHS } from 'app/router';

import { EntityBadge, EntityBadgeProps } from 'components/text';

import { ContactPersonDto } from 'features/domain/contact-person';
import { useUserName } from 'features/domain/user';

export interface ContactPersonLinkProps extends Omit<
    EntityBadgeProps,
    'deleted' | 'to' | 'children'
> {
    contactPerson: ContactPersonDto;
}

export const ContactPersonLink: React.FC<ContactPersonLinkProps> = ({
    contactPerson,
    ...badgeProps
}: ContactPersonLinkProps) => {
    const userName = useUserName(contactPerson);
    const { id, deleted } = contactPerson;
    return (
        <EntityBadge
            to={PATHS.COMPANIES.CONTACT_PEOPLE.DETAIL(id)}
            deleted={deleted}
            {...badgeProps}
        >
            {userName}
        </EntityBadge>
    );
};
