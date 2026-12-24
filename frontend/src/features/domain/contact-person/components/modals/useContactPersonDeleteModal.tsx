import { App } from 'antd';
import { PATHS } from 'app/router';
import { useTranslation } from 'react-i18next';
import { useNavigate } from 'react-router-dom';

import { useLanguageConfig } from 'features/lang';

import {
    ContactPersonDto,
    useContactPersonDeleteMutation,
} from 'features/domain/contact-person';
import { buildUserName, useUserDeleteModal } from 'features/domain/user';

interface UseContactPersonDeleteModalProps {
    contactPerson: ContactPersonDto;
}

export const useContactPersonDeleteModal = ({
    contactPerson,
}: UseContactPersonDeleteModalProps) => {
    const { notification } = App.useApp();
    const navigate = useNavigate();

    const { lang } = useLanguageConfig();
    const { t } = useTranslation('contactPerson', {
        keyPrefix: 'action.delete',
    });
    const fullName = buildUserName(contactPerson, lang);

    const { mutateAsync: deleteContactPerson } = useContactPersonDeleteMutation(
        { errorTitle: () => t('error', { fullName }) },
    );

    const onDelete = async () => {
        await deleteContactPerson({ id: contactPerson.id });
        notification.success({ description: t('success', { fullName }) });
        navigate(PATHS.COMPANIES.CONTACT_PEOPLE.ROOT, { replace: true });
    };

    return useUserDeleteModal({
        user: contactPerson,
        title: t('confirmTitle', { fullName }),
        description: t('confirmDescription'),
        onDelete,
    });
};
