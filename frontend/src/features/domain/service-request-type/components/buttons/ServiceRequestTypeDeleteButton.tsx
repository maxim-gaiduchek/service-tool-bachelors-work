import React, { PropsWithChildren } from 'react';

import { DeleteOutlined } from '@ant-design/icons';
import { App } from 'antd';
import {
    ServiceRequestTypeDto,
    useServiceRequestTypeDeleteMutation,
} from 'features/domain/service-request-type';
import { fetchTranslationOrFallback, useLanguageConfig } from 'features/lang';
import { useTranslation } from 'react-i18next';

import { ConfirmationButton } from 'components/buttons';

interface ServiceRequestTypeDeleteButtonProps {
    serviceRequestType: ServiceRequestTypeDto;
}

export const ServiceRequestTypeDeleteButton: React.FC<
    ServiceRequestTypeDeleteButtonProps & PropsWithChildren
> = ({ serviceRequestType, children }) => {
    const { mutateAsync: deleteServiceRequestType } =
        useServiceRequestTypeDeleteMutation();
    const { notification } = App.useApp();

    const { lang } = useLanguageConfig();
    const { t } = useTranslation();
    const ns = 'serviceRequestType.action.delete';

    const onDelete = async () =>
        deleteServiceRequestType({ id: serviceRequestType.id })
            .then(() => {
                notification.success({
                    description: t(`${ns}.success`, {
                        name: fetchTranslationOrFallback(
                            serviceRequestType.names,
                            lang,
                        ),
                    }),
                });
            })
            .catch(() => {
                notification.error({
                    description: t(`${ns}.error`, {
                        name: fetchTranslationOrFallback(
                            serviceRequestType.names,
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
                    serviceRequestType.names,
                    lang,
                ),
            })}
            description={t(`${ns}.confirmDescription`)}
            onConfirm={onDelete}
            disabled={
                serviceRequestType.emergencyFlag || serviceRequestType.deleted
            }
        >
            {children}
        </ConfirmationButton>
    );
};
