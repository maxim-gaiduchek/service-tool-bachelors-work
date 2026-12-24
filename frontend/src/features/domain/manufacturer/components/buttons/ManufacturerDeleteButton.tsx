import React, { PropsWithChildren } from 'react';

import { DeleteOutlined } from '@ant-design/icons';
import { App } from 'antd';
import { useTranslation } from 'react-i18next';

import { ConfirmationButton } from 'components/buttons';

import { ignoreRequestError } from 'features/errors';

import {
    ManufacturerDto,
    useManufacturerDeleteMutation,
} from 'features/domain/manufacturer';

interface ManufacturerDeleteButtonProps {
    manufacturer: ManufacturerDto;
}

export const ManufacturerDeleteButton: React.FC<
    ManufacturerDeleteButtonProps & PropsWithChildren
> = ({ manufacturer, children }) => {
    const { notification } = App.useApp();

    const { t } = useTranslation('manufacturer', {
        keyPrefix: 'action.delete',
    });
    const { mutateAsync: deleteManufacturer } = useManufacturerDeleteMutation({
        errorTitle: () => t('error', { name: manufacturer.name }),
    });

    const onDelete = async () =>
        deleteManufacturer({ id: manufacturer.id })
            .then(() => {
                notification.success({
                    description: t('success', {
                        name: manufacturer.name,
                    }),
                });
            })
            .catch(ignoreRequestError);

    return (
        <ConfirmationButton
            icon={<DeleteOutlined />}
            hint="delete"
            danger
            title={t('confirmTitle', { name: manufacturer.name })}
            description={t('confirmDescription')}
            onConfirm={onDelete}
            disabled={manufacturer.deleted}
        >
            {children}
        </ConfirmationButton>
    );
};
