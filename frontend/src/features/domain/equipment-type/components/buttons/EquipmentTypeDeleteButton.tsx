import React, { PropsWithChildren } from 'react';

import { DeleteOutlined } from '@ant-design/icons';
import { App } from 'antd';
import { useTranslation } from 'react-i18next';

import { ConfirmationButton } from 'components/buttons';

import { ignoreRequestError } from 'features/errors';
import { fetchTranslationOrFallback, useLanguageConfig } from 'features/lang';

import {
    EquipmentTypeDto,
    useEquipmentTypeDeleteMutation,
} from 'features/domain/equipment-type';

interface EquipmentTypeDeleteButtonProps {
    equipmentType: EquipmentTypeDto;
}

export const EquipmentTypeDeleteButton: React.FC<
    EquipmentTypeDeleteButtonProps & PropsWithChildren
> = ({ equipmentType, children }) => {
    const { notification } = App.useApp();

    const { lang } = useLanguageConfig();
    const { t } = useTranslation('equipmentType', {
        keyPrefix: 'action.delete',
    });
    const { mutateAsync: deleteEquipmentType } = useEquipmentTypeDeleteMutation(
        {
            errorTitle: () =>
                t('error', {
                    name: fetchTranslationOrFallback(equipmentType.names, lang),
                }),
        },
    );

    const onDelete = async () =>
        deleteEquipmentType({ id: equipmentType.id })
            .then(() => {
                notification.success({
                    description: t('success', {
                        name: fetchTranslationOrFallback(
                            equipmentType.names,
                            lang,
                        ),
                    }),
                });
            })
            .catch(ignoreRequestError);

    return (
        <ConfirmationButton
            icon={<DeleteOutlined />}
            hint="delete"
            danger
            title={t('confirmTitle', {
                name: fetchTranslationOrFallback(equipmentType.names, lang),
            })}
            description={t('confirmDescription')}
            onConfirm={onDelete}
            disabled={equipmentType.deleted}
        >
            {children}
        </ConfirmationButton>
    );
};
