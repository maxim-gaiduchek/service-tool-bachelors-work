import React from 'react';

import { useServiceRequestStatusesQuery } from 'features/domain/service-request-status';

import { TableContainer } from 'components/tables';

import { useServiceRequestStatusesTableColumns } from './useServiceRequestStatusesTableColumns';

export const ServiceRequestStatusesTable: React.FC = () => {
    const { data: serviceRequestStatuses, isLoading: loading } =
        useServiceRequestStatusesQuery();
    const columns = useServiceRequestStatusesTableColumns();
    console.log('ServiceRequestStatusesTable', 'columns', columns);
    return (
        <TableContainer
            columns={columns}
            data={serviceRequestStatuses}
            loading={loading}
        />
    );
};
