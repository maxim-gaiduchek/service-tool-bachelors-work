import React from 'react';

import {
    ContactPeopleSortVariant,
    ContactPeopleTable,
    useContactPersonFiltering,
} from 'features/domain/contact-person';
import { LocationDto } from 'features/domain/location';
import { usePagination, useSorting } from 'features/search';

import { StretchedFlex } from 'components/containers';

import { LocationContactPeopleTableHeader } from './headers/LocationContactPeopleTableHeader';

interface LocationContactPeopleTableProps {
    location: LocationDto;
}

export const LocationContactPeopleTable: React.FC<
    LocationContactPeopleTableProps
> = ({ location }) => {
    const filteringConfig = useContactPersonFiltering({
        initParams: {
            locationIds: [location.id],
        },
    });
    const paginationConfig = usePagination();
    const sortingConfig = useSorting<ContactPeopleSortVariant>();
    return (
        <StretchedFlex vertical byWidth>
            <LocationContactPeopleTableHeader location={location} />
            <ContactPeopleTable
                filteringConfig={filteringConfig}
                paginationConfig={paginationConfig}
                sortingConfig={sortingConfig}
            />
        </StretchedFlex>
    );
};
