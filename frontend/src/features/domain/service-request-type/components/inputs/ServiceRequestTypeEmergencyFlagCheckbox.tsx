import React from 'react';

import { LoadingOutlined } from '@ant-design/icons';
import { App, Checkbox, Tooltip } from 'antd';
import {
    ServiceRequestTypeDto,
    useServiceRequestTypeEmergencyFlagUpdateMutation,
} from 'features/domain/service-request-type';
import { fetchTranslationOrFallback, useLanguageConfig } from 'features/lang';
import { useTranslation } from 'react-i18next';

interface ServiceRequestTypeEmergencyFlagCheckboxProps {
    type: ServiceRequestTypeDto;
}

export const ServiceRequestTypeEmergencyFlagCheckbox: React.FC<
    ServiceRequestTypeEmergencyFlagCheckboxProps
> = ({ type }) => {
    const { mutateAsync: setEmergencyFlag, isPending: loading } =
        useServiceRequestTypeEmergencyFlagUpdateMutation();

    const { notification } = App.useApp();
    const { lang } = useLanguageConfig();
    const { t } = useTranslation();
    const ns = 'serviceRequestType.table.emergencyFlag.checkbox';

    const onCheckboxChange = (selected: boolean) => {
        if (!selected) {
            return;
        }
        setEmergencyFlag({ id: type.id, entity: { emergencyFlag: true } })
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
                checked={type.emergencyFlag}
                onChange={(e) => onCheckboxChange(e.target.checked)}
            />
        </Tooltip>
    );
};
