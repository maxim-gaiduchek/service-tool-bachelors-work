import React, { PropsWithChildren } from 'react';

import { DeleteOutlined } from '@ant-design/icons';
import { App } from 'antd';
import { useTranslation } from 'react-i18next';

import { GuardedConfirmationButton } from 'components/buttons';

import { ignoreRequestError } from 'features/errors';

import { UnitDto } from 'features/domain/unit';
import {
    UnitDocumentDto,
    useUnitDocumentDeleteMutation,
} from 'features/domain/unit/document';
import { UNIT_MANAGEMENT_ROLES } from 'features/domain/user';

interface UnitDocumentDeleteButtonProps {
    unit: UnitDto;
    unitDocument: UnitDocumentDto;
}

export const UnitDocumentDeleteButton: React.FC<
    UnitDocumentDeleteButtonProps & PropsWithChildren
> = ({ unit, unitDocument, children }) => {
    const { notification } = App.useApp();

    const { t } = useTranslation('unit', {
        keyPrefix: 'page.detail.document.action.delete',
    });
    const { mutateAsync: deleteUnitDocument } = useUnitDocumentDeleteMutation(
        unit.id,
        {
            errorTitle: () =>
                t('error', {
                    name: unitDocument.name,
                }),
        },
    );

    const onDelete = async () =>
        deleteUnitDocument({ id: unitDocument.id })
            .then(() => {
                notification.success({
                    description: t('success', {
                        name: unitDocument.name,
                    }),
                });
            })
            .catch(ignoreRequestError);

    return (
        <GuardedConfirmationButton
            roles={UNIT_MANAGEMENT_ROLES}
            icon={<DeleteOutlined />}
            hint="delete"
            danger
            title={t('confirmTitle', {
                name: unitDocument.name,
            })}
            description={t('confirmDescription')}
            onConfirm={onDelete}
        >
            {children}
        </GuardedConfirmationButton>
    );
};
