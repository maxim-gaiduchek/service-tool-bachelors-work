import React, { PropsWithChildren } from 'react';

import { DeleteOutlined } from '@ant-design/icons';
import { App } from 'antd';
import { PATHS } from 'app/router';
import { useTranslation } from 'react-i18next';
import { useNavigate } from 'react-router-dom';

import { GuardedConfirmationButton } from 'components/buttons';

import { ignoreRequestError } from 'features/errors';

import {
    LocationDto,
    useLocationDeleteMutation,
} from 'features/domain/location';
import { REFERENCE_DATA_MANAGEMENT_ROLES } from 'features/domain/user';

interface LocationDeleteButtonProps {
    location: LocationDto;
}

export const LocationDeleteButton: React.FC<
    LocationDeleteButtonProps & PropsWithChildren
> = ({ location, children }) => {
    const { notification } = App.useApp();
    const navigate = useNavigate();

    const { t } = useTranslation('location', { keyPrefix: 'action.delete' });
    const { mutateAsync: deleteLocation } = useLocationDeleteMutation({
        errorTitle: () => t('error', { name: location.name }),
    });

    const onDelete = async () =>
        deleteLocation({ id: location.id })
            .then(() => {
                notification.success({
                    description: t('success', {
                        name: location.name,
                    }),
                });
            })
            .then(() => {
                navigate(PATHS.LOCATIONS.ROOT, { replace: true });
            })
            .catch(ignoreRequestError);

    return (
        <GuardedConfirmationButton
            roles={REFERENCE_DATA_MANAGEMENT_ROLES}
            icon={<DeleteOutlined />}
            hint="delete"
            danger
            title={t('confirmTitle', { name: location.name })}
            description={t('confirmDescription')}
            onConfirm={onDelete}
            disabled={location.deleted}
        >
            {children}
        </GuardedConfirmationButton>
    );
};
