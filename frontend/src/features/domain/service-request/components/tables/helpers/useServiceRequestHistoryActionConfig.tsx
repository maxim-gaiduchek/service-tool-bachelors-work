import {
    FileDoneOutlined,
    FireOutlined,
    PlusOutlined,
} from '@ant-design/icons';
import { ServiceRequestDto } from 'features/domain/service-request';
import { HistoryTableProps } from 'features/domain/history';
import React from 'react';

export const useServiceRequestHistoryActionConfig =
    (): HistoryTableProps<ServiceRequestDto>['actionConfigs'] => {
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
        ];
    };
