import { TableProps } from 'antd';
import {
    CompaniesSearchParams,
    CompanyDto,
    CompanyLink,
    CompanyTableColumnsActionButtons,
} from 'features/domain/company';

import { useTableColumns } from 'components/tables';

export const useCompaniesTableColumns = (
    params: Pick<CompaniesSearchParams, 'sortBy' | 'sortDirection'> = {},
): TableProps<CompanyDto>['columns'] => {
    const ns = 'company.table';
    return useTableColumns<CompanyDto>({
        ns,
        columns: [
            {
                key: 'name',
                dataIndex: 'name',
                fixed: 'start',
                width: 300,
                render: (_, company) => <CompanyLink company={company} />,
                sortKey: 'name',
            },
            {
                key: 'address',
                dataIndex: 'address',
                width: '30%',
                sortKey: 'address',
            },
            {
                key: 'description',
                dataIndex: 'description',
                width: '45%',
            },
            {
                key: 'actions',
                title: false,
                align: 'center',
                fixed: 'end',
                render: (company) => (
                    <CompanyTableColumnsActionButtons company={company} />
                ),
            },
        ],
        ...params,
    });
};
