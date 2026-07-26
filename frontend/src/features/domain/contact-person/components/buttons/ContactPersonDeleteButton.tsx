import React, { PropsWithChildren } from 'react';

import { DeleteOutlined } from '@ant-design/icons';
import { App } from 'antd';
import { PATHS } from 'app/router';
import { buildUserName } from 'features/domain/user';
import {
    ContactPersonDto,
    useContactPersonDeleteMutation,
} from 'features/domain/contact-person';
import { useLanguageConfig } from 'features/lang';
import { useTranslation } from 'react-i18next';
import { useNavigate } from 'react-router-dom';

import { ConfirmationButton } from 'components/buttons';

interface ContactPersonDeleteButtonProps {
    contactPerson: ContactPersonDto;
}

export const ContactPersonDeleteButton: React.FC<
    ContactPersonDeleteButtonProps & PropsWithChildren
> = ({ contactPerson, children }) => {
    const { mutateAsync: deleteContactPerson } =
        useContactPersonDeleteMutation();
    const { notification } = App.useApp();
    const navigate = useNavigate();

    const { lang } = useLanguageConfig();
    const { t } = useTranslation();
    const ns = 'contactPerson.page.actions.delete';

    const onDelete = async () =>
        deleteContactPerson({ id: contactPerson.id })
            .then(() => {
                notification.success({
                    description: t(`${ns}.success`, {
                        fullName: buildUserName(contactPerson, lang),
                    }),
                });
            })
            .then(() => {
                navigate(PATHS.COMPANIES.CONTRACTS.ROOT);
            })
            .catch(() => {
                notification.error({
                    description: t(`${ns}.error`, {
                        fullName: buildUserName(contactPerson, lang),
                    }),
                });
            });

    return (
        <ConfirmationButton
            icon={<DeleteOutlined />}
            danger
            title={t(`${ns}.confirmTitle`, {
                fullName: buildUserName(contactPerson, lang),
            })}
            description={t(`${ns}.confirmDescription`)}
            onConfirm={onDelete}
        >
            {children}
        </ConfirmationButton>
    );
};
