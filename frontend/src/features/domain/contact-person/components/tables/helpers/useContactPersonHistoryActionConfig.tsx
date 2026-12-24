import { useCustomFieldsHistoryActionConfig } from 'features/domain/custom-field';
import { HistoryTableActionConfig } from 'features/domain/history';

export const useContactPersonHistoryActionConfig =
    (): HistoryTableActionConfig[] => {
        const customFieldsActionConfig = useCustomFieldsHistoryActionConfig();
        return [
            {
                action: 'CREATE_CONTACT_PERSON',
            },
            {
                action: 'UPDATE_CONTACT_PERSON',
            },
            {
                action: 'UPDATE_CONTACT_PERSON_SETTINGS',
            },
            {
                action: 'DELETE_CONTACT_PERSON',
            },
            customFieldsActionConfig,
        ];
    };
