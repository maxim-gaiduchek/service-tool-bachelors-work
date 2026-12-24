import React from 'react';

import {
    FileDoneOutlined,
    FireOutlined,
    PlusOutlined,
} from '@ant-design/icons';

import { useCustomFieldsHistoryActionConfig } from 'features/domain/custom-field';
import { HistoryTableProps } from 'features/domain/history';
import { ServiceRequestDto } from 'features/domain/service-request';

export const useServiceRequestHistoryActionConfig =
    (): HistoryTableProps<ServiceRequestDto>['actionConfigs'] => {
        const customFieldsActionConfig = useCustomFieldsHistoryActionConfig();
        return [
            {
                action: 'CREATE_SERVICE_REQUEST',
            },
            {
                action: 'CREATE_EMERGENCE_SERVICE_REQUEST',
                icon: (
                    <>
                        <FireOutlined /> <PlusOutlined />
                    </>
                ),
            },
            {
                action: 'UPDATE_SERVICE_REQUEST',
            },
            {
                action: 'CLOSE_SERVICE_REQUEST',
                icon: <FileDoneOutlined />,
            },
            customFieldsActionConfig,
        ];
    };
