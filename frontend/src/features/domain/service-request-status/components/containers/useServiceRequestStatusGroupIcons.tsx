import { ReactNode } from 'react';

import {
    CheckCircleOutlined,
    ClockCircleOutlined,
    CloseCircleOutlined,
    PauseCircleOutlined,
    QuestionCircleOutlined,
    SyncOutlined,
} from '@ant-design/icons';
import { theme } from 'antd';
import { ServiceRequestStatusGroupWithUndefined } from 'features/domain/service-request-status';

export const useServiceRequestStatusGroupIcons = (): Record<
    ServiceRequestStatusGroupWithUndefined,
    ReactNode
> => {
    const { token } = theme.useToken();
    return {
        PENDING: <ClockCircleOutlined style={{ color: token.colorWarning }} />,
        IN_PROGRESS: (
            <SyncOutlined spin style={{ color: token.colorPrimary }} />
        ),
        POSTPONED: (
            <PauseCircleOutlined style={{ color: token.colorWarning }} />
        ),
        SUCCESSFUL: (
            <CheckCircleOutlined style={{ color: token.colorSuccess }} />
        ),
        CANCELED: <CloseCircleOutlined style={{ color: token.colorError }} />,
        UNDEFINED: (
            <QuestionCircleOutlined
                style={{ color: token.colorTextSecondary }}
            />
        ),
    };
};
