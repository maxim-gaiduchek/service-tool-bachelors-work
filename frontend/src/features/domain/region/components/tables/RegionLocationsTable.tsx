import React from 'react';

import {
    LocationsSortVariant,
    LocationsTable,
    useLocationFiltering,
} from 'features/domain/location';
import { RegionDto } from 'features/domain/region';
import { usePagination, useSorting } from 'features/search';

import { StretchedFlex } from 'components/containers';

import { RegionLocationsTableHeader } from './RegionLocationsTableHeader';

interface RegionLocationsTableProps {
    region: RegionDto;
}

export const RegionLocationsTable: React.FC<RegionLocationsTableProps> = ({
    region,
}) => {
    const filteringConfig = useLocationFiltering({
        initParams: {
            regionIds: [region.id],
        },
    });
    const paginationConfig = usePagination();
    const sortingConfig = useSorting<LocationsSortVariant>();
    return (
        <StretchedFlex vertical byWidth>
            <RegionLocationsTableHeader region={region} />
            <LocationsTable
                filteringConfig={filteringConfig}
                paginationConfig={paginationConfig}
                sortingConfig={sortingConfig}
                showRegionSort={false}
            />
        </StretchedFlex>
    );
};
