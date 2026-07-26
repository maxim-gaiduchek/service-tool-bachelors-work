import React, { PropsWithChildren } from 'react';

import { DeleteOutlined } from '@ant-design/icons';
import { App } from 'antd';
import { PATHS } from 'app/router';
import {
    ForkliftDto,
    useForkliftDeleteMutation,
} from 'features/domain/forklift';
import { useTranslation } from 'react-i18next';
import { useNavigate } from 'react-router-dom';

import { GuardedConfirmationButton } from 'components/buttons';

interface ForkliftDeleteButtonProps {
    forklift: ForkliftDto;
}

export const ForkliftDeleteButton: React.FC<
    ForkliftDeleteButtonProps & PropsWithChildren
> = ({ forklift, children }) => {
    const { mutateAsync: deleteForklift } = useForkliftDeleteMutation();
    const { notification } = App.useApp();
    const navigate = useNavigate();

    const { t } = useTranslation();
    const ns = 'forklift.action.delete';

    const onDelete = async () =>
        deleteForklift({ id: forklift.id })
            .then(() => {
                notification.success({
                    description: t(`${ns}.success`, {
                        serialNumber: forklift.serialNumber,
                    }),
                });
            })
            .then(() => {
                navigate(PATHS.FORKLIFTS.ROOT);
            })
            .catch(() => {
                notification.error({
                    description: t(`${ns}.error`, {
                        serialNumber: forklift.serialNumber,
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
                serialNumber: forklift.serialNumber,
            })}
            description={t(`${ns}.confirmDescription`)}
            onConfirm={onDelete}
            disabled={forklift.deleted}
        >
            {children}
        </GuardedConfirmationButton>
    );
};
