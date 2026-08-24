import React from 'react';

import { PATHS } from 'app/router';
import { CompanyDto } from 'features/domain/company';

import { LinkText, LinkTextProps } from 'components/text';

export interface CompanyLinkProps extends Omit<
    LinkTextProps,
    'deleted' | 'to'
> {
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
