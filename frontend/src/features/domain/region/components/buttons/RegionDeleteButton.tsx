import React, { PropsWithChildren } from 'react';

import { DeleteOutlined } from '@ant-design/icons';
import { App } from 'antd';
import { PATHS } from 'app/router';
import { useTranslation } from 'react-i18next';
import { useNavigate } from 'react-router-dom';

import { GuardedConfirmationButton } from 'components/buttons';

import { ignoreRequestError } from 'features/errors';

import { RegionDto, useRegionDeleteMutation } from 'features/domain/region';
import { REFERENCE_DATA_MANAGEMENT_ROLES } from 'features/domain/user';

interface RegionDeleteButtonProps {
    region: RegionDto;
}

export const RegionDeleteButton: React.FC<
    RegionDeleteButtonProps & PropsWithChildren
> = ({ region, children }) => {
    const { notification } = App.useApp();
    const navigate = useNavigate();

    const { t } = useTranslation('region', { keyPrefix: 'action.delete' });
    const { mutateAsync: deleteRegion } = useRegionDeleteMutation({
        errorTitle: () => t('error', { name: region.name }),
    });

    const onDelete = async () =>
        deleteRegion({ id: region.id })
            .then(() => {
                notification.success({
                    description: t('success', {
                        name: region.name,
                    }),
                });
            })
            .then(() => {
                navigate(PATHS.REGIONS.ROOT, { replace: true });
            })
            .catch(ignoreRequestError);
    return (
        <GuardedConfirmationButton
            roles={REFERENCE_DATA_MANAGEMENT_ROLES}
            icon={<DeleteOutlined />}
            hint="delete"
            danger
            title={t('confirmTitle', { name: region.name })}
            description={t('confirmDescription')}
            onConfirm={onDelete}
            disabled={region.deleted}
        >
            {children}
        </GuardedConfirmationButton>
    );
};
