import React, { PropsWithChildren } from 'react';

import { DeleteOutlined } from '@ant-design/icons';
import { App } from 'antd';
import {
    EquipmentTypeDto,
    useEquipmentTypeDeleteMutation,
} from 'features/domain/equipment-type';
import { fetchTranslationOrFallback, useLanguageConfig } from 'features/lang';
import { useTranslation } from 'react-i18next';

import { ConfirmationButton } from 'components/buttons';

interface EquipmentTypeDeleteButtonProps {
    equipmentType: EquipmentTypeDto;
}

export const EquipmentTypeDeleteButton: React.FC<
    EquipmentTypeDeleteButtonProps & PropsWithChildren
> = ({ equipmentType, children }) => {
    const { mutateAsync: deleteEquipmentType } =
        useEquipmentTypeDeleteMutation();
    const { notification } = App.useApp();

    const { lang } = useLanguageConfig();
    const { t } = useTranslation();
    const ns = 'equipmentType.action.delete';

    const onDelete = async () =>
        deleteEquipmentType({ id: equipmentType.id })
            .then(() => {
                notification.success({
                    description: t(`${ns}.success`, {
                        name: fetchTranslationOrFallback(
                            equipmentType.names,
                            lang,
                        ),
                    }),
                });
            })
            .catch(() => {
                notification.error({
                    description: t(`${ns}.error`, {
                        name: fetchTranslationOrFallback(
                            equipmentType.names,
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
                name: fetchTranslationOrFallback(equipmentType.names, lang),
            })}
            description={t(`${ns}.confirmDescription`)}
            onConfirm={onDelete}
            disabled={equipmentType.deleted}
        >
            {children}
        </ConfirmationButton>
    );
};
