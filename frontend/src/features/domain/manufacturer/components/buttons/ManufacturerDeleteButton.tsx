import React, { PropsWithChildren } from 'react';

import { DeleteOutlined } from '@ant-design/icons';
import { App } from 'antd';
import {
    ManufacturerDto,
    useManufacturerDeleteMutation,
} from 'features/domain/manufacturer';
import { useTranslation } from 'react-i18next';

import { ConfirmationButton } from 'components/buttons';

interface ManufacturerDeleteButtonProps {
    manufacturer: ManufacturerDto;
}

export const ManufacturerDeleteButton: React.FC<
    ManufacturerDeleteButtonProps & PropsWithChildren
> = ({ manufacturer, children }) => {
    const { mutateAsync: deleteManufacturer } = useManufacturerDeleteMutation();
    const { notification } = App.useApp();

    const { t } = useTranslation();
    const ns = 'manufacturer.action.delete';

    const onDelete = async () =>
        deleteManufacturer({ id: manufacturer.id })
            .then(() => {
                notification.success({
                    description: t(`${ns}.success`, {
                        name: manufacturer.name,
                    }),
                });
            })
            .catch(() => {
                notification.error({
                    description: t(`${ns}.error`, { name: manufacturer.name }),
                });
            });

    return (
        <ConfirmationButton
            icon={<DeleteOutlined />}
            danger
            title={t(`${ns}.confirmTitle`, { name: manufacturer.name })}
            description={t(`${ns}.confirmDescription`)}
            onConfirm={onDelete}
            disabled={manufacturer.deleted}
        >
            {children}
        </ConfirmationButton>
    );
};
