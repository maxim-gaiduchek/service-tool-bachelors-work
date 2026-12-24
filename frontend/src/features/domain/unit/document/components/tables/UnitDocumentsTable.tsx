import React, { useEffect } from 'react';

import { StretchedFlex } from 'components/containers';
import { TableContainer } from 'components/tables';

import { usePagination } from 'features/search';

import { UnitDto } from 'features/domain/unit';
import { useUnitDocumentQuery } from 'features/domain/unit/document';

import { UnitDocumentsTableHeader } from './headers';
import { useUnitDocumentsTableColumns } from './useUnitDocumentsTableColumns';

interface UnitDocumentsTableProps {
    unit: UnitDto;
}

export const UnitDocumentsTable: React.FC<UnitDocumentsTableProps> = ({
    unit,
}) => {
    const paginationConfig = usePagination({
        initPageSize: 5,
    });
    const { data: unitDocuments, isLoading: loading } = useUnitDocumentQuery(
        unit.id,
    );
    const sortedUnitDocuments = unitDocuments?.sort((a, b) =>
        b.createdAt.localeCompare(a.createdAt),
    );

    const columns = useUnitDocumentsTableColumns({ unit });

    useEffect(() => {
        paginationConfig.setTotalMatches(unitDocuments?.length);
    }, [unitDocuments?.length, paginationConfig]);

    return (
        <StretchedFlex vertical byWidth>
            <UnitDocumentsTableHeader unit={unit} />
            <TableContainer
                data={sortedUnitDocuments}
                columns={columns}
                loading={loading}
                pagination={paginationConfig.config}
                bordered={false}
            />
        </StretchedFlex>
    );
};
