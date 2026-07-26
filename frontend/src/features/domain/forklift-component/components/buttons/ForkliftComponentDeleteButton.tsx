import React, { PropsWithChildren } from 'react';

import { DeleteOutlined } from '@ant-design/icons';
import { App } from 'antd';
import { PATHS } from 'app/router';
import {
    ForkliftComponentDto,
    useForkliftComponentDeleteMutation,
} from 'features/domain/forklift-component';
import { useTranslation } from 'react-i18next';
import { useNavigate } from 'react-router-dom';

import { GuardedConfirmationButton } from 'components/buttons';

interface ForkliftComponentDeleteButtonProps {
    forkliftComponent: ForkliftComponentDto;
}

export const ForkliftComponentDeleteButton: React.FC<
    ForkliftComponentDeleteButtonProps & PropsWithChildren
> = ({ forkliftComponent, children }) => {
    const { mutateAsync: deleteForkliftComponent } =
        useForkliftComponentDeleteMutation();
    const { notification } = App.useApp();
    const navigate = useNavigate();

    const { t } = useTranslation();
    const ns = 'forkliftComponent.action.delete';

    const onDelete = async () =>
        deleteForkliftComponent({ id: forkliftComponent.id })
            .then(() => {
                notification.success({
                    description: t(`${ns}.success`, {
                        serialNumber: forkliftComponent.serialNumber,
                    }),
                });
            })
            .then(() => {
                navigate(PATHS.LOCATIONS.ROOT);
            })
            .catch(() => {
                notification.error({
                    description: t(`${ns}.error`, {
                        serialNumber: forkliftComponent.serialNumber,
                    }),
                });
            });
    
    return (
        <GuardedConfirmationButton
            roles={[
                'ROLE_ADMIN',
                'ROLE_SERVICE_MANAGER',
                'ROLE_SERVICE_COORDINATOR',
            ]}
            icon={<DeleteOutlined />}
            danger
            title={t(`${ns}.confirmTitle`, {
                serialNumber: forkliftComponent.serialNumber,
            })}
            description={t(`${ns}.confirmDescription`)}
            onConfirm={onDelete}
            disabled={forkliftComponent.deleted}
        >
            {children}
        </GuardedConfirmationButton>
    );
};
