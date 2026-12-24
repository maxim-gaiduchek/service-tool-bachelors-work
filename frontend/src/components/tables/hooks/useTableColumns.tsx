import { TableColumnsType, TableColumnType } from 'antd';
import { useTranslation } from 'react-i18next';

import { hasAccess } from 'components/buttons';

import { useUser } from 'features/auth';
import { SortDirection, toAntSortDirectionMap } from 'features/search';

import { Role } from 'features/domain/user';

export interface ColumnConfig<T, S extends string = string> extends Omit<
    TableColumnType<T>,
    'title'
> {
    title?: string | boolean;
    sortKey?: S;
    roles?: Role[];
}

export interface UseTableColumnsParams<T, S extends string = string> {
    ns: string;
    sortBy?: S;
    sortDirection?: SortDirection;
    excludeSorter?: S[];
    columns: ColumnConfig<T, S>[];
}

export function useTableColumns<T, S extends string = string>({
    ns,
    sortBy,
    sortDirection = 'desc',
    excludeSorter = [],
    columns,
}: UseTableColumnsParams<T, S>): TableColumnsType<T> {
    const { t } = useTranslation();
    const { user } = useUser();
    const visibleColumns = columns.filter(({ roles }) =>
        hasAccess(user, roles),
    );

    return visibleColumns.map((column) => {
        const key = String(column.key ?? column.dataIndex);
        const { title, sortKey } = column;

        const isSortable = Boolean(sortKey && !excludeSorter.includes(sortKey));

        const isSorted = Boolean(sortKey && sortBy === sortKey);

        const columnTitle =
            title === false ? undefined : (title ?? t(`${ns}.columns.${key}`));

        const columnSorter = column.sorter ?? isSortable;

        const columnExtra =
            column.sortOrder !== undefined || isSorted
                ? {
                      sortOrder:
                          column.sortOrder ??
                          (isSorted
                              ? toAntSortDirectionMap[sortDirection]
                              : undefined),
                  }
                : {};

        return {
            ...column,
            title: columnTitle,
            sorter: columnSorter,
            ...columnExtra,
        };
    });
}
