import React from 'react';

import { PATHS } from 'app/router';
import { CompanyDto } from 'features/domain/company';

import { LinkText } from 'components/text';

export interface CompanyLinkProps {
    company: CompanyDto;
}

export const CompanyLink: React.FC<CompanyLinkProps> = ({
    company,
}: CompanyLinkProps) => {
    const { id, name, deleted } = company;
    return (
        <LinkText to={PATHS.COMPANIES.DETAIL(id)} deleted={deleted}>
            {name}
        </LinkText>
    );
};
