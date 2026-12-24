import React from 'react';

import { StretchedFlex } from 'components/containers';

import { usePagination, useSorting } from 'features/search';

import { CompanyDto } from 'features/domain/company';
import {
    ContactPeopleSortVariant,
    ContactPeopleTable,
    useContactPersonFiltering,
} from 'features/domain/contact-person';

import { CompanyContactPeopleTableHeader } from './headers';

interface CompanyContactPeopleTableProps {
    company: CompanyDto;
}

export const CompanyContactPeopleTable: React.FC<
    CompanyContactPeopleTableProps
> = ({ company }) => {
    const filteringConfig = useContactPersonFiltering({
        initParams: {
            companyIds: [company.id],
        },
    });
    const paginationConfig = usePagination();
    const sortingConfig = useSorting<ContactPeopleSortVariant>();
    return (
        <StretchedFlex vertical byWidth>
            <CompanyContactPeopleTableHeader company={company} />
            <ContactPeopleTable
                filteringConfig={filteringConfig}
                paginationConfig={paginationConfig}
                sortingConfig={sortingConfig}
                showCompanySort={false}
            />
        </StretchedFlex>
    );
};
