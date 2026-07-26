import { Table, TableProps } from 'antd';
import { useTranslation } from 'react-i18next';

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
    pagination = false,
    scroll,
    style,
    ...tableProps
}: TableContainerProps<T>) => {
    const { t } = useTranslation();
    const ns = 'table';

    return (
        <Table<T>
            dataSource={data}
            size="small"
            pagination={
                pagination && {
                    placement: ['bottomEnd'],
                    showSizeChanger: true,
                    pageSizeOptions: [5, 10, 20, 50, 100],
                    defaultCurrent: 1,
                    defaultPageSize: 20,
                    showTotal: (total, [rangeFrom, rangeTo]) =>
                        t(`${ns}.pagination.total`, {
                            count: total,
                            from: rangeFrom,
                            to: rangeTo,
                        }),
                    ...pagination,
                }
            }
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
