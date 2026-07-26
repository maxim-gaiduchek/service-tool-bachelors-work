import React, { PropsWithChildren } from 'react';

import { DeleteOutlined } from '@ant-design/icons';
import { App } from 'antd';
import { UnitDto } from 'features/domain/unit';
import {
    UnitDocumentDto,
    useUnitDocumentDeleteMutation,
} from 'features/domain/unit/document';
import { useTranslation } from 'react-i18next';

import { ConfirmationButton } from 'components/buttons';

interface UnitDocumentDeleteButtonProps {
    unit: UnitDto;
    unitDocument: UnitDocumentDto;
}

export const UnitDocumentDeleteButton: React.FC<
    UnitDocumentDeleteButtonProps & PropsWithChildren
> = ({ unit, unitDocument, children }) => {
    const { mutateAsync: deleteUnitDocument } = useUnitDocumentDeleteMutation(
        unit.id,
    );
    const { notification } = App.useApp();

    const { t } = useTranslation();
    const ns = 'unit.page.detail.document.action.delete';

    const onDelete = async () =>
        deleteUnitDocument({ id: unitDocument.id })
            .then(() => {
                notification.success({
                    description: t(`${ns}.success`, {
                        name: unitDocument.name,
                    }),
                });
            })
            .catch(() => {
                notification.error({
                    description: t(`${ns}.error`, {
                        name: unitDocument.name,
                    }),
                });
            });

    return (
        <ConfirmationButton
            icon={<DeleteOutlined />}
            danger
            title={t(`${ns}.confirmTitle`, {
                name: unitDocument.name,
            })}
            description={t(`${ns}.confirmDescription`)}
            onConfirm={onDelete}
        >
            {children}
        </ConfirmationButton>
    );
};
