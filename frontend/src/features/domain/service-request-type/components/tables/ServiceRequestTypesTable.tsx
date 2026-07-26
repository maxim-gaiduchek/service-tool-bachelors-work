import React from 'react';

import { useServiceRequestTypesQuery } from 'features/domain/service-request-type';

import { TableContainer } from 'components/tables';

import { useServiceRequestTypesTableColumns } from './useServiceRequestTypesTableColumns';

export const ServiceRequestTypesTable: React.FC = () => {
    const { data: serviceRequestTypes, isLoading: loading } =
        useServiceRequestTypesQuery();
    const columns = useServiceRequestTypesTableColumns();
    return (
        <TableContainer
            columns={columns}
            data={serviceRequestTypes}
            loading={loading}
        />
    );
};
