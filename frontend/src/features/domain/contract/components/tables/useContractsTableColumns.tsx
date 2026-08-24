import { TableProps } from 'antd';
import { useUser } from 'features/auth';
import dayjs from 'features/dates';
import { CompanyLink } from 'features/domain/company';
import {
    ContractDto,
    ContractLink,
    ContractTableColumnsActionButtons,
} from 'features/domain/contract';
import { useTranslation } from 'react-i18next';

import {
    ColumnConfig,
    useTableColumns,
    UseTableColumnsParams,
} from 'components/tables';

interface UseContractsTableColumnsHook extends Pick<
    UseTableColumnsParams<ContractDto>,
    'sortBy' | 'sortDirection'
> {
    showActions?: boolean;
}

export const useContractsTableColumns = ({
    showActions = true,
    ...params
}: UseContractsTableColumnsHook = {}): TableProps<ContractDto>['columns'] => {
    const { t } = useTranslation('contract');
    const { user: { currentRole } = {} } = useUser();

    const ns = 'contract:table';

    const actionsColumn: ColumnConfig<ContractDto> = {
        key: 'actions',
        title: false,
        align: 'center',
        fixed: 'end',
        render: (contract) => (
            <ContractTableColumnsActionButtons contract={contract} />
        ),
    };

    return useTableColumns<ContractDto>({
        ns,
        columns: [
            {
                key: 'id',
                fixed: 'start',
                render: (_, contract) => <ContractLink contract={contract} />,
                sortKey: 'id',
            },
            {
                key: 'company',
                dataIndex: 'company',
                render: (company) => <CompanyLink company={company} />,
                sortKey: 'company',
            },
            {
                key: 'ownershipType',
                dataIndex: 'ownershipType',
                render: (ownershipType) =>
                    t(`unitOwnershipType.${ownershipType}`),
                sortKey: 'ownershipType',
            },
            {
                key: 'contractStartDate',
                dataIndex: 'contractStartDate',
                render: (contractStartDate) =>
                    dayjs(contractStartDate, 'YYYY-MM-DD').format('L'),
                sortKey: 'contractStartDate',
            },
            {
                key: 'contractEndDate',
                dataIndex: 'contractEndDate',
                render: (contractEndDate) =>
                    contractEndDate &&
                    dayjs(contractEndDate, 'YYYY-MM-DD').format('L'),
                sortKey: 'contractEndDate',
            },
            {
                key: 'description',
                dataIndex: 'description',
                width: 300,
            },
            ...(showActions &&
            (currentRole === 'ROLE_ADMIN' ||
                currentRole === 'ROLE_SERVICE_MANAGER') // TODO change logic
                ? [actionsColumn]
                : []),
        ],
        ...params,
    });
};
