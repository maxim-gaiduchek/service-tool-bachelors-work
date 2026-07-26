import React from 'react';

import { CompanyContactPeopleTableHeader } from './headers';
import { usePagination, useSorting } from 'features/search';
import {
    ContactPeopleSortVariant,
    ContactPeopleTable,
    useContactPersonFiltering,
} from 'features/domain/contact-person';
import { StretchedFlex } from 'components/containers';
import { CompanyDto } from 'features/domain/company';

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
