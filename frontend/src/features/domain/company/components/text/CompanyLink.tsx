import React from 'react';

import { PATHS } from 'app/router';

import { EntityBadge, EntityBadgeProps } from 'components/text';

import { CompanyDto } from 'features/domain/company';

export interface CompanyLinkProps extends Omit<
    EntityBadgeProps,
    'deleted' | 'to' | 'children'
> {
    company: Pick<CompanyDto, 'id' | 'name'> &
        Partial<Pick<CompanyDto, 'deleted'>>;
}

export const CompanyLink: React.FC<CompanyLinkProps> = ({
    company,
    ...badgeProps
}: CompanyLinkProps) => {
    const { id, name, deleted } = company;
    return (
        <EntityBadge
            to={PATHS.COMPANIES.DETAIL(id)}
            deleted={deleted}
            {...badgeProps}
        >
            {name}
        </EntityBadge>
    );
};
