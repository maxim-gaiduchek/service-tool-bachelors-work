import React from 'react';

import { useManufacturersQuery } from 'features/domain/manufacturer';
import { UnitType } from 'features/domain/unit';

import { TableContainer } from 'components/tables';

import { useManufacturersTableColumns } from './useManufacturersTableColumns';

interface ManufacturersTableProps {
    unitType?: UnitType;
}

export const ManufacturersTable: React.FC<ManufacturersTableProps> = ({
    unitType,
}) => {
    const { data: manufacturers, isLoading: loading } = useManufacturersQuery({
        unitTypes: unitType ? [unitType] : undefined,
    });
    const columns = useManufacturersTableColumns();
    return (
        <TableContainer
            columns={columns}
            data={manufacturers}
            loading={loading}
        />
    );
};
