import React from 'react';

import { TableContainer } from 'components/tables';

import { useModelsQuery } from 'features/domain/model';
import { UnitType } from 'features/domain/unit';

import { useModelsTableColumns } from './useModelsTableColumns';

interface ModelsTableProps {
    unitType?: UnitType;
    manufacturerIds?: number[];
}

export const ModelsTable: React.FC<ModelsTableProps> = ({
    unitType,
    manufacturerIds,
}) => {
    const { data: models, isLoading: loading } = useModelsQuery({
        unitTypes: unitType ? [unitType] : undefined,
        manufacturerIds,
    });
    const columns = useModelsTableColumns();
    return <TableContainer columns={columns} data={models} loading={loading} />;
};
