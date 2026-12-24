import React from 'react';

import { LoadingOutlined } from '@ant-design/icons';
import { App, Checkbox, Tooltip } from 'antd';
import { useTranslation } from 'react-i18next';

import { ignoreRequestError } from 'features/errors';
import { fetchTranslationOrFallback, useLanguageConfig } from 'features/lang';

import {
    ServiceRequestTypeDto,
    useServiceRequestTypeEmergencyFlagUpdateMutation,
} from 'features/domain/service-request-type';

interface ServiceRequestTypeEmergencyFlagCheckboxProps {
    type: ServiceRequestTypeDto;
}

export const ServiceRequestTypeEmergencyFlagCheckbox: React.FC<
    ServiceRequestTypeEmergencyFlagCheckboxProps
> = ({ type }) => {
    const { notification } = App.useApp();
    const { lang } = useLanguageConfig();
    const { t } = useTranslation('serviceRequestType', {
        keyPrefix: 'table.emergencyFlag.checkbox',
    });
    const { mutateAsync: setEmergencyFlag, isPending: loading } =
        useServiceRequestTypeEmergencyFlagUpdateMutation({
            errorTitle: () => t('error'),
        });

    const onCheckboxChange = (selected: boolean) => {
        if (!selected) {
            return;
        }
        setEmergencyFlag({ id: type.id, entity: { emergencyFlag: true } })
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
                checked={type.emergencyFlag}
                onChange={(e) => onCheckboxChange(e.target.checked)}
            />
        </Tooltip>
    );
};
