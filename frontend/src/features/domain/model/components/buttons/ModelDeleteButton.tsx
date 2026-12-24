import React from 'react';

import { DeleteOutlined } from '@ant-design/icons';
import { App } from 'antd';
import { useTranslation } from 'react-i18next';

import { ConfirmationButton } from 'components/buttons';

import { ignoreRequestError } from 'features/errors';

import { ModelDto, useModelDeleteMutation } from 'features/domain/model';

interface ModelDeleteButtonProps {
    model: ModelDto;
}

export const ModelDeleteButton: React.FC<ModelDeleteButtonProps> = ({
    model,
}) => {
    const { notification } = App.useApp();

    const { t } = useTranslation('model', { keyPrefix: 'action.delete' });
    const { mutateAsync: deleteModel } = useModelDeleteMutation({
        errorTitle: () => t('error', { name: model.name }),
    });

    const onDelete = async () =>
        deleteModel({ id: model.id })
            .then(() => {
                notification.success({
                    description: t('success', { name: model.name }),
                });
            })
            .catch(ignoreRequestError);

    return (
        <ConfirmationButton
            icon={<DeleteOutlined />}
            hint="delete"
            danger
            title={t('confirmTitle', { name: model.name })}
            description={t('confirmDescription')}
            onConfirm={onDelete}
            disabled={model.deleted}
        />
    );
};
