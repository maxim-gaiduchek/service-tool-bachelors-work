import React, { PropsWithChildren } from 'react';

import { DeleteOutlined } from '@ant-design/icons';
import { App } from 'antd';
import { PATHS } from 'app/router';
import { useTranslation } from 'react-i18next';
import { useNavigate } from 'react-router-dom';

import { GuardedConfirmationButton } from 'components/buttons';

import { ignoreRequestError } from 'features/errors';

import { TruckDto, useTruckDeleteMutation } from 'features/domain/truck';
import { UNIT_MANAGEMENT_ROLES } from 'features/domain/user';

interface TruckDeleteButtonProps {
    truck: TruckDto;
}

export const TruckDeleteButton: React.FC<
    TruckDeleteButtonProps & PropsWithChildren
> = ({ truck, children }) => {
    const { notification } = App.useApp();
    const navigate = useNavigate();

    const { t } = useTranslation('truck', { keyPrefix: 'action.delete' });
    const { mutateAsync: deleteTruck } = useTruckDeleteMutation({
        errorTitle: () =>
            t('error', {
                serialNumber: truck.serialNumber,
            }),
    });

    const onDelete = async () =>
        deleteTruck({ id: truck.id })
            .then(() => {
                notification.success({
                    description: t('success', {
                        serialNumber: truck.serialNumber,
                    }),
                });
            })
            .then(() => {
                navigate(PATHS.TRUCKS.ROOT, { replace: true });
            })
            .catch(ignoreRequestError);

    return (
        <GuardedConfirmationButton
            roles={UNIT_MANAGEMENT_ROLES}
            icon={<DeleteOutlined />}
            hint="delete"
            danger
            title={t('confirmTitle', {
                serialNumber: truck.serialNumber,
            })}
            description={t('confirmDescription')}
            onConfirm={onDelete}
            disabled={truck.deleted}
        >
            {children}
        </GuardedConfirmationButton>
    );
};
