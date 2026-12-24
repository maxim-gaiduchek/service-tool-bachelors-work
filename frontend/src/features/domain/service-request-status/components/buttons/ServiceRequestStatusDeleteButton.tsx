import React, { PropsWithChildren } from 'react';

import { DeleteOutlined } from '@ant-design/icons';
import { App } from 'antd';
import { useTranslation } from 'react-i18next';

import { ConfirmationButton } from 'components/buttons';

import { ignoreRequestError } from 'features/errors';
import { fetchTranslationOrFallback, useLanguageConfig } from 'features/lang';

import {
    ServiceRequestStatusDto,
    useServiceRequestStatusDeleteMutation,
} from 'features/domain/service-request-status';

interface ServiceRequestStatusDeleteButtonProps {
    serviceRequestStatus: ServiceRequestStatusDto;
}

export const ServiceRequestStatusDeleteButton: React.FC<
    ServiceRequestStatusDeleteButtonProps & PropsWithChildren
> = ({ serviceRequestStatus, children }) => {
    const { notification } = App.useApp();

    const { lang } = useLanguageConfig();
    const { t } = useTranslation('serviceRequestStatus', {
        keyPrefix: 'action.delete',
    });
    const { mutateAsync: deleteServiceRequestStatus } =
        useServiceRequestStatusDeleteMutation({
            errorTitle: () =>
                t('error', {
                    name: fetchTranslationOrFallback(
                        serviceRequestStatus.names,
                        lang,
                    ),
                }),
        });

    const onDelete = async () =>
        deleteServiceRequestStatus({ id: serviceRequestStatus.id })
            .then(() => {
                notification.success({
                    description: t('success', {
                        name: fetchTranslationOrFallback(
                            serviceRequestStatus.names,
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
                    serviceRequestStatus.names,
                    lang,
                ),
            })}
            description={t('confirmDescription')}
            onConfirm={onDelete}
            disabled={
                serviceRequestStatus.defaultFlag ||
                serviceRequestStatus.emergencyFlag ||
                serviceRequestStatus.deleted
            }
        >
            {children}
        </ConfirmationButton>
    );
};
