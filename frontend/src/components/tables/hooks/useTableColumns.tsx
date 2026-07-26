import { TableColumnsType, TableColumnType } from 'antd';
import { SortDirection, toAntSortDirectionMap } from 'features/search';
import { useTranslation } from 'react-i18next';

export interface ColumnConfig<T> extends Omit<TableColumnType<T>, 'title'> {
    title?: string | boolean;
    sortKey?: string;
}

export interface UseTableColumnsParams<T> {
    ns: string;
    sortBy?: string;
    sortDirection?: SortDirection;
    excludeSorter?: string[];
    columns: ColumnConfig<T>[];
}

export function useTableColumns<T>({
    ns,
    sortBy,
    sortDirection,
    excludeSorter = [],
    columns,
}: UseTableColumnsParams<T>): TableColumnsType<T> {
    const { t } = useTranslation();
    return columns.map((column) => {
        const key = String(column.key ?? column.dataIndex);
        const { title, sorter, sortOrder, sortKey } = column;
        return {
            ...column,
            title:
                title === false
                    ? undefined
                    : (title ?? t(`${ns}.columns.${key}`)),
            sorter: sorter ?? (!!sortKey && !excludeSorter.includes(sortKey)),
            ...(sortOrder || (sortBy === column.sortKey && sortDirection)
                ? {
                      sortOrder:
                          sortOrder ??
                          (sortBy === column.sortKey && sortDirection
                              ? toAntSortDirectionMap[sortDirection]
                              : undefined),
                  }
                : {}),
        };
    });
}
