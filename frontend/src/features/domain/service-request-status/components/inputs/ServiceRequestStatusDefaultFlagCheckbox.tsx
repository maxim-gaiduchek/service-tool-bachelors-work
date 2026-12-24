import React from 'react';

import { LoadingOutlined } from '@ant-design/icons';
import { App, Checkbox, Tooltip } from 'antd';
import { useTranslation } from 'react-i18next';

import { ignoreRequestError } from 'features/errors';
import { fetchTranslationOrFallback, useLanguageConfig } from 'features/lang';

import {
    ServiceRequestStatusDto,
    useServiceRequestStatusDefaultFlagUpdateMutation,
} from 'features/domain/service-request-status';

interface ServiceRequestStatusDefaultFlagCheckboxProps {
    status: ServiceRequestStatusDto;
}

export const ServiceRequestStatusDefaultFlagCheckbox: React.FC<
    ServiceRequestStatusDefaultFlagCheckboxProps
> = ({ status }) => {
    const { notification } = App.useApp();
    const { lang } = useLanguageConfig();
    const { t } = useTranslation('serviceRequestStatus', {
        keyPrefix: 'table.defaultFlag.checkbox',
    });
    const { mutateAsync: setDefaultFlag, isPending: loading } =
        useServiceRequestStatusDefaultFlagUpdateMutation({
            errorTitle: () => t('error'),
        });

    const onCheckboxChange = (selected: boolean) => {
        if (!selected) {
            return;
        }
        setDefaultFlag({ id: status.id, entity: { defaultFlag: true } })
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
                checked={status.defaultFlag}
                onChange={(e) => onCheckboxChange(e.target.checked)}
            />
        </Tooltip>
    );
};
