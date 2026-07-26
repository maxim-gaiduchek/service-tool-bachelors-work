import React, { PropsWithChildren } from 'react';

import { DeleteOutlined } from '@ant-design/icons';
import { App } from 'antd';
import {
    ServiceRequestStatusDto,
    useServiceRequestStatusDeleteMutation,
} from 'features/domain/service-request-status';
import { fetchTranslationOrFallback, useLanguageConfig } from 'features/lang';
import { useTranslation } from 'react-i18next';

import { ConfirmationButton } from 'components/buttons';

interface ServiceRequestStatusDeleteButtonProps {
    serviceRequestStatus: ServiceRequestStatusDto;
}

export const ServiceRequestStatusDeleteButton: React.FC<
    ServiceRequestStatusDeleteButtonProps & PropsWithChildren
> = ({ serviceRequestStatus, children }) => {
    const { mutateAsync: deleteServiceRequestStatus } =
        useServiceRequestStatusDeleteMutation();
    const { notification } = App.useApp();

    const { lang } = useLanguageConfig();
    const { t } = useTranslation();
    const ns = 'serviceRequestStatus.action.delete';

    const onDelete = async () =>
        deleteServiceRequestStatus({ id: serviceRequestStatus.id })
            .then(() => {
                notification.success({
                    description: t(`${ns}.success`, {
                        name: fetchTranslationOrFallback(
                            serviceRequestStatus.names,
                            lang,
                        ),
                    }),
                });
            })
            .catch(() => {
                notification.error({
                    description: t(`${ns}.error`, {
                        name: fetchTranslationOrFallback(
                            serviceRequestStatus.names,
                            lang,
                        ),
                    }),
                });
            });
    return (
        <ConfirmationButton
            icon={<DeleteOutlined />}
            danger
            title={t(`${ns}.confirmTitle`, {
                name: fetchTranslationOrFallback(
                    serviceRequestStatus.names,
                    lang,
                ),
            })}
            description={t(`${ns}.confirmDescription`)}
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
