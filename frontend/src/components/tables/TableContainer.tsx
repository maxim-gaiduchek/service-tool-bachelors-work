import { useMemo } from 'react';

import { Table, TableProps } from 'antd';
import { useTranslation } from 'react-i18next';

import { useScreenBreakpoints } from 'components/layout';

type HorizontalTableScroll = Omit<
    NonNullable<TableProps<unknown>['scroll']>,
    'y'
>;

export interface TableContainerProps<T> extends Omit<
    TableProps<T>,
    'dataSource' | 'scroll'
> {
    data: T[] | undefined;
    scroll?: HorizontalTableScroll;
}

export const TableContainer = <T,>({
    data,
    columns,
    pagination = false,
    scroll,
    style,
    rowKey = 'id',
    ...tableProps
}: TableContainerProps<T>) => {
    const { t } = useTranslation('common', { keyPrefix: 'table' });
    const { isPhone } = useScreenBreakpoints();

    const tableColumns = useMemo(
        () =>
            isPhone
                ? columns?.map((column) => ({ ...column, fixed: undefined }))
                : columns,
        [columns, isPhone],
    );

    return (
        <Table<T>
            dataSource={data}
            columns={tableColumns}
            size="small"
            pagination={
                pagination && {
                    placement: ['bottomEnd'],
                    showSizeChanger: !isPhone,
                    simple: isPhone,
                    pageSizeOptions: [5, 10, 20, 50, 100],
                    defaultCurrent: 1,
                    defaultPageSize: 20,
                    showTotal: (total, [rangeFrom, rangeTo]) =>
                        t('pagination.total', {
                            count: total,
                            from: rangeFrom,
                            to: rangeTo,
                        }),
                    ...pagination,
                }
            }
            rowKey={rowKey}
            bordered
            sticky
            scroll={{
                x: 'max-content',
                scrollToFirstRowOnChange: true,
                ...scroll,
            }}
            style={{
                width: '100%',
                maxWidth: '100%',
                ...style,
            }}
            {...tableProps}
        />
    );
};
