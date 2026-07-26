import React from 'react';

import { LoadingOutlined } from '@ant-design/icons';
import { App, Checkbox, Tooltip } from 'antd';
import {
    ServiceRequestStatusDto,
    useServiceRequestStatusEmergencyFlagUpdateMutation,
} from 'features/domain/service-request-status';
import { fetchTranslationOrFallback, useLanguageConfig } from 'features/lang';
import { useTranslation } from 'react-i18next';

interface ServiceRequestStatusEmergencyFlagCheckboxProps {
    status: ServiceRequestStatusDto;
}

export const ServiceRequestStatusEmergencyFlagCheckbox: React.FC<
    ServiceRequestStatusEmergencyFlagCheckboxProps
> = ({ status }) => {
    const { mutateAsync: setEmergencyFlag, isPending: loading } =
        useServiceRequestStatusEmergencyFlagUpdateMutation();

    const { notification } = App.useApp();
    const { lang } = useLanguageConfig();
    const { t } = useTranslation();
    const ns = 'serviceRequestStatus.table.emergencyFlag.checkbox';

    const onCheckboxChange = (selected: boolean) => {
        if (!selected) {
            return;
        }
        setEmergencyFlag({ id: status.id, entity: { emergencyFlag: true } })
            .then((resultDto) => {
                notification.success({
                    description: t(`${ns}.success`, {
                        name: fetchTranslationOrFallback(resultDto.names, lang),
                    }),
                });
            })
            .catch(() => {
                notification.error({
                    description: t(`${ns}.error`),
                });
            });
    };

    if (loading) {
        return <LoadingOutlined spin />;
    }
    return (
        <Tooltip title={t(`${ns}.hint`)}>
            <Checkbox
                checked={status.emergencyFlag}
                onChange={(e) => onCheckboxChange(e.target.checked)}
            />
        </Tooltip>
    );
};
