import React, { PropsWithChildren } from 'react';

import { DeleteOutlined } from '@ant-design/icons';
import { App } from 'antd';
import { useTranslation } from 'react-i18next';
import { useNavigate } from 'react-router-dom';
import { GuardedConfirmationButton } from 'components/buttons';
import { PATHS } from 'app/router';
import {
    LocationDto,
    useLocationDeleteMutation,
} from 'features/domain/location';

interface LocationDeleteButtonProps {
    location: LocationDto;
}

export const LocationDeleteButton: React.FC<
    LocationDeleteButtonProps & PropsWithChildren
> = ({ location, children }) => {
    const { mutateAsync: deleteLocation } = useLocationDeleteMutation();
    const { notification } = App.useApp();
    const navigate = useNavigate();

    const { t } = useTranslation();
    const ns = 'location.action.delete';

    const onDelete = async () =>
        deleteLocation({ id: location.id })
            .then(() => {
                notification.success({
                    description: t(`${ns}.success`, {
                        name: location.name,
                    }),
                });
            })
            .then(() => {
                navigate(PATHS.LOCATIONS.ROOT);
            })
            .catch(() => {
                notification.error({
                    description: t(`${ns}.error`, { name: location.name }),
                });
            });

    return (
        <GuardedConfirmationButton
            roles={['ROLE_ADMIN', 'ROLE_SERVICE_MANAGER']}
            icon={<DeleteOutlined />}
            danger
            title={t(`${ns}.confirmTitle`, { name: location.name })}
            description={t(`${ns}.confirmDescription`)}
            onConfirm={onDelete}
            disabled={location.deleted}
        >
            {children}
        </GuardedConfirmationButton>
    );
};
