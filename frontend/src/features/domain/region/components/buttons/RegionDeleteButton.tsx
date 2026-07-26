import React, { PropsWithChildren } from 'react';

import { DeleteOutlined } from '@ant-design/icons';
import { App } from 'antd';
import { PATHS } from 'app/router';
import { RegionDto, useRegionDeleteMutation } from 'features/domain/region';
import { useTranslation } from 'react-i18next';
import { useNavigate } from 'react-router-dom';

import { GuardedConfirmationButton } from 'components/buttons';

interface RegionDeleteButtonProps {
    region: RegionDto;
}

export const RegionDeleteButton: React.FC<
    RegionDeleteButtonProps & PropsWithChildren
> = ({ region, children }) => {
    const { mutateAsync: deleteRegion } = useRegionDeleteMutation();
    const { notification } = App.useApp();
    const navigate = useNavigate();

    const { t } = useTranslation();
    const ns = 'region.action.delete';

    const onDelete = async () =>
        deleteRegion({ id: region.id })
            .then(() => {
                notification.success({
                    description: t(`${ns}.success`, {
                        name: region.name,
                    }),
                });
            })
            .then(() => {
                navigate(PATHS.REGIONS.ROOT);
            })
            .catch(() => {
                notification.error({
                    description: t(`${ns}.error`, { name: region.name }),
                });
            });
    return (
        <GuardedConfirmationButton
            roles={['ROLE_ADMIN', 'ROLE_SERVICE_MANAGER']}
            icon={<DeleteOutlined />}
            danger
            title={t(`${ns}.confirmTitle`, { name: region.name })}
            description={t(`${ns}.confirmDescription`)}
            onConfirm={onDelete}
            disabled={region.deleted}
        >
            {children}
        </GuardedConfirmationButton>
    );
};
