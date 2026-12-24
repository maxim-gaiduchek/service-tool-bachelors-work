import React, { PropsWithChildren } from 'react';

import { DeleteOutlined } from '@ant-design/icons';
import { App } from 'antd';
import { useTranslation } from 'react-i18next';

import { ConfirmationButton } from 'components/buttons';

import { ignoreRequestError } from 'features/errors';
import { fetchTranslationOrFallback, useLanguageConfig } from 'features/lang';

import {
    ServiceRequestTypeDto,
    useServiceRequestTypeDeleteMutation,
} from 'features/domain/service-request-type';

interface ServiceRequestTypeDeleteButtonProps {
    serviceRequestType: ServiceRequestTypeDto;
}

export const ServiceRequestTypeDeleteButton: React.FC<
    ServiceRequestTypeDeleteButtonProps & PropsWithChildren
> = ({ serviceRequestType, children }) => {
    const { notification } = App.useApp();

    const { lang } = useLanguageConfig();
    const { t } = useTranslation('serviceRequestType', {
        keyPrefix: 'action.delete',
    });
    const { mutateAsync: deleteServiceRequestType } =
        useServiceRequestTypeDeleteMutation({
            errorTitle: () =>
                t('error', {
                    name: fetchTranslationOrFallback(
                        serviceRequestType.names,
                        lang,
                    ),
                }),
        });

    const onDelete = async () =>
        deleteServiceRequestType({ id: serviceRequestType.id })
            .then(() => {
                notification.success({
                    description: t('success', {
                        name: fetchTranslationOrFallback(
                            serviceRequestType.names,
                            lang,
                        ),
                    }),
                });
            })
            .catch(ignoreRequestError);
    return (
        <ConfirmationButton
            icon={<DeleteOutlined />}
            hint="delete"
            danger
            title={t('confirmTitle', {
                name: fetchTranslationOrFallback(
                    serviceRequestType.names,
                    lang,
                ),
            })}
            description={t('confirmDescription')}
            onConfirm={onDelete}
            disabled={
                serviceRequestType.emergencyFlag || serviceRequestType.deleted
            }
        >
            {children}
        </ConfirmationButton>
    );
};
