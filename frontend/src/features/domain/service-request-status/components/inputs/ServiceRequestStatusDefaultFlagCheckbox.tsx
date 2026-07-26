import React from 'react';

import { LoadingOutlined } from '@ant-design/icons';
import { App, Checkbox, Tooltip } from 'antd';
import {
    ServiceRequestStatusDto,
    useServiceRequestStatusDefaultFlagUpdateMutation,
} from 'features/domain/service-request-status';
import { fetchTranslationOrFallback, useLanguageConfig } from 'features/lang';
import { useTranslation } from 'react-i18next';

interface ServiceRequestStatusDefaultFlagCheckboxProps {
    status: ServiceRequestStatusDto;
}

export const ServiceRequestStatusDefaultFlagCheckbox: React.FC<
    ServiceRequestStatusDefaultFlagCheckboxProps
> = ({ status }) => {
    const { mutateAsync: setDefaultFlag, isPending: loading } =
        useServiceRequestStatusDefaultFlagUpdateMutation();

    const { notification } = App.useApp();
    const { lang } = useLanguageConfig();
    const { t } = useTranslation();
    const ns = 'serviceRequestStatus.table.defaultFlag.checkbox';

    const onCheckboxChange = (selected: boolean) => {
        if (!selected) {
            return;
        }
        setDefaultFlag({ id: status.id, entity: { defaultFlag: true } })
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
                checked={status.defaultFlag}
                onChange={(e) => onCheckboxChange(e.target.checked)}
            />
        </Tooltip>
    );
};
