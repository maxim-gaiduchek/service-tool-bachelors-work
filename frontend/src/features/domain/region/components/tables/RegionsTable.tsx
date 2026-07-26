import { useRegionsQuery } from 'features/domain/region';

import { TableContainer } from 'components/tables';

import { useRegionsTableColumns } from './useRegionsTableColumns';

export const RegionsTable = () => {
    const { data: regions, isLoading: loading } = useRegionsQuery();
    const columns = useRegionsTableColumns();
    return (
        <TableContainer columns={columns} data={regions} loading={loading} />
    );
};
