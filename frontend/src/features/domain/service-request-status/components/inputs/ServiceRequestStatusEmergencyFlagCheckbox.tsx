import React from 'react';

import { LoadingOutlined } from '@ant-design/icons';
import { App, Checkbox, Tooltip } from 'antd';
import { useTranslation } from 'react-i18next';

import { ignoreRequestError } from 'features/errors';
import { fetchTranslationOrFallback, useLanguageConfig } from 'features/lang';

import {
    ServiceRequestStatusDto,
    useServiceRequestStatusEmergencyFlagUpdateMutation,
} from 'features/domain/service-request-status';

interface ServiceRequestStatusEmergencyFlagCheckboxProps {
    status: ServiceRequestStatusDto;
}

export const ServiceRequestStatusEmergencyFlagCheckbox: React.FC<
    ServiceRequestStatusEmergencyFlagCheckboxProps
> = ({ status }) => {
    const { notification } = App.useApp();
    const { lang } = useLanguageConfig();
    const { t } = useTranslation('serviceRequestStatus', {
        keyPrefix: 'table.emergencyFlag.checkbox',
    });
    const { mutateAsync: setEmergencyFlag, isPending: loading } =
        useServiceRequestStatusEmergencyFlagUpdateMutation({
            errorTitle: () => t('error'),
        });

    const onCheckboxChange = (selected: boolean) => {
        if (!selected) {
            return;
        }
        setEmergencyFlag({ id: status.id, entity: { emergencyFlag: true } })
            .then((resultDto) => {
                notification.success({
                    description: t('success', {
                        name: fetchTranslationOrFallback(resultDto.names, lang),
                    }),
                });
            })
            .catch(ignoreRequestError);
    };

    if (loading) {
        return <LoadingOutlined spin />;
    }
    return (
        <Tooltip title={t('hint')}>
            <Checkbox
                checked={status.emergencyFlag}
                onChange={(e) => onCheckboxChange(e.target.checked)}
            />
        </Tooltip>
    );
};
