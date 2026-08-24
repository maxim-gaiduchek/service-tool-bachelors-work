import React from 'react';

import { PATHS } from 'app/router';
import { ContactPersonDto } from 'features/domain/contact-person';
import { useUserName } from 'features/domain/user';

import { LinkText, LinkTextProps } from 'components/text';

export interface ContactPersonLinkProps extends Omit<
    LinkTextProps,
    'deleted' | 'to'
> {
    contactPerson: ContactPersonDto;
}

export const ContactPersonLink: React.FC<ContactPersonLinkProps> = ({
    contactPerson,
}: ContactPersonLinkProps) => {
    const userName = useUserName(contactPerson);
    const { id } = contactPerson;
    return (
        <LinkText to={PATHS.COMPANIES.CONTACT_PEOPLE.DETAIL(id)}>
            {userName}
        </LinkText>
    );
};
