import { TableProps } from 'antd';

import { useTableColumns } from 'components/tables';

import {
    CompaniesSearchParams,
    CompanyDto,
    CompanyLink,
    CompanyTableColumnsActionButtons,
} from 'features/domain/company';
import { COMPANY_MANAGEMENT_ROLES } from 'features/domain/user';

export const useCompaniesTableColumns = (
    params: Pick<CompaniesSearchParams, 'sortBy' | 'sortDirection'> = {},
): TableProps<CompanyDto>['columns'] => {
    const ns = 'company:table';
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
                key: 'registrationNumber',
                dataIndex: 'registrationNumber',
                sortKey: 'registrationNumber',
            },
            {
                key: 'address',
                dataIndex: 'address',
                sortKey: 'address',
            },
            {
                key: 'description',
                dataIndex: 'description',
            },
            {
                key: 'actions',
                roles: COMPANY_MANAGEMENT_ROLES,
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
