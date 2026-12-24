import { useCustomFieldsHistoryActionConfig } from 'features/domain/custom-field';
import { HistoryTableActionConfig } from 'features/domain/history';

export const useWorkerHistoryActionConfig = (): HistoryTableActionConfig[] => {
    const customFieldsActionConfig = useCustomFieldsHistoryActionConfig();
    return [
        {
            action: 'CREATE_WORKER',
        },
        {
            action: 'UPDATE_WORKER',
        },
        {
            action: 'UPDATE_WORKER_SETTINGS',
        },
        {
            action: 'DELETE_WORKER',
        },
        customFieldsActionConfig,
    ];
};
