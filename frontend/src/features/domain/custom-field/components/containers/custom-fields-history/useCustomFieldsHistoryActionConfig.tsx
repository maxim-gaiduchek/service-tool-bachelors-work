import React from 'react';

import { HistoryTableActionConfig } from 'features/domain/history';

import { CustomFieldsHistoryChanges } from './CustomFieldsHistoryChanges';

export const useCustomFieldsHistoryActionConfig =
    (): HistoryTableActionConfig => ({
        action: 'UPDATE_CUSTOM_FIELDS',
        renderDescription: (history) => (
            <CustomFieldsHistoryChanges history={history} />
        ),
    });
