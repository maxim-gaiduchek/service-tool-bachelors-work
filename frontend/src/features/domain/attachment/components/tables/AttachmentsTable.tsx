import React, { useEffect } from 'react';

import { TableContainer, TableContainerProps } from 'components/tables';

import { PaginationConfig, SortingConfig } from 'features/search';

import {
    AttachmentDto,
    AttachmentFilteringConfig,
    AttachmentsSortVariant,
    useAttachmentsQuery,
} from 'features/domain/attachment';

import { useAttachmentsTableColumns } from './useAttachmentsTableColumns';

interface AttachmentsTableProps extends Omit<
    TableContainerProps<AttachmentDto>,
    'columns' | 'data'
> {
    filteringConfig?: AttachmentFilteringConfig;
    paginationConfig?: PaginationConfig;
    sortingConfig?: SortingConfig<AttachmentsSortVariant>;
    data?: AttachmentDto[];
    enableQuery?: boolean;
    showActions?: boolean;
    showTruckSort?: boolean;
}

export const AttachmentsTable: React.FC<AttachmentsTableProps> = ({
    filteringConfig,
    paginationConfig,
    sortingConfig,
    data,
    enableQuery = true,
    showActions = true,
    showTruckSort = true,
    ...tableProps
}) => {
    const { data: attachmentsPage, isLoading: attachmentsLoading } =
        useAttachmentsQuery(
            {
                ...filteringConfig?.filterParams,
                page: paginationConfig?.page,
                pageSize: paginationConfig?.pageSize,
                sortBy: sortingConfig?.sortBy,
                sortDirection: sortingConfig?.sortDirection,
            },
            enableQuery,
            'always',
        );
    const columns = useAttachmentsTableColumns({
        showActions,
        excludeSorter: showTruckSort ? [] : ['truck'],
        sortBy: sortingConfig?.sortBy,
        sortDirection: sortingConfig?.sortDirection,
    });

    useEffect(() => {
        paginationConfig?.setTotalMatches(attachmentsPage?.totalMatches);
    }, [attachmentsPage?.totalMatches, paginationConfig]);

    return (
        <TableContainer
            columns={columns}
            data={data ?? attachmentsPage?.attachments}
            loading={attachmentsLoading}
            pagination={paginationConfig?.config}
            onChange={(_, __, sorter) => {
                sortingConfig?.handleSorterChange(sorter);
            }}
            rowKey="id"
            {...tableProps}
        />
    );
};
