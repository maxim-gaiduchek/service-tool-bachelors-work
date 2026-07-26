import React from 'react';

import { useEquipmentTypesQuery } from 'features/domain/equipment-type';
import { UnitType } from 'features/domain/unit';

import { TableContainer } from 'components/tables';

import { useEquipmentTypesTableColumns } from './useEquipmentTypesTableColumns';

interface EquipmentTypesTableProps {
    unitType?: UnitType;
}

export const EquipmentTypesTable: React.FC<EquipmentTypesTableProps> = ({
    unitType,
}) => {
    const { data: equipmentTypes, isLoading: loading } = useEquipmentTypesQuery(
        {
            unitTypes: unitType ? [unitType] : undefined,
        },
    );
    const columns = useEquipmentTypesTableColumns();
    return (
        <TableContainer
            columns={columns}
            data={equipmentTypes}
            loading={loading}
        />
    );
};
