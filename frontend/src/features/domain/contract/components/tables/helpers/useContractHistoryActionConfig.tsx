import { ContractDto } from 'features/domain/contract';
import { HistoryTableProps } from 'features/domain/history';

export const useContractHistoryActionConfig =
    (): HistoryTableProps<ContractDto>['actionConfigs'] => [
        {
            action: 'CREATE_CONTRACT',
        },
        {
            action: 'UPDATE_CONTRACT',
        },
        {
            action: 'DELETE_CONTRACT',
        },
        {
            action: 'END_CONTRACT',
        },
        {
            action: 'ATTACH_UNITS_TO_CONTRACT',
        },
    ];
